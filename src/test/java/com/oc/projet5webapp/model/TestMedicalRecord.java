package com.oc.projet5webapp.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestMedicalRecord {

    @Test
    void shouldCreateMedicalRecordWithNoArgsConstructor() {
        // When
        MedicalRecord medicalRecord = new MedicalRecord();
        // Then
        assertNotNull(medicalRecord);
    }

    @Test
    void shouldCreateMedicalRecordWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        LocalDate date = LocalDate.now();
        List<String> medications = List.of("medication1, medication2");
        List<String> allergies = List.of("allergies1, allergies2");
        // When
        MedicalRecord medicalRecord = new MedicalRecord(firstName, lastName, date, medications, allergies);
        assertNotNull(medicalRecord);
        assertEquals(firstName, medicalRecord.getFirstName());
        assertEquals(lastName, medicalRecord.getLastName());
        assertEquals(date, medicalRecord.getBirthdate());
        assertEquals(medications, medicalRecord.getMedications());
        assertEquals(allergies, medicalRecord.getAllergies());
    }

}
