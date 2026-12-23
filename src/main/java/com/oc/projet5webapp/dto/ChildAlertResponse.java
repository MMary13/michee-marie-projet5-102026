package com.oc.projet5webapp.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the response returned by the child alert endpoint.
 * Contains the children living at the specified address and other household members.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChildAlertResponse {

    private List<ChildInfo> childrenInfo;
    private List<String> otherHouseMembers;
}
