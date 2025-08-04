package org.fiware.tmforum.demo.events;

import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.BaseEntity;
import reactor.core.publisher.Mono;

import jakarta.inject.Singleton;
import java.time.Instant;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Generic event handler implementation demonstrating the event patterns used in TMForum APIs.
 * 
 * This shows how events are:
 * - Published for entity lifecycle changes
 * - Logged for audit purposes
 * - Queued for potential external notification
 * - Handled asynchronously without blocking business operations
 */
@Singleton
@Slf4j
public class DemoEventHandler<T extends BaseEntity> implements EventHandler<T> {
    
    private final ConcurrentLinkedQueue<DemoEvent> eventQueue = new ConcurrentLinkedQueue<>();
    private final Class<T> entityType;
    
    public DemoEventHandler(Class<T> entityType) {
        this.entityType = entityType;
        log.info("Created event handler for {}", entityType.getSimpleName());
    }
    
    @Override
    public Mono<Void> handleCreate(T entity) {
        return Mono.fromRunnable(() -> {
            DemoEvent event = new DemoEvent(
                EventType.CREATED,
                entity.getType(),
                entity.getId(),
                "Entity created: " + entity.getType() + " with ID " + entity.getId(),
                entity
            );
            
            publishEvent(event);
            log.info("Created event published for {} with ID: {}", entity.getType(), entity.getId());
        });
    }
    
    @Override
    public Mono<Void> handleUpdate(T oldEntity, T newEntity) {
        return Mono.fromRunnable(() -> {
            DemoEvent event = new DemoEvent(
                EventType.UPDATED,
                newEntity.getType(),
                newEntity.getId(),
                "Entity updated: " + newEntity.getType() + " with ID " + newEntity.getId(),
                newEntity
            );
            
            publishEvent(event);
            log.info("Update event published for {} with ID: {}", newEntity.getType(), newEntity.getId());
        });
    }
    
    @Override
    public Mono<Void> handleDelete(T entity) {
        return Mono.fromRunnable(() -> {
            DemoEvent event = new DemoEvent(
                EventType.DELETED,
                entity.getType(),
                entity.getId(),
                "Entity deleted: " + entity.getType() + " with ID " + entity.getId(),
                entity
            );
            
            publishEvent(event);
            log.info("Delete event published for {} with ID: {}", entity.getType(), entity.getId());
        });
    }
    
    @Override
    public Class<T> getSupportedEntityType() {
        return entityType;
    }
    
    /**
     * Publishes event to queue for potential external processing.
     * In full TMForum implementation, this would integrate with:
     * - Message brokers (Kafka, RabbitMQ)
     * - Webhook systems
     * - Audit systems
     * - Monitoring tools
     */
    private void publishEvent(DemoEvent event) {
        eventQueue.offer(event);
        log.debug("Event queued: {}", event);
        
        // In real implementation, this would be sent to external systems
        // For demo, we just log and queue locally
    }
    
    /**
     * Gets all events (for demo/testing purposes)
     */
    public ConcurrentLinkedQueue<DemoEvent> getEventQueue() {
        return eventQueue;
    }
    
    /**
     * Event types following TMForum event patterns
     */
    public enum EventType {
        CREATED,
        UPDATED,
        DELETED,
        STATE_CHANGED
    }
    
    /**
     * Event data structure demonstrating TMForum event payload patterns
     */
    public static class DemoEvent {
        private final EventType eventType;
        private final String entityType;
        private final String entityId;
        private final String description;
        private final BaseEntity entity;
        private final Instant timestamp;
        private final String eventId;
        
        public DemoEvent(EventType eventType, String entityType, String entityId, String description, BaseEntity entity) {
            this.eventType = eventType;
            this.entityType = entityType;
            this.entityId = entityId;
            this.description = description;
            this.entity = entity;
            this.timestamp = Instant.now();
            this.eventId = java.util.UUID.randomUUID().toString();
        }
        
        // Getters
        public EventType getEventType() { return eventType; }
        public String getEntityType() { return entityType; }
        public String getEntityId() { return entityId; }
        public String getDescription() { return description; }
        public BaseEntity getEntity() { return entity; }
        public Instant getTimestamp() { return timestamp; }
        public String getEventId() { return eventId; }
        
        @Override
        public String toString() {
            return String.format("DemoEvent{eventType=%s, entityType='%s', entityId='%s', timestamp=%s}", 
                    eventType, entityType, entityId, timestamp);
        }
    }
}