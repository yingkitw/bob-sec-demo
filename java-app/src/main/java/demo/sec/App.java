// INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
package demo.sec;

import com.sun.net.httpserver.HttpServer;
import demo.sec.config.AppConfig;
import demo.sec.db.Database;
import demo.sec.service.AuditLog;
import demo.sec.service.Services;
import demo.sec.web.Routes;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class App {
    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();
        Database db = Database.open(config);
        Services services = new Services(config, db);
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", config.port()), 0);
        server.createContext("/", new Routes(services).handler());
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        AuditLog.info("system", "server started on port " + config.port());
    }
}
