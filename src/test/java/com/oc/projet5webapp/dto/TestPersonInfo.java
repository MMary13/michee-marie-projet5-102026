package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestPersonInfo {

    @Test
    void shouldCreatePersonInfoWithNoArgsConstructor() {
        // When
        PersonInfo personInfo = new PersonInfo();
        // Then
        assertNotNull(personInfo);
    }

    @Test
    void shouldCreatePersonInfoWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        int age = 32;
        String phone = "0612345678";
        String email = "john.doe@email.com";
        MedicalHistory medicalHistory = new MedicalHistory(List.of("medication1, medication2"), List.of("allergies1, allergies2"));
        // When
        PersonInfo personInfo = new PersonInfo(firstName,lastName,age,phone,email,medicalHistory);
        // Then
        assertNotNull(personInfo);
        assertEquals(firstName, personInfo.getFirstName());
        assertEquals(lastName, personInfo.getLastName());
        assertEquals(age, personInfo.getAge());
        assertEquals(phone, personInfo.getPhone());
        assertEquals(email, personInfo.getEmail());
        assertThat(personInfo.getMedicalHistory()).isEqualTo(medicalHistory);
    }
}
