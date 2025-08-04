# TMForum API - Proof of Concept Demo

This is a simplified proof-of-concept demonstration project that showcases the key technical ideas and architectural patterns implemented in the full TMForum API project.

## Key Technical Concepts Demonstrated

### 1. NGSI-LD Integration Pattern
- **Purpose**: Demonstrates how TMForum APIs can be backed by FIWARE's NGSI-LD Context Broker
- **Implementation**: Shows mapping between domain objects and NGSI-LD entities
- **Benefits**: Provides semantic interoperability and graph-based data model

### 2. Micronaut-Based Microservice Architecture
- **Purpose**: Lightweight, reactive microservice framework
- **Implementation**: REST API controllers with dependency injection
- **Benefits**: Fast startup, low memory footprint, native compilation support

### 3. Common Pattern Library
- **Purpose**: Reusable components across multiple API implementations
- **Implementation**: Abstract base classes, repository pattern, event handling
- **Benefits**: Consistency, reduced code duplication, maintainability

### 4. Event-Driven Architecture
- **Purpose**: Loose coupling and real-time notifications
- **Implementation**: Event handlers for entity lifecycle events
- **Benefits**: Scalability, extensibility, integration capabilities

### 5. Multi-Backend Support
- **Purpose**: Flexible deployment options
- **Implementation**: Configurable storage backends (in-memory, NGSI-LD)
- **Benefits**: Development flexibility, production scalability

### 6. Schema Extension Support
- **Purpose**: Dynamic entity extension without code changes
- **Implementation**: JSON Schema validation for @schemaLocation properties
- **Benefits**: Flexibility, future-proofing, customization

## Demo Project Structure

```
tmforum-poc-demo/
├── src/main/java/org/fiware/tmforum/demo/
│   ├── Application.java                    # Main application entry point
│   ├── domain/                             # Domain models
│   │   ├── Product.java                   # Sample Product entity
│   │   └── Customer.java                  # Sample Customer entity
│   ├── repository/                         # Data access layer
│   │   ├── DemoRepository.java            # Repository interface
│   │   └── NgsiLdDemoRepository.java      # NGSI-LD implementation
│   ├── rest/                              # REST API controllers
│   │   ├── ProductController.java         # Product API
│   │   └── CustomerController.java        # Customer API
│   ├── events/                            # Event handling
│   │   ├── EventHandler.java              # Event interface
│   │   └── DemoEventHandler.java          # Event implementation
│   └── config/                            # Configuration
│       └── DemoConfiguration.java         # Application config
├── src/main/resources/
│   ├── application.yml                     # Main configuration
│   ├── application-in-memory.yml          # In-memory backend config
│   └── application-ngsi-ld.yml            # NGSI-LD backend config
├── src/test/java/                          # Tests
├── docker/                                 # Container configuration
│   ├── Dockerfile                         # Application container
│   └── docker-compose.yml                # Development environment
└── docs/                                  # Documentation
    ├── architecture.md                    # Architecture overview
    └── deployment.md                      # Deployment guide
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker (optional, for NGSI-LD backend)

### Quick Start

1. **Run with in-memory backend** (simplest):
```bash
mvn micronaut:run -Dmicronaut.environments=in-memory
```

2. **Run with NGSI-LD backend** (full feature demonstration):
```bash
# Start NGSI-LD broker
docker-compose up -d orion-ld

# Run application
mvn micronaut:run -Dmicronaut.environments=ngsi-ld
```

### API Examples

Create a product:
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Demo Product",
    "description": "A demonstration product",
    "price": 99.99
  }'
```

Extend a product with custom schema:
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Extended Product",
    "customField": "custom value",
    "@schemaLocation": "http://example.com/product-extension-schema.json"
  }'
```

## Architecture Highlights

This demo showcases the following architectural patterns from the full TMForum API implementation:

1. **Repository Pattern**: Clean separation between business logic and data access
2. **Event-Driven Design**: Automatic event publishing for entity changes
3. **Configuration Profiles**: Easy switching between deployment scenarios
4. **Schema Validation**: Runtime validation of entity extensions
5. **Reactive Programming**: Non-blocking I/O with Reactor
6. **Dependency Injection**: Loose coupling through Micronaut DI

## Key Differences from Full Implementation

This demo is intentionally simplified to focus on core concepts:
- Only 2 entities (Product, Customer) vs 20+ in full implementation
- Simplified event model
- Basic schema validation (vs full JSON Schema support)
- Single service vs distributed microservices
- Simplified deployment (vs Kubernetes orchestration)

For the full implementation with all TMForum APIs, refer to the parent project.