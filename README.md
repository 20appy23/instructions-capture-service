# Instructions Capture Service

Spring Boot microservice for processing trade instructions.

## Prerequisites

- Java 17+
- Maven 3.6+
- Kafka (install via Homebrew: `brew install kafka`)

## Setup

### 1. Start Kafka

```bash
brew services start kafka

kafka-topics --create --topic instructions.inbound --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
kafka-topics --create --topic instructions.outbound --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

### 2. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

Application runs on http://localhost:8080

### 3. Run Tests

```bash
mvn test
```

## API Endpoints

**Upload File:**
```bash
POST /api/trades/upload
```

**Get All Trades:**
```bash
GET /api/trades
```

**Health Check:**
```bash
GET /actuator/health
```

**Swagger UI:**
```
http://localhost:8080/swagger-ui.html
```

## Testing

### Upload CSV
```bash
curl -X POST http://localhost:8080/api/trades/upload -F "file=@sample-data/sample-trades.csv"
```

### Upload JSON
```bash
curl -X POST http://localhost:8080/api/trades/upload -F "file=@sample-data/sample-trades.json"
```

### Query Trades
```bash
curl http://localhost:8080/api/trades
```

### Kafka Producer
```bash
kafka-console-producer --topic instructions.inbound --bootstrap-server localhost:9092
```
Paste: `{"account_number":"123456789","security_id":"ABC123","trade_type":"Buy","amount":100000,"timestamp":"2025-08-04T21:15:33","platform_id":"ACCT123"}`

### Kafka Consumer
```bash
kafka-console-consumer --topic instructions.outbound --bootstrap-server localhost:9092 --from-beginning
```

## Sample Data

- `sample-data/sample-trades.csv` - CSV input
- `sample-data/sample-trades.json` - JSON input
- `sample-data/expected-output.json` - Expected output format

## Postman Collection

Import `postman/Instructions-Capture-Service.postman_collection.json` into Postman.

## Configuration

### Spring Profiles

**Dev:**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Prod:**
```bash
export KAFKA_BOOTSTRAP_SERVERS=prod-kafka:9092
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Kafka Topics

- Inbound: `instructions.inbound`
- Outbound: `instructions.outbound`

## Docker

```bash
mvn clean package -DskipTests
docker build -t instructions-capture-service .
docker run -p 8080:8080 -e KAFKA_BOOTSTRAP_SERVERS=host.docker.internal:9092 instructions-capture-service
```

## Transformations

| Input | Output |
|-------|--------|
| `account_number: "123456789"` | `account: "****6789"` |
| `security_id: "abc123"` | `security: "ABC123"` |
| `trade_type: "Buy"` | `type: "B"` |
| `trade_type: "Sell"` | `type: "S"` |

Security ID format: 3 letters + 3 digits (e.g., ABC123)
