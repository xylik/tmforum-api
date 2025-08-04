package org.fiware.tmforum.demo.repository;

import io.micronaut.context.annotation.Requires;
import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.BaseEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.inject.Singleton;
import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NGSI-LD repository implementation demonstrating the pattern used in the full TMForum implementation.
 * 
 * This shows how entities are mapped to NGSI-LD format and stored in a context broker.
 * In the full implementation, this would use the ngsi-ld-java-mapping library and
 * make actual HTTP calls to Orion-LD or Scorpio.
 * 
 * Activated when 'ngsi-ld' profile is active.
 */
@Singleton
@Requires(env = "ngsi-ld")
@Slf4j
public class NgsiLdRepository<T extends BaseEntity> implements DemoRepository<T> {
    
    // Simulated NGSI-LD entity storage
    private final Map<String, NgsiLdEntity> ngsiLdEntities = new ConcurrentHashMap<>();
    private final Class<T> entityClass;
    
    public NgsiLdRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
        log.info("Created NGSI-LD repository for {} (simulated)", entityClass.getSimpleName());
    }
    
    @Override
    public Mono<T> create(T entity) {
        return Mono.fromCallable(() -> {
            if (entity.getId() == null) {
                entity.setId(java.util.UUID.randomUUID().toString());
            }
            
            entity.markModified();
            
            // Convert to NGSI-LD format (simplified simulation)
            NgsiLdEntity ngsiLdEntity = toNgsiLd(entity);
            ngsiLdEntities.put(entity.getId(), ngsiLdEntity);
            
            log.debug("Created NGSI-LD entity {} with ID: {}", entityClass.getSimpleName(), entity.getId());
            log.debug("NGSI-LD representation: {}", ngsiLdEntity);
            
            return entity;
        });
    }
    
    @Override
    public Mono<T> update(String id, T entity) {
        return Mono.fromCallable(() -> {
            if (!ngsiLdEntities.containsKey(id)) {
                throw new RuntimeException("Entity not found: " + id);
            }
            
            entity.setId(id);
            entity.markModified();
            
            NgsiLdEntity ngsiLdEntity = toNgsiLd(entity);
            ngsiLdEntities.put(id, ngsiLdEntity);
            
            log.debug("Updated NGSI-LD entity {} with ID: {}", entityClass.getSimpleName(), id);
            return entity;
        });
    }
    
    @Override
    public Mono<Optional<T>> findById(String id) {
        return Mono.fromCallable(() -> {
            NgsiLdEntity ngsiLdEntity = ngsiLdEntities.get(id);
            if (ngsiLdEntity == null) {
                return Optional.<T>empty();
            }
            
            T entity = fromNgsiLd(ngsiLdEntity);
            log.debug("Retrieved NGSI-LD entity {} with ID: {}", entityClass.getSimpleName(), id);
            return Optional.of(entity);
        });
    }
    
    @Override
    public Flux<T> findAll(int offset, int limit) {
        return Flux.fromIterable(ngsiLdEntities.values())
                .map(this::fromNgsiLd)
                .skip(offset)
                .take(limit)
                .doOnSubscribe(s -> log.debug("Finding all NGSI-LD {} entities (offset: {}, limit: {})", 
                        entityClass.getSimpleName(), offset, limit));
    }
    
    @Override
    public Flux<T> findByQuery(String query, int offset, int limit) {
        // In real implementation, this would translate to NGSI-LD query format
        return Flux.fromIterable(ngsiLdEntities.values())
                .map(this::fromNgsiLd)
                .filter(entity -> query == null || query.isEmpty() || matchesQuery(entity, query))
                .skip(offset)
                .take(limit)
                .doOnSubscribe(s -> log.debug("Querying NGSI-LD {} entities with query: '{}' (offset: {}, limit: {})", 
                        entityClass.getSimpleName(), query, offset, limit));
    }
    
    @Override
    public Mono<Boolean> deleteById(String id) {
        return Mono.fromCallable(() -> {
            boolean removed = ngsiLdEntities.remove(id) != null;
            log.debug("Deleted NGSI-LD entity {} with ID: {} -> {}", entityClass.getSimpleName(), id, removed);
            return removed;
        });
    }
    
    @Override
    public Mono<Boolean> existsById(String id) {
        return Mono.fromCallable(() -> ngsiLdEntities.containsKey(id));
    }
    
    @Override
    public Mono<Long> count() {
        return Mono.fromCallable(() -> (long) ngsiLdEntities.size());
    }
    
    @Override
    public Class<T> getEntityClass() {
        return entityClass;
    }
    
    /**
     * Converts domain entity to NGSI-LD format.
     * In the full implementation, this uses the ngsi-ld-java-mapping library.
     */
    private NgsiLdEntity toNgsiLd(T entity) {
        NgsiLdEntity ngsiLdEntity = new NgsiLdEntity();
        ngsiLdEntity.id = entity.toNgsiLdId();
        ngsiLdEntity.type = entity.getType();
        ngsiLdEntity.originalEntity = entity;
        ngsiLdEntity.context = entity.getContext();
        return ngsiLdEntity;
    }
    
    /**
     * Converts NGSI-LD entity back to domain entity.
     * In the full implementation, this uses the ngsi-ld-java-mapping library.
     */
    @SuppressWarnings("unchecked")
    private T fromNgsiLd(NgsiLdEntity ngsiLdEntity) {
        return (T) ngsiLdEntity.originalEntity;
    }
    
    private boolean matchesQuery(T entity, String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        
        String entityStr = entity.toString().toLowerCase();
        String queryStr = query.toLowerCase();
        return entityStr.contains(queryStr);
    }
    
    /**
     * Simplified NGSI-LD entity representation for demo purposes.
     * The full implementation would use proper NGSI-LD JSON-LD structures.
     */
    private static class NgsiLdEntity {
        URI id;
        String type;
        String context;
        BaseEntity originalEntity; // In real implementation, this would be NGSI-LD properties
        
        @Override
        public String toString() {
            return String.format("NgsiLdEntity{id=%s, type='%s', context='%s'}", id, type, context);
        }
    }
}