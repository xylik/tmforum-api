package org.fiware.tmforum.demo.config;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.Customer;
import org.fiware.tmforum.demo.domain.Product;
import org.fiware.tmforum.demo.events.DemoEventHandler;
import org.fiware.tmforum.demo.events.EventHandler;
import org.fiware.tmforum.demo.repository.DemoRepository;
import org.fiware.tmforum.demo.repository.InMemoryRepository;
import org.fiware.tmforum.demo.repository.NgsiLdRepository;

import jakarta.inject.Singleton;

/**
 * Configuration factory for demo application beans.
 * 
 * This demonstrates the dependency injection patterns used in the full TMForum implementation
 * and shows how different repository and event handler implementations can be configured.
 */
@Factory
@Slf4j
public class DemoConfiguration {
    
    /**
     * Provides Product repository bean for in-memory profile
     */
    @Bean
    @Singleton
    @io.micronaut.context.annotation.Requires(env = "in-memory")
    public DemoRepository<Product> inMemoryProductRepository() {
        log.info("Configuring in-memory Product repository");
        return new InMemoryRepository<>(Product.class);
    }
    
    /**
     * Provides Customer repository bean for in-memory profile
     */
    @Bean
    @Singleton
    @io.micronaut.context.annotation.Requires(env = "in-memory")
    public DemoRepository<Customer> inMemoryCustomerRepository() {
        log.info("Configuring in-memory Customer repository");
        return new InMemoryRepository<>(Customer.class);
    }
    
    /**
     * Provides Product repository bean for NGSI-LD profile
     */
    @Bean
    @Singleton
    @io.micronaut.context.annotation.Requires(env = "ngsi-ld")
    public DemoRepository<Product> ngsiLdProductRepository() {
        log.info("Configuring NGSI-LD Product repository");
        return new NgsiLdRepository<>(Product.class);
    }
    
    /**
     * Provides Customer repository bean for NGSI-LD profile
     */
    @Bean
    @Singleton
    @io.micronaut.context.annotation.Requires(env = "ngsi-ld")
    public DemoRepository<Customer> ngsiLdCustomerRepository() {
        log.info("Configuring NGSI-LD Customer repository");
        return new NgsiLdRepository<>(Customer.class);
    }
    
    /**
     * Provides Product event handler
     */
    @Bean
    @Singleton
    public EventHandler<Product> productEventHandler() {
        log.info("Configuring Product event handler");
        return new DemoEventHandler<>(Product.class);
    }
    
    /**
     * Provides Customer event handler
     */
    @Bean
    @Singleton
    public EventHandler<Customer> customerEventHandler() {
        log.info("Configuring Customer event handler");
        return new DemoEventHandler<>(Customer.class);
    }
}