package com.bookstore.user.service;

import com.bookstore.user.dto.*;

public interface UserService {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);

    LoginResponse refreshToken(String refreshToken);

    UserVO getCurrentUser(Long userId);

    UserVO updateProfile(Long userId, UpdateProfileRequest request);
}
