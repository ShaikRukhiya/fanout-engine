package com.rukhiya.orchestrator;

import com.rukhiya.model.Record;
import com.rukhiya.sink.Sink;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

public class FanoutOrchestratorTest {

    @Test
    public void testProcessRecord() throws Exception {
        // Given
        Sink mockSink = Mockito.mock(Sink.class);
        when(mockSink.getName()).thenReturn("TestSink");
        when(mockSink.send(any(Record.class))).thenReturn(null);

        FanoutOrchestrator orchestrator = new FanoutOrchestrator(List.of(mockSink));

        Map<String, Object> data = Map.of("id", "1", "name", "Test");
        Record record = new Record(data);

        // When
        orchestrator.process(record);

        // Then
        verify(mockSink, times(1)).send(record);
        orchestrator.shutdown();
    }

    @Test
    public void testRetryOnFailure() throws Exception {
        // Given
        Sink mockSink = Mockito.mock(Sink.class);
        when(mockSink.getName()).thenReturn("TestSink");
        when(mockSink.send(any(Record.class)))
                .thenThrow(new RuntimeException("First attempt fails"))
                .thenThrow(new RuntimeException("Second attempt fails"))
                .thenReturn(null); // Third attempt succeeds

        FanoutOrchestrator orchestrator = new FanoutOrchestrator(List.of(mockSink));

        Map<String, Object> data = Map.of("id", "1", "name", "Test");
        Record record = new Record(data);

        // When
        orchestrator.process(record);

        // Then
        verify(mockSink, times(3)).send(record); // Should retry 3 times
        orchestrator.shutdown();
    }
}