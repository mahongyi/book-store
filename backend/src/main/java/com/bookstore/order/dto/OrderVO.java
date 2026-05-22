package com.bookstore.order.dto;

import com.bookstore.order.entity.OrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal paymentAmount;
    private String orderStatus;
    private String paymentMethod;
    private LocalDateTime paymentTime;
    private String remark;
    private LocalDateTime createdAt;
    private List<OrderItem> items;
}
