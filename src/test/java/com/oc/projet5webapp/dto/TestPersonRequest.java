package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestPersonRequest {

    @Test
    void shouldCreatePersonRequestWithNoArgsConstructor() {
        // When
        PersonRequest personRequest = new PersonRequest();
        // Then
        assertNotNull(personRequest);
    }

    @Test
    void shouldCreatePersonRequestWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        String address = "10 rue de Paris";
        String city = "Versailles";
        String zip = "78000";
        String phone = "0612345678";
        String email = "john.doe@email.com";
        // When
        PersonRequest personRequest = new PersonRequest(firstName,lastName,address,city,zip,phone,email);
        // Then
        assertNotNull(personRequest);
        assertEquals(firstName, personRequest.getFirstName());
        assertEquals(lastName, personRequest.getLastName());
        assertEquals(address, personRequest.getAddress());
        assertEquals(city, personRequest.getCity());
        assertEquals(zip, personRequest.getZip());
        assertEquals(phone, personRequest.getPhone());
        assertEquals(email, personRequest.getEmail());
    }
}
