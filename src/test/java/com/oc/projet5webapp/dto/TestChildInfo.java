package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestChildInfo {

    @Test
    void shouldCreateChildInfoWithNoArgsConstructor() {
        // When
        ChildInfo childInfo = new ChildInfo();
        // Then
        assertNotNull(childInfo);
    }

    @Test
    void shouldCreateChildInfoWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        int age = 5;
        // When
        ChildInfo childInfo = new ChildInfo(firstName, lastName, age);
        // Then
        assertNotNull(childInfo);
        assertThat(childInfo.getAge()).isEqualTo(age);
        assertThat(childInfo.getLastName()).isEqualTo(lastName);
        assertThat(childInfo.getFirstName()).isEqualTo(firstName);
    }
}
