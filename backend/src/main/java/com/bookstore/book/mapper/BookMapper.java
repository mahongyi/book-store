package com.bookstore.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookstore.book.dto.BookVO;
import com.bookstore.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "WHERE b.is_active = 1 AND b.category_id = #{categoryId} " +
            "ORDER BY b.created_at DESC")
    IPage<BookVO> selectPageByCategory(Page<?> page, @Param("categoryId") Long categoryId);

    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "WHERE b.is_active = 1 " +
            "AND (b.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.author LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.description LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY b.sales_count DESC")
    IPage<BookVO> searchByKeyword(Page<?> page, @Param("keyword") String keyword);

    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "WHERE b.id = #{id}")
    BookVO selectBookVOById(@Param("id") Long id);

    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "WHERE b.is_active = 1 ORDER BY b.sales_count DESC")
    IPage<BookVO> selectBestSellers(Page<?> page);

    @Select("SELECT b.*, c.name as category_name FROM book b " +
            "LEFT JOIN category c ON b.category_id = c.id " +
            "ORDER BY b.created_at DESC")
    IPage<BookVO> selectAdminPage(Page<?> page);
}
