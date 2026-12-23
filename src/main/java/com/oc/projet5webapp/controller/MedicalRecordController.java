package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.MedicalRecordRequest;
import com.oc.projet5webapp.model.MedicalRecord;
import com.oc.projet5webapp.service.MedicalRecordService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/medicalRecord")
public class MedicalRecordController {

    private static final Logger logger = LogManager.getLogger(MedicalRecordController.class);

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    /**
     * Create a new medical record.
     *
     * @param medicalRecordRequest the medical record to create, provided in the request body
     * @return a {@link ResponseEntity} containing the created medical record with HTTP status 200 OK
     */
    @PostMapping
    public ResponseEntity<MedicalRecord> createMedicalRecord(@Valid @RequestBody MedicalRecordRequest medicalRecordRequest) {
        logger.info("POST /medicalRecord - Request received");
        MedicalRecord newMedicalRecord = medicalRecordService.addMedicalRecord(medicalRecordRequest);
        logger.info("POST /medicalRecord - Medical record successfully created");
        return ResponseEntity.ok(newMedicalRecord);
    }


    /**
     * Update an existing medical record's information.
     * The medical record is identified by the first name and last name of the person's medical record.
     * These fields remain unchanged; only the other supported fields
     * are updated.
     *
     * @param medicalRecordRequest the medical record containing the updated values, provided in the request body
     * @return a {@link ResponseEntity} containing the updated medical record with HTTP status 200 OK
     */
    @PutMapping
    public ResponseEntity<MedicalRecord> updateMedicalRecord(@Valid @RequestBody MedicalRecordRequest medicalRecordRequest) {
        logger.info("PUT /medicalRecord - Request received");
        MedicalRecord updatedMedicalRecord = medicalRecordService.updateMedicalRecord(medicalRecordRequest);
        logger.info("PUT /medicalRecord - Medical record successfully updated");
        return ResponseEntity.ok(updatedMedicalRecord);
    }

    /**
     * Delete a medical record identified by the first name and last name of the person's medical record
     *
     * @param firstName the first name of the person's medical record to delete
     * @param lastName  the last name of the person's medical record to delete
     * @return a {@link ResponseEntity} containing an empty response with HTTP status 204 No Content if the medical record was deleted
     */
    @DeleteMapping("/{firstName}/{lastName}")
    public ResponseEntity<Void> deleteMedicalRecord(@NotBlank @PathVariable String firstName, @NotBlank @PathVariable String lastName) {
        logger.info("DELETE /medicalRecord - Request received");
        medicalRecordService.deleteMedicalRecord(firstName, lastName);
        logger.info("DELETE /medicalRecord - Medical record successfully deleted");
        return ResponseEntity.noContent().build();
    }

}
