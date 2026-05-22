package com.bookstore.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.result.Result;
import com.bookstore.order.entity.Order;
import com.bookstore.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderMapper orderMapper;

    @GetMapping
    public Result<IPage<Order>> list(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(orderMapper.selectPage(new Page<>(page, pageSize), null));
    }

    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            order.setOrderStatus("SHIPPED");
            orderMapper.updateById(order);
        }
        return Result.success();
    }

    @PutMapping("/{id}/deliver")
    public Result<Void> deliver(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            order.setOrderStatus("DELIVERED");
            orderMapper.updateById(order);
        }
        return Result.success();
    }
}
