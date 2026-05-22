package com.bookstore.order.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.book.entity.Book;
import com.bookstore.book.mapper.BookMapper;
import com.bookstore.cart.entity.CartItem;
import com.bookstore.cart.mapper.CartItemMapper;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import com.bookstore.order.dto.CreateOrderRequest;
import com.bookstore.order.dto.OrderVO;
import com.bookstore.order.entity.Order;
import com.bookstore.order.entity.OrderItem;
import com.bookstore.order.mapper.OrderItemMapper;
import com.bookstore.order.mapper.OrderMapper;
import com.bookstore.order.service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final BookMapper bookMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, CreateOrderRequest request) {
        List<CartItem> cartItems = cartItemMapper.selectBatchIds(request.getCartItemIds());

        if (cartItems.isEmpty()) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }

        // Validate all items belong to this user
        for (CartItem item : cartItems) {
            if (!item.getUserId().equals(userId)) {
                throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
            }
        }

        List<Long> bookIds = cartItems.stream()
                .map(CartItem::getBookId)
                .collect(Collectors.toList());

        Map<Long, Book> bookMap = bookMapper.selectBatchIds(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, b -> b));

        // Check stock and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Book book = bookMap.get(cartItem.getBookId());
            if (book == null || book.getIsActive() == 0) {
                throw new BusinessException(ResultCode.BOOK_NOT_FOUND, "book not found: " + cartItem.getBookId());
            }
            if (book.getStockQuantity() < cartItem.getQuantity()) {
                throw new BusinessException(ResultCode.BOOK_OUT_OF_STOCK, "out of stock: " + book.getTitle());
            }

            BigDecimal unitPrice = book.getDiscountPrice() != null ? book.getDiscountPrice() : book.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            // Build book snapshot
            Map<String, Object> snapshot = Map.of(
                    "title", book.getTitle(),
                    "author", book.getAuthor(),
                    "coverImageUrl", book.getCoverImageUrl() != null ? book.getCoverImageUrl() : ""
            );

            OrderItem orderItem = new OrderItem();
            orderItem.setBookId(book.getId());
            try {
                orderItem.setBookSnapshot(objectMapper.writeValueAsString(snapshot));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("JSON serialization error", e);
            }
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);
            orderItems.add(orderItem);

            // Deduct stock
            book.setStockQuantity(book.getStockQuantity() - cartItem.getQuantity());
            book.setSalesCount(book.getSalesCount() + cartItem.getQuantity());
            bookMapper.updateById(book);
        }

        // Create order
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPaymentAmount(totalAmount);
        order.setOrderStatus("PENDING_PAYMENT");
        order.setAddressSnapshot("{}");
        order.setRemark(request.getRemark());
        orderMapper.insert(order);

        // Save order items
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderItemMapper.insert(orderItems);

        // Clear cart
        cartItemMapper.deleteBatchIds(request.getCartItemIds());

        return toOrderVO(order, orderItems);
    }

    @Override
    public OrderVO getOrderByNo(Long userId, String orderNo) {
        Order order = orderMapper.selectOne(Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        List<OrderItem> items = orderItemMapper.findByOrderId(order.getId());
        return toOrderVO(order, items);
    }

    @Override
    public IPage<OrderVO> getUserOrders(Long userId, Integer page, Integer pageSize) {
        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderMapper.selectPage(orderPage,
                Wrappers.<Order>lambdaQuery().eq(Order::getUserId, userId).orderByDesc(Order::getCreatedAt));

        Page<OrderVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<OrderVO> voList = result.getRecords().stream()
                .map(order -> toOrderVO(order, orderItemMapper.findByOrderId(order.getId())))
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo) {
        Order order = orderMapper.selectOne(Wrappers.<Order>lambdaQuery().eq(Order::getOrderNo, orderNo));
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!"PENDING_PAYMENT".equals(order.getOrderStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_INVALID, "only pending payment orders can be cancelled");
        }

        order.setOrderStatus("CANCELLED");
        orderMapper.updateById(order);

        // Restore stock
        List<OrderItem> items = orderItemMapper.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Book book = bookMapper.selectById(item.getBookId());
            if (book != null) {
                book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
                book.setSalesCount(book.getSalesCount() - item.getQuantity());
                bookMapper.updateById(book);
            }
        }
    }

    private String generateOrderNo() {
        return DateTime.now().toString(DatePattern.PURE_DATETIME_MS_PATTERN)
                + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }

    private OrderVO toOrderVO(Order order, List<OrderItem> items) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setPaymentAmount(order.getPaymentAmount());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentTime(order.getPaymentTime());
        vo.setRemark(order.getRemark());
        vo.setCreatedAt(order.getCreatedAt());
        vo.setItems(items);
        return vo;
    }
}
