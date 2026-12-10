package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/personInfolastName")
public class PersonAlertController {

    private static final Logger logger = LogManager.getLogger(PersonAlertController.class);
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
        logger.info("GET /personInfolastName - Request received");
        List<PersonInfo> personsInfos = alertService.getPersonsInfoByLastName(lastName);
        if(personsInfos.isEmpty()) {
            logger.info("GET /personInfolastName - No persons infos to retrieve for the concerned last name");
            return ResponseEntity.notFound().build();
        }
        logger.info("GET /personInfolastName - Successfully returned the info of {} persons for the concerned last name", personsInfos.size());
        return ResponseEntity.ok(personsInfos);
    }
}
