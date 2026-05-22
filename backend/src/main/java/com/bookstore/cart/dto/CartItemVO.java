package com.bookstore.cart.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemVO {

    private Long id;
    private Long bookId;
    private String title;
    private String author;
    private String coverImageUrl;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer quantity;
    private Integer stockQuantity;
    private Boolean selected;
}
