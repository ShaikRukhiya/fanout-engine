package com.rukhiya.orchestrator;

import com.rukhiya.model.Record;
import com.rukhiya.sink.Sink;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class FanoutOrchestrator {

    private final List<Sink> sinks;
    private final ExecutorService executorService;
    private final MetricsCollector metricsCollector;

    public static final AtomicLong totalProcessed = new AtomicLong();
    public static final AtomicLong totalSuccess = new AtomicLong();
    public static final AtomicLong totalFailure = new AtomicLong();

    public FanoutOrchestrator(List<Sink> sinks) {
        this.sinks = sinks;
        this.metricsCollector = new MetricsCollector();
        // Use virtual threads if available (Java 21+), otherwise cached thread pool
        ExecutorService tempExecutor;
        try {
            tempExecutor = Executors.newVirtualThreadPerTaskExecutor();
        } catch (Exception e) {
            tempExecutor = Executors.newCachedThreadPool();
        }
        this.executorService = tempExecutor;
    }

    public void process(Record record) {
        totalProcessed.incrementAndGet();

        // Process each sink asynchronously
        List<CompletableFuture<Void>> futures = sinks.stream()
                .map(sink -> CompletableFuture.runAsync(() -> processForSink(record, sink), executorService))
                .toList();

        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    private void processForSink(Record record, Sink sink) {
        int attempts = 0;
        boolean success = false;

        while (attempts < 3 && !success) {
            try {
                sink.send(record);
                totalSuccess.incrementAndGet();
                metricsCollector.recordSuccess(sink.getName());
                success = true;
            } catch (Exception e) {
                attempts++;
                if (attempts == 3) {
                    totalFailure.incrementAndGet();
                    metricsCollector.recordFailure(sink.getName());
                    System.err.println("Failed after 3 retries for sink '" + sink.getName() + "': " + e.getMessage());
                } else {
                    // Exponential backoff
                    try {
                        Thread.sleep(100 * attempts);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
    }

    public MetricsCollector getMetricsCollector() {
        return metricsCollector;
    }

    public void awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        if (!executorService.awaitTermination(timeout, unit)) {
            executorService.shutdownNow();
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
