package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.service.AlertService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

    private static final Logger logger = LogManager.getLogger(FloodController.class);
    private final AlertService alertService;

    public FloodController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<Map<String, List<PersonInfo>>> getPersonsInfoForFloodAlert(
            @RequestParam List<Integer> stations) {
        logger.info("GET /flood/stations - Request received");
        Map<String, List<PersonInfo>> response =
                alertService.getPersonsInfoForFloodAlert(stations);
        if(response.isEmpty()) {
            logger.info("GET /flood/stations - No info found for these stations");
            return ResponseEntity.notFound().build();
        }
        logger.info("GET /flood/stations - Successfully returned the infos of {} persons", response.size());
        return ResponseEntity.ok(response);
    }


}
