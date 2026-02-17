package com.rukhiya.transform;

import com.rukhiya.model.Record;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ProtobufTransformerTest {

    @Test
    public void testTransform() throws Exception {
        // Given
        Map<String, Object> data = new HashMap<>();
        data.put("id", "1");
        data.put("name", "Alice");
        Record record = new Record(data);

        ProtobufTransformer transformer = new ProtobufTransformer();

        // When
        byte[] result = transformer.transform(record);

        // Then
        assertTrue(result.length > 0);
        assertEquals("PROTOBUF", transformer.getTargetFormat());
    }
}