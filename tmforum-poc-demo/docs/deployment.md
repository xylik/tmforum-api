# TMForum PoC Demo - Deployment Guide

## Quick Start

### Option 1: In-Memory Backend (Simplest)

```bash
# Build the project
mvn clean package

# Run with in-memory storage
mvn mn:run -Dmicronaut.environments=in-memory
```

The application will start on `http://localhost:8080` with in-memory storage.

### Option 2: Docker (Recommended)

```bash
# Build the project
mvn clean package

# Build and run with Docker Compose
cd docker
docker-compose up --build
```

This starts the application with in-memory storage in a container.

### Option 3: NGSI-LD Backend (Full Demo)

```bash
# Start NGSI-LD infrastructure
cd docker
docker-compose up -d orion-ld mongo-db

# Wait for services to be ready (check health)
docker-compose ps

# Run the demo application with NGSI-LD backend
docker-compose --profile ngsi-ld up --build tmforum-demo-ngsi
```

This demonstrates the full NGSI-LD integration pattern.

## API Usage Examples

### Create a Product

```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Demo Product",
    "description": "A sample product for testing",
    "price": 99.99,
    "category": "Electronics"
  }'
```

Response:
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "href": "http://localhost:8080/products/123e4567-e89b-12d3-a456-426614174000",
  "@type": "Product",
  "name": "Demo Product",
  "description": "A sample product for testing",
  "price": 99.99,
  "category": "Electronics",
  "lifecycleState": "DESIGNED",
  "createdAt": "2024-08-04T19:00:00Z",
  "modifiedAt": "2024-08-04T19:00:00Z",
  "version": 1
}
```

### Get a Product

```bash
curl http://localhost:8080/products/123e4567-e89b-12d3-a456-426614174000
```

### List Products

```bash
# List all products
curl http://localhost:8080/products

# List with pagination
curl "http://localhost:8080/products?offset=0&limit=10"

# Search products
curl "http://localhost:8080/products?q=Demo"
```

### Update a Product

```bash
curl -X PATCH http://localhost:8080/products/123e4567-e89b-12d3-a456-426614174000 \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Updated description",
    "price": 149.99
  }'
```

### Delete a Product

```bash
curl -X DELETE http://localhost:8080/products/123e4567-e89b-12d3-a456-426614174000
```

### Create a Customer

```bash
curl -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "+1-555-0123",
    "customerType": "INDIVIDUAL"
  }'
```

### Schema Extension Example

```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Extended Product",
    "description": "Product with custom extension",
    "price": 199.99,
    "customField": "custom value",
    "extendedData": {
      "warranty": "2 years",
      "certification": "ISO 9001"
    },
    "@schemaLocation": "http://example.com/product-extension-schema.json"
  }'
```

## Health Monitoring

### Check Application Health

```bash
curl http://localhost:8080/products/health
```

Response:
```json
{
  "status": "UP",
  "message": "Product service is running",
  "productCount": 5
}
```

### Check Infrastructure Health (Docker)

```bash
# Check all services
docker-compose ps

# Check specific service logs
docker-compose logs tmforum-demo
docker-compose logs orion-ld
```

## Configuration Options

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `MICRONAUT_ENVIRONMENTS` | Active profile (in-memory, ngsi-ld) | in-memory |
| `MICRONAUT_SERVER_PORT` | Server port | 8080 |
| `MICRONAUT_SERVER_HOST` | Server host | localhost |

### Profile-Specific Settings

#### In-Memory Profile
- **Storage**: ConcurrentHashMap
- **Persistence**: None (data lost on restart)
- **Use Case**: Development, testing, demos

#### NGSI-LD Profile
- **Storage**: Simulated NGSI-LD Context Broker
- **Persistence**: Demonstrates broker integration patterns
- **Use Case**: Production-like demonstration

## Troubleshooting

### Common Issues

#### Port Already in Use
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

#### Docker Issues
```bash
# Clean up containers
docker-compose down -v

# Remove images
docker-compose down --rmi all

# Rebuild from scratch
docker-compose build --no-cache
```

#### Memory Issues
```bash
# Increase JVM memory
export JAVA_OPTS="-Xmx1g -Xms512m"
mvn mn:run
```

### Logs

#### Application Logs
```bash
# View real-time logs
docker-compose logs -f tmforum-demo

# View specific log levels
docker-compose logs tmforum-demo | grep ERROR
```

#### NGSI-LD Broker Logs
```bash
# Orion-LD logs
docker-compose logs orion-ld

# MongoDB logs
docker-compose logs mongo-db
```

## Production Considerations

### Security
- Add authentication and authorization
- Enable HTTPS/TLS
- Implement rate limiting
- Add request validation

### Monitoring
- Add metrics collection (Micrometer/Prometheus)
- Implement distributed tracing
- Add centralized logging
- Health checks and alerts

### Performance
- Connection pooling
- Caching strategies
- Database optimization
- Load balancing

### Deployment
- Use Kubernetes for orchestration
- Implement blue-green deployments
- Add CI/CD pipelines
- Environment-specific configurations

## Development Tips

### Hot Reload Development
```bash
# Use continuous compilation
mvn mn:run -Dmn.watch=true
```

### Testing
```bash
# Run tests
mvn test

# Run with specific profile
mvn test -Dmicronaut.environments=in-memory

# Integration tests
mvn integration-test
```

### Debugging
```bash
# Debug mode
mvn mn:run -Dmn.debug=true

# Remote debugging
mvn mn:run -Dmn.debug.port=5005
```