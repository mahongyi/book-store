package com.bookstore.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.common.result.Result;
import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderVO;
import com.bookstore.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderVO> createOrder(@AuthenticationPrincipal Long userId,
                                       @Valid @RequestBody CreateOrderRequest request) {
        return Result.success(orderService.createOrder(userId, request));
    }

    @GetMapping
    public Result<IPage<OrderVO>> getOrders(@AuthenticationPrincipal Long userId,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(orderService.getUserOrders(userId, page, pageSize));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderVO> getOrderByNo(@AuthenticationPrincipal Long userId,
                                        @PathVariable String orderNo) {
        return Result.success(orderService.getOrderByNo(userId, orderNo));
    }

    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancelOrder(@AuthenticationPrincipal Long userId,
                                    @PathVariable String orderNo) {
        orderService.cancelOrder(userId, orderNo);
        return Result.success();
    }
}
