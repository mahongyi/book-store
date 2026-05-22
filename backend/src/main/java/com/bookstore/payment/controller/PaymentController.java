package com.bookstore.payment.controller;

import com.bookstore.common.result.Result;
import com.bookstore.payment.dto.PayRequest;
import com.bookstore.payment.dto.PayResponse;
import com.bookstore.payment.service.AlipayServiceImpl;
import com.bookstore.payment.service.WechatPayServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final AlipayServiceImpl alipayService;
    private final WechatPayServiceImpl wechatPayService;

    @PostMapping("/pay")
    public Result<PayResponse> pay(@Valid @RequestBody PayRequest request) {
        PayResponse response;
        if ("ALIPAY".equalsIgnoreCase(request.getPaymentMethod())) {
            response = alipayService.createPayment(request);
        } else if ("WECHAT_PAY".equalsIgnoreCase(request.getPaymentMethod())) {
            response = wechatPayService.createPayment(request);
        } else {
            return Result.error(400, "不支持的支付方式");
        }
        return Result.success(response);
    }

    @GetMapping("/status/{orderNo}")
    public Result<PayResponse> queryStatus(@PathVariable String orderNo) {
        PayResponse aliRes = alipayService.queryPayment(orderNo);
        if (aliRes != null) {
            return Result.success(aliRes);
        }
        return Result.success(wechatPayService.queryPayment(orderNo));
    }

    @PostMapping("/alipay/notify")
    public String alipayNotify(@RequestBody String notifyData) {
        log.debug("Alipay notify received: {}", notifyData);
        return alipayService.handleNotify("ALIPAY", notifyData);
    }

    @GetMapping("/callback/alipay/return")
    public Result<String> alipayReturn(@RequestParam String out_trade_no,
                                        @RequestParam(required = false) String trade_no,
                                        @RequestParam(required = false) String total_amount) {
        log.info("Alipay return: orderNo={}, tradeNo={}", out_trade_no, trade_no);
        return Result.success("支付成功，请返回查看订单状态");
    }

    @PostMapping("/wechat/notify")
    public String wechatNotify(@RequestBody String notifyData) {
        log.debug("WeChat Pay notify received: {}", notifyData);
        return wechatPayService.handleNotify("WECHAT_PAY", notifyData);
    }
}
