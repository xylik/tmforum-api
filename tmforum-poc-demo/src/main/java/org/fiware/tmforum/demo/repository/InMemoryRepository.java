package org.fiware.tmforum.demo.repository;

import io.micronaut.context.annotation.Requires;
import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.BaseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.inject.Singleton;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory repository implementation for development and testing.
 * 
 * This demonstrates the repository pattern used in the TMForum implementation
 * with a simple in-memory storage backend. The full implementation would
 * have similar classes for NGSI-LD, Redis, and other backends.
 * 
 * Activated when 'in-memory' profile is active.
 */
@Singleton
@Requires(env = "in-memory")
@Slf4j
public class InMemoryRepository<T extends BaseEntity> implements DemoRepository<T> {
    
    private final Map<String, T> entities = new ConcurrentHashMap<>();
    private final Class<T> entityClass;
    
    public InMemoryRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
        log.info("Created in-memory repository for {}", entityClass.getSimpleName());
    }
    
    @Override
    public Mono<T> create(T entity) {
        return Mono.fromCallable(() -> {
            if (entity.getId() == null) {
                entity.setId(java.util.UUID.randomUUID().toString());
            }
            
            entity.markModified();
            entities.put(entity.getId(), entity);
            
            log.debug("Created entity {} with ID: {}", entityClass.getSimpleName(), entity.getId());
            return entity;
        });
    }
    
    @Override
    public Mono<T> update(String id, T entity) {
        return Mono.fromCallable(() -> {
            if (!entities.containsKey(id)) {
                throw new RuntimeException("Entity not found: " + id);
            }
            
            entity.setId(id);
            entity.markModified();
            entities.put(id, entity);
            
            log.debug("Updated entity {} with ID: {}", entityClass.getSimpleName(), id);
            return entity;
        });
    }
    
    @Override
    public Mono<Optional<T>> findById(String id) {
        return Mono.fromCallable(() -> {
            T entity = entities.get(id);
            log.debug("Found entity {} with ID: {} -> {}", entityClass.getSimpleName(), id, entity != null);
            return Optional.ofNullable(entity);
        });
    }
    
    @Override
    public Flux<T> findAll(int offset, int limit) {
        return Flux.fromIterable(entities.values())
                .skip(offset)
                .take(limit)
                .doOnSubscribe(s -> log.debug("Finding all {} entities (offset: {}, limit: {})", 
                        entityClass.getSimpleName(), offset, limit));
    }
    
    @Override
    public Flux<T> findByQuery(String query, int offset, int limit) {
        // Simple query implementation - in real NGSI-LD implementation this would be more sophisticated
        return Flux.fromIterable(entities.values())
                .filter(entity -> query == null || query.isEmpty() || matchesQuery(entity, query))
                .skip(offset)
                .take(limit)
                .doOnSubscribe(s -> log.debug("Querying {} entities with query: '{}' (offset: {}, limit: {})", 
                        entityClass.getSimpleName(), query, offset, limit));
    }
    
    @Override
    public Mono<Boolean> deleteById(String id) {
        return Mono.fromCallable(() -> {
            boolean removed = entities.remove(id) != null;
            log.debug("Deleted entity {} with ID: {} -> {}", entityClass.getSimpleName(), id, removed);
            return removed;
        });
    }
    
    @Override
    public Mono<Boolean> existsById(String id) {
        return Mono.fromCallable(() -> entities.containsKey(id));
    }
    
    @Override
    public Mono<Long> count() {
        return Mono.fromCallable(() -> (long) entities.size());
    }
    
    @Override
    public Class<T> getEntityClass() {
        return entityClass;
    }
    
    /**
     * Simple query matching for demo purposes.
     * Real implementation would use NGSI-LD query language.
     */
    private boolean matchesQuery(T entity, String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        
        // Simple string matching in entity's string representation
        String entityStr = entity.toString().toLowerCase();
        String queryStr = query.toLowerCase();
        
        return entityStr.contains(queryStr);
    }
}