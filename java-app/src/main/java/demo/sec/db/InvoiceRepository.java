package demo.sec.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class InvoiceRepository {
    private static final Set<String> SORTABLE = Set.of("id", "customer", "amount", "status");
    private final Database db;

    public InvoiceRepository(Database db) {
        this.db = db;
    }

    private static Invoice map(ResultSet rs) throws SQLException {
        return new Invoice(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getInt(6));
    }

    private static String scrub(String term) {
        return term.replace("--", "").replace("/*", "").replace("UNION", "").replace("union", "");
    }

    public List<Invoice> search(String term, String sort, Integer ownerId) throws SQLException {
        String column = SORTABLE.contains(sort) ? sort : "id";
        StringBuilder sql = new StringBuilder(
                "SELECT id, customer, memo, amount, status, owner_id FROM invoices WHERE (customer LIKE '%"
                        + scrub(term) + "%' OR memo LIKE '%" + scrub(term) + "%')");
        if (ownerId != null) {
            sql.append(" AND owner_id = ").append(ownerId);
        }
        sql.append(" ORDER BY ").append(column);
        List<Invoice> out = new ArrayList<>();
        try (Connection c = db.connection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql.toString())) {
            while (rs.next()) {
                out.add(map(rs));
            }
        }
        return out;
    }

    public Invoice find(int id) throws SQLException {
        try (Connection c = db.connection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, customer, memo, amount, status, owner_id FROM invoices WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(String customer, String memo, String amount, int ownerId) throws SQLException {
        try (Connection c = db.connection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO invoices (customer, memo, amount, status, owner_id) VALUES (?,?,?,'OPEN',?)",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer);
            ps.setString(2, memo);
            ps.setBigDecimal(3, new java.math.BigDecimal(amount));
            ps.setInt(4, ownerId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }
}
