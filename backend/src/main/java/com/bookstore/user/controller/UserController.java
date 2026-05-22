package com.bookstore.user.controller;

import com.bookstore.common.result.Result;
import com.bookstore.user.dto.*;
import com.bookstore.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(@AuthenticationPrincipal Long userId) {
        return Result.success(userService.getCurrentUser(userId));
    }

    @PutMapping("/me")
    public Result<UserVO> updateProfile(@AuthenticationPrincipal Long userId,
                                        @RequestBody UpdateProfileRequest request) {
        return Result.success(userService.updateProfile(userId, request));
    }
}
