package com.rukhiya.model;

import java.util.Map;

public class Record {

    private final Map<String, Object> data;

    public Record(Map<String, Object> data) {
        this.data = data;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
