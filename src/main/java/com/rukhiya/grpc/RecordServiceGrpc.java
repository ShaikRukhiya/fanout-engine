package com.rukhiya.grpc;

import java.util.concurrent.TimeUnit;

public class RecordServiceGrpc {

    public static class RecordServiceBlockingStub {
        public RecordServiceBlockingStub(io.grpc.Channel channel) {
            // Mock implementation
        }

        public RecordServiceProto.RecordResponse sendRecord(RecordServiceProto.RecordRequest request) {
            // Mock response
            return RecordServiceProto.RecordResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Record processed")
                    .build();
        }

        public RecordServiceBlockingStub withDeadlineAfter(long timeout, TimeUnit unit) {
            return this;
        }
    }

    public static RecordServiceBlockingStub newBlockingStub(io.grpc.ManagedChannel channel) {
        return new RecordServiceBlockingStub(channel);
    }
}