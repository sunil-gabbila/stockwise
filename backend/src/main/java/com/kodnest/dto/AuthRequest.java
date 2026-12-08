package com.kodnest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRequest(
        @NotBlank @Email(message = "Enter a valid email address") String email,
        @NotBlank @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters") String password
) { }
