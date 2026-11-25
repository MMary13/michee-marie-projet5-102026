package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.ChildAlertResponse;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/childAlert")
public class ChildAlertController {

    private final AlertService alertService;

    public ChildAlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get children living at a given address and the other members of their house.
     *
     * @param address the address to search
     * @return the children living at this address and their household members
     */
    @GetMapping
    public ResponseEntity<ChildAlertResponse> getChildrenForAddress(@Valid @RequestParam String address) {

        ChildAlertResponse childAlertResponse = alertService.getChildrenFromAddress(address);
        if (childAlertResponse.getChildrenInfo().isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(childAlertResponse);
        }
    }
}
