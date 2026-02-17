package com.rukhiya;

import com.rukhiya.config.Config;
import com.rukhiya.ingestion.FileReaderService;
import com.rukhiya.model.Record;
import com.rukhiya.orchestrator.FanoutOrchestrator;
import com.rukhiya.orchestrator.MetricsCollector;
import com.rukhiya.sink.Sink;
import com.rukhiya.sink.SinkFactory;

import java.util.List;
import java.util.concurrent.*;

public class App {

    private static final int QUEUE_CAPACITY = 10000; // Increased for better backpressure

    public static void main(String[] args) throws Exception {

        System.out.println("Fanout Engine Starting...");

        // Load configuration
        Config config = Config.load();
        System.out.println("Configuration loaded. Input file: " + config.getInputFile());

        // Create sinks from configuration
        List<Sink> sinks = config.getSinks().stream()
                .map(SinkFactory::createSink)
                .toList();

        System.out.println("Created " + sinks.size() + " sinks:");
        sinks.forEach(sink -> System.out.println("  - " + sink.getName() + " (rate limit: " + sink.getRateLimit() + " req/sec)"));

        // Create orchestrator
        FanoutOrchestrator orchestrator = new FanoutOrchestrator(sinks);
        MetricsCollector metricsCollector = orchestrator.getMetricsCollector();

        // Create bounded queue for backpressure
        BlockingQueue<Record> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);

        // Determine thread pool size based on CPU cores and sinks
        int threadPoolSize = Math.max(Runtime.getRuntime().availableProcessors() * 2, sinks.size() * 2);
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);

        // Start metrics reporting thread
        ScheduledExecutorService metricsExecutor = Executors.newScheduledThreadPool(1);
        metricsExecutor.scheduleAtFixedRate(metricsCollector::printStatus, 5, 5, TimeUnit.SECONDS);

        // Consumer workers
        for (int i = 0; i < threadPoolSize; i++) {
            executor.submit(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        Record record = queue.take();
                        orchestrator.process(record);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        long startTime = System.currentTimeMillis();

        try {
            // Producer: stream file
            FileReaderService reader = new FileReaderService();
            reader.streamFile(config.getInputFile(), record -> {
                try {
                    queue.put(record); // blocks if queue is full (backpressure)
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            // Wait for all records to be processed
            while (queue.size() > 0) {
                Thread.sleep(100);
            }

            // Give some time for in-flight operations to complete
            Thread.sleep(2000);

        } finally {
            // Shutdown
            System.out.println("Shutting down...");

            metricsExecutor.shutdown();
            executor.shutdown();
            orchestrator.shutdown();

            // Wait for graceful shutdown
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
            orchestrator.awaitTermination(10, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();
            long totalTimeSeconds = (endTime - startTime) / 1000;

            // Final status report
            System.out.println("\n=== Final Report ===");
            System.out.println("Total processing time: " + totalTimeSeconds + " seconds");
            metricsCollector.printStatus();
            System.out.println("Fanout Engine completed successfully!");
        }
    }
}
