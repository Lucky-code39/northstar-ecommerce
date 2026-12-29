package com.lucky.ecommerce_api.controller;

import com.lucky.ecommerce_api.dto.AuthResponse;
import com.lucky.ecommerce_api.dto.ChangePasswordRequest;
import com.lucky.ecommerce_api.dto.ForgotPasswordRequest;
import com.lucky.ecommerce_api.dto.ResetPasswordRequest;
import com.lucky.ecommerce_api.dto.LoginRequest;
import com.lucky.ecommerce_api.dto.RegisterRequest;
import com.lucky.ecommerce_api.dto.UserResponse;
import com.lucky.ecommerce_api.service.AuthService;
import com.lucky.ecommerce_api.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.lucky.ecommerce_api.security.AppUserPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, login and token management")
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "refresh_token";

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final boolean refreshCookieSecure;
    private final String refreshCookieSameSite;
    private final boolean passwordResetEnabled;

    public AuthController(
            AuthService authService,
            PasswordResetService passwordResetService,
            @Value("${app.auth.refresh-cookie-secure:false}")
            boolean refreshCookieSecure,
            @Value("${app.auth.refresh-cookie-same-site:Lax}")
            String refreshCookieSameSite,
            @Value("${app.password-reset.enabled:true}")
            boolean passwordResetEnabled
    ) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
        this.refreshCookieSecure = refreshCookieSecure;
        this.refreshCookieSameSite = refreshCookieSameSite;
        this.passwordResetEnabled = passwordResetEnabled;
    }

    @GetMapping("/csrf")
    @Operation(
            summary = "Get CSRF token",
            description = "Returns a CSRF token required for cookie-authenticated requests.",
            security = {}
    )
    public ResponseEntity<Map<String, String>> getCsrfToken(
            CsrfToken csrfToken
    ) {
        return ResponseEntity.ok(
                Map.of("token", csrfToken.getToken())
        );
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register a customer",
            description = "Creates a new customer account.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration details"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        UserResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Customer login",
            description = "Authenticates the user, returns an access token and sets an HttpOnly refresh-token cookie.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthService.LoginResult result = authService.login(request);

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(
                                result.refreshToken().rawToken(),
                                result.refreshToken().expiresAt()
                        ).toString()
                )
                .body(result.response());
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh access token",
            description = "Rotates the refresh token and issues a new access token.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Refresh token invalid, expired or revoked"),
            @ApiResponse(responseCode = "403", description = "Invalid CSRF token")
    })
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(
                    name = REFRESH_COOKIE_NAME,
                    required = false
            ) String rawRefreshToken
    ) {
        AuthService.LoginResult result =
                authService.refresh(rawRefreshToken);

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(
                                result.refreshToken().rawToken(),
                                result.refreshToken().expiresAt()
                        ).toString()
                )
                .body(result.response());
    }

    @PostMapping("/logout")
    @Operation(
            summary = "Logout",
            description = "Revokes the refresh token and clears the refresh-token cookie.",
            security = {}
    )
    @ApiResponse(responseCode = "204", description = "Logged out successfully")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = REFRESH_COOKIE_NAME,
                    required = false
            ) String rawRefreshToken
    ) {
        authService.logout(rawRefreshToken);

        ResponseCookie clearCookie = createRefreshCookie(
                "",
                Instant.EPOCH
        );

        return ResponseEntity
                .noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearCookie.toString()
                )
                .build();
    }

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Request a password reset",
            description = "Sends a single-use password reset link when the account exists. The response does not disclose account existence.",
            security = {}
    )
    @ApiResponse(responseCode = "200", description = "If the account exists, reset instructions will be sent")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        ensurePasswordResetEnabled();
        passwordResetService.requestReset(request.getEmail());
        return ResponseEntity.ok(Map.of(
                "message", "If an account exists for that email, password reset instructions will be sent."
        ));
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Reset password using email token",
            description = "Consumes a valid single-use reset token and updates the account password.",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Reset link invalid, expired or passwords do not match")
    })
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        ensurePasswordResetEnabled();
        passwordResetService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-password")
    @Operation(
            summary = "Change account password",
            description = "Requires the current password. Revokes all refresh-token sessions; sign in again after changing the password."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed successfully"),
            @ApiResponse(responseCode = "400", description = "Current password incorrect or new passwords do not match"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        authService.changePassword(principal.getId(), request);

        ResponseCookie clearCookie = createRefreshCookie("", Instant.EPOCH);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .build();
    }

    private void ensurePasswordResetEnabled() {
        if (!passwordResetEnabled) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private ResponseCookie createRefreshCookie(
            String token,
            Instant expiresAt
    ) {
        Duration maxAge = Duration.between(
                Instant.now(),
                expiresAt
        );

        if (maxAge.isNegative()) {
            maxAge = Duration.ZERO;
        }

        return ResponseCookie
                .from(REFRESH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .path("/api/auth")
                .sameSite(refreshCookieSameSite)
                .maxAge(maxAge)
                .build();
    }
}
