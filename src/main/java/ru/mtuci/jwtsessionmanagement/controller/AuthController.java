
package ru.mtuci.jwtsessionmanagement.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.mtuci.jwtsessionmanagement.dto.LoginRequest;
import ru.mtuci.jwtsessionmanagement.dto.RegisterRequest;
import ru.mtuci.jwtsessionmanagement.dto.TokenResponse;
import ru.mtuci.jwtsessionmanagement.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        TokenResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        TokenResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}
