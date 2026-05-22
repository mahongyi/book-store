package com.bookstore.user.dto;

import lombok.Data;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String email;
    private String phone;
    private String avatarUrl;
    private String role;
    private Integer status;
}
