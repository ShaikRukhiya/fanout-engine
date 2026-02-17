package com.rukhiya.transform;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.rukhiya.model.Record;

public class XmlTransformer implements Transformer<String> {

    private final XmlMapper xmlMapper = new XmlMapper();

    @Override
    public String transform(Record record) throws Exception {
        return xmlMapper.writeValueAsString(record.getData());
    }

    @Override
    public String getTargetFormat() {
        return "XML";
    }
}