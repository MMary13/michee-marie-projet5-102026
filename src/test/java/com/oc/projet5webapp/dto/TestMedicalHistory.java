package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestMedicalHistory {

    @Test
    void shouldCreateMedicalHistoryWithNoArgsConstructor() {
        // When
        MedicalHistory medicalHistory = new MedicalHistory();
        // Then
        assertNotNull(medicalHistory);
    }

    @Test
    void shouldCreateMedicalHistoryWithAllArgsConstructor() {
        // Given
        List<String> medications = List.of("medication1, medication2");
        List<String> allergies = List.of("allergies1, allergies2");
        // When
        MedicalHistory medicalHistory = new MedicalHistory(medications, allergies);

        assertNotNull(medicalHistory);
        assertEquals(medications, medicalHistory.getMedications());
        assertEquals(allergies, medicalHistory.getAllergies());
    }
}
