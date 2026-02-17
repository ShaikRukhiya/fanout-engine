package com.rukhiya.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rukhiya.model.Record;

public class JsonTransformer implements Transformer<String> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String transform(Record record) throws Exception {
        return objectMapper.writeValueAsString(record.getData());
    }

    @Override
    public String getTargetFormat() {
        return "JSON";
    }
}