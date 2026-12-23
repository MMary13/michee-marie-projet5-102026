package com.oc.projet5webapp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the personal information of a child identified by the child alert endpoint.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChildInfo {

    private String firstName;
    private String lastName;
    private int age;
}
