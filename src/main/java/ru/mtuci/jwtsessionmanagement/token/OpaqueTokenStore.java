
package ru.mtuci.jwtsessionmanagement.token;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OpaqueTokenStore {

    private final Map<String, OpaqueTokenData> tokens =
            new ConcurrentHashMap<>();

    public void save(String token, OpaqueTokenData data) {
        tokens.put(token, data);
    }

    public Optional<OpaqueTokenData> find(String token) {
        return Optional.ofNullable(tokens.get(token));
    }

    public boolean exists(String token) {
        return tokens.containsKey(token);
    }

    public void delete(String token) {
        tokens.remove(token);
    }

    public int size() {
        return tokens.size();
    }

    public void clear() {
        tokens.clear();
    }
}
