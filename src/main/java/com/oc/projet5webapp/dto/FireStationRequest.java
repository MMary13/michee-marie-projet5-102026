package com.oc.projet5webapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a request containing the information of a fire station.
 * Validates that the address and fire station number are provided.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FireStationRequest {

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Station is required")
    private Integer station;
}
