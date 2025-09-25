package edu.ccrm.util;

import java.nio.file.*;
import java.io.IOException;

/**
 * Recursion utility: compute folder size recursively.
 */
public class RecursionUtils {
    public static long folderSize(Path path) {
        try {
            if (!Files.exists(path)) return 0;
            return Files.walk(path).filter(p -> Files.isRegularFile(p)).mapToLong(p -> {
                try { return Files.size(p); } catch (IOException e) { return 0L; }
            }).sum();
        } catch (IOException e) { return 0L; }
    }
}
