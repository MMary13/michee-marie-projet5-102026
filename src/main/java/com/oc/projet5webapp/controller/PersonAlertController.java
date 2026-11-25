package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/personInfolastName")
public class PersonAlertController {

    private final AlertService alertService;

    public PersonAlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get all infos on persons with the same last name.
     *
     * @param lastName the lastName to search
     * @return the list of person with all their infos for a giving lastName
     */
    @GetMapping
    public ResponseEntity<List<PersonInfo>> getPersonsInfosByLastName(@Valid @RequestParam String lastName) {
        List<PersonInfo> personsInfos = alertService.getPersonsInfoByLastName(lastName);
        return ResponseEntity.ok(personsInfos);
    }
}
