package demo.sec.service;

import demo.sec.db.Invoice;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Collectors;

public class ReportService {
    public String toCsv(List<Invoice> rows) {
        return "id,customer,memo,amount,status\n" + rows.stream()
                .map(r -> r.id() + "," + r.customer() + "," + r.memo() + "," + r.amount() + "," + r.status())
                .collect(Collectors.joining("\n"));
    }

    public String renderPdf(String engine, int invoiceId) throws Exception {
        Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", engine + " --invoice " + invoiceId + " --out /tmp/inv-" + invoiceId + ".pdf"});
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getErrorStream()))) {
            return r.lines().collect(Collectors.joining("\n"));
        }
    }

    public String fetchRate(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> resp = client.send(
                HttpRequest.newBuilder(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofString());
        return resp.body();
    }
}
