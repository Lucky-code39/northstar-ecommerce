package com.lucky.ecommerce_api.repository;

import com.lucky.ecommerce_api.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    @Query(
            value = "SELECT * FROM password_reset_tokens WHERE token_hash = :hash FOR UPDATE",
            nativeQuery = true
    )
    Optional<PasswordResetToken> findByTokenHashForUpdate(@Param("hash") String hash);

    @Modifying
    @Query("update PasswordResetToken t set t.usedAt = :now where t.user.id = :userId and t.usedAt is null")
    int invalidateAllForUser(@Param("userId") Long userId, @Param("now") Instant now);

    @Query("select case when count(t) > 0 then true else false end from PasswordResetToken t where t.user.id = :userId and t.createdAt > :cutoff")
    boolean hasRecentRequest(@Param("userId") Long userId, @Param("cutoff") Instant cutoff);
}
