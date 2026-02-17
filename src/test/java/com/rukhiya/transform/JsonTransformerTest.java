package com.rukhiya.transform;

import com.rukhiya.model.Record;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class JsonTransformerTest {

    @Test
    public void testTransform() throws Exception {
        // Given
        Map<String, Object> data = new HashMap<>();
        data.put("id", "1");
        data.put("name", "Alice");
        data.put("age", 30);
        Record record = new Record(data);

        JsonTransformer transformer = new JsonTransformer();

        // When
        String result = transformer.transform(record);

        // Then
        assertTrue(result.contains("\"id\":\"1\""));
        assertTrue(result.contains("\"name\":\"Alice\""));
        assertTrue(result.contains("\"age\":30"));
        assertEquals("JSON", transformer.getTargetFormat());
    }
}