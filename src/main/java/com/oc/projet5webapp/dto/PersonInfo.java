package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the personal and medical information of a resident.
 * Contains contact details, age, and medical history.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PersonInfo {

    private String firstName;
    private String lastName;
    private Integer age;
    private String phone;
    private String email;
    private MedicalHistory medicalHistory;

}
