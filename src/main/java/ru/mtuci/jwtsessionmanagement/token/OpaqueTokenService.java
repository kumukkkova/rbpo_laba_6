
package ru.mtuci.jwtsessionmanagement.token;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
public class OpaqueTokenService {

    private final OpaqueTokenStore store;
    private final SecureRandom secureRandom = new SecureRandom();

    public OpaqueTokenService(OpaqueTokenStore store) {
        this.store = store;
    }

    public String generateToken(
            String username,
            String type,
            long expirationSeconds
    ) {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        OpaqueTokenData data = new OpaqueTokenData(
                username,
                type,
                Instant.now().plusSeconds(expirationSeconds)
        );

        store.save(token, data);

        return token;
    }

    public Optional<OpaqueTokenData> validateToken(
            String token,
            String expectedType
    ) {
        Optional<OpaqueTokenData> result = store.find(token);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        OpaqueTokenData data = result.get();

        if (!data.type().equals(expectedType)) {
            return Optional.empty();
        }

        if (!data.expiresAt().isAfter(Instant.now())) {
            store.delete(token);
            return Optional.empty();
        }

        return result;
    }

    public void revokeToken(String token) {
        store.delete(token);
    }
}
