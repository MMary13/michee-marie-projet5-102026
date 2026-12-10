package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.dto.FireStationResponse;
import com.oc.projet5webapp.model.FireStation;
import com.oc.projet5webapp.service.FireStationService;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/firestation")
public class FireStationController {

    private static final Logger logger = LogManager.getLogger(FireStationController.class);

    private final FireStationService fireStationService;

    public FireStationController(FireStationService fireStationService) {
        this.fireStationService = fireStationService;
    }


    /**
     * Get all persons covered by a fire station, along with the number of adults and children.
     *
     * @param stationNumber the fire station number
     * @return a ResponseEntity containing the persons covered by the station,
     *         the adult count and the child count
     */
    @GetMapping
    public ResponseEntity<FireStationResponse> getPersonsForOneStation(
            @RequestParam int stationNumber) {
        logger.info("GET /firestation - Request received for station number: {}", stationNumber);
        FireStationResponse response = fireStationService.getPersonsForOneStation(stationNumber);
        logger.info("GET /firestation - Successfully returned {} persons", response.getPersons().size());
        return ResponseEntity.ok(response);
    }

    /**
     * Create a new fire station.
     *
     * @param fireStationRequest the fire station to create, provided in the request body
     * @return a ResponseEntity containing the created fire station with HTTP status 200 OK
     */
    @PostMapping
    public ResponseEntity<FireStation> createFireStation(@Valid @RequestBody FireStationRequest fireStationRequest) {

        logger.info("POST /firestation - Request received");
        FireStation newFireStation = fireStationService.addFirestation(fireStationRequest);
        logger.info("POST /firestation - Fire station successfully created");
        return ResponseEntity.ok(newFireStation);
    }



    /**
     * Update the fire station number of an existing fire station.
     *
     * @param fireStationRequest the fire station to update
     * @return a ResponseEntity containing the updated fire station
     *         with HTTP status 200 OK, or an empty response
     *         with HTTP status 404 Not Found if the fire station does not exist
     */
    @PutMapping
    public ResponseEntity<FireStation> updateFireStation(@Valid @RequestBody FireStationRequest fireStationRequest) {
        logger.info("PUT /firestation - Request received");
        Optional<FireStation> updatedFireStation = fireStationService.updateFireStation(fireStationRequest);
        if (updatedFireStation.isEmpty()) {
            logger.info("PUT /firestation - Fire station not found");
            return ResponseEntity.notFound().build();
        }
        logger.info("PUT /firestation - Fire station successfully updated");
        return ResponseEntity.ok(updatedFireStation.get());
    }

    /**
     * Delete a fire station identified by their address and station number.
     *
     * @param address the address of the fire station to delete
     * @param stationNumber the station number of the fire station to delete
     * @return an empty response with HTTP status 204 No Content
     *         if the fire station was deleted, or HTTP status 404 Not Found
     *         if no matching fire station exists
     */
    @DeleteMapping("/{address}/{stationNumber}")
    public ResponseEntity<Void> deleteFireStation(@PathVariable String address, @PathVariable int stationNumber) {
        logger.info("DELETE /firestation - Request received for station number: {}", stationNumber);
        boolean deleted = fireStationService.deleteFireStation(address, stationNumber);
        if (!deleted) {
            logger.info("DELETE /firestation - Fire station not found");
            return ResponseEntity.notFound().build();
        }
        logger.info("DELETE /firestation - Fire station successfully deleted");
        return ResponseEntity.noContent().build();
    }
}
