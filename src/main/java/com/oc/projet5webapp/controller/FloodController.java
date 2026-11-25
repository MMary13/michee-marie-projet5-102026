package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/flood/stations")
public class FloodController {

    private final AlertService alertService;

    public FloodController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<Map<String, List<PersonInfo>>> getPersonsInfoForFloodAlert(
            @RequestParam List<Integer> stations) {

        Map<String, List<PersonInfo>> response =
                alertService.getPersonsInfoForFloodAlert(stations);

        return ResponseEntity.ok(response);
    }


}
