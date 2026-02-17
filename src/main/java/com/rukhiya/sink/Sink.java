package com.rukhiya.sink;

import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;

public interface Sink {

    String getName();

    void send(Record record) throws Exception;

    Transformer<?> getTransformer();

    int getRateLimit();

    default boolean isRateLimited() {
        // Basic rate limiting - in a real implementation, you'd use a proper rate limiter
        return false;
    }
}
