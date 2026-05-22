package com.bookstore.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderVO;

public interface OrderService {

    OrderVO createOrder(Long userId, CreateOrderRequest request);

    OrderVO getOrderByNo(Long userId, String orderNo);

    IPage<OrderVO> getUserOrders(Long userId, Integer page, Integer pageSize);

    void cancelOrder(Long userId, String orderNo);
}
