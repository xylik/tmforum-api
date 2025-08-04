package org.fiware.tmforum.demo.events;

import org.fiware.tmforum.demo.domain.BaseEntity;
import reactor.core.publisher.Mono;

/**
 * Event handler interface demonstrating the event-driven architecture used in TMForum APIs.
 * 
 * This pattern allows for:
 * - Loose coupling between components
 * - Audit trails and monitoring
 * - Integration with external systems
 * - Real-time notifications
 * - Event sourcing capabilities
 */
public interface EventHandler<T extends BaseEntity> {
    
    /**
     * Handles entity creation events
     */
    Mono<Void> handleCreate(T entity);
    
    /**
     * Handles entity update events
     */
    Mono<Void> handleUpdate(T oldEntity, T newEntity);
    
    /**
     * Handles entity deletion events
     */
    Mono<Void> handleDelete(T entity);
    
    /**
     * Gets the entity type this handler supports
     */
    Class<T> getSupportedEntityType();
}