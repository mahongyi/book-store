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
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.CloseOrderRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.Base64;

@Slf4j
@Service("wechatPayService")
@RequiredArgsConstructor
public class WechatPayServiceImpl implements PaymentService {

    private final PaymentProperties paymentProperties;
    private final OrderMapper orderMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    private NativePayService nativePayService;
    private Config config;

    @jakarta.annotation.PostConstruct
    public void init() {
        try {
            PaymentProperties.WechatPay wechatConfig = paymentProperties.getWechatPay();
            this.config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(wechatConfig.getMchId())
                    .privateKeyFromPath(wechatConfig.getPrivateKeyPath())
                    .merchantSerialNumber(wechatConfig.getMerchantSerialNo())
                    .apiV3Key(wechatConfig.getApiV3Key())
                    .build();
            this.nativePayService = new NativePayService.Builder().config(config).build();
        } catch (Exception e) {
            log.error("WeChat Pay init failed. Payments will not work until config is set.", e);
        }
    }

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
        record.setPaymentMethod("WECHAT_PAY");
        record.setTotalAmount(order.getPaymentAmount());
        record.setStatus("PENDING");
        paymentRecordMapper.insert(record);

        if (nativePayService == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "微信支付未配置，请先配置支付参数");
        }

        PaymentProperties.WechatPay wechatConfig = paymentProperties.getWechatPay();

        Amount amount = new Amount();
        amount.setTotal(order.getPaymentAmount().multiply(java.math.BigDecimal.valueOf(100)).intValue());
        amount.setCurrency("CNY");

        PrepayRequest prepayRequest = new PrepayRequest();
        prepayRequest.setAppid(wechatConfig.getAppId());
        prepayRequest.setMchid(wechatConfig.getMchId());
        prepayRequest.setDescription("网上书店-订单" + request.getOrderNo());
        prepayRequest.setOutTradeNo(request.getOrderNo());
        prepayRequest.setNotifyUrl(paymentProperties.getNotifyDomain() + wechatConfig.getNotifyUrl());
        prepayRequest.setAmount(amount);

        try {
            PrepayResponse response = nativePayService.prepay(prepayRequest);
            String codeUrl = response.getCodeUrl();

            record.setTradeNo("");
            paymentRecordMapper.updateById(record);

            return PayResponse.builder()
                    .qrCodeUrl(codeUrl)
                    .totalAmount(order.getPaymentAmount().longValue())
                    .orderNo(request.getOrderNo())
                    .build();
        } catch (Exception e) {
            log.error("WeChat Pay prepay failed", e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "微信支付创建失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleNotify(String paymentMethod, String notifyData) {
        try {
            RequestParam requestParam = JSONUtil.toBean(notifyData, RequestParam.class);
            NotificationParser parser = new NotificationParser((NotificationConfig) config);
            com.wechat.pay.java.service.payments.model.Transaction transaction =
                    parser.parse(requestParam, com.wechat.pay.java.service.payments.model.Transaction.class);

            if ("SUCCESS".equals(transaction.getTradeState())) {
                processPaymentSuccess(
                        transaction.getOutTradeNo(),
                        "WECHAT_PAY",
                        transaction.getTransactionId(),
                        notifyData
                );
            }
            return "success";
        } catch (Exception e) {
            log.error("WeChat Pay notify handling failed", e);
            return "fail";
        }
    }

    @Override
    public boolean verifySignature(String paymentMethod, Object params) {
        // The wechatpay-java SDK handles signature verification in NotificationParser
        return true;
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

    public PayResponse queryPayment(String orderNo) {
        try {
            CloseOrderRequest closeRequest = new CloseOrderRequest();
            closeRequest.setOutTradeNo(orderNo);
            nativePayService.closeOrder(closeRequest);
        } catch (Exception ignored) {}

        Order order = orderMapper.selectOne(
                Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (order == null) return null;

        return PayResponse.builder()
                .orderNo(order.getOrderNo())
                .totalAmount(order.getPaymentAmount().longValue())
                .build();
    }
}
