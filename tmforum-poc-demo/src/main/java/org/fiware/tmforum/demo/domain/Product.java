package org.fiware.tmforum.demo.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/**
 * Product entity demonstrating TMForum domain model patterns.
 * 
 * This showcases key concepts from the full TMForum implementation:
 * - Entity with ID pattern
 * - Schema extension support via @schemaLocation
 * - Additional properties for dynamic fields
 * - Lifecycle state management
 * - Reference handling
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {
    
    public static final String TYPE_PRODUCT = "Product";
    
    @NotNull
    private String name;
    
    private String description;
    
    private BigDecimal price;
    
    private String category;
    
    /**
     * Product lifecycle states following TMForum patterns
     */
    public enum LifecycleState {
        FEASIBILITY_CHECKED,
        DESIGNED,
        APPROVED,
        ACTIVE,
        LAUNCHED,
        RETIRED,
        OBSOLETE
    }
    
    private LifecycleState lifecycleState = LifecycleState.DESIGNED;
    
    /**
     * Schema location for entity extension.
     * This demonstrates the @schemaLocation pattern used throughout TMForum APIs
     * for dynamic entity extension without code changes.
     */
    @JsonProperty("@schemaLocation")
    private String schemaLocation;
    
    /**
     * Additional properties to support schema extensions.
     * When @schemaLocation is provided, additional fields are validated
     * against the referenced JSON Schema.
     */
    private Map<String, Object> additionalProperties;
    
    public Product() {
        super();
        setType(TYPE_PRODUCT);
    }
    
    public Product(String id, String name) {
        this();
        setId(id);
        this.name = name;
    }
    
    /**
     * Determines if this product has schema-based extensions
     */
    public boolean hasSchemaExtensions() {
        return schemaLocation != null && !schemaLocation.trim().isEmpty();
    }
    
    /**
     * Gets additional property by key
     */
    public Object getAdditionalProperty(String key) {
        return additionalProperties != null ? additionalProperties.get(key) : null;
    }
    
    /**
     * Sets additional property, initializing map if needed
     */
    public void setAdditionalProperty(String key, Object value) {
        if (additionalProperties == null) {
            additionalProperties = new java.util.HashMap<>();
        }
        additionalProperties.put(key, value);
    }
}