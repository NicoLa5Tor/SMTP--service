package com.sofinser.smtp.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class DotenvLoader {

  private DotenvLoader() {}

  public static void loadIfPresent() {
    Path envPath = Path.of(".env");
    if (!Files.exists(envPath)) {
      return;
    }
    try {
      List<String> lines = Files.readAllLines(envPath);
      for (String rawLine : lines) {
        String line = rawLine.trim();
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        int idx = line.indexOf('=');
        if (idx <= 0) {
          continue;
        }
        String key = line.substring(0, idx).trim();
        String value = line.substring(idx + 1).trim();
        value = value.replaceAll("^['\"]|['\"]$", "");

        if (System.getProperty(key) != null || System.getenv(key) != null) {
          continue;
        }
        System.setProperty(key, value);
      }
    } catch (Exception ex) {
      System.err.println("No se pudo cargar .env: " + ex.getMessage());
    }
  }
}
