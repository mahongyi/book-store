package com.bookstore.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.review.dto.ReviewVO;
import com.bookstore.review.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    @Select("SELECT r.*, u.username FROM review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.book_id = #{bookId} AND r.is_approved = 1 " +
            "ORDER BY r.created_at DESC")
    IPage<ReviewVO> selectApprovedByBookId(Page<?> page, @Param("bookId") Long bookId);
}
