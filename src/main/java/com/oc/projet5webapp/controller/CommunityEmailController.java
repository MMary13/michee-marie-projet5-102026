package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/communityEmail?city")

public class CommunityEmailController {

    private final AlertService alertService;

    public CommunityEmailController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<List<String>> getCommunityEmails(
            @RequestParam String city) {

        List<String> response = alertService.getCommunityEmails(city);

        return ResponseEntity.ok(response);
    }
}
