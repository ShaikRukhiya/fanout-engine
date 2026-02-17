package com.rukhiya.sink;

import com.rukhiya.model.Record;
import com.rukhiya.transform.Transformer;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class RestApiSink extends AbstractSink {

    private final OkHttpClient client;

    public RestApiSink(String name, String endpoint, Transformer<?> transformer, int rateLimit) {
        super(name, endpoint, transformer, rateLimit);

        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public void send(Record record) throws Exception {
        if (isRateLimited()) {
            Thread.sleep(100); // Backoff when rate limited
        }
        rateLimiter.acquire();

        Object transformedData = transformer.transform(record);
        doSend(transformedData);
    }

    @Override
    protected void doSend(Object transformedData) throws Exception {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(transformedData.toString(), JSON);

        Request request = new Request.Builder()
                .url(endpoint)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected response code: " + response.code());
            }
            // Simulate processing
            Thread.sleep(50);
        }
    }
}