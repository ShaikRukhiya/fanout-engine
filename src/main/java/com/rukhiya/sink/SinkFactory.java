package com.rukhiya.sink;

import com.rukhiya.config.Config;
import com.rukhiya.transform.TransformerFactory;

public class SinkFactory {

    public static Sink createSink(Config.SinkConfig config) {
        String type = config.getType().toUpperCase();
        String format = getFormatForType(type);

        var transformer = TransformerFactory.createTransformer(format);

        switch (type) {
            case "REST":
                return new RestApiSink(config.getName(), config.getEndpoint(), transformer, config.getRateLimit());
            case "GRPC":
                return new GrpcSink(config.getName(), config.getEndpoint(), transformer, config.getRateLimit());
            case "MQ":
                String topic = (String) config.getProperties().get("topic");
                return new MessageQueueSink(config.getName(), config.getEndpoint(), transformer, config.getRateLimit(), topic);
            case "CASSANDRA":
                String keyspace = (String) config.getProperties().get("keyspace");
                String table = (String) config.getProperties().get("table");
                return new WideColumnDbSink(config.getName(), config.getEndpoint(), transformer, config.getRateLimit(), keyspace, table);
            default:
                throw new IllegalArgumentException("Unknown sink type: " + type);
        }
    }

    private static String getFormatForType(String type) {
        switch (type) {
            case "REST": return "JSON";
            case "GRPC": return "PROTOBUF";
            case "MQ": return "XML";
            case "CASSANDRA": return "AVRO";
            default: return "JSON";
        }
    }
}