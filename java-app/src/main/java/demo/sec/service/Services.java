package demo.sec.service;

import demo.sec.config.AppConfig;
import demo.sec.db.Database;
import demo.sec.db.InvoiceRepository;
import demo.sec.db.UserRepository;
import java.io.IOException;

public class Services {
    public final AppConfig config;
    public final Database db;
    public final InvoiceRepository invoices;
    public final UserRepository users;
    public final TokenService tokens;
    public final ImportService imports;
    public final FileService files;
    public final ReportService reports = new ReportService();

    public Services(AppConfig config, Database db) throws IOException {
        this.config = config;
        this.db = db;
        this.invoices = new InvoiceRepository(db);
        this.users = new UserRepository(db);
        this.tokens = new TokenService(config);
        this.imports = new ImportService(invoices);
        this.files = new FileService(config);
    }
}
