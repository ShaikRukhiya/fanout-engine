package com.rukhiya.sink;

import com.google.common.util.concurrent.RateLimiter;
import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;

public abstract class AbstractSink implements Sink {

    protected final String name;
    protected final String endpoint;
    protected final Transformer<?> transformer;
    protected final RateLimiter rateLimiter;

    public AbstractSink(String name, String endpoint, Transformer<?> transformer, int rateLimit) {
        this.name = name;
        this.endpoint = endpoint;
        this.transformer = transformer;
        this.rateLimiter = RateLimiter.create(rateLimit);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Transformer<?> getTransformer() {
        return transformer;
    }

    @Override
    public int getRateLimit() {
        return (int) rateLimiter.getRate();
    }

    @Override
    public boolean isRateLimited() {
        return !rateLimiter.tryAcquire();
    }

    protected abstract void doSend(Object transformedData) throws Exception;
}