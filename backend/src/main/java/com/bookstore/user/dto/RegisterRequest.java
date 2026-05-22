package com.bookstore.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "username cannot be empty")
    @Size(min = 3, max = 50, message = "username must be 3-50 characters")
    private String username;

    @NotBlank(message = "password cannot be empty")
    @Size(min = 6, max = 50, message = "password must be 6-50 characters")
    private String password;

    @NotBlank(message = "email cannot be empty")
    @Email(message = "invalid email format")
    private String email;

    private String phone;
}
