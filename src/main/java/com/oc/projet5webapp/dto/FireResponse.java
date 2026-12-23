package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Represents the response returned by the fire alert endpoint.
 * Contains the personal information of residents living at the specified address
 * and the associated fire station number.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FireResponse {
    private List<PersonInfo> persons;
    private int fireStationNumber;
}
