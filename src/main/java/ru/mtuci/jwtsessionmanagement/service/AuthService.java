
package ru.mtuci.jwtsessionmanagement.service;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mtuci.jwtsessionmanagement.dto.LoginRequest;
import ru.mtuci.jwtsessionmanagement.dto.RegisterRequest;
import ru.mtuci.jwtsessionmanagement.dto.TokenResponse;
import ru.mtuci.jwtsessionmanagement.entity.SessionStatus;
import ru.mtuci.jwtsessionmanagement.entity.UserAccount;
import ru.mtuci.jwtsessionmanagement.entity.UserSession;
import ru.mtuci.jwtsessionmanagement.repository.UserSessionRepository;
import ru.mtuci.jwtsessionmanagement.token.JwtService;

@Service
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final UserSessionRepository sessionRepository;

    public AuthService(
            UserService userService,
            JwtService jwtService,
            UserSessionRepository sessionRepository
    ) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {

        UserAccount user = userService.register(request);

        return createSession(user, request.deviceId());
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {

        UserAccount user = userService.authenticate(request);

        return createSession(user, request.deviceId());
    }

    private TokenResponse createSession(
            UserAccount user,
            String deviceId
    ) {
        String accessToken =
                jwtService.generateAccessToken(user.getUsername());

        String refreshToken =
                jwtService.generateRefreshToken(user.getUsername());

        Claims accessClaims =
                jwtService.validateAccessToken(accessToken);

        Claims refreshClaims =
                jwtService.validateRefreshToken(refreshToken);

        UserSession session = UserSession.builder()
                .username(user.getUsername())
                .deviceId(deviceId)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .accessTokenExpiry(
                        accessClaims.getExpiration().toInstant()
                )
                .refreshTokenExpiry(
                        refreshClaims.getExpiration().toInstant()
                )
                .status(SessionStatus.ACTIVE)
                .build();

        sessionRepository.save(session);

        return new TokenResponse(accessToken, refreshToken);
    }
}
