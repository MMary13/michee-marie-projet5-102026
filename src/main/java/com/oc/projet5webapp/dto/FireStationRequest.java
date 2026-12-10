package com.oc.projet5webapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FireStationRequest {

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Station is required")
    private int station;
}
