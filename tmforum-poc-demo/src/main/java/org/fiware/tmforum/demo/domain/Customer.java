package org.fiware.tmforum.demo.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Customer entity demonstrating TMForum relationship patterns.
 * 
 * This showcases:
 * - Entity relationships and references
 * - Contact information patterns
 * - Schema extension support
 * - Validation annotations
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Customer extends BaseEntity {
    
    public static final String TYPE_CUSTOMER = "Customer";
    
    @NotNull
    private String name;
    
    @Email
    private String email;
    
    private String phone;
    
    /**
     * Customer status following TMForum patterns
     */
    public enum Status {
        PROSPECT,
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        TERMINATED
    }
    
    private Status status = Status.PROSPECT;
    
    /**
     * Customer type classification
     */
    public enum CustomerType {
        INDIVIDUAL,
        ORGANIZATION
    }
    
    private CustomerType customerType = CustomerType.INDIVIDUAL;
    
    /**
     * Address information
     */
    private Address address;
    
    /**
     * References to products owned by this customer.
     * This demonstrates the reference pattern used throughout TMForum APIs.
     */
    private List<ProductRef> products;
    
    /**
     * Schema location for entity extension
     */
    @JsonProperty("@schemaLocation")
    private String schemaLocation;
    
    /**
     * Additional properties for schema extensions
     */
    private Map<String, Object> additionalProperties;
    
    public Customer() {
        super();
        setType(TYPE_CUSTOMER);
    }
    
    public Customer(String id, String name, String email) {
        this();
        setId(id);
        this.name = name;
        this.email = email;
    }
    
    /**
     * Nested address class demonstrating complex object patterns
     */
    @Data
    public static class Address {
        private String street;
        private String city;
        private String state;
        private String postalCode;
        private String country;
    }
    
    /**
     * Product reference class demonstrating relationship patterns.
     * This shows how TMForum APIs handle cross-entity references.
     */
    @Data
    public static class ProductRef {
        @NotNull
        private String id;
        
        private String href;
        
        private String name;
        
        /**
         * Reference type for polymorphic handling
         */
        @JsonProperty("@referredType")
        private String referredType = Product.TYPE_PRODUCT;
        
        public ProductRef() {}
        
        public ProductRef(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }
    
    /**
     * Adds a product reference to this customer
     */
    public void addProduct(Product product) {
        if (products == null) {
            products = new java.util.ArrayList<>();
        }
        products.add(new ProductRef(product.getId(), product.getName()));
    }
    
    /**
     * Removes a product reference from this customer
     */
    public boolean removeProduct(String productId) {
        if (products == null) return false;
        return products.removeIf(ref -> ref.getId().equals(productId));
    }
}