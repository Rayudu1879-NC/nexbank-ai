
package com.nexbank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100,
                message = "Full name must contain 2 to 100 characters")
        String fullName,

        @NotBlank(message = "Username is required")
        @Size(min = 4, max = 30,
                message = "Username must contain 4 to 30 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9_]+$",
                message = "Username can contain only letters, numbers and underscores"
        )
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72,
                message = "Password must contain 8 to 72 characters")
        String password,

        @Email(message = "Enter a valid email address")
        @Size(max = 254,
                message = "Email cannot exceed 254 characters")
        String email,

        @Pattern(
                regexp = "^$|^[+]?[0-9]{10,15}$",
                message = "Enter a valid phone number with 10 to 15 digits"
        )
        String phone

) {}
