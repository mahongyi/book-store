package com.bookstore.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartRequest {

    @NotNull(message = "bookId cannot be empty")
    private Long bookId;

    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;
}
