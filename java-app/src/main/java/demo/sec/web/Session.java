package demo.sec.web;

import com.sun.net.httpserver.HttpExchange;
import demo.sec.service.TokenService;
import java.util.Map;

record Session(int userId, String email, String role) {
    static Session from(HttpExchange ex, TokenService tokens) {
        String header = ex.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        try {
            Map<String, Object> claims = tokens.verify(header.substring(7));
            return new Session(((Number) claims.get("uid")).intValue(), (String) claims.get("email"), (String) claims.get("role"));
        } catch (Exception e) {
            return null;
        }
    }

    boolean isStaff() {
        return role.equals("ADMIN") || role.equals("CLERK");
    }
}
