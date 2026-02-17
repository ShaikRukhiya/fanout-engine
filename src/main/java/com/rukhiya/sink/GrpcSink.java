package com.rukhiya.sink;

import com.rukhiya.grpc.RecordServiceGrpc;
import com.rukhiya.grpc.RecordServiceProto;
import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class GrpcSink extends AbstractSink {

    private final ManagedChannel channel;
    private final RecordServiceGrpc.RecordServiceBlockingStub stub;

    public GrpcSink(String name, String endpoint, Transformer<?> transformer, int rateLimit) {
        super(name, endpoint, transformer, rateLimit);

        String[] parts = endpoint.split(":");
        String host = parts[0];
        int port = Integer.parseInt(parts[1]);

        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.stub = RecordServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public void send(Record record) throws Exception {
        if (isRateLimited()) {
            Thread.sleep(50); // Backoff when rate limited
        }
        rateLimiter.acquire();

        Object transformedData = transformer.transform(record);
        doSend(transformedData);
    }

    @Override
    protected void doSend(Object transformedData) throws Exception {
        RecordServiceProto.RecordRequest request = RecordServiceProto.RecordRequest.newBuilder()
                .setData(com.google.protobuf.ByteString.copyFrom((byte[]) transformedData))
                .build();

        RecordServiceProto.RecordResponse response = stub
                .withDeadlineAfter(5, TimeUnit.SECONDS)
                .sendRecord(request);

        if (!"SUCCESS".equals(response.getStatus())) {
            throw new RuntimeException("gRPC call failed: " + response.getMessage());
        }

        // Simulate processing
        Thread.sleep(30);
    }

    // Batch processing method for streaming
    public void sendBatch(List<Record> records) throws Exception {
        if (records.isEmpty()) return;

        // Check rate limit for batch
        int batchSize = records.size();
        if (rateLimiter.tryAcquire(batchSize)) {
            // Transform all records
            List<byte[]> transformedData = records.stream()
                    .map(record -> {
                        try {
                            return (byte[]) transformer.transform(record);
                        } catch (Exception e) {
                            throw new RuntimeException("Transform failed", e);
                        }
                    })
                    .collect(Collectors.toList());

            // Simulate batch gRPC streaming call
            System.out.println("gRPC streaming batch of " + batchSize + " records");

            // Simulate network latency for batch
            Thread.sleep(Math.min(100, batchSize * 10));

            // Simulate occasional batch failures
            if (Math.random() < 0.03) { // 3% failure rate for batches
                throw new RuntimeException("gRPC batch streaming failed");
            }
        } else {
            // Rate limited - process individually with backoff
            Thread.sleep(100);
            for (Record record : records) {
                send(record);
            }
        }
    }

    public void shutdown() {
        channel.shutdown();
        try {
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        } catch (InterruptedException e) {
            channel.shutdownNow();
        }
    }
}