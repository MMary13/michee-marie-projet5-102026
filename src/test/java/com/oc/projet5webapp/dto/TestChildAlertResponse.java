package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestChildAlertResponse {

    @Test
    void shouldCreateChildAlertResponseWithNoArgsConstructor() {
        // When
        ChildAlertResponse childAlertResponse = new ChildAlertResponse();
        // Then
        assertNotNull(childAlertResponse);
    }

    @Test
    void shouldCreateChildAlertResponseWithAllArgsConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        int age = 5;
        ChildInfo childInfo = new ChildInfo(firstName, lastName, age);
        List<String> otherHouseMembers = List.of("Mum", "Dad", "Big brother");
        // When
        ChildAlertResponse childAlertResponse = new ChildAlertResponse(Collections.singletonList(childInfo), otherHouseMembers);
        // Then
        assertNotNull(childAlertResponse);
        assertThat(childAlertResponse.getChildrenInfo()).isEqualTo(Collections.singletonList(childInfo));
        assertThat(childAlertResponse.getOtherHouseMembers()).containsExactlyInAnyOrderElementsOf(otherHouseMembers);
    }
}
