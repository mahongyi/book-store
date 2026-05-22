package com.bookstore.cart.controller;

import com.bookstore.cart.dto.CartItemVO;
import com.bookstore.cart.dto.CartRequest;
import com.bookstore.cart.service.CartService;
import com.bookstore.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Result<List<CartItemVO>> getCart(@AuthenticationPrincipal Long userId) {
        return Result.success(cartService.getCartItems(userId));
    }

    @PostMapping
    public Result<Void> addItem(@AuthenticationPrincipal Long userId,
                                @Valid @RequestBody CartRequest request) {
        cartService.addItem(userId, request);
        return Result.success();
    }

    @PutMapping("/{itemId}")
    public Result<Void> updateQuantity(@AuthenticationPrincipal Long userId,
                                       @PathVariable Long itemId,
                                       @RequestParam Integer quantity) {
        cartService.updateQuantity(userId, itemId, quantity);
        return Result.success();
    }

    @DeleteMapping("/{itemId}")
    public Result<Void> removeItem(@AuthenticationPrincipal Long userId,
                                   @PathVariable Long itemId) {
        cartService.removeItem(userId, itemId);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> clearCart(@AuthenticationPrincipal Long userId) {
        cartService.clearCart(userId);
        return Result.success();
    }
}
