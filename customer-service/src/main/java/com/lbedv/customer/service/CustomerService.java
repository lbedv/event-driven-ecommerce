package com.lbedv.customer.service;

import com.lbedv.customer.common.exception.CustomerNotFoundException;
import com.lbedv.customer.dto.CustomerRequest;
import com.lbedv.customer.dto.CustomerResponse;
import com.lbedv.customer.mapper.CustomerMapper;
import com.lbedv.customer.model.Customer;
import com.lbedv.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    @Transactional
    public String createCustomer(String userId, CustomerRequest request) {
        log.info("Creating customer with ID: {} and email: {}", userId, request.email());
        Customer customer = mapper.toCustomer(request);
        customer.setId(userId); // Explicitly setting ID from Keycloak
        customer = repository.save(customer);
        return customer.getId();
    }

    @Transactional
    public void updateCustomer(String customerId, CustomerRequest request) {
        log.info("Updating customer with ID: {}", customerId);
        Customer customer = repository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        String.format("Cannot update customer:: No customer found with the provided ID:: %s", customerId)
                ));
        mergeCustomer(customer, request);
        repository.save(customer);
    }

    private void mergeCustomer(Customer customer, CustomerRequest request) {
        if (request.firstName() != null) {
            customer.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            customer.setLastName(request.lastName());
        }
        if (request.email() != null) {
            customer.setEmail(request.email());
        }
        if (request.address() != null) {
            customer.setAddress(request.address());
        }
    }

    public List<CustomerResponse> findAllCustomers() {
        log.info("Fetching all customers");
        return repository.findAll()
                .stream()
                .map(mapper::fromCustomer)
                .collect(Collectors.toList());
    }

    public Boolean existsById(String customerId) {
        log.info("Checking if customer exists with ID: {}", customerId);
        return repository.existsById(customerId);
    }

    public CustomerResponse findById(String customerId) {
        log.info("Fetching customer with ID: {}", customerId);
        return repository.findById(customerId)
                .map(mapper::fromCustomer)
                .orElseThrow(() -> new CustomerNotFoundException(
                        String.format("No customer found with the provided ID:: %s", customerId)
                ));
    }

    @Transactional
    public void deleteCustomer(String customerId) {
        log.info("Deleting customer with ID: {}", customerId);
        if (!repository.existsById(customerId)) {
            throw new CustomerNotFoundException(
                    String.format("Cannot delete customer:: No customer found with the provided ID:: %s", customerId)
            );
        }
        repository.deleteById(customerId);
    }
}
