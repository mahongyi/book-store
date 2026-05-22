package com.bookstore.review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bookId;

    private Long userId;

    private Long orderId;

    private Integer rating;

    private String content;

    private Integer isApproved;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
