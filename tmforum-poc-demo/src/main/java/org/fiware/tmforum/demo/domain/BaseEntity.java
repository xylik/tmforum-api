package org.fiware.tmforum.demo.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;

/**
 * Base entity class demonstrating common TMForum entity patterns.
 * 
 * This shows the foundation patterns used across all TMForum entities:
 * - Unique identifier management
 * - HREF generation for REST APIs
 * - Base type handling for NGSI-LD mapping
 * - Lifecycle timestamps
 * - JSON-LD context support
 */
@Data
public abstract class BaseEntity {
    
    /**
     * Unique identifier for the entity.
     * In the full TMForum implementation, this maps to NGSI-LD entity IDs.
     */
    private String id;
    
    /**
     * HREF reference for REST API navigation.
     * Follows TMForum REST API guidelines.
     */
    private String href;
    
    /**
     * Entity type for NGSI-LD and polymorphic handling.
     * Subclasses should set this in their constructor.
     */
    @JsonProperty("@type")
    private String type;
    
    /**
     * JSON-LD context for semantic interoperability.
     * In full implementation, this links to TMForum contexts.
     */
    @JsonProperty("@context")
    private String context;
    
    /**
     * Entity creation timestamp
     */
    private Instant createdAt;
    
    /**
     * Entity last modification timestamp
     */
    private Instant modifiedAt;
    
    /**
     * Version for optimistic locking
     */
    private Long version;
    
    public BaseEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Instant.now();
        this.modifiedAt = this.createdAt;
        this.version = 1L;
    }
    
    /**
     * Generates HREF based on entity type and ID.
     * This follows TMForum HREF patterns.
     */
    public void generateHref(String baseUrl) {
        if (id != null && type != null) {
            this.href = baseUrl + "/" + type.toLowerCase() + "s/" + id;
        }
    }
    
    /**
     * Converts entity ID to NGSI-LD URI format.
     * This demonstrates the ID transformation pattern used in the full implementation.
     */
    public URI toNgsiLdId() {
        return URI.create("urn:ngsi-ld:" + type + ":" + id);
    }
    
    /**
     * Updates modification timestamp and version.
     * Called before persistence operations.
     */
    public void markModified() {
        this.modifiedAt = Instant.now();
        this.version = (this.version != null ? this.version : 0L) + 1L;
    }
    
    /**
     * Checks if entity is new (not yet persisted)
     */
    public boolean isNew() {
        return version == null || version <= 1L;
    }
}