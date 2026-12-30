
package com.lucky.ecommerce_api.repository;

import com.lucky.ecommerce_api.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Query(
            value = "SELECT * FROM refresh_tokens WHERE token_hash = :tokenHash FOR UPDATE",
            nativeQuery = true
    )
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    List<RefreshToken> findAllByFamilyIdAndRevokedAtIsNull(
            String familyId
    );

    @Modifying
    @Transactional
    @Query("""
            UPDATE RefreshToken rt
            SET rt.revokedAt = CURRENT_TIMESTAMP
            WHERE rt.user.id = :userId
              AND rt.revokedAt IS NULL
            """)
    int revokeAllActiveTokensForUser(@Param("userId") Long userId);
}
