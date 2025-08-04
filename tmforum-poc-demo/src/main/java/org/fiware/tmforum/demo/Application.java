package org.fiware.tmforum.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.event.BeanCreatedEvent;
import io.micronaut.context.event.BeanCreatedEventListener;
import io.micronaut.runtime.Micronaut;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Singleton;
import java.time.Clock;

/**
 * Main application class for TMForum PoC Demo.
 * 
 * This demonstrates the key architectural patterns from the full TMForum API implementation:
 * - Micronaut framework for lightweight microservices
 * - Reactive programming with Project Reactor  
 * - Event-driven architecture
 * - Repository pattern with multiple backend support
 * - Schema-based entity extension
 */
@Factory
@Slf4j
public class Application {

    public static void main(String[] args) {
        log.info("Starting TMForum PoC Demo Application...");
        log.info("This demo showcases key technical concepts from the full TMForum API implementation:");
        log.info("- NGSI-LD integration patterns");
        log.info("- Micronaut-based microservice architecture");
        log.info("- Event-driven design");
        log.info("- Multi-backend repository pattern");
        log.info("- Schema extension support");
        
        Micronaut.run(Application.class, args);
    }

    /**
     * Provides a system UTC clock bean for consistent time handling.
     * This follows the same pattern as the full TMForum implementation.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * Configures Jackson ObjectMapper with proper settings for TMForum entities.
     * This demonstrates the configuration pattern used across all TMForum APIs.
     */
    @Singleton
    static class ObjectMapperConfiguration implements BeanCreatedEventListener<ObjectMapper> {

        @Override
        public ObjectMapper onCreated(BeanCreatedEvent<ObjectMapper> event) {
            final ObjectMapper objectMapper = event.getBean();
            
            // Configure for TMForum entity serialization
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            
            log.debug("Configured ObjectMapper for TMForum entity serialization");
            return objectMapper;
        }
    }
}