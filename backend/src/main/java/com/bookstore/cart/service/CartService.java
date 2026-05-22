package com.bookstore.cart.service;

import com.bookstore.cart.dto.CartItemVO;
import com.bookstore.cart.dto.CartRequest;

import java.util.List;

public interface CartService {

    List<CartItemVO> getCartItems(Long userId);

    void addItem(Long userId, CartRequest request);

    void updateQuantity(Long userId, Long itemId, Integer quantity);

    void removeItem(Long userId, Long itemId);

    void clearCart(Long userId);
}
