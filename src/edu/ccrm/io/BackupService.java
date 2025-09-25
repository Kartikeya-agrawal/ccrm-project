package edu.ccrm.io;

import edu.ccrm.config.AppConfig;

import java.nio.file.*;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * Backup exported files to a timestamped folder and return path.
 */
public class BackupService {
    private final Path base = AppConfig.getInstance().getExportDir();

    public Path runBackup() {
        try {
            if (!Files.exists(base)) Files.createDirectories(base);
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path dest = base.resolve("backup_" + ts);
            Files.createDirectories(dest);
            // copy all files from base (except backups) into dest
            try (var stream = Files.list(base)) {
                stream.filter(p -> !p.equals(dest) && !p.getFileName().toString().startsWith("backup_"))
                      .forEach(p->{
                          try { Files.copy(p, dest.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING); } catch (IOException e) {}
                      });
            }
            System.out.println("Backup created: " + dest);
            return dest;
        } catch (IOException e) {
            System.out.println("Backup error: " + e.getMessage());
            return base;
        }
    }

    public java.util.Optional<Path> getLatestBackup() {
        try {
            return Files.list(base)
                    .filter(p -> p.getFileName().toString().startsWith("backup_"))
                    .sorted((a,b) -> b.getFileName().toString().compareTo(a.getFileName().toString()))
                    .findFirst();
        } catch (IOException e) {
            return java.util.Optional.empty();
        }
    }
}
