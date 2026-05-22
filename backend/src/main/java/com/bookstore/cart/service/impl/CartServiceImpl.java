package com.bookstore.cart.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bookstore.cart.dto.CartItemVO;
import com.bookstore.cart.dto.CartRequest;
import com.bookstore.cart.entity.CartItem;
import com.bookstore.cart.mapper.CartItemMapper;
import com.bookstore.cart.service.CartService;
import com.bookstore.common.exception.BusinessException;
import com.bookstore.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemMapper cartItemMapper;

    @Override
    public List<CartItemVO> getCartItems(Long userId) {
        return cartItemMapper.selectCartItemsByUserId(userId);
    }

    @Override
    public void addItem(Long userId, CartRequest request) {
        CartItem existing = cartItemMapper.selectOne(Wrappers.<CartItem>lambdaQuery()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getBookId, request.getBookId()));

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            cartItemMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setBookId(request.getBookId());
            item.setQuantity(request.getQuantity());
            cartItemMapper.insert(item);
        }
    }

    @Override
    public void updateQuantity(Long userId, Long itemId, Integer quantity) {
        CartItem item = cartItemMapper.selectById(itemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        item.setQuantity(quantity);
        cartItemMapper.updateById(item);
    }

    @Override
    public void removeItem(Long userId, Long itemId) {
        CartItem item = cartItemMapper.selectById(itemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_FOUND);
        }
        cartItemMapper.deleteById(itemId);
    }

    @Override
    public void clearCart(Long userId) {
        cartItemMapper.delete(Wrappers.<CartItem>lambdaQuery().eq(CartItem::getUserId, userId));
    }
}
