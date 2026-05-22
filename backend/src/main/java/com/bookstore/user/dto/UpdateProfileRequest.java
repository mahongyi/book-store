package com.bookstore.user.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String phone;
    private String avatarUrl;
}
