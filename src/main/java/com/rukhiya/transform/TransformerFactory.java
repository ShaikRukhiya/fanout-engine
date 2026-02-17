package com.rukhiya.transform;

public class TransformerFactory {

    public static Transformer<?> createTransformer(String format) {
        switch (format.toUpperCase()) {
            case "JSON":
                return new JsonTransformer();
            case "XML":
                return new XmlTransformer();
            case "PROTOBUF":
                return new ProtobufTransformer();
            case "AVRO":
                return new AvroTransformer();
            default:
                throw new IllegalArgumentException("Unknown transformer format: " + format);
        }
    }
}