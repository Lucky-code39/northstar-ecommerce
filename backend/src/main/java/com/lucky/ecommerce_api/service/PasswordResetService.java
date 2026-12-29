package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.dto.ResetPasswordRequest;
import com.lucky.ecommerce_api.entity.PasswordResetToken;
import com.lucky.ecommerce_api.entity.User;
import com.lucky.ecommerce_api.repository.PasswordResetTokenRepository;
import com.lucky.ecommerce_api.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final Duration REQUEST_COOLDOWN = Duration.ofMinutes(1);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean mailEnabled;
    private final String fromAddress;
    private final String frontendBaseUrl;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${spring.mail.username:}") String fromAddress,
            @Value("${app.frontend.base-url:http://localhost:5173}") String frontendBaseUrl
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.mailSenderProvider = mailSenderProvider;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.frontendBaseUrl = frontendBaseUrl.replaceAll("/+$", "");
    }

    @Transactional
    public void requestReset(String suppliedEmail) {
        String email = suppliedEmail.trim().toLowerCase();
        Optional<User> userOptional = userRepository.findByEmail(email);

        // Always return the same API response. Do not reveal whether an account exists.
        if (userOptional.isEmpty() || !mailEnabled) {
            return;
        }

        User user = userOptional.get();
        Instant now = Instant.now();
        if (tokenRepository.hasRecentRequest(user.getId(), now.minus(REQUEST_COOLDOWN))) {
            return;
        }

        tokenRepository.invalidateAllForUser(user.getId(), now);

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        PasswordResetToken resetToken = PasswordResetToken.create(
                user,
                sha256(rawToken),
                now.plus(TOKEN_LIFETIME)
        );
        tokenRepository.save(resetToken);

        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null || fromAddress.isBlank()) {
            resetToken.markUsed();
            log.error("Password reset email is enabled but SMTP is not configured.");
            return;
        }

        String resetUrl = frontendBaseUrl + "/reset-password?token=" + rawToken;
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(user.getEmail());
            helper.setSubject("Reset your Northstar password");
            helper.setText(
                    "<p>We received a request to reset your Northstar password.</p>"
                    + "<p><a href=\"" + resetUrl + "\">Reset your password</a></p>"
                    + "<p>This link expires in 15 minutes and can only be used once.</p>"
                    + "<p>If you did not request this, you can ignore this email.</p>",
                    true
            );
            sender.send(message);
        } catch (MailException | MessagingException exception) {
            resetToken.markUsed();
            log.error("Could not send Northstar password reset email.", exception);
        }
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }

        String tokenHash = sha256(request.getToken());
        PasswordResetToken resetToken = tokenRepository.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("This password reset link is invalid or has expired"));

        if (resetToken.isUsed() || resetToken.isExpired()) {
            throw new IllegalArgumentException("This password reset link is invalid or has expired");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        resetToken.markUsed();
        tokenRepository.invalidateAllForUser(user.getId(), Instant.now());
        refreshTokenService.revokeAllForUser(user.getId());
    }

    private String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
