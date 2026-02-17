package com.rukhiya.transform;

import com.rukhiya.model.Record;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class AvroTransformer implements Transformer<byte[]> {

    private static final String SCHEMA_STRING = "{"
            + "\"type\": \"record\","
            + "\"name\": \"RecordData\","
            + "\"fields\": ["
            + "{\"name\": \"data\", \"type\": {\"type\": \"map\", \"values\": \"string\"}}"
            + "]}";

    private final Schema schema = new Schema.Parser().parse(SCHEMA_STRING);

    @Override
    public byte[] transform(Record record) throws Exception {
        GenericRecord avroRecord = new GenericData.Record(schema);

        // Convert Map<String, Object> to Map<String, String> for Avro
        java.util.Map<String, String> stringMap = new java.util.HashMap<>();
        record.getData().forEach((key, value) -> {
            stringMap.put(key, value != null ? value.toString() : "");
        });

        avroRecord.put("data", stringMap);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(out, null);
        DatumWriter<GenericRecord> writer = new SpecificDatumWriter<>(schema);

        writer.write(avroRecord, encoder);
        encoder.flush();
        out.close();

        return out.toByteArray();
    }

    @Override
    public String getTargetFormat() {
        return "AVRO";
    }
}