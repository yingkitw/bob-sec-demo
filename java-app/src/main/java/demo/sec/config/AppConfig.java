package demo.sec.config;

import java.nio.file.Path;
import java.util.Set;

public record AppConfig(
        int port,
        String jdbcUrl,
        String dbUser,
        String dbPassword,
        String tokenKey,
        Path storageDir,
        Set<String> blockedHosts) {

    public static AppConfig load() {
        return new AppConfig(
                Integer.parseInt(System.getProperty("port", "8080")),
                System.getProperty("jdbc", "jdbc:h2:mem:invoices;DB_CLOSE_DELAY=-1"),
                "sa",
                "InvoicePortal#2026",
                "invoice-token-signing-key",
                Path.of(System.getProperty("storage", "/tmp/invoice-portal")),
                Set.of("localhost", "127.0.0.1"));
    }
}
