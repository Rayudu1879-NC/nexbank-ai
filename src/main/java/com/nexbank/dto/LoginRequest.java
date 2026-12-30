
package com.nexbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(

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
        String password

) {}
