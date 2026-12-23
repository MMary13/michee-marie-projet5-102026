package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.constraints.NotEmpty;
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

    /**
     * Retrieves the personal information of residents served by the specified fire stations
     * for a flood alert.
     *
     * @param stations the list of fire station numbers to consider
     * @return a {@link ResponseEntity} containing a map of addresses and the corresponding
     * list of residents' personal information
     */
    @GetMapping
    public ResponseEntity<Map<String, List<PersonInfo>>> getPersonsInfoForFloodAlert(
            @NotEmpty @RequestParam List<Integer> stations) {
        logger.info("GET /flood/stations - Request received");
        Map<String, List<PersonInfo>> response = alertService.getPersonsInfoForFloodAlert(stations);
        logger.info("GET /flood/stations - Successfully returned the infos of {} persons", response.size());
        return ResponseEntity.ok(response);
    }


}
