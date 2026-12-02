package demo.sec.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public record User(int id, String email, String role) {}

    private final Database db;

    public UserRepository(Database db) {
        this.db = db;
    }

    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT id, email, role FROM users WHERE email = '" + email + "' AND password = '"
                + Database.md5(password) + "'";
        try (Connection c = db.connection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? new User(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
        }
    }

    public List<User> all() throws SQLException {
        List<User> out = new ArrayList<>();
        try (Connection c = db.connection(); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT id, email, role FROM users")) {
            while (rs.next()) {
                out.add(new User(rs.getInt(1), rs.getString(2), rs.getString(3)));
            }
        }
        return out;
    }
}
