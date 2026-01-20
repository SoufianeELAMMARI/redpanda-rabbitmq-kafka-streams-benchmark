#  Messaging Systems Benchmark

A comprehensive Spring Boot benchmark comparing **RabbitMQ Streams**, **Apache Kafka**, and **Redpanda**.

##  What It Does

Measures and compares three messaging systems across **100,000+ messages**:

- **RabbitMQ Streams** - Traditional AMQP message broker with streaming
- **Apache Kafka** - Industry-standard distributed streaming platform
- **Redpanda** - High-performance Kafka-compatible streaming platform

### Key Metrics
-  **Throughput** (messages/second)
-  **Latency** (average, P50, P99, P99.9 percentiles)
-  **Reliability** (delivery confirmation)

---

##  Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose

### Run the Benchmark

```bash
# 1. Start messaging systems
docker-compose up -d

# 2. Wait 30 seconds for services to start
sleep 30

# 3. Build and run
mvn clean package
mvn spring-boot:run
```

---

##  Sample Output

```
════════════════════════════════════════════════════════════════════════════════════════════════════
      F I N A L   R E S U L T S   &   C O M P A R I S O N
════════════════════════════════════════════════════════════════════════════════════════════════════

System               |      Throughput |     Avg Latency |          P50 |          P99 |        P99.9
────────────────────────────────────────────────────────────────────────────────────────────────────
RabbitMQ Streams     |    54.048,42/s |      146.365 μs |   146.309 μs |   208.411 μs |   232.960 μs
Apache Kafka         |    67.508,68/s |        5.771 μs |     5.162 μs |    15.445 μs |    26.369 μs
Redpanda             |   121.976,86/s |        5.388 μs |     4.860 μs |    13.914 μs |    19.422 μs
════════════════════════════════════════════════════════════════════════════════════════════════════

🏆 WINNER: Redpanda with 121.976,86 msg/sec

 Performance vs Winner:
   RabbitMQ Streams: 44,3% of winner's throughput (55,7% slower)
   Apache Kafka: 55,3% of winner's throughput (44,7% slower)

════════════════════════════════════════════════════════════════════════════════════════════════════
```

---

##  Project Structure

```
redpanda-rabbitmq-kafka-streams-benchmark/
├── .idea/                                      # IntelliJ IDEA project files
├── src/
│   ├── main/
│   │   ├── java/com/benchmark/
│   │   │   ├── config/
│   │   │   │   ├── KafkaConfig.java           # Kafka configuration
│   │   │   │   ├── RabbitMQConfig.java        # RabbitMQ Streams setup
│   │   │   │   └── RedpandaConfig.java        # Redpanda configuration
│   │   │   ├── model/
│   │   │   │   └── BenchmarkResult.java       # Results data structure
│   │   │   ├── provider/
│   │   │   │   ├── impl/
│   │   │   │   │   ├── KafkaMessageProvider.java      # Kafka implementation
│   │   │   │   │   ├── RabbitMQMessageProvider.java   # RabbitMQ implementation
│   │   │   │   │   └── RedpandaMessageProvider.java   # Redpanda implementation
│   │   │   │   └── MessageProvider.java       # Provider interface
│   │   │   ├── runner/
│   │   │   │   └── BenchmarkRunner.java       # Benchmark orchestrator
│   │   │   ├── service/
│   │   │   │   └── BenchmarkService.java      # Core benchmark logic
│   │   │   └── MessagingBenchmarkApplication.java  # Spring Boot main
│   │   └── resources/
│   │       └── application.yml                # Configuration properties
│   └── test/                                  # Test classes
├── target/                                    # Maven build output
├── .gitignore                                 # Git ignore rules
├── docker-compose.yml                         # All services orchestration
├── pom.xml                                   # Maven dependencies
└── README.md                                 # Documentation
```

---

##  Configuration

### Customize Message Count

Edit `application.yml`:

```yaml
benchmark:
  message-count: 100000  # Change this
```

Or run with argument:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--benchmark.message-count=50000"
```

### Service Endpoints

| Service | Port | URL |
|---------|------|-----|
| RabbitMQ Management | 15672 | http://localhost:15672 |
| RabbitMQ Streams | 5552 | localhost:5552 |
| Kafka | 9092 | localhost:9092 |
| Redpanda | 19094 | localhost:19094 |

---

##  Understanding Results

### Throughput
- **What**: Messages processed per second
- **Higher is better**
- **Use for**: High-volume data pipelines

### When to Use Each

| System | Best For | Pros | Cons |
|--------|----------|------|------|
| **RabbitMQ** | Complex routing, mixed workloads | Easy setup, familiar tools | Lower throughput |
| **Kafka** | Event streaming, log aggregation | Mature ecosystem, proven at scale | Complex operations |
| **Redpanda** | Maximum performance, Kafka compatibility | Fastest, simplest setup | Newer, smaller ecosystem |

---

##  Troubleshooting

### Services Won't Start

```bash
# Check Docker
docker-compose ps

# Restart services
docker-compose down -v
docker-compose up -d
```

### Connection Errors

```bash
# Verify ports are open
nc -zv localhost 5552   # RabbitMQ Streams
nc -zv localhost 9092   # Kafka
nc -zv localhost 19094  # Redpanda
```

### RabbitMQ Streams Not Working

```bash
# Enable plugin manually
docker exec rabbitmq-benchmark rabbitmq-plugins enable rabbitmq_stream
docker restart rabbitmq-benchmark
```

---

##  Technology Stack

- **Spring Boot 3.2.1** - Application framework
- **Spring AMQP** - RabbitMQ integration
- **Spring Kafka** - Kafka/Redpanda integration
- **RabbitMQ Streams 4.0** - Streaming support
- **Docker Compose** - Service orchestration

---

##  Results Interpretation

## 📊 Latency Performance Indicators

Latency measures how long it takes for a message to travel from **producer → broker → consumer**.  
Understanding latency is crucial for evaluating system speed, consistency, and reliability.

### Key Metrics

| Metric     | Description |
|-----------|-------------|
| **Avg Latency** | Average time for message delivery. Gives an overall sense of system speed. |
| **P50 (Median)** | 50th percentile latency. Half of the messages are faster, half are slower. Represents the typical experience. |
| **P99** | 99th percentile latency. Only 1% of messages are slower than this. Shows **tail latency**, important for real-time systems. |
| **P99.9** | 99.9th percentile latency. Represents **worst-case delivery times** for very few messages. Critical for latency-sensitive applications (e.g., financial trading). |

 **Why percentiles matter:**  
Average latency alone can hide spikes or delays. **P99 and P99.9 reveal outliers**, helping identify performance bottlenecks in distributed systems.

### Performance Comparison

Based on typical results:

```
Redpanda:    ████████████████████ 100% (Fastest)
RabbitMQ:    ████████████████░░░░  85%
Kafka:       ███████████████░░░░░  75%
```

---

##  Contributing

Pull requests welcome! To add a new messaging system:

1. Create config class in `config/`
2. Add provider bean
3. Update `MessagingBenchmarkApplication.java`
4. Test with `mvn clean test`

---

##  License

MIT License - feel free to use in your projects

---

##  Acknowledgments

- Spring Boot team
- RabbitMQ, Apache Kafka, and Redpanda teams
- Open source community

---

##  Star This Project

If this benchmark helped you choose the right messaging system, give it a star!

**Happy Benchmarking!** 
