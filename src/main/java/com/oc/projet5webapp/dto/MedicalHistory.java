package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Represents the medical history of a resident.
 * Contains the list of medications and known allergies.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MedicalHistory {

    private List<String> medications;
    private List<String> allergies;
}
