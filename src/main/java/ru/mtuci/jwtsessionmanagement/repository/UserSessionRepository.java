
package ru.mtuci.jwtsessionmanagement.repository;

import ru.mtuci.jwtsessionmanagement.entity.UserSession;
import ru.mtuci.jwtsessionmanagement.entity.SessionStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.util.UUID;

public interface UserSessionRepository
        extends JpaRepository<UserSession, UUID> {

    Optional<UserSession> findByRefreshToken(String refreshToken);

    Optional<UserSession> findByRefreshTokenAndStatus(
            String refreshToken,
            SessionStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM UserSession s
            WHERE s.refreshToken = :refreshToken
            """)
    Optional<UserSession> findByRefreshTokenForUpdate(
            @Param("refreshToken") String refreshToken
    );

    long countByUsername(String username);
}
