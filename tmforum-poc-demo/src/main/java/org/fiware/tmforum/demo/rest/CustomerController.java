package org.fiware.tmforum.demo.rest;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import lombok.extern.slf4j.Slf4j;
import org.fiware.tmforum.demo.domain.Customer;
import org.fiware.tmforum.demo.events.EventHandler;
import org.fiware.tmforum.demo.repository.DemoRepository;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * Customer REST API controller demonstrating TMForum API patterns.
 * 
 * Similar to ProductController but shows relationship handling patterns.
 */
@Controller("/customers")
@Slf4j
public class CustomerController {
    
    private final DemoRepository<Customer> customerRepository;
    private final EventHandler<Customer> eventHandler;
    
    public CustomerController(DemoRepository<Customer> customerRepository, EventHandler<Customer> eventHandler) {
        this.customerRepository = customerRepository;
        this.eventHandler = eventHandler;
    }
    
    @Post
    public Mono<HttpResponse<Customer>> createCustomer(@Body @Valid Customer customer) {
        log.info("Creating new customer: {}", customer.getName());
        
        return customerRepository.create(customer)
                .flatMap(createdCustomer -> {
                    createdCustomer.generateHref("http://localhost:8080");
                    
                    return eventHandler.handleCreate(createdCustomer)
                            .then(Mono.just(createdCustomer));
                })
                .map(createdCustomer -> (HttpResponse<Customer>) HttpResponse.created(createdCustomer))
                .doOnSuccess(response -> log.info("Customer created successfully with ID: {}", 
                        response.body().getId()))
                .onErrorReturn(HttpResponse.serverError());
    }
    
    @Get("/{id}")
    public Mono<HttpResponse<Customer>> getCustomer(@PathVariable String id) {
        log.debug("Retrieving customer with ID: {}", id);
        
        return customerRepository.findById(id)
                .map(optionalCustomer -> {
                    if (optionalCustomer.isPresent()) {
                        Customer customer = optionalCustomer.get();
                        customer.generateHref("http://localhost:8080");
                        return (HttpResponse<Customer>) HttpResponse.ok(customer);
                    } else {
                        return (HttpResponse<Customer>) HttpResponse.<Customer>notFound();
                    }
                })
                .onErrorReturn(HttpResponse.serverError());
    }
    
    @Get
    public Mono<HttpResponse<List<Customer>>> listCustomers(
            @QueryValue Optional<String> q,
            @QueryValue Optional<Integer> offset,
            @QueryValue Optional<Integer> limit) {
        
        String query = q.orElse(null);
        int offsetValue = offset.orElse(0);
        int limitValue = limit.orElse(20);
        
        log.debug("Listing customers with query: '{}', offset: {}, limit: {}", query, offsetValue, limitValue);
        
        return customerRepository.findByQuery(query, offsetValue, limitValue)
                .map(customer -> {
                    customer.generateHref("http://localhost:8080");
                    return customer;
                })
                .collectList()
                .map(customers -> (HttpResponse<List<Customer>>) HttpResponse.ok(customers))
                .onErrorReturn(HttpResponse.serverError());
    }
    
    @Patch("/{id}")
    public Mono<HttpResponse<Customer>> updateCustomer(@PathVariable String id, @Body @Valid Customer customer) {
        log.info("Updating customer with ID: {}", id);
        
        return customerRepository.findById(id)
                .flatMap(optionalExisting -> {
                    if (optionalExisting.isEmpty()) {
                        return Mono.just(HttpResponse.<Customer>notFound());
                    }
                    
                    Customer existing = optionalExisting.get();
                    
                    return customerRepository.update(id, customer)
                            .flatMap(updatedCustomer -> {
                                updatedCustomer.generateHref("http://localhost:8080");
                                
                                return eventHandler.handleUpdate(existing, updatedCustomer)
                                        .then(Mono.just(updatedCustomer));
                            })
                            .map(updatedCustomer -> (HttpResponse<Customer>) HttpResponse.ok(updatedCustomer));
                })
                .onErrorReturn(HttpResponse.serverError());
    }
    
    @Delete("/{id}")
    public Mono<HttpResponse<Void>> deleteCustomer(@PathVariable String id) {
        log.info("Deleting customer with ID: {}", id);
        
        return customerRepository.findById(id)
                .flatMap(optionalCustomer -> {
                    if (optionalCustomer.isEmpty()) {
                        return Mono.just(HttpResponse.<Void>notFound());
                    }
                    
                    Customer customer = optionalCustomer.get();
                    
                    return customerRepository.deleteById(id)
                            .flatMap(deleted -> {
                                if (deleted) {
                                    return eventHandler.handleDelete(customer)
                                            .then(Mono.just((HttpResponse<Void>) HttpResponse.<Void>noContent()));
                                } else {
                                    return Mono.just((HttpResponse<Void>) HttpResponse.<Void>serverError());
                                }
                            });
                })
                .onErrorReturn(HttpResponse.serverError());
    }
}