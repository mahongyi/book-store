package com.bookstore.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PayRequest {
    @NotBlank
    private String orderNo;

    @NotBlank
    private String paymentMethod;
}
