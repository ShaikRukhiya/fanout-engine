package com.rukhiya.grpc;

import com.google.protobuf.ByteString;

public class RecordServiceProto {

    public static class RecordRequest {
        private final ByteString data;

        public RecordRequest(ByteString data) {
            this.data = data;
        }

        public static Builder newBuilder() {
            return new Builder();
        }

        public static class Builder {
            private ByteString data;

            public Builder setData(ByteString data) {
                this.data = data;
                return this;
            }

            public RecordRequest build() {
                return new RecordRequest(data);
            }
        }
    }

    public static class RecordResponse {
        private final String status;
        private final String message;

        public RecordResponse(String status, String message) {
            this.status = status;
            this.message = message;
        }

        public String getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public static Builder newBuilder() {
            return new Builder();
        }

        public static class Builder {
            private String status;
            private String message;

            public Builder setStatus(String status) {
                this.status = status;
                return this;
            }

            public Builder setMessage(String message) {
                this.message = message;
                return this;
            }

            public RecordResponse build() {
                return new RecordResponse(status, message);
            }
        }
    }

    // Streaming response for batch processing
    public static class RecordBatchResponse {
        private final int processedCount;
        private final String status;

        public RecordBatchResponse(int processedCount, String status) {
            this.processedCount = processedCount;
            this.status = status;
        }

        public int getProcessedCount() {
            return processedCount;
        }

        public String getStatus() {
            return status;
        }
    }
}