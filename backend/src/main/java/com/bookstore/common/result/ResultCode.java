package com.bookstore.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "success"),
    FAIL(400, "request failed"),
    UNAUTHORIZED(401, "not logged in"),
    FORBIDDEN(403, "no permission"),
    NOT_FOUND(404, "resource not found"),

    // User
    USERNAME_EXISTS(1001, "username already exists"),
    EMAIL_EXISTS(1002, "email already exists"),
    USER_NOT_FOUND(1003, "user not found"),
    PASSWORD_ERROR(1004, "incorrect password"),
    USER_DISABLED(1005, "account has been disabled"),

    // Book
    BOOK_NOT_FOUND(2001, "book not found"),
    BOOK_OUT_OF_STOCK(2002, "book out of stock"),

    // Order
    ORDER_NOT_FOUND(3001, "order not found"),
    ORDER_STATUS_INVALID(3002, "invalid order status"),

    // Cart
    CART_ITEM_NOT_FOUND(4001, "cart item not found"),

    // Review
    REVIEW_NOT_ALLOWED(5001, "only purchased users can review"),
    REVIEW_EXISTS(5002, "already reviewed"),

    // Payment
    PAYMENT_NOT_FOUND(6001, "payment record not found"),
    PAYMENT_ALREADY_PAID(6002, "order already paid"),
    PAYMENT_METHOD_UNSUPPORTED(6003, "unsupported payment method"),

    // Common
    PARAM_ERROR(9001, "parameter error"),
    SYSTEM_ERROR(9999, "system error");

    private final int code;
    private final String message;
}
