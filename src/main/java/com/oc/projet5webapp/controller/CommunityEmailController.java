package com.oc.projet5webapp.controller;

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

import java.util.List;

@RestController
@RequestMapping("/communityEmail")

public class CommunityEmailController {

    private static final Logger logger = LogManager.getLogger(CommunityEmailController.class);

    private final AlertService alertService;

    public CommunityEmailController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Retrieves the email addresses of all residents living in the specified city.
     *
     * @param city the name of the city for which to retrieve residents' email addresses
     * @return a {@link ResponseEntity} containing the list of email addresses
     */
    @GetMapping
    public ResponseEntity<List<String>> getCommunityEmails(
            @NotBlank @RequestParam String city) {
        logger.info("GET /communityEmail - Request received");
        List<String> response = alertService.getCommunityEmails(city);
        logger.info("GET /communityEmail - Successfully returned {} addresses", response.size());
        return ResponseEntity.ok(response);
    }
}
