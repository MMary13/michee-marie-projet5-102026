package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestFireStationResponse {

    @Test
    void shouldCreateFireStationResponseWithNoArgsConstructor() {
        // When
        FireStationResponse fireStationResponse = new FireStationResponse();
        // Then
        assertNotNull(fireStationResponse);
    }

    @Test
    void shouldCreateFireStationResponseWithAllArgsConstructor() {
        // Given
        FireStationPerson fireStationPerson1 = new FireStationPerson("John","Doe","10 rue de Paris","0612345678");
        FireStationPerson fireStationPerson2 = new FireStationPerson("Jeanne","Doe","10 rue de Paris","0612426678");
        FireStationPerson fireStationPerson3 = new FireStationPerson("Rick","Smith","22 rue de Paris","0612373952");
        // When
        FireStationResponse fireStationResponse = new FireStationResponse(List.of(fireStationPerson1,fireStationPerson2,fireStationPerson3),2,1,0);
        // Then
        assertNotNull(fireStationResponse);
        assertThat(fireStationResponse.getPersons())
                .containsExactlyInAnyOrderElementsOf(List.of(fireStationPerson1,fireStationPerson2,fireStationPerson3));
        assertEquals(2, fireStationResponse.getAdultCount());
        assertEquals(1, fireStationResponse.getChildCount());
        assertEquals(0, fireStationResponse.getUnknownCount());
    }
}
