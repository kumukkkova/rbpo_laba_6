
package ru.mtuci.jwtsessionmanagement.token;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OpaqueTokenServiceTest {

    private OpaqueTokenStore store;
    private OpaqueTokenService service;

    @BeforeEach
    void setUp() {
        store = new OpaqueTokenStore();
        service = new OpaqueTokenService(store);
    }

    @Test
    void shouldGenerateOpaqueToken() {
        String token = service.generateToken(
                "amina",
                "access",
                900
        );

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(store.exists(token));
    }

    @Test
    void shouldValidateCorrectToken() {
        String token = service.generateToken(
                "amina",
                "access",
                900
        );

        Optional<OpaqueTokenData> result =
                service.validateToken(token, "access");

        assertTrue(result.isPresent());
        assertEquals("amina", result.get().username());
    }

    @Test
    void shouldRejectWrongTokenType() {
        String token = service.generateToken(
                "amina",
                "access",
                900
        );

        assertTrue(
                service.validateToken(token, "refresh").isEmpty()
        );
    }

    @Test
    void shouldRevokeToken() {
        String token = service.generateToken(
                "amina",
                "access",
                900
        );

        service.revokeToken(token);

        assertFalse(store.exists(token));
    }

    @Test
    void shouldGenerateDifferentTokens() {
        String first = service.generateToken(
                "amina", "access", 900
        );

        String second = service.generateToken(
                "amina", "access", 900
        );

        assertNotEquals(first, second);
    }
}
