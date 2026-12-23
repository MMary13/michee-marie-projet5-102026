package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.FireResponse;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fire")
public class FireController {

    private static final Logger logger = LogManager.getLogger(FireController.class);
    private final AlertService alertService;

    public FireController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get people living at a given address and the fire station number.
     *
     * @param address the address to search
     * @return a {@link ResponseEntity} containing the people living at this address
     */
    @GetMapping
    public ResponseEntity<FireResponse> getPersonsByAddress(@NotBlank @RequestParam String address) {
        logger.info("GET /fire - Request received");
        FireResponse fireResponse = alertService.getPersons(address);
        logger.info("GET /fire - Successfully returned {} persons for the requested address", fireResponse.getPersons().size());
        return ResponseEntity.ok(fireResponse);
    }
}
