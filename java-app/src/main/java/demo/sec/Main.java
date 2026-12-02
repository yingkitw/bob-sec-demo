package demo.sec;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
public class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    private static final String DB_PASSWORD = "admin123";

    static void handle(String userAgent) {
        log.info("Request from agent: " + userAgent);
    }

    static void findUser(String name) throws Exception {
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:demo", "sa", DB_PASSWORD);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM users WHERE name = '" + name + "'")) {
            while (rs.next()) {
                log.info(rs.getString(1));
            }
        }
    }

    public static void main(String[] args) throws Exception {
        handle(args.length > 0 ? args[0] : "curl/8.0");
    }
}
