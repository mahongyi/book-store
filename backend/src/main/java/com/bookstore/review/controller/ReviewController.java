package com.bookstore.review.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookstore.common.result.Result;
import com.bookstore.review.dto.ReviewRequest;
import com.bookstore.review.dto.ReviewVO;
import com.bookstore.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/reviews")
    public Result<Void> createReview(@AuthenticationPrincipal Long userId,
                                     @Valid @RequestBody ReviewRequest request) {
        reviewService.createReview(userId, request);
        return Result.success();
    }

    @GetMapping("/api/books/{bookId}/reviews")
    public Result<IPage<ReviewVO>> getBookReviews(@PathVariable Long bookId,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(reviewService.getBookReviews(bookId, page, pageSize));
    }
}
