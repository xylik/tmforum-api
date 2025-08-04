# TMForum PoC Demo - Architecture Overview

## Introduction

This proof-of-concept demonstration project showcases the key technical ideas and architectural patterns implemented in the full FIWARE TMForum API project. It serves as a simplified, focused example of how modern API architectures can be built using proven patterns and technologies.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                     TMForum PoC Demo                            │
├─────────────────────────────────────────────────────────────────┤
│  REST API Layer (Micronaut Controllers)                        │
│  ┌─────────────────┐  ┌─────────────────┐                     │
│  │ ProductController│  │CustomerController│                     │
│  └─────────────────┘  └─────────────────┘                     │
├─────────────────────────────────────────────────────────────────┤
│  Business Logic Layer                                          │
│  ┌─────────────────┐  ┌─────────────────┐                     │
│  │   Product       │  │   Customer      │                     │
│  │   Domain        │  │   Domain        │                     │
│  └─────────────────┘  └─────────────────┘                     │
├─────────────────────────────────────────────────────────────────┤
│  Event Layer                                                   │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │            Event Handler System                             │ │
│  │  (CREATE, UPDATE, DELETE events)                           │ │
│  └─────────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Repository Layer (Multi-Backend Support)                      │
│  ┌─────────────────┐  ┌─────────────────┐                     │
│  │  In-Memory      │  │   NGSI-LD       │                     │
│  │  Repository     │  │  Repository     │                     │
│  └─────────────────┘  └─────────────────┘                     │
├─────────────────────────────────────────────────────────────────┤
│  Storage Layer                                                 │
│  ┌─────────────────┐  ┌─────────────────┐                     │
│  │   In-Memory     │  │  Context Broker │                     │
│  │   Storage       │  │   (NGSI-LD)     │                     │
│  └─────────────────┘  └─────────────────┘                     │
└─────────────────────────────────────────────────────────────────┘
```

## Key Architectural Patterns

### 1. Repository Pattern
- **Interface**: `DemoRepository<T>` provides a contract for data access
- **Implementations**: 
  - `InMemoryRepository<T>` for development/testing
  - `NgsiLdRepository<T>` for production NGSI-LD integration
- **Benefits**: Clean separation of concerns, testability, backend flexibility

### 2. Event-Driven Architecture
- **Interface**: `EventHandler<T>` defines event handling contract
- **Implementation**: `DemoEventHandler<T>` provides logging and queuing
- **Events**: CREATE, UPDATE, DELETE lifecycle events
- **Benefits**: Loose coupling, audit trails, integration hooks

### 3. Domain-Driven Design
- **Base Entity**: `BaseEntity` provides common patterns (ID, HREF, timestamps)
- **Domain Models**: `Product` and `Customer` demonstrate TMForum entity patterns
- **Schema Extensions**: Support for `@schemaLocation` dynamic extensions
- **Benefits**: Rich domain models, TMForum compliance, extensibility

### 4. Reactive Programming
- **Framework**: Uses Project Reactor (Mono/Flux) throughout
- **Controllers**: Non-blocking REST endpoints
- **Repository**: Reactive data access patterns
- **Benefits**: Better resource utilization, scalability, responsiveness

### 5. Configuration Profiles
- **In-Memory Profile**: Simple storage for development
- **NGSI-LD Profile**: Context broker integration for production
- **Configuration**: Environment-specific settings and bean creation
- **Benefits**: Environment flexibility, easy deployment variations

## Technology Stack

### Core Framework
- **Micronaut 3.9.1**: Lightweight, fast-starting microservice framework
- **Java 17**: Modern Java with enhanced performance and features
- **Project Reactor**: Reactive streams implementation

### Data & Persistence
- **In-Memory Storage**: ConcurrentHashMap-based for simplicity
- **NGSI-LD Integration**: Simulated context broker interaction patterns

### API & Serialization
- **Jackson**: JSON serialization with TMForum-specific configurations
- **Bean Validation**: JSR-303 annotations for input validation
- **Micronaut HTTP**: Built-in HTTP server and client

### Testing
- **JUnit 5**: Modern testing framework
- **Micronaut Test**: Framework-specific testing utilities
- **Integration Testing**: Full HTTP stack testing

### Build & Deployment
- **Maven**: Build automation and dependency management
- **Docker**: Containerization for deployment
- **Docker Compose**: Multi-service orchestration

## Design Principles

### 1. SOLID Principles
- **Single Responsibility**: Each class has a focused purpose
- **Open/Closed**: Extensible through interfaces and configuration
- **Liskov Substitution**: Repository implementations are interchangeable
- **Interface Segregation**: Focused, role-specific interfaces
- **Dependency Inversion**: Depend on abstractions, not concretions

### 2. TMForum Compliance
- **Entity Patterns**: ID, HREF, type, lifecycle management
- **REST Conventions**: Standard HTTP methods and response codes
- **Reference Handling**: Proper cross-entity relationship patterns
- **Extension Support**: Schema-based entity extensions

### 3. Production Readiness
- **Error Handling**: Proper exception handling and HTTP status codes
- **Logging**: Structured logging with appropriate levels
- **Health Checks**: Service health monitoring endpoints
- **Configuration**: Environment-specific configurations

## Comparison with Full Implementation

| Aspect | Full TMForum Implementation | PoC Demo |
|--------|---------------------------|----------|
| APIs | 20+ TMForum APIs | 2 sample entities |
| Dependencies | Complex NGSI-LD mapping | Simplified simulation |
| Deployment | Kubernetes orchestration | Docker Compose |
| Testing | Multi-layer (Unit/Integration/Conformance) | Basic integration tests |
| Validation | Full JSON Schema support | Basic validation |
| Event System | Complex notification system | Simple logging/queuing |

## Learning Outcomes

This demo teaches:
1. **Microservice Architecture**: Modern Java microservice patterns
2. **Reactive Programming**: Non-blocking, scalable API design
3. **Repository Pattern**: Clean data access abstraction
4. **Event-Driven Design**: Decoupled, extensible architectures
5. **Configuration Management**: Environment-specific deployments
6. **TMForum Patterns**: Industry-standard API conventions

## Next Steps

To extend this demo:
1. Add more TMForum entities (Service, Resource, etc.)
2. Implement real NGSI-LD integration
3. Add subscription/notification webhooks
4. Implement full JSON Schema validation
5. Add comprehensive test coverage
6. Deploy to Kubernetes with full monitoring