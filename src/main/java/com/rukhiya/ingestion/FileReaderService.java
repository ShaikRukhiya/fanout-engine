package com.rukhiya.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rukhiya.model.Record;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class FileReaderService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void streamFile(String filePath, Consumer<Record> recordConsumer) throws IOException {
        String extension = getFileExtension(filePath).toLowerCase();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    Record record = parseLine(line, extension, lineNumber);
                    recordConsumer.accept(record);
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                    // Continue processing other lines
                }
            }
        }
    }

    private Record parseLine(String line, String extension, int lineNumber) throws Exception {
        Map<String, Object> data = new HashMap<>();

        switch (extension) {
            case "jsonl":
            case "json":
                // Parse as JSON
                JsonNode jsonNode = objectMapper.readTree(line);
                data.putAll(objectMapper.convertValue(jsonNode, Map.class));
                break;

            case "csv":
                // Simple CSV parsing (assuming comma-separated, first line might be header)
                String[] parts = line.split(",");
                for (int i = 0; i < parts.length; i++) {
                    data.put("field" + i, parts[i].trim());
                }
                break;

            default:
                // Treat as plain text
                data.put("raw", line);
                data.put("lineNumber", lineNumber);
                break;
        }

        return new Record(data);
    }

    private String getFileExtension(String filePath) {
        int lastDot = filePath.lastIndexOf('.');
        return lastDot > 0 ? filePath.substring(lastDot + 1) : "";
    }
}
