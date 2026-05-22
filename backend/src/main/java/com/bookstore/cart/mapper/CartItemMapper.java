package com.bookstore.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookstore.cart.dto.CartItemVO;
import com.bookstore.cart.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

    @Select("SELECT ci.id, ci.book_id, ci.quantity, " +
            "b.title, b.author, b.cover_image_url, b.price, b.discount_price, b.stock_quantity " +
            "FROM cart_item ci LEFT JOIN book b ON ci.book_id = b.id " +
            "WHERE ci.user_id = #{userId} ORDER BY ci.created_at DESC")
    List<CartItemVO> selectCartItemsByUserId(@Param("userId") Long userId);
}
