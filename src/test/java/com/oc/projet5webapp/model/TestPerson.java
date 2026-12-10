package com.oc.projet5webapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestPerson {

    @Test
    void shouldCreatePersonWithNoArgsConstructor() {
        // When
        Person person = new Person();
        // Then
        assertNotNull(person);
    }

    @Test
    void shouldCreatePersonWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        String address = "10 rue de Paris";
        String city = "Versailles";
        String zip = "78000";
        String phone = "0612345678";
        String email = "john.doe@email.com";
        // When
        Person person = new Person(firstName,lastName,address,city,zip,phone,email);
        // Then
        assertNotNull(person);
        assertEquals(firstName, person.getFirstName());
        assertEquals(lastName, person.getLastName());
        assertEquals(address, person.getAddress());
        assertEquals(city, person.getCity());
        assertEquals(zip, person.getZip());
        assertEquals(phone, person.getPhone());
        assertEquals(email, person.getEmail());
    }
}
