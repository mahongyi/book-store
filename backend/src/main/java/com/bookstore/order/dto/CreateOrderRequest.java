package com.bookstore.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull(message = "addressId cannot be empty")
    private Long addressId;

    @NotEmpty(message = "cartItemIds cannot be empty")
    private List<Long> cartItemIds;

    private String remark;
}
