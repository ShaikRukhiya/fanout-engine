package com.rukhiya.sink;

import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;

public class MessageQueueSink extends AbstractSink {

    private final String topic;

    public MessageQueueSink(String name, String endpoint, Transformer<?> transformer, int rateLimit, String topic) {
        super(name, endpoint, transformer, rateLimit);
        this.topic = topic;
    }

    @Override
    public void send(Record record) throws Exception {
        if (isRateLimited()) {
            Thread.sleep(25); // Backoff when rate limited
        }
        rateLimiter.acquire();

        Object transformedData = transformer.transform(record);
        doSend(transformedData);
    }

    @Override
    protected void doSend(Object transformedData) throws Exception {
        // Simulate publishing to message queue (Kafka/RabbitMQ)
        System.out.println("Publishing to topic '" + topic + "': " + transformedData);

        // Simulate network latency and processing
        Thread.sleep(20);

        // Simulate occasional failures
        if (Math.random() < 0.05) { // 5% failure rate
            throw new RuntimeException("Message queue publish failed");
        }
    }
}