package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.model.FireStation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class TestFireStationMapper {

    private FireStationMapper fireStationMapper;

    @BeforeEach
    void setUp() {
        fireStationMapper = Mappers.getMapper(FireStationMapper.class);
    }

    @Test
    void shouldMapFireStationRequestToFireStation() {
        // Given
        FireStationRequest fireStationRequest = new FireStationRequest("Avenue de Paris", 1);
        // When
        FireStation fireStation = fireStationMapper.toFireStation(fireStationRequest);
        // Then
        assertNotNull(fireStation);
        assertEquals("Avenue de Paris", fireStation.getAddress());
        assertEquals(1, fireStation.getStation());

    }

    @Test
    void shouldMapFireStationToFireStationRequest() {
        // Given
        FireStation fireStation = new FireStation("Avenue de Paris", 1);
        // When
        FireStationRequest fireStationRequest = fireStationMapper.toFireStationRequest(fireStation);
        // Then
        assertNotNull(fireStationRequest);
        assertEquals("Avenue de Paris", fireStationRequest.getAddress());
        assertEquals(1, fireStationRequest.getStation());
        }

    @Test
    void shouldReturnNullWhenFireStationRequestIsNull() {
        // When
        FireStation fireStation = fireStationMapper.toFireStation(null);
        // Then
        assertNull(fireStation);
    }

    @Test
    void shouldReturnNullWhenFireStationIsNull() {
        // When
        FireStationRequest fireStationRequest = fireStationMapper.toFireStationRequest(null);
        // Then
        assertNull(fireStationRequest);
    }
}
