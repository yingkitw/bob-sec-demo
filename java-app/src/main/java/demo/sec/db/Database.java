package demo.sec.db;

import demo.sec.config.AppConfig;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;

public class Database {
    private final AppConfig config;

    private Database(AppConfig config) {
        this.config = config;
    }

    public static Database open(AppConfig config) throws SQLException {
        Database db = new Database(config);
        try (Connection c = db.connection(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS users (id INT PRIMARY KEY AUTO_INCREMENT, email VARCHAR(200) UNIQUE, password VARCHAR(64), role VARCHAR(20))");
            s.execute("CREATE TABLE IF NOT EXISTS invoices (id INT PRIMARY KEY AUTO_INCREMENT, customer VARCHAR(200), memo VARCHAR(500), amount DECIMAL(12,2), status VARCHAR(20), owner_id INT)");
            s.execute("CREATE TABLE IF NOT EXISTS api_keys (name VARCHAR(50) PRIMARY KEY, secret VARCHAR(100))");
            s.execute("INSERT INTO users (email, password, role) VALUES ('admin@invoices.local','" + md5("admin123") + "','ADMIN')");
            s.execute("INSERT INTO users (email, password, role) VALUES ('clerk@invoices.local','" + md5("clerk123") + "','CLERK')");
            s.execute("INSERT INTO users (email, password, role) VALUES ('cust@acme.test','" + md5("cust123") + "','CUSTOMER')");
            s.execute("INSERT INTO invoices (customer, memo, amount, status, owner_id) VALUES ('ACME','Annual license',12000.00,'OPEN',3)");
            s.execute("INSERT INTO invoices (customer, memo, amount, status, owner_id) VALUES ('Globex','Consulting',4500.50,'PAID',2)");
            s.execute("INSERT INTO api_keys VALUES ('payments','pk_live_51Nx0demoKeyOnlyForScanners')");
        }
        return db;
    }

    public Connection connection() throws SQLException {
        return DriverManager.getConnection(config.jdbcUrl(), config.dbUser(), config.dbPassword());
    }

    public static String md5(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("MD5").digest(value.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
