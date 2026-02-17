package com.rukhiya.sink;

import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;

public class WideColumnDbSink extends AbstractSink {

    private final String keyspace;
    private final String table;

    public WideColumnDbSink(String name, String endpoint, Transformer<?> transformer, int rateLimit, String keyspace, String table) {
        super(name, endpoint, transformer, rateLimit);
        this.keyspace = keyspace;
        this.table = table;
    }

    @Override
    public void send(Record record) throws Exception {
        if (isRateLimited()) {
            Thread.sleep(1); // Minimal backoff for high-throughput DB
        }
        rateLimiter.acquire();

        Object transformedData = transformer.transform(record);
        doSend(transformedData);
    }

    @Override
    protected void doSend(Object transformedData) throws Exception {
        // Simulate Cassandra/DynamoDB UPSERT operation
        System.out.println("UPSERT to " + keyspace + "." + table + ": " + transformedData);

        // Simulate database operation latency
        Thread.sleep(5);

        // Simulate occasional failures
        if (Math.random() < 0.02) { // 2% failure rate
            throw new RuntimeException("Database upsert failed");
        }
    }
}