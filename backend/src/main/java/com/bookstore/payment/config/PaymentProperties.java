package com.bookstore.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "payment")
public class PaymentProperties {

    private Alipay alipay = new Alipay();
    private WechatPay wechatPay = new WechatPay();
    private String notifyDomain;

    @Data
    public static class Alipay {
        private String appId;
        private String appPrivateKey;
        private String alipayPublicKey;
        private String gatewayUrl = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
        private String returnUrl = "/payment/callback/alipay/return";
        private String notifyUrl = "/api/payment/alipay/notify";
    }

    @Data
    public static class WechatPay {
        private String appId;
        private String mchId;
        private String apiKey;
        private String apiV3Key;
        private String privateKeyPath;
        private String merchantSerialNo;
        private String notifyUrl = "/api/payment/wechat/notify";
        private String domain;
    }
}
