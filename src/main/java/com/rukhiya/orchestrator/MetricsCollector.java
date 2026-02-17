package com.rukhiya.orchestrator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class MetricsCollector {

    private final long startTime = System.currentTimeMillis();
    private final Map<String, AtomicLong> sinkSuccessCount = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> sinkFailureCount = new ConcurrentHashMap<>();

    public void recordSuccess(String sinkName) {
        sinkSuccessCount.computeIfAbsent(sinkName, k -> new AtomicLong()).incrementAndGet();
    }

    public void recordFailure(String sinkName) {
        sinkFailureCount.computeIfAbsent(sinkName, k -> new AtomicLong()).incrementAndGet();
    }

    public void printStatus() {
        long currentTime = System.currentTimeMillis();
        long elapsedSeconds = (currentTime - startTime) / 1000;
        if (elapsedSeconds == 0) elapsedSeconds = 1;

        long totalProcessed = FanoutOrchestrator.totalProcessed.get();
        long totalSuccess = FanoutOrchestrator.totalSuccess.get();
        long totalFailure = FanoutOrchestrator.totalFailure.get();

        double throughput = totalProcessed / (double) elapsedSeconds;

        System.out.println("\n=== Fanout Engine Status Report ===");
        System.out.println("Elapsed Time: " + elapsedSeconds + " seconds");
        System.out.println("Records Processed: " + totalProcessed);
        System.out.println("Throughput: " + String.format("%.2f", throughput) + " records/sec");
        System.out.println("Total Success: " + totalSuccess);
        System.out.println("Total Failure: " + totalFailure);
        System.out.println("Success Rate: " + String.format("%.2f%%", (totalSuccess * 100.0) / Math.max(totalProcessed, 1)));

        System.out.println("\nPer-Sink Statistics:");
        sinkSuccessCount.forEach((sink, count) -> {
            long failures = sinkFailureCount.getOrDefault(sink, new AtomicLong(0)).get();
            long total = count.get() + failures;
            double successRate = total > 0 ? (count.get() * 100.0) / total : 0.0;
            System.out.println("  " + sink + ": " + count.get() + " success, " + failures + " failures (" + String.format("%.1f%%", successRate) + " success rate)");
        });
        System.out.println("===================================\n");
    }
}