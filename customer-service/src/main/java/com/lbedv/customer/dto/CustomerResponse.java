package com.lbedv.customer.dto;

import com.lbedv.customer.model.Address;

public record CustomerResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        Address address
) {
}
