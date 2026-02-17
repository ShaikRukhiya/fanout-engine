package com.rukhiya.proto;

import java.util.Map;

public class RecordProto {

    public static class RecordData {
        private final Map<String, String> data;

        public RecordData(Map<String, String> data) {
            this.data = data;
        }

        public Map<String, String> getData() {
            return data;
        }

        public byte[] toByteArray() {
            // Simple serialization for demo - in real implementation use proper protobuf
            StringBuilder sb = new StringBuilder();
            data.forEach((k, v) -> sb.append(k).append("=").append(v).append(";"));
            return sb.toString().getBytes();
        }

        public static RecordData parseFrom(byte[] bytes) {
            // Simple deserialization for demo
            return new RecordData(Map.of());
        }

        public static Builder newBuilder() {
            return new Builder();
        }

        public static class Builder {
            private Map<String, String> data = new java.util.HashMap<>();

            public Builder putData(String key, String value) {
                data.put(key, value);
                return this;
            }

            public RecordData build() {
                return new RecordData(data);
            }
        }
    }
}