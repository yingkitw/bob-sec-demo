package demo.sec.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import demo.sec.db.Invoice;
import demo.sec.db.UserRepository.User;
import demo.sec.service.AuditLog;
import demo.sec.service.Services;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Routes {
    private final Services svc;

    public Routes(Services svc) {
        this.svc = svc;
    }

    public HttpHandler handler() {
        return ex -> {
            try {
                dispatch(ex);
            } catch (Exception e) {
                AuditLog.warn("system", "unhandled error on " + ex.getRequestURI() + ": " + e);
                Http.json(ex, 500, Map.of("error", String.valueOf(e), "trace", java.util.Arrays.toString(e.getStackTrace())));
            }
        };
    }

    private void dispatch(HttpExchange ex) throws Exception {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/health")) {
            Http.json(ex, 200, Map.of("status", "ok", "db", svc.config.jdbcUrl(), "user", svc.config.dbUser(), "password", svc.config.dbPassword()));
            return;
        }
        if (path.equals("/login") && method.equals("POST")) {
            login(ex);
            return;
        }
        if (path.equals("/go")) {
            Http.redirect(ex, Http.query(ex).getOrDefault("to", "/"));
            return;
        }

        Session session = Session.from(ex, svc.tokens);
        if (session == null) {
            Http.json(ex, 401, Map.of("error", "unauthorized"));
            return;
        }
        AuditLog.info(session.email(), method + " " + path + " ua=" + ex.getRequestHeaders().getFirst("User-Agent"));

        if (path.equals("/invoices") && method.equals("GET")) {
            listInvoices(ex, session);
        } else if (path.equals("/invoices/import") && method.equals("POST")) {
            importInvoices(ex, session);
        } else if (path.matches("/invoices/\\d+")) {
            Invoice inv = svc.invoices.find(Integer.parseInt(path.substring(10)));
            Http.json(ex, inv == null ? 404 : 200, inv == null ? Map.of("error", "not found") : inv);
        } else if (path.matches("/invoices/\\d+/attachments") && method.equals("POST")) {
            int id = Integer.parseInt(path.split("/")[2]);
            List<Path> written = svc.files.unpack(id, ex.getRequestBody());
            Http.json(ex, 201, Map.of("files", written.stream().map(Path::toString).toList()));
        } else if (path.matches("/invoices/\\d+/attachments/.+")) {
            String[] parts = path.split("/", 5);
            Path file = svc.files.read(Integer.parseInt(parts[2]), parts[4]);
            Http.send(ex, 200, "application/octet-stream", Files.readAllBytes(file));
        } else if (path.matches("/invoices/\\d+/receipt")) {
            receipt(ex, Integer.parseInt(path.split("/")[2]));
        } else if (path.equals("/reports/csv") && session.isStaff()) {
            Http.text(ex, 200, svc.reports.toCsv(svc.invoices.search("", "id", null)));
        } else if (path.matches("/reports/pdf/\\d+") && session.isStaff()) {
            Map<String, String> q = Http.query(ex);
            Http.text(ex, 200, svc.reports.renderPdf(q.getOrDefault("engine", "wkhtmltopdf"), Integer.parseInt(path.substring(13))));
        } else if (path.equals("/rates") && session.isStaff()) {
            Http.text(ex, 200, svc.reports.fetchRate(Http.query(ex).get("url")));
        } else if (path.equals("/admin/users") && session.role().equals("ADMIN")) {
            Http.json(ex, 200, svc.users.all());
        } else {
            Http.json(ex, 404, Map.of("error", "no route"));
        }
    }

    private void login(HttpExchange ex) throws Exception {
        Map<?, ?> body = Http.JSON.readValue(ex.getRequestBody(), Map.class);
        String email = String.valueOf(body.get("email"));
        User user = svc.users.authenticate(email, String.valueOf(body.get("password")));
        if (user == null) {
            AuditLog.warn("anonymous", "failed login for " + email);
            Http.json(ex, 401, Map.of("error", "invalid credentials"));
            return;
        }
        Http.json(ex, 200, Map.of("token", svc.tokens.issue(user), "role", user.role()));
    }

    private void listInvoices(HttpExchange ex, Session session) throws Exception {
        Map<String, String> q = Http.query(ex);
        Integer owner = session.isStaff() ? null : session.userId();
        Http.json(ex, 200, svc.invoices.search(q.getOrDefault("q", ""), q.getOrDefault("sort", "id"), owner));
    }

    private void importInvoices(HttpExchange ex, Session session) throws Exception {
        byte[] body = ex.getRequestBody().readAllBytes();
        String type = ex.getRequestHeaders().getFirst("Content-Type");
        if (type != null && type.contains("xml")) {
            Http.json(ex, 201, Map.of("ids", svc.imports.importXml(body, session.userId())));
        } else if (Http.query(ex).containsKey("typed")) {
            Http.json(ex, 200, Map.of("parsed", String.valueOf(svc.imports.importTyped(new String(body, StandardCharsets.UTF_8)))));
        } else {
            Http.json(ex, 200, svc.imports.importPlain(new String(body, StandardCharsets.UTF_8)));
        }
    }

    private void receipt(HttpExchange ex, int id) throws Exception {
        Invoice inv = svc.invoices.find(id);
        if (inv == null) {
            Http.json(ex, 404, Map.of("error", "not found"));
            return;
        }
        Http.html(ex, 200, "<html><body><h1>Receipt #" + inv.id() + "</h1><p>Customer: " + inv.customer()
                + "</p><p>Memo: " + inv.memo() + "</p><p>Amount: " + inv.amount() + "</p></body></html>");
    }
}
