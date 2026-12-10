package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.MedicalRecordRequest;
import com.oc.projet5webapp.model.MedicalRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class TestMedicalRecordMapper {

    private MedicalRecordMapper medicalRecordMapper;

    @BeforeEach
    void setUp() {
        medicalRecordMapper = Mappers.getMapper(MedicalRecordMapper.class);
    }

    @Test
    void shouldMapMedicalRecordRequestToMedicalRecord() {
        // Given
        MedicalRecordRequest medicalRecordRequest = new MedicalRecordRequest(
                "John",
                "Doe",
                LocalDate.of(2000,1,1),
                List.of("medication1","medication2"),
                List.of("allergie1", "allergie2")
        );
        // When
        MedicalRecord medicalRecord = medicalRecordMapper.toMedicalRecord(medicalRecordRequest);
        // Then
        assertNotNull(medicalRecord);
        assertEquals("John", medicalRecord.getFirstName());
        assertEquals("Doe", medicalRecord.getLastName());
        assertEquals(LocalDate.of(2000,1,1), medicalRecord.getBirthdate());
        assertThat(medicalRecord.getAllergies()).containsExactlyInAnyOrderElementsOf(List.of("allergie1", "allergie2"));
        assertThat(medicalRecord.getMedications()).containsExactlyInAnyOrderElementsOf(List.of("medication1", "medication2"));

    }

    @Test
    void shouldMapMedicalRecordToMedicalRecordRequest() {
        // Given
        MedicalRecord medicalRecord = new MedicalRecord(
                "John",
                "Doe",
                LocalDate.of(2000,1,1),
                List.of("medication1","medication2"),
                List.of("allergie1", "allergie2")
        );
        // When
        MedicalRecordRequest medicalRecordRequest = medicalRecordMapper.toMedicalRecordRequest(medicalRecord);
        // Then
        assertNotNull(medicalRecordRequest);
        assertEquals("John", medicalRecordRequest.getFirstName());
        assertEquals("Doe", medicalRecordRequest.getLastName());
        assertEquals(LocalDate.of(2000,1,1), medicalRecordRequest.getBirthdate());
        assertThat(medicalRecordRequest.getAllergies()).containsExactlyInAnyOrderElementsOf(List.of("allergie1", "allergie2"));
        assertThat(medicalRecordRequest.getMedications()).containsExactlyInAnyOrderElementsOf(List.of("medication1", "medication2"));

    }

    @Test
    void shouldReturnNullWhenMedicalRecordRequestIsNull() {
        // When
        MedicalRecord medicalRecord = medicalRecordMapper.toMedicalRecord(null);
        // Then
        assertNull(medicalRecord);
    }

    @Test
    void shouldReturnNullWhenMedicalRecordIsNull() {
        // When
        MedicalRecordRequest medicalRecordRequest = medicalRecordMapper.toMedicalRecordRequest(null);
        // Then
        assertNull(medicalRecordRequest);
    }
}
