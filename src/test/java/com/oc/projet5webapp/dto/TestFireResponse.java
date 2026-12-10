package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestFireResponse {

    @Test
    void shouldCreateFireResponseWithNoArgsConstructor() {
        // When
        FireResponse fireResponse = new FireResponse();
        // Then
        assertNotNull(fireResponse);
    }

    @Test
    void shouldCreateFireResponseWithAllArgsConstructor() {
        // Given
        int station = 1;
        String firstName = "John";
        String lastName = "Doe";
        int age = 28;
        String phone = "0612345678";
        String email = "john.doe@email.com";
        List<String> medications = List.of("medication1", "medication2", "medication3");
        List<String> allergies = List.of("allergies1", "allergies2", "allergies3");
        MedicalHistory medicalHistory = new MedicalHistory(medications, allergies);
        PersonInfo personInfo = new PersonInfo(firstName, lastName, age, phone, email, medicalHistory);
        // When
        FireResponse fireResponse = new FireResponse(List.of(personInfo), station);
        // Then
        assertNotNull(fireResponse);
        assertEquals(station, fireResponse.getFireStationNumber());
        assertThat(fireResponse.getPersons()).containsExactlyInAnyOrderElementsOf(List.of(personInfo));
    }
}
