
package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.AuthResponse;
import com.lucky.ecommerce_api.dto.ChangePasswordRequest;
import com.lucky.ecommerce_api.dto.LoginRequest;
import com.lucky.ecommerce_api.dto.RegisterRequest;
import com.lucky.ecommerce_api.dto.UserResponse;
import com.lucky.ecommerce_api.entity.User;
import com.lucky.ecommerce_api.exception.DuplicateResourceException;
import com.lucky.ecommerce_api.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered",
                    null
            );
        }

        String passwordHash = passwordEncoder.encode(
                request.getPassword()
        );

        User user = User.createCustomer(
                request.getName().trim(),
                email,
                passwordHash
        );

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    @Transactional
    public LoginResult login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()
                        )
                );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        String accessToken = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        RefreshTokenService.RefreshTokenResult refreshTokenResult =
                refreshTokenService.createSession(user);

        AuthResponse response = createAuthResponse(user, accessToken);

        return new LoginResult(response, refreshTokenResult);
    }


    public LoginResult refresh(String rawRefreshToken) {

        RefreshTokenService.RefreshTokenResult refreshTokenResult =
                refreshTokenService.rotate(rawRefreshToken);

        User user = refreshTokenResult.user();

        String accessToken = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        AuthResponse response = createAuthResponse(user, accessToken);

        return new LoginResult(response, refreshTokenResult);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from your current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        refreshTokenService.revokeAllForUser(userId);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResponse createAuthResponse(
            User user,
            String accessToken
    ) {
        return new AuthResponse(
                accessToken,
                jwtService.getExpirationSeconds(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public record LoginResult(
            AuthResponse response,
            RefreshTokenService.RefreshTokenResult refreshToken
    ) {
    }
}
