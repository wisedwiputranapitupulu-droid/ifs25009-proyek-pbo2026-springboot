package org.delcom.ifs25009springbootplantcare;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DotEnv {
    private DotEnv() {
    }

    /** Memuat .env ke System properties; environment variable asli tetap diprioritaskan. */
    public static void load(Path path) {
        if (!Files.isRegularFile(path)) {
            return;
        }
        try {
            for (String raw : Files.readAllLines(path)) {
                String line = raw.strip();
                int eq = line.indexOf('=');
                if (line.startsWith("#") || eq < 1) {
                    continue;
                }
                String key = line.substring(0, eq).strip();
                String value = unquote(line.substring(eq + 1).strip());
                if (System.getenv(key) == null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca " + path, e);
        }
    }

    private static String unquote(String v) {
        if (v.length() < 2) {
            return v;
        }
        char first = v.charAt(0);
        char last = v.charAt(v.length() - 1);
        if (first == '"') {
            if (last == '"') {
                return v.substring(1, v.length() - 1);
            }
        }
        if (first == '\'') {
            if (last == '\'') {
                return v.substring(1, v.length() - 1);
            }
        }
        return v;
    }
}
