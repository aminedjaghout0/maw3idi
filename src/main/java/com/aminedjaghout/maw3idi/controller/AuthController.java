package com.aminedjaghout.maw3idi.controller;

import com.aminedjaghout.maw3idi.dto.AuthDtos.AuthResponse;
import com.aminedjaghout.maw3idi.dto.AuthDtos.LoginRequest;
import com.aminedjaghout.maw3idi.dto.AuthDtos.RegisterRequest;
import com.aminedjaghout.maw3idi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Public authentication endpoints (register / login). */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Business owner registration and login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a business + owner account",
               description = "Creates the business (with a unique URL slug) and its owner, "
                             + "and returns the JWT to use as a Bearer token.")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Log in", description = "Returns a fresh JWT (24 h validity).")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
