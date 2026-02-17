package com.rukhiya.transform;

import com.rukhiya.model.Record;
import com.rukhiya.proto.RecordProto;

public class ProtobufTransformer implements Transformer<byte[]> {

    @Override
    public byte[] transform(Record record) throws Exception {
        RecordProto.RecordData.Builder builder = RecordProto.RecordData.newBuilder();

        // Convert Map<String, Object> to Map<String, String> for protobuf
        record.getData().forEach((key, value) -> {
            builder.putData(key, value != null ? value.toString() : "");
        });

        return builder.build().toByteArray();
    }

    @Override
    public String getTargetFormat() {
        return "PROTOBUF";
    }
}