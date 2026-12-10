package com.oc.projet5webapp.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestFireStationRequest {

    @Test
    void shouldCreateFireStationRequestWithNoArgsConstructor() {
        // When
        FireStationRequest fireStationRequest = new FireStationRequest();
        // Then
        assertNotNull(fireStationRequest);
    }

    @Test
    void shouldCreateFireStationRequestWithAllArgsConstructor() {
        // Given
        String address = "10 rue de Paris";
        int station = 1;
        // When
        FireStationRequest fireStationRequest = new FireStationRequest(address, station);
        assertNotNull(fireStationRequest);
        assertEquals(address, fireStationRequest.getAddress());
        assertEquals(station, fireStationRequest.getStation());
    }

}
