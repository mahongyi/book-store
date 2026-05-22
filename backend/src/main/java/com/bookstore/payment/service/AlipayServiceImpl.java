package com.bookstore.payment.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import com.bookstore.order.entity.Order;
import com.bookstore.order.mapper.OrderMapper;
import com.bookstore.payment.config.PaymentProperties;
import com.bookstore.payment.dto.PayRequest;
import com.bookstore.payment.dto.PayResponse;
import com.bookstore.payment.entity.PaymentRecord;
import com.bookstore.payment.mapper.PaymentRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service("alipayService")
@RequiredArgsConstructor
public class AlipayServiceImpl implements PaymentService {

    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String CHARSET = "UTF-8";
    private static final String SIGN_TYPE = "RSA2";
    private static final String FORMAT = "json";
    private static final String VERSION = "1.0";
    private static final String METHOD = "alipay.trade.page.pay";

    private final PaymentProperties paymentProperties;
    private final OrderMapper orderMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayResponse createPayment(PayRequest request) {
        Order order = orderMapper.selectOne(
                Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, request.getOrderNo()));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus())) {
            throw new BusinessException(ResultCode.PAYMENT_ALREADY_PAID);
        }

        PaymentRecord record = new PaymentRecord();
        record.setOrderNo(request.getOrderNo());
        record.setPaymentMethod("ALIPAY");
        record.setTotalAmount(order.getPaymentAmount());
        record.setStatus("PENDING");
        paymentRecordMapper.insert(record);

        PaymentProperties.Alipay alipayConfig = paymentProperties.getAlipay();

        // Build request parameters
        Map<String, String> params = new LinkedHashMap<>();
        params.put("app_id", alipayConfig.getAppId());
        params.put("method", METHOD);
        params.put("format", FORMAT);
        params.put("return_url", paymentProperties.getNotifyDomain() + alipayConfig.getReturnUrl());
        params.put("charset", CHARSET);
        params.put("sign_type", SIGN_TYPE);
        params.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        params.put("version", VERSION);
        params.put("notify_url", paymentProperties.getNotifyDomain() + alipayConfig.getNotifyUrl());
        params.put("biz_content", JSONUtil.createObj()
                .set("out_trade_no", request.getOrderNo())
                .set("product_code", "FAST_INSTANT_TRADE_PAY")
                .set("total_amount", order.getPaymentAmount().toString())
                .set("subject", "网上书店-订单" + request.getOrderNo())
                .toString());

        // Generate sign
        String sign = generateSign(params, alipayConfig.getAppPrivateKey());
        params.put("sign", sign);

        // Build the full URL with encoded params
        String payUrl = GATEWAY_URL + "?" + buildQueryString(params);

        return PayResponse.builder()
                .payUrl(payUrl)
                .totalAmount(order.getPaymentAmount().longValue())
                .orderNo(request.getOrderNo())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleNotify(String paymentMethod, String notifyData) {
        Map<String, String> params = parseFormData(notifyData);
        String tradeStatus = params.get("trade_status");
        String outTradeNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");

        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            return "fail";
        }

        processPaymentSuccess(outTradeNo, "ALIPAY", tradeNo, JSONUtil.toJsonStr(params));
        return "success";
    }

    @Override
    public boolean verifySignature(String paymentMethod, Object params) {
        @SuppressWarnings("unchecked")
        Map<String, String> signParams = (Map<String, String>) params;
        String sign = signParams.remove("sign");
        String signType = signParams.getOrDefault("sign_type", SIGN_TYPE);

        String content = buildSignContent(signParams);
        try {
            return verifySign(content, sign, paymentProperties.getAlipay().getAlipayPublicKey());
        } catch (Exception e) {
            log.error("Alipay signature verification failed", e);
            return false;
        }
    }

    public PayResponse queryPayment(String orderNo) {
        Order order = orderMapper.selectOne(
                Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (order == null) return null;

        return PayResponse.builder()
                .orderNo(order.getOrderNo())
                .totalAmount(order.getPaymentAmount().longValue())
                .orderStatus(order.getOrderStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentTime(order.getPaymentTime() != null ? order.getPaymentTime().toString() : null)
                .build();
    }

    private void processPaymentSuccess(String orderNo, String method, String tradeNo, String notifyData) {
        Order order = orderMapper.selectOne(
                Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (order == null || !"PENDING_PAYMENT".equals(order.getOrderStatus())) return;

        order.setOrderStatus("PAID");
        order.setPaymentMethod(method);
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);

        PaymentRecord record = paymentRecordMapper.selectOne(
                Wrappers.<PaymentRecord>lambdaQuery().eq(PaymentRecord::getOrderNo, orderNo));
        if (record != null) {
            record.setStatus("SUCCESS");
            record.setTradeNo(tradeNo);
            record.setNotifyData(notifyData);
            record.setNotifyTime(LocalDateTime.now());
            paymentRecordMapper.updateById(record);
        }
    }

    private String generateSign(Map<String, String> params, String privateKeyStr) {
        String content = buildSignContent(params);
        try {
            return sign(content, privateKeyStr);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "支付宝签名生成失败");
        }
    }

    private String buildSignContent(Map<String, String> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        keys.remove("sign");
        keys.remove("sign_type");
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            String value = params.get(key);
            if (value != null && !value.isEmpty()) {
                sb.append(key).append("=").append(value).append("&");
            }
        }
        return sb.substring(0, sb.length() - 1);
    }

    private String sign(String content, String privateKeyStr) throws Exception {
        String key = privateKeyStr
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = kf.generatePrivate(spec);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    private boolean verifySign(String content, String sign, String publicKeyStr) throws Exception {
        String key = publicKeyStr
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(key);
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        java.security.PublicKey publicKey = kf.generatePublic(spec);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        return signature.verify(Base64.getDecoder().decode(sign));
    }

    private String buildQueryString(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            try {
                sb.append(entry.getKey()).append("=")
                        .append(URLEncoder.encode(entry.getValue(), CHARSET)).append("&");
            } catch (Exception e) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        return sb.substring(0, sb.length() - 1);
    }

    private Map<String, String> parseFormData(String formData) {
        Map<String, String> map = new LinkedHashMap<>();
        if (formData == null || formData.isBlank()) return map;
        for (String pair : formData.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    map.put(kv[0], java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                } catch (Exception e) {
                    map.put(kv[0], kv[1]);
                }
            } else if (kv.length == 1) {
                map.put(kv[0], "");
            }
        }
        return map;
    }
}
