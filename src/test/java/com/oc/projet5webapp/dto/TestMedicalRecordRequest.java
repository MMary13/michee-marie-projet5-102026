package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestMedicalRecordRequest {

    @Test
    void shouldCreateMedicalRecordRequestWithNoArgsConstructor() {
        // When
        MedicalRecordRequest medicalRecordRequest = new MedicalRecordRequest();
        // Then
        assertNotNull(medicalRecordRequest);
    }

    @Test
    void shouldCreateMedicalRecordRequestWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        LocalDate date = LocalDate.now();
        List<String> medications = List.of("medication1, medication2");
        List<String> allergies = List.of("allergies1, allergies2");
        // When
        MedicalRecordRequest medicalRecordRequest = new MedicalRecordRequest(firstName, lastName, date, medications, allergies);
        assertNotNull(medicalRecordRequest);
        assertEquals(firstName, medicalRecordRequest.getFirstName());
        assertEquals(lastName, medicalRecordRequest.getLastName());
        assertEquals(date, medicalRecordRequest.getBirthdate());
        assertEquals(medications, medicalRecordRequest.getMedications());
        assertEquals(allergies, medicalRecordRequest.getAllergies());
    }

}
