package com.bookstore.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "bookId cannot be empty")
    private Long bookId;

    @NotNull(message = "orderId cannot be empty")
    private Long orderId;

    @Min(value = 1, message = "rating must be 1-5")
    @Max(value = 5, message = "rating must be 1-5")
    private Integer rating;

    private String content;
}
