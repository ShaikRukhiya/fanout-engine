# Architecture Diagrams

## High-Level Data Flow

```mermaid
graph TD
    A[File Source<br/>CSV/JSONL/Text] --> B[Ingestion Layer<br/>FileReaderService]
    B --> C[Record Objects]
    C --> D[Transformation Layer<br/>Strategy Pattern]
    D --> E[Distribution Layer<br/>FanoutOrchestrator]
    E --> F[REST API Sink<br/>Rate Limited]
    E --> G[gRPC Sink<br/>Rate Limited]
    E --> H[Message Queue Sink<br/>Rate Limited]
    E --> I[Wide-Column DB Sink<br/>Rate Limited]

    F --> J[HTTP/2 POST<br/>JSON Payload]
    G --> K[gRPC Streaming<br/>Protobuf Payload]
    H --> L[MQ Publish<br/>XML Payload]
    I --> M[DB UPSERT<br/>Avro Payload]
```

## Concurrency Model

```mermaid
graph TD
    A[Main Thread<br/>Producer] --> B[File Streaming]
    B --> C[BlockingQueue<br/>Backpressure]
    C --> D[Consumer Thread Pool<br/>Virtual Threads]

    D --> E[Sink 1<br/>Rate Limited]
    D --> F[Sink 2<br/>Rate Limited]
    D --> G[Sink 3<br/>Rate Limited]
    D --> H[Sink 4<br/>Rate Limited]

    E --> I[CompletableFuture<br/>Async Processing]
    F --> I
    G --> I
    H --> I

    I --> J[Metrics Collector<br/>Observability]
```

## Class Diagram

```mermaid
classDiagram
    class App {
        +main()
    }

    class Config {
        +load(): Config
        +inputFile: String
        +sinks: List~SinkConfig~
    }

    class FileReaderService {
        +streamFile(filePath, consumer)
    }

    class FanoutOrchestrator {
        -sinks: List~Sink~
        -executorService: ExecutorService
        -metricsCollector: MetricsCollector
        +process(record)
        +shutdown()
    }

    class MetricsCollector {
        +recordSuccess(sinkName)
        +recordFailure(sinkName)
        +printStatus()
    }

    class Sink {
        <<interface>>
        +getName(): String
        +send(record): void
        +getTransformer(): Transformer
        +getRateLimit(): int
    }

    class AbstractSink {
        +name: String
        +endpoint: String
        +transformer: Transformer
        +rateLimiter: RateLimiter
        +send(record)
        #doSend(data)
    }

    class Transformer~T~ {
        <<interface>>
        +transform(record): T
        +getTargetFormat(): String
    }

    App --> Config
    App --> FileReaderService
    App --> FanoutOrchestrator
    FanoutOrchestrator --> MetricsCollector
    FanoutOrchestrator --> Sink
    Sink <|.. AbstractSink
    AbstractSink --> Transformer
    AbstractSink --> RateLimiter

    AbstractSink <|-- RestApiSink
    AbstractSink <|-- GrpcSink
    AbstractSink <|-- MessageQueueSink
    AbstractSink <|-- WideColumnDbSink

    Transformer <|.. JsonTransformer
    Transformer <|.. XmlTransformer
    Transformer <|.. ProtobufTransformer
    Transformer <|.. AvroTransformer
```

## Error Handling Flow

```mermaid
flowchart TD
    A[Record Processing] --> B{Transform Success?}
    B -->|Yes| C[Send to Sink]
    B -->|No| D[Log Error<br/>Continue]

    C --> E{Rate Limited?}
    E -->|Yes| F[Sleep/Backoff]
    E -->|No| G[Acquire Permit]

    F --> G
    G --> H{Send Success?}
    H -->|Yes| I[Record Success<br/>Update Metrics]
    H -->|No| J{Retries < 3?}

    J -->|Yes| K[Exponential Backoff<br/>Retry]
    J -->|No| L[Record Failure<br/>Update Metrics]

    K --> H
```