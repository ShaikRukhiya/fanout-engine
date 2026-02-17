package com.rukhiya;

import com.rukhiya.config.Config;
import com.rukhiya.ingestion.FileReaderService;
import com.rukhiya.model.Record;
import com.rukhiya.orchestrator.FanoutOrchestrator;
import com.rukhiya.sink.ConsoleSink;
import com.rukhiya.sink.Sink;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FanoutEngineIntegrationTest {

    @Test
    public void testFullPipeline() throws Exception {
        // Given - Create a test file
        File testFile = createTestFile();
        String testFilePath = testFile.getAbsolutePath();

        // Create orchestrator with console sink
        Sink consoleSink = new ConsoleSink();
        FanoutOrchestrator orchestrator = new FanoutOrchestrator(List.of(consoleSink));

        // When - Process records
        FileReaderService reader = new FileReaderService();
        reader.streamFile(testFilePath, record -> {
            orchestrator.process(record);
        });

        // Cleanup
        orchestrator.shutdown();
        testFile.delete();

        // Then - Verify processing completed
        assertTrue(FanoutOrchestrator.totalProcessed.get() > 0);
        assertEquals(FanoutOrchestrator.totalSuccess.get(), FanoutOrchestrator.totalProcessed.get());
        assertEquals(0, FanoutOrchestrator.totalFailure.get());
    }

    @Test
    public void testConfigurationLoading() throws Exception {
        // Given - Config should load from resources
        // When
        Config config = Config.load();

        // Then
        assertEquals("sample.jsonl", config.getInputFile());
        assertEquals(4, config.getSinks().size());
    }

    private File createTestFile() throws IOException {
        File tempFile = File.createTempFile("test", ".jsonl");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("{\"id\": \"1\", \"name\": \"Test User\"}\n");
            writer.write("{\"id\": \"2\", \"name\": \"Another User\"}\n");
        }
        return tempFile;
    }
}