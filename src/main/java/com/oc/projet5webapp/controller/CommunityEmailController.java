package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.service.AlertService;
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

    @GetMapping
    public ResponseEntity<List<String>> getCommunityEmails(
            @RequestParam String city) {
        logger.info("GET /communityEmail - Request received");
        List<String> response = alertService.getCommunityEmails(city);
        logger.info("GET /communityEmail - Successfully returned {} addresses", response.size());
        if(response.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
