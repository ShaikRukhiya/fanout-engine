package com.rukhiya.transform;

import com.rukhiya.model.Record;

public interface Transformer<T> {

    T transform(Record record) throws Exception;

    String getTargetFormat();
}
