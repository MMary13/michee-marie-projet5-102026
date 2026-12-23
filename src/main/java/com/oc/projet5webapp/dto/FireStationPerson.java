package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the personal information of a resident covered by a fire station.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FireStationPerson {

    private String firstName;
    private String lastName;
    private String address;
    private String phone;
}
