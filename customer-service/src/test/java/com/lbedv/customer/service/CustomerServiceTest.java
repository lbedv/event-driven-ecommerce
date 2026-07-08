package com.lbedv.customer.service;

import com.lbedv.customer.common.exception.CustomerNotFoundException;
import com.lbedv.customer.dto.CustomerRequest;
import com.lbedv.customer.dto.CustomerResponse;
import com.lbedv.customer.mapper.CustomerMapper;
import com.lbedv.customer.model.Address;
import com.lbedv.customer.model.Customer;
import com.lbedv.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repository;

    @Mock
    private CustomerMapper mapper;

    @InjectMocks
    private CustomerService service;

    private Customer customer;
    private CustomerRequest request;
    private CustomerResponse response;

    @BeforeEach
    void setUp() {
        Address address = new Address("Main St", "123", "12345", "City", "Country");
        customer = Customer.builder()
                .id("123")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .address(address)
                .build();
        
        request = new CustomerRequest("John", "Doe", "john.doe@example.com", address);
        response = new CustomerResponse("123", "John", "Doe", "john.doe@example.com", address);
    }

    @Test
    void shouldCreateCustomer() {
        when(mapper.toCustomer(any(CustomerRequest.class))).thenReturn(customer);
        when(repository.save(any(Customer.class))).thenReturn(customer);

        String id = service.createCustomer("123", request);

        assertThat(id).isEqualTo("123");
        verify(repository, times(1)).save(customer);
    }

    @Test
    void shouldUpdateCustomer() {
        when(repository.findById("123")).thenReturn(Optional.of(customer));
        when(repository.save(any(Customer.class))).thenReturn(customer);

        service.updateCustomer("123", request);

        verify(repository, times(1)).findById("123");
        verify(repository, times(1)).save(customer);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCustomer() {
        when(repository.findById("123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateCustomer("123", request))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("No customer found with the provided ID:: 123");

        verify(repository, times(1)).findById("123");
        verify(repository, never()).save(any(Customer.class));
    }

    @Test
    void shouldFindAllCustomers() {
        when(repository.findAll()).thenReturn(List.of(customer));
        when(mapper.fromCustomer(any(Customer.class))).thenReturn(response);

        List<CustomerResponse> customers = service.findAllCustomers();

        assertThat(customers).hasSize(1);
        assertThat(customers.get(0).firstName()).isEqualTo("John");
        verify(repository, times(1)).findAll();
    }

    @Test
    void shouldFindCustomerById() {
        when(repository.findById("123")).thenReturn(Optional.of(customer));
        when(mapper.fromCustomer(any(Customer.class))).thenReturn(response);

        CustomerResponse found = service.findById("123");

        assertThat(found).isNotNull();
        assertThat(found.firstName()).isEqualTo("John");
        verify(repository, times(1)).findById("123");
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFoundById() {
        when(repository.findById("123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("123"))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("No customer found with the provided ID:: 123");

        verify(repository, times(1)).findById("123");
    }

    @Test
    void shouldDeleteCustomer() {
        when(repository.existsById("123")).thenReturn(true);
        
        service.deleteCustomer("123");

        verify(repository, times(1)).existsById("123");
        verify(repository, times(1)).deleteById("123");
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentCustomer() {
        when(repository.existsById("123")).thenReturn(false);

        assertThatThrownBy(() -> service.deleteCustomer("123"))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("No customer found with the provided ID:: 123");

        verify(repository, times(1)).existsById("123");
        verify(repository, never()).deleteById("123");
    }
}
