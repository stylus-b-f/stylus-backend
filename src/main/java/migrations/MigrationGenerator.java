package migrations;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MigrationGenerator {
    private static final String CHANGELOG_TEMPLATE = """
        <?xml version="1.0" encoding="UTF-8"?>
        <databaseChangeLog xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
                           xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                           xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
                           http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-3.1.xsd">
                           %s
        </databaseChangeLog>
        """;

    private static final String INCLUDE_TEMPLATE = "<include file=\"%s\" relativeToChangelogFile=\"true\" />";
    private final Path migrationsPath;
    private String message;

    public MigrationGenerator(String migrationsPath, String message) {
        this.migrationsPath = Paths.get(migrationsPath);
        this.message = sanitizeMessage(message);
    }

    private String sanitizeMessage(String message) {
        return message.trim().replaceAll("[\\s\\-]+", "_");
    }

    public void makeMigration() {
        try {
            String fileName = generateFileName();
            Path fullPath = migrationsPath.resolve(fileName);
            Files.createDirectories(fullPath.getParent());
            Files.createFile(fullPath);
            updateChangelogXml();
            System.out.println("Migration created: " + fullPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create migration", e);
        }
    }

    private String generateFileName() throws IOException {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int version = getNextVersionNumber();
        String hash = getHash(UUID.randomUUID().toString()).substring(0, 6);
        return String.format("%s_%04d_%s_%s.sql", today, version, message, hash);
    }

    private int getNextVersionNumber() throws IOException {
        if (!Files.exists(migrationsPath)) {
            return 1;
        }

        try (Stream<Path> files = Files.list(migrationsPath)) {
            List<Path> sqlFiles = files
                    .filter(f -> f.getFileName().toString().endsWith(".sql"))
                    .collect(Collectors.toList());

            return sqlFiles.stream()
                    .map(this::extractVersion)
                    .max(Integer::compareTo)
                    .orElse(0) + 1;
        }
    }

    private int extractVersion(Path file) {
        try {
            String name = file.getFileName().toString();
            String[] parts = name.split("_");
            return Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    private String getHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA3-256");
            byte[] hash = digest.digest(input.getBytes());
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error generating hash", e);
        }
    }

    private void updateChangelogXml() throws IOException {
        List<Path> migrations = Files.list(migrationsPath)
                .filter(f -> f.getFileName().toString().endsWith(".sql"))
                .sorted(Comparator.comparing(f -> f.getFileName().toString()))
                .collect(Collectors.toList());

        List<String> includes = migrations.stream()
                .map(f -> INCLUDE_TEMPLATE.formatted("sql/" + f.getFileName()))
                .toList();

        String content = CHANGELOG_TEMPLATE.formatted(String.join("\n                           ", includes));
        Path changelogPath = Paths.get("migrations/changelog.xml");
        Files.writeString(changelogPath, content);
    }
}
