package com.oc.projet5webapp.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a resident and their personal and contact information.
 * Contains identity details, residential address, and contact information.
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Person {

    private String firstName;
    private String lastName;
    private String address;
    private String city;
    private String zip;
    private String phone;
    private String email;
}
