package org.fiware.tmforum.demo.rest;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.Product;
import org.fiware.tmforum.demo.events.EventHandler;
import org.fiware.tmforum.demo.repository.DemoRepository;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * Product REST API controller demonstrating TMForum API patterns.
 * 
 * This showcases:
 * - TMForum REST API conventions
 * - Reactive programming with Mono/Flux
 * - Event handling integration
 * - Repository pattern usage
 * - Error handling
 * - Validation
 */
@Controller("/products")
@Slf4j
public class ProductController {
    
    private final DemoRepository<Product> productRepository;
    private final EventHandler<Product> eventHandler;
    
    public ProductController(DemoRepository<Product> productRepository, EventHandler<Product> eventHandler) {
        this.productRepository = productRepository;
        this.eventHandler = eventHandler;
    }
    
    /**
     * Creates a new product following TMForum POST conventions
     */
    @Post
    public Mono<HttpResponse<Product>> createProduct(@Body @Valid Product product) {
        log.info("Creating new product: {}", product.getName());
        
        return productRepository.create(product)
                .flatMap(createdProduct -> {
                    // Generate HREF following TMForum patterns
                    createdProduct.generateHref("http://localhost:8080");
                    
                    // Publish creation event
                    return eventHandler.handleCreate(createdProduct)
                            .then(Mono.just(createdProduct));
                })
                .map(createdProduct -> (HttpResponse<Product>) HttpResponse.created(createdProduct))
                .doOnSuccess(response -> log.info("Product created successfully with ID: {}", 
                        response.body().getId()))
                .onErrorReturn(HttpResponse.serverError());
    }
    
    /**
     * Retrieves a product by ID following TMForum GET conventions
     */
    @Get("/{id}")
    public Mono<HttpResponse<Product>> getProduct(@PathVariable String id) {
        log.debug("Retrieving product with ID: {}", id);
        
        return productRepository.findById(id)
                .map(optionalProduct -> {
                    if (optionalProduct.isPresent()) {
                        Product product = optionalProduct.get();
                        product.generateHref("http://localhost:8080");
                        return (HttpResponse<Product>) HttpResponse.ok(product);
                    } else {
                        return (HttpResponse<Product>) HttpResponse.<Product>notFound();
                    }
                })
                .onErrorReturn(HttpResponse.serverError());
    }
    
    /**
     * Lists products with optional query and pagination following TMForum conventions
     */
    @Get
    public Mono<HttpResponse<List<Product>>> listProducts(
            @QueryValue Optional<String> q,
            @QueryValue Optional<Integer> offset,
            @QueryValue Optional<Integer> limit) {
        
        String query = q.orElse(null);
        int offsetValue = offset.orElse(0);
        int limitValue = limit.orElse(20); // TMForum default
        
        log.debug("Listing products with query: '{}', offset: {}, limit: {}", query, offsetValue, limitValue);
        
        return productRepository.findByQuery(query, offsetValue, limitValue)
                .map(product -> {
                    product.generateHref("http://localhost:8080");
                    return product;
                })
                .collectList()
                .map(products -> (HttpResponse<List<Product>>) HttpResponse.ok(products))
                .onErrorReturn(HttpResponse.serverError());
    }
    
    /**
     * Updates a product following TMForum PATCH conventions
     */
    @Patch("/{id}")
    public Mono<HttpResponse<Product>> updateProduct(@PathVariable String id, @Body @Valid Product product) {
        log.info("Updating product with ID: {}", id);
        
        return productRepository.findById(id)
                .flatMap(optionalExisting -> {
                    if (optionalExisting.isEmpty()) {
                        return Mono.just(HttpResponse.<Product>notFound());
                    }
                    
                    Product existing = optionalExisting.get();
                    
                    return productRepository.update(id, product)
                            .flatMap(updatedProduct -> {
                                updatedProduct.generateHref("http://localhost:8080");
                                
                                // Publish update event
                                return eventHandler.handleUpdate(existing, updatedProduct)
                                        .then(Mono.just(updatedProduct));
                            })
                            .map(updatedProduct -> (HttpResponse<Product>) HttpResponse.ok(updatedProduct));
                })
                .onErrorReturn(HttpResponse.serverError());
    }
    
    /**
     * Deletes a product following TMForum DELETE conventions
     */
    @Delete("/{id}")
    public Mono<HttpResponse<Void>> deleteProduct(@PathVariable String id) {
        log.info("Deleting product with ID: {}", id);
        
        return productRepository.findById(id)
                .flatMap(optionalProduct -> {
                    if (optionalProduct.isEmpty()) {
                        return Mono.just(HttpResponse.<Void>notFound());
                    }
                    
                    Product product = optionalProduct.get();
                    
                    return productRepository.deleteById(id)
                            .flatMap(deleted -> {
                                if (deleted) {
                                    // Publish deletion event
                                    return eventHandler.handleDelete(product)
                                            .then(Mono.just((HttpResponse<Void>) HttpResponse.<Void>noContent()));
                                } else {
                                    return Mono.just((HttpResponse<Void>) HttpResponse.<Void>serverError());
                                }
                            });
                })
                .onErrorReturn(HttpResponse.serverError());
    }
    
    /**
     * Health check endpoint for the product service
     */
    @Get("/health")
    public Mono<HttpResponse<HealthStatus>> health() {
        return productRepository.count()
                .map(count -> {
                    HealthStatus status = new HealthStatus("UP", "Product service is running", count);
                    return (HttpResponse<HealthStatus>) HttpResponse.ok(status);
                })
                .onErrorReturn((HttpResponse<HealthStatus>) HttpResponse.ok(new HealthStatus("DOWN", "Product service error", 0L)));
    }
    
    /**
     * Health status response
     */
    public static class HealthStatus {
        private final String status;
        private final String message;
        private final Long productCount;
        
        public HealthStatus(String status, String message, Long productCount) {
            this.status = status;
            this.message = message;
            this.productCount = productCount;
        }
        
        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public Long getProductCount() { return productCount; }
    }
}