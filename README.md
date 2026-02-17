# High-Throughput Fan-Out Engine

A distributed data fan-out & transformation engine built in Java that reads records from flat-file sources and distributes them to multiple specialized sinks with different data formats and rate limiting.

## Overview

This project implements a high-throughput data processing pipeline that:
- Reads data from flat files (CSV, JSONL, Fixed-width)
- Transforms data into different formats (JSON, Protobuf, XML, Avro)
- Distributes data to multiple sinks (REST API, gRPC, Message Queue, Wide-Column DB)
- Implements rate limiting, backpressure, and error handling
- Provides observability with real-time metrics

## Architecture

### Data Flow
```
File Source → Ingestion Layer → Transformation Layer → Distribution Layer → Sinks
     ↓              ↓              ↓                      ↓              ↓
  CSV/JSONL     FileReader     Transformers          Orchestrator    REST/gRPC/MQ/DB
```

### Key Components

1. **Ingestion Layer**: Streams large files without loading into memory
2. **Transformation Layer**: Strategy pattern for format conversion
3. **Distribution Layer**: Concurrent processing with backpressure
4. **Sinks**: Mock implementations with rate limiting
5. **Observability**: Real-time metrics and status reporting

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build
```bash
mvn clean compile
```

### Run
```bash
mvn exec:java -Dexec.mainClass="com.rukhiya.App"
```

### Test
```bash
mvn test
```

## Configuration

The application is configured via `src/main/resources/application.yaml`:

```yaml
inputFile: "sample.jsonl"
sinks:
  - name: "rest-api"
    type: "REST"
    endpoint: "http://localhost:8080/api/records"
    rateLimit: 50
    properties:
      timeout: 5000
  - name: "grpc-service"
    type: "GRPC"
    endpoint: "localhost:9090"
    rateLimit: 100
  - name: "message-queue"
    type: "MQ"
    endpoint: "kafka:9092"
    rateLimit: 200
    properties:
      topic: "records"
  - name: "wide-column-db"
    type: "CASSANDRA"
    endpoint: "localhost:9042"
    rateLimit: 1000
    properties:
      keyspace: "fanout"
      table: "records"
```

## Design Decisions

### Concurrency Model
- **Virtual Threads**: Uses Java's virtual threads (Project Loom) for high concurrency when available
- **Fallback**: Cached thread pool for older Java versions
- **Backpressure**: BlockingQueue with configurable capacity prevents memory overflow

### Backpressure Handling
- **Bounded Queue**: ArrayBlockingQueue limits memory usage
- **Blocking Put**: Producer blocks when queue is full
- **Rate Limiting**: Guava RateLimiter prevents sink overload

### Error Handling
- **Retry Logic**: Maximum 3 retries per record with exponential backoff
- **Per-Sink Tracking**: Individual success/failure metrics
- **Graceful Degradation**: Continues processing other records on failure

### Memory Management
- **Streaming**: Files processed line-by-line, not loaded entirely
- **Small Heap**: Designed to run with -Xmx512m regardless of file size
- **Efficient Data Structures**: Minimal object creation

## Supported Formats

### Input Files
- **CSV**: Comma-separated values with automatic field mapping
- **JSONL**: JSON Lines format for structured data
- **Fixed-width**: Plain text with line-based processing

### Output Formats
- **JSON**: For REST APIs
- **Protobuf**: For gRPC services
- **XML**: For legacy message queues
- **Avro**: For wide-column databases

## Observability

The engine provides real-time metrics every 5 seconds:
- Records processed and throughput
- Success/failure counts per sink
- Processing time and efficiency

## Assumptions

1. **Network Conditions**: Sinks are assumed to be reliable with occasional failures
2. **Data Formats**: Input files contain well-formed data (CSV/JSON)
3. **Rate Limits**: Configured limits are appropriate for target systems
4. **File Size**: Files up to 100GB can be processed with sufficient disk I/O
5. **Java Version**: Optimized for Java 17+ with virtual thread support

## Sample Data

### JSONL Format (sample.jsonl)
```json
{"id": "1", "name": "Alice", "email": "alice@example.com", "age": 30}
{"id": "2", "name": "Bob", "email": "bob@example.com", "age": 25}
```

### CSV Format (sample.csv)
```csv
id,name,email,age
1,Alice,alice@example.com,30
2,Bob,bob@example.com,25
```

## Testing

### Unit Tests
- Transformer implementations
- Orchestrator logic
- Error handling and retries

### Integration Tests
- End-to-end data flow
- Configuration loading
- Sink interactions

## Performance Characteristics

- **Scalability**: Linear scaling with CPU cores
- **Throughput**: Configurable per sink (50-1000 req/sec)
- **Memory**: Bounded memory usage regardless of file size
- **Zero Data Loss**: All records accounted for (success or failure)

## Extensibility

Adding a new sink requires:
1. Implement the `Sink` interface
2. Create appropriate transformer
3. Add configuration in `application.yaml`
4. Update `SinkFactory`

The orchestrator core remains unchanged when adding new sinks.

## Prompts Used

### Initial Architecture Design
"Design a high-throughput fan-out engine in Java that reads from files and distributes to multiple sinks with different data formats and rate limiting."

### Concurrency Implementation
"Implement concurrent processing with virtual threads and backpressure using BlockingQueue."

### Error Handling Strategy
"Add retry logic with exponential backoff and per-sink error tracking."

### Observability Features
"Add real-time metrics reporting every 5 seconds showing throughput and success rates."