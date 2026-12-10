package com.oc.projet5webapp.controller;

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
@RequestMapping("/phoneAlert")
public class PhoneAlertController {

    private static final Logger logger = LogManager.getLogger(PhoneAlertController.class);
    private final AlertService alertService;

    public PhoneAlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get children living at a given address and the other members of their house.
     *
     * @param fireStation the number of the fire station to search
     * @return a phone number list of people covered by the fire station
     */
    @GetMapping
    public ResponseEntity<List<String>> getPhoneNumbersByFireStation(@Valid @RequestParam int fireStation) {
        logger.info("GET /phoneAlert - Request received");
        List<String> phoneNumbers = alertService.getPhoneNumbers(fireStation);
        if (phoneNumbers.isEmpty()) {
            logger.info("GET /phoneAlert - No phone number found for the requested fire station");
            return ResponseEntity.notFound().build();
        } else {
            logger.info("GET /phoneAlert - Successfully returned {} phone numbers for this fire station", phoneNumbers.size());
            return ResponseEntity.ok(phoneNumbers);
        }
    }
}
