
package com.siva.bank_api;

import com.siva.bank_api.service.JwtTokenService;
import com.siva.bank_api.service.RefreshTokenService;
import com.siva.bank_api.service.AuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final AuthService authService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            RefreshTokenService refreshTokenService,
            AuthService authService) {

        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                            request.username(),
                            request.password()
                        )
                    );

            String accessToken =
                    jwtTokenService.generateAccessToken(authentication);

            String refreshToken =
                    refreshTokenService.createRefreshToken(
                        authentication.getName()
                    );

            return ResponseEntity.ok(
                new RefreshTokenService.TokenPair(
                    accessToken,
                    refreshToken,
                    "Bearer",
                    900
                )
            );

        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @RequestBody RefreshRequest request) {

        try {
            return ResponseEntity.ok(
                refreshTokenService.refresh(request.refreshToken())
            );

        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestBody RefreshRequest request) {

        try {
            refreshTokenService.revokeRefreshToken(
                request.refreshToken()
            );

            return ResponseEntity.noContent().build();

        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token"));
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        String errorMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid registration details");

        return ResponseEntity.badRequest()
                .body(Map.of("error", errorMessage));
    }

        @PostMapping("/register")
        public ResponseEntity<?> register(
                @Valid @RequestBody RegisterRequest request) {

            try {
                String message = authService.register(
                        request.email(),
                        request.phoneNumber(),
                        request.username(),
                        request.password()
                );

                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("message", message));

            } catch (IllegalArgumentException exception) {

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", exception.getMessage()));
            }
        }

    public record LoginRequest(String username, String password) {}

    public record RefreshRequest(String refreshToken) {}
   
    public record RegisterRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Phone number is required")
        @Size(min = 10, max = 20,
            message = "Phone number must contain 10 to 20 characters")
        String phoneNumber,

        @NotBlank(message = "Username is required")
        @Size(min = 3, message = "Username must contain at least 3 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must contain at least 6 characters")
        String password
        ) {}

}
