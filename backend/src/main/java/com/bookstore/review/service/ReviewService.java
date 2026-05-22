package com.bookstore.review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.review.dto.ReviewRequest;
import com.bookstore.review.dto.ReviewVO;

public interface ReviewService {

    void createReview(Long userId, ReviewRequest request);

    IPage<ReviewVO> getBookReviews(Long bookId, Integer page, Integer pageSize);
}
