package com.oc.projet5webapp.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a fire station and its associated address.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FireStation {

    private String address;
    private int station;
}
