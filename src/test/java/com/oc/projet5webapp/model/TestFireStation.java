package com.oc.projet5webapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestFireStation {

    @Test
    void shouldCreateFireStationWithNoArgsConstructor() {
        // When
        FireStation fireStation = new FireStation();
        // Then
        assertNotNull(fireStation);
    }

    @Test
    void shouldCreateFireStationWithAllArgsConstructor() {
        // Given
        String address = "10 rue de Paris";
        int station = 1;
        // When
        FireStation fireStation = new FireStation(address, station);
        assertNotNull(fireStation);
        assertEquals(address, fireStation.getAddress());
        assertEquals(station, fireStation.getStation());
    }

}
