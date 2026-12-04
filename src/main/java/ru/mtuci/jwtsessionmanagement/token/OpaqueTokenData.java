
package ru.mtuci.jwtsessionmanagement.token;

import java.time.Instant;

public record OpaqueTokenData(
        String username,
        String type,
        Instant expiresAt
) {
}
