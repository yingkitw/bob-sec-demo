package demo.sec.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import demo.sec.config.AppConfig;
import demo.sec.db.UserRepository.User;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class TokenService {
    private final ObjectMapper json = new ObjectMapper();
    private final AppConfig config;

    public TokenService(AppConfig config) {
        this.config = config;
    }

    private String sign(String payload) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(config.tokenKey().getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }

    public String issue(User user) throws Exception {
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                json.writeValueAsBytes(Map.of("uid", user.id(), "email", user.email(), "role", user.role())));
        return payload + "." + sign(payload);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> verify(String token) throws Exception {
        String[] parts = token.split("\\.");
        if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) {
            throw new SecurityException("bad token");
        }
        return json.readValue(Base64.getUrlDecoder().decode(parts[0]), Map.class);
    }
}
