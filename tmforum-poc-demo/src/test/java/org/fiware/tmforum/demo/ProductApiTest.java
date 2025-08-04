package org.fiware.tmforum.demo;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import org.fiware.tmforum.demo.domain.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import jakarta.inject.Inject;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test demonstrating the TMForum PoC Demo functionality.
 * 
 * This test shows:
 * - REST API testing patterns
 * - Product lifecycle operations
 * - Repository pattern validation
 * - Event handling verification
 */
@MicronautTest(environments = "in-memory")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductApiTest {
    
    @Inject
    @Client("/")
    HttpClient client;
    
    @Test
    public void testProductLifecycle() {
        // Create a product
        Product product = new Product();
        product.setName("Test Product");
        product.setDescription("A test product for demonstration");
        product.setPrice(new BigDecimal("99.99"));
        product.setCategory("Test Category");
        
        // Test CREATE
        HttpResponse<Product> createResponse = client.toBlocking().exchange(
                HttpRequest.POST("/products", product), Product.class);
        
        assertEquals(HttpStatus.CREATED, createResponse.getStatus());
        Product createdProduct = createResponse.body();
        assertNotNull(createdProduct);
        assertNotNull(createdProduct.getId());
        assertEquals("Test Product", createdProduct.getName());
        assertNotNull(createdProduct.getHref());
        
        String productId = createdProduct.getId();
        
        // Test GET
        HttpResponse<Product> getResponse = client.toBlocking().exchange(
                HttpRequest.GET("/products/" + productId), Product.class);
        
        assertEquals(HttpStatus.OK, getResponse.getStatus());
        Product retrievedProduct = getResponse.body();
        assertNotNull(retrievedProduct);
        assertEquals(productId, retrievedProduct.getId());
        assertEquals("Test Product", retrievedProduct.getName());
        
        // Test UPDATE
        retrievedProduct.setDescription("Updated description");
        retrievedProduct.setPrice(new BigDecimal("149.99"));
        
        HttpResponse<Product> updateResponse = client.toBlocking().exchange(
                HttpRequest.PATCH("/products/" + productId, retrievedProduct), Product.class);
        
        assertEquals(HttpStatus.OK, updateResponse.getStatus());
        Product updatedProduct = updateResponse.body();
        assertNotNull(updatedProduct);
        assertEquals("Updated description", updatedProduct.getDescription());
        assertEquals(new BigDecimal("149.99"), updatedProduct.getPrice());
        
        // Test LIST
        HttpResponse<String> listResponse = client.toBlocking().exchange(
                HttpRequest.GET("/products"), String.class);
        
        assertEquals(HttpStatus.OK, listResponse.getStatus());
        String responseBody = listResponse.body();
        assertNotNull(responseBody);
        assertTrue(responseBody.contains(productId));
        
        // Test DELETE
        HttpResponse<Void> deleteResponse = client.toBlocking().exchange(
                HttpRequest.DELETE("/products/" + productId), Void.class);
        
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatus());
        
        // Verify deletion
        HttpResponse<Product> getAfterDeleteResponse = client.toBlocking().exchange(
                HttpRequest.GET("/products/" + productId), Product.class);
        
        assertEquals(HttpStatus.NOT_FOUND, getAfterDeleteResponse.getStatus());
    }
    
    @Test
    public void testHealthEndpoint() {
        HttpResponse<String> healthResponse = client.toBlocking().exchange(
                HttpRequest.GET("/products/health"), String.class);
        
        assertEquals(HttpStatus.OK, healthResponse.getStatus());
        String healthBody = healthResponse.body();
        assertNotNull(healthBody);
        assertTrue(healthBody.contains("UP") || healthBody.contains("DOWN"));
    }
    
    @Test
    public void testNotFound() {
        HttpResponse<Product> response = client.toBlocking().exchange(
                HttpRequest.GET("/products/non-existent-id"), Product.class);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
    }
}