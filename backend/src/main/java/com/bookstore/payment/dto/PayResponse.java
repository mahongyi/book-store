package com.bookstore.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayResponse {
    private String payUrl;
    private String qrCodeUrl;
    private String tradeNo;
    private Long totalAmount;
    private String orderNo;
    private String orderStatus;
    private String paymentMethod;
    private String paymentTime;
}
