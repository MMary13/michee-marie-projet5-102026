package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Represents the response returned by the fire station alert endpoint.
 * Contains the residents covered by a fire station and the corresponding population counts.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FireStationResponse {

    private List<FireStationPerson> persons;
    private int adultCount;
    private int childCount;
    /**
     * Number of residents whose age information is unavailable.
     */
    private int unknownCount;

}
