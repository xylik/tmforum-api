package org.fiware.tmforum.demo.repository;

import org.fiware.tmforum.demo.domain.BaseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

/**
 * Repository interface demonstrating the repository pattern used throughout TMForum APIs.
 * 
 * This interface abstracts the data access layer, allowing for multiple implementations:
 * - In-memory storage for development/testing
 * - NGSI-LD broker for production
 * - Redis for caching
 * - Any other storage backend
 * 
 * The reactive pattern with Mono/Flux follows the full TMForum implementation approach.
 */
public interface DemoRepository<T extends BaseEntity> {
    
    /**
     * Creates a new entity
     */
    Mono<T> create(T entity);
    
    /**
     * Updates an existing entity
     */
    Mono<T> update(String id, T entity);
    
    /**
     * Finds an entity by ID
     */
    Mono<Optional<T>> findById(String id);
    
    /**
     * Finds all entities with optional pagination
     */
    Flux<T> findAll(int offset, int limit);
    
    /**
     * Finds entities by a simple query string
     * In the full implementation, this would support complex NGSI-LD queries
     */
    Flux<T> findByQuery(String query, int offset, int limit);
    
    /**
     * Deletes an entity by ID
     */
    Mono<Boolean> deleteById(String id);
    
    /**
     * Checks if an entity exists
     */
    Mono<Boolean> existsById(String id);
    
    /**
     * Counts total entities
     */
    Mono<Long> count();
    
    /**
     * Gets the entity type this repository handles
     */
    Class<T> getEntityClass();
}