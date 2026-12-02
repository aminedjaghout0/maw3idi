package com.aminedjaghout.maw3idi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTOs for registration and login. Java records: immutable and concise. */
public final class AuthDtos {

    private AuthDtos() { }

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String businessName,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @Size(max = 40) String phone,
            @Size(max = 250) String address,
            @Size(max = 1000) String description
    ) { }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) { }

    /** Returned on register/login: the JWT plus the business context. */
    public record AuthResponse(String token, String email, String fullName, String businessSlug, String businessName) { }
}
