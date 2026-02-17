package com.rukhiya.sink;

import com.rukhiya.model.Record;
import com.rukhiya.transform.JsonTransformer;
import com.rukhiya.transform.Transformer;

public class ConsoleSink extends AbstractSink {

    public ConsoleSink() {
        super("ConsoleSink", "console", new JsonTransformer(), Integer.MAX_VALUE);
    }

    @Override
    public void send(Record record) throws Exception {
        if (isRateLimited()) {
            Thread.sleep(10); // Simple backoff
        }
        rateLimiter.acquire();
        Object transformedData = transformer.transform(record);
        doSend(transformedData);
    }

    @Override
    protected void doSend(Object transformedData) throws Exception {
        System.out.println("ConsoleSink received: " + transformedData);
    }
}
