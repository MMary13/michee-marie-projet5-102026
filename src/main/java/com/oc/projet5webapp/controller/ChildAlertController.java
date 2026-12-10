package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.ChildAlertResponse;
import com.oc.projet5webapp.service.AlertService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/childAlert")
public class ChildAlertController {

    private static final Logger logger = LogManager.getLogger(ChildAlertController.class);
    private final AlertService alertService;

    public ChildAlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get children living at a given address and the other members of their house.
     *
     * @param address the address to search
     * @return the children living at this address and their household members
     */
    @GetMapping
    public ResponseEntity<ChildAlertResponse> getChildrenForAddress(@Valid @RequestParam String address) {
        logger.info("GET /childALert - Request received");
        ChildAlertResponse childAlertResponse = alertService.getChildrenFromAddress(address);
        if (null == childAlertResponse) {
            logger.info("GET /childAlert - Address not found");
            return ResponseEntity.notFound().build();
        } else {
            logger.info("GET /childAlert - Successfully returned {} children", childAlertResponse.getChildrenInfo().size());
            return ResponseEntity.ok(childAlertResponse);
        }
    }
}
