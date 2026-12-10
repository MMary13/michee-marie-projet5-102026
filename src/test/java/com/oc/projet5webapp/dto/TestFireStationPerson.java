package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestFireStationPerson {

    @Test
    void shouldCreateFireStationPersonWithNoArgsConstructor() {
        // When
        FireStationPerson fireStationPerson = new FireStationPerson();
        // Then
        assertNotNull(fireStationPerson);
    }

    @Test
    void shouldCreateFireStationPersonWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        String address = "10 rue de Paris";
        String phone = "0612345678";
        // When
        FireStationPerson fireStationPerson = new FireStationPerson(firstName,lastName,address,phone);
        // Then
        assertNotNull(fireStationPerson);
        assertEquals(firstName, fireStationPerson.getFirstName());
        assertEquals(lastName, fireStationPerson.getLastName());
        assertEquals(address, fireStationPerson.getAddress());
        assertEquals(phone, fireStationPerson.getPhone());
    }
}
