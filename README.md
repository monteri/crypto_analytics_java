# Crypto Analytics Java API

A Spring Boot REST API for cryptocurrency analytics and alerts, similar to the FastAPI implementation but using Java/Spring Boot with H2 in-memory database.

## Features

- **Crypto Analytics Endpoints**:
  - Daily statistics for crypto symbols
  - Monthly statistics for crypto symbols  
  - Hourly statistics for crypto symbols
  - Summary data for all symbols
  - Single symbol summary

- **Crypto Alerts Endpoints**:
  - Get latest crypto price alerts
  - High-performance alert retrieval

- **Data Management**:
  - H2 in-memory database
  - Data fixtures for testing
  - Mock data generation (1 year of historical data)

## Quick Start

### Prerequisites
- Java 21+ (for local development)
- Maven (or use the included Maven wrapper)
- Docker & Docker Compose (for containerized deployment)

### Option 1: Docker Deployment (Recommended)

1. **Quick Docker setup with fixtures**:
   ```bash
   make docker-setup
   ```
   This will build the Docker image, start the application, and generate test data.

2. **Manual Docker steps**:
   ```bash
   # Build and run
   make docker-build
   make docker-run
   
   # Generate test data
   make fixtures-all
   ```

3. **Access the API**:
   - API Base URL: http://localhost:8080
   - **API Documentation**: http://localhost:8080/swagger-ui.html
   - **OpenAPI JSON**: http://localhost:8080/api-docs
   - H2 Console: http://localhost:8080/h2-console
   - Health Check: http://localhost:8080/health

### Option 2: Local Development

1. **Build and run the application**:
   ```bash
   make run
   ```
   Or manually:
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Generate test data**:
   ```bash
   make fixtures-all
   ```
   Or manually:
   ```bash
   curl -X POST http://localhost:8080/fixtures/analytics
   curl -X POST http://localhost:8080/fixtures/alerts
   ```

3. **Access the API**:
   - API Base URL: http://localhost:8080
   - **API Documentation**: http://localhost:8080/swagger-ui.html
   - **OpenAPI JSON**: http://localhost:8080/api-docs
   - H2 Console: http://localhost:8080/h2-console
   - Health Check: http://localhost:8080/health

## API Documentation

The API includes comprehensive documentation powered by **SpringDoc OpenAPI** (Swagger UI):

- **Interactive Documentation**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON Spec**: http://localhost:8080/api-docs
- **Try it out**: All endpoints can be tested directly from the Swagger UI
- **Schema Documentation**: Complete request/response models with examples

## API Endpoints

### Analytics Endpoints

- `GET /crypto/analytics/daily/{symbol}?limit=30` - Get daily stats for a symbol
- `GET /crypto/analytics/monthly/{symbol}?limit=12` - Get monthly stats for a symbol
- `GET /crypto/analytics/hourly/{symbol}?limit=24` - Get hourly stats for a symbol
- `GET /crypto/analytics/summary` - Get summary for all symbols
- `GET /crypto/analytics/summary/{symbol}` - Get summary for a specific symbol

### Alerts Endpoints

- `GET /alerts?limit=2` - Get latest crypto alerts

### Utility Endpoints

- `GET /health` - Health check
- `POST /fixtures/analytics` - Generate analytics data
- `POST /fixtures/alerts` - Generate alerts data
- `DELETE /fixtures/all` - Clear all data

## Makefile Commands

### Local Development
```bash
make help              # Show available commands
make build             # Build the application
make run               # Run the application
make test              # Run tests
make clean             # Clean build artifacts
make fixtures-analytics # Generate analytics data
make fixtures-alerts   # Generate alerts data
make fixtures-all      # Generate all data
make clear-data        # Clear all data
make setup             # Full setup (build, run, generate fixtures)
```

### Docker Commands
```bash
make docker-build      # Build Docker image
make docker-run        # Run application in Docker
make docker-stop       # Stop Docker containers
make docker-logs       # Show Docker logs
make docker-clean      # Clean Docker resources
make docker-setup      # Full Docker setup with fixtures
make docker-persistent # Run with persistent H2 database
```

## Example Usage

### Get daily stats for Bitcoin
```bash
curl "http://localhost:8080/crypto/analytics/daily/BTC?limit=7"
```

### Get all symbols summary
```bash
curl "http://localhost:8080/crypto/analytics/summary"
```

### Get latest alerts
```bash
curl "http://localhost:8080/alerts?limit=5"
```

## Data Models

### Supported Cryptocurrencies
- BTCUSDT (Bitcoin)
- ETHUSDT (Ethereum)
- ADAUSDT (Cardano)
- DOTUSDT (Polkadot)
- LINKUSDT (Chainlink)
- UNIUSDT (Uniswap)
- LTCUSDT (Litecoin)
- BCHUSDT (Bitcoin Cash)
- XLMUSDT (Stellar)
- VETUSDT (VeChain)

### Time Series Data
- **Daily**: 1 year of data
- **Monthly**: 1 year of data  
- **Hourly**: Last 7 days of data

### Alerts Data
- 100 mock alerts over the last 30 days
- Various alert types: price_increase, price_decrease, volume_spike, volatility_alert
- Severity levels: low, medium, high, critical

## CORS Configuration

The API is configured to allow CORS requests from:
- http://localhost:5173
- http://127.0.0.1:5173

## Docker Deployment

### Docker Compose Services

The application includes several Docker Compose configurations:

1. **Basic Setup** (default):
   ```bash
   docker-compose up -d
   ```
   - Runs the Spring Boot application
   - Uses in-memory H2 database
   - Accessible on http://localhost:8080

2. **Persistent Database**:
   ```bash
   docker-compose --profile persistent-db up -d
   ```
   - Uses separate H2 database container
   - Data persists between container restarts
   - H2 Console on http://localhost:8082

### Docker Features

- **Multi-stage build** for optimized image size
- **Non-root user** for security
- **Health checks** for container monitoring
- **Volume mounting** for logs
- **Environment-specific configurations**

## Database

- **Type**: H2 in-memory database (default) or persistent H2 database
- **Console**: http://localhost:8080/h2-console (or http://localhost:8082 for persistent)
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: password

## Development

### Project Structure
```
src/main/java/com/cryptoanalytics/
├── controller/          # REST controllers
├── dto/                # Data Transfer Objects
├── model/              # JPA entities
├── repository/         # Data access layer
└── service/            # Business logic
```

### Adding New Endpoints

1. Create DTO classes in `dto/` package
2. Add repository methods in `repository/` package
3. Implement business logic in `service/` package
4. Create REST controller in `controller/` package

## Testing

Run the test suite:
```bash
make test
```

Or manually:
```bash
./mvnw test
```
