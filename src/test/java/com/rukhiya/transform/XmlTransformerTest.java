package com.rukhiya.transform;

import com.rukhiya.model.Record;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class XmlTransformerTest {

    @Test
    public void testTransform() throws Exception {
        // Given
        Map<String, Object> data = new HashMap<>();
        data.put("id", "1");
        data.put("name", "Alice");
        data.put("age", 30);
        Record record = new Record(data);

        XmlTransformer transformer = new XmlTransformer();

        // When
        String result = transformer.transform(record);

        // Then
        assertTrue(result.contains("<id>1</id>"));
        assertTrue(result.contains("<name>Alice</name>"));
        assertTrue(result.contains("<age>30</age>"));
        assertEquals("XML", transformer.getTargetFormat());
    }
}