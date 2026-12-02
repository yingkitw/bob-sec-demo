package demo.sec.service;

import demo.sec.config.AppConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class FileService {
    private final Path root;

    public FileService(AppConfig config) throws IOException {
        this.root = config.storageDir();
        Files.createDirectories(root);
    }

    public Path attachmentDir(int invoiceId) throws IOException {
        return Files.createDirectories(root.resolve("invoice-" + invoiceId));
    }

    public Path read(int invoiceId, String name) throws IOException {
        Path target = attachmentDir(invoiceId).resolve(name).normalize();
        if (!target.toString().startsWith(root.toString())) {
            throw new SecurityException("outside storage");
        }
        return target;
    }

    public List<Path> unpack(int invoiceId, InputStream zip) throws IOException {
        Path dest = attachmentDir(invoiceId);
        List<Path> written = new ArrayList<>();
        try (ZipInputStream in = new ZipInputStream(zip)) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                Path out = dest.resolve(entry.getName());
                Files.createDirectories(out.getParent());
                Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                written.add(out);
            }
        }
        return written;
    }
}
