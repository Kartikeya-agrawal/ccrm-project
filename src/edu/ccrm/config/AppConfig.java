package edu.ccrm.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

/**
 * Simple Singleton for app configuration / datastore folder.
 */
public class AppConfig {
    private static AppConfig instance;
    private Path exportDir;

    private AppConfig() {
        this.exportDir = Paths.get("exports");
        try {
            if (!Files.exists(exportDir)) Files.createDirectories(exportDir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) instance = new AppConfig();
        return instance;
    }

    public Path getExportDir() { return exportDir; }
}
