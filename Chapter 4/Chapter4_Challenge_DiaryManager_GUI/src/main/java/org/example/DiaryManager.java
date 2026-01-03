package org.example;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DiaryManager {
    private static final String DIARY_DIR = "diary_entries";
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public DiaryManager() {
        try {
            Files.createDirectories(Paths.get(DIARY_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveEntry(DiaryEntry entry) throws IOException {
        String filename = entry.getFilename();
        if (filename == null || filename.isEmpty()) {
            filename = "entry_" + entry.getTimestamp().format(FILE_DATE_FORMAT) + ".txt";
            entry.setFilename(filename);
        }
        
        Path path = Paths.get(DIARY_DIR, filename);
        // Simple format: Title\nTimestamp\nContent
        String fileContent = entry.getTitle() + "\n" + 
                             entry.getTimestamp().toString() + "\n" + 
                             entry.getContent();
        
        Files.writeString(path, fileContent);
    }

    public List<DiaryEntry> getAllEntries() throws IOException {
        try (Stream<Path> paths = Files.list(Paths.get(DIARY_DIR))) {
            return paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".txt"))
                        .map(this::loadEntryFromFile)
                        .filter(e -> e != null)
                        .collect(Collectors.toList());
        }
    }

    private DiaryEntry loadEntryFromFile(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.size() >= 3) {
                String title = lines.get(0);
                LocalDateTime timestamp = LocalDateTime.parse(lines.get(1));
                String content = String.join("\n", lines.subList(2, lines.size()));
                DiaryEntry entry = new DiaryEntry(title, content, timestamp);
                entry.setFilename(path.getFileName().toString());
                return entry;
            }
        } catch (Exception e) {
            System.err.println("Error loading entry from " + path + ": " + e.getMessage());
        }
        return null;
    }

    public void deleteEntry(DiaryEntry entry) throws IOException {
        if (entry.getFilename() != null) {
            Files.deleteIfExists(Paths.get(DIARY_DIR, entry.getFilename()));
        }
    }

    public List<DiaryEntry> searchEntries(String query) throws IOException {
        String lowerQuery = query.toLowerCase();
        return getAllEntries().stream()
                .filter(e -> e.getTitle().toLowerCase().contains(lowerQuery) || 
                             e.getContent().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
}