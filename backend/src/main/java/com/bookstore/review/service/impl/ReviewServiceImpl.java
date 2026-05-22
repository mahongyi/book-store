package com.bookstore.review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import com.bookstore.order.entity.Order;
import com.bookstore.order.entity.OrderItem;
import com.bookstore.order.mapper.OrderItemMapper;
import com.bookstore.order.mapper.OrderMapper;
import com.bookstore.review.dto.ReviewRequest;
import com.bookstore.review.dto.ReviewVO;
import com.bookstore.review.entity.Review;
import com.bookstore.review.mapper.ReviewMapper;
import com.bookstore.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    public void createReview(Long userId, ReviewRequest request) {
        // Verify order ownership and status
        Order order = orderMapper.selectById(request.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!"DELIVERED".equals(order.getOrderStatus())) {
            throw new BusinessException(ResultCode.REVIEW_NOT_ALLOWED, "only delivered orders can be reviewed");
        }

        // Verify the book is in this order
        List<OrderItem> items = orderItemMapper.findByOrderId(order.getId());
        boolean hasBook = items.stream().anyMatch(item -> item.getBookId().equals(request.getBookId()));
        if (!hasBook) {
            throw new BusinessException(ResultCode.REVIEW_NOT_ALLOWED, "book not in this order");
        }

        // Check for duplicate review
        Long count = reviewMapper.selectCount(Wrappers.<Review>lambdaQuery()
                .eq(Review::getUserId, userId)
                .eq(Review::getBookId, request.getBookId())
                .eq(Review::getOrderId, request.getOrderId()));
        if (count > 0) {
            throw new BusinessException(ResultCode.REVIEW_EXISTS);
        }

        Review review = new Review();
        review.setBookId(request.getBookId());
        review.setUserId(userId);
        review.setOrderId(request.getOrderId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setIsApproved(1);

        reviewMapper.insert(review);
    }

    @Override
    public IPage<ReviewVO> getBookReviews(Long bookId, Integer page, Integer pageSize) {
        return reviewMapper.selectApprovedByBookId(new Page<>(page, pageSize), bookId);
    }
}
