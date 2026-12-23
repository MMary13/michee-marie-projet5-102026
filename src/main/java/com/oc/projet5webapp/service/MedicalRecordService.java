package com.oc.projet5webapp.service;


import com.oc.projet5webapp.dto.MedicalRecordRequest;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.MedicalRecordMapper;
import com.oc.projet5webapp.model.MedicalRecord;
import com.oc.projet5webapp.model.Person;
import jakarta.annotation.Nonnull;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class MedicalRecordService {

    private static final Logger logger = LogManager.getLogger(MedicalRecordService.class);

    private final ObjectMapper objectMapper;

    private final MedicalRecordMapper medicalRecordMapper;

    private final Path dataFile;

    public MedicalRecordService(ObjectMapper objectMapper, MedicalRecordMapper medicalRecordMapper,
                                @Value("${app.data-file}") String dataFilePath) {
        this.objectMapper = objectMapper;
        this.medicalRecordMapper = medicalRecordMapper;
        this.dataFile = Path.of(dataFilePath);
    }

    /**
     * Adds a new medical record to the JSON data file.
     * Existing medical records and other JSON properties are preserved.
     *
     * @param medicalRecordRequest the medical record data to add
     * @return the newly created medical record
     * @throws ResourceAlreadyExistsException if a medical record already exists for the specified person
     */
    public MedicalRecord addMedicalRecord(@Nonnull MedicalRecordRequest medicalRecordRequest) {
        logger.debug("Adding a new medical record");
        // read file
        List<MedicalRecord> medicalRecords = readMedicalRecords();
        logger.debug("Retrieved {} existing medical records", medicalRecords.size());

        // add the new medical record
        MedicalRecord medicalRecord = medicalRecordMapper.toMedicalRecord(medicalRecordRequest);

        // check that medical record doesn't already exist
        Optional<MedicalRecord> existingMedicalRecord = findMedicalRecord(medicalRecord.getFirstName(),
                medicalRecord.getLastName(), medicalRecords);

        if (existingMedicalRecord.isPresent()) {
            throw new ResourceAlreadyExistsException("Medical record already exists for: " + medicalRecord.getFirstName() + " "
                    + medicalRecord.getLastName());
        }
        // add new medical record
        medicalRecords.add(medicalRecord);

        // update dataFile
        updateMedicalRecordInNodeFile(medicalRecords);
        logger.debug("Medical record successfully added. Total records: {}", medicalRecords.size());
        return medicalRecord;
    }

    /**
     * Retrieves all medical records stored in the JSON data file.
     *
     * @return the list of all available medical records, or an empty list if none exist
     */
    public List<MedicalRecord> getMedicalRecords() {
        logger.debug("Retrieving all medical records");
        return readMedicalRecords();
    }


    /**
     * Calculates the age of a person based on their birthdate stored in the medical records.
     *
     * @param person         the person whose age is to be calculated
     * @param medicalRecords the list of medical records to search
     * @return an {@link Optional} containing the person's age in years,
     * or an empty {@link Optional} if no matching medical record is found
     */
    public Optional<Integer> getAge(Person person, List<MedicalRecord> medicalRecords) {
        logger.debug("Calculating person's age from medical records");

        return medicalRecords.stream()
                .filter(medRecord ->
                        medRecord.getFirstName().equals(person.getFirstName())
                                && medRecord.getLastName().equals(person.getLastName()))
                .findFirst()
                .map(MedicalRecord::getBirthdate)
                .map(birthdate ->
                        Period.between(birthdate, LocalDate.now()).getYears());
    }

    /**
     * Updates an existing medical record.
     * The person's first name and last name cannot be changed.
     * Only the birthdate, medications, and allergies are updated.
     *
     * @param medicalRecordRequest the medical record containing the updated data
     * @return the updated medical record
     * @throws ResourceNotFoundException if no medical record exists for the specified person
     */
    public MedicalRecord updateMedicalRecord(@Nonnull MedicalRecordRequest medicalRecordRequest) {
        logger.debug("Updating an existing medical record");
        // Read file
        List<MedicalRecord> medicalRecords = readMedicalRecords();
        //Mapping
        MedicalRecord medicalRecord = medicalRecordMapper.toMedicalRecord(medicalRecordRequest);
        // Search for the medical record to update
        MedicalRecord medicalRecordToUpdate = findMedicalRecord(
                medicalRecord.getFirstName(),
                medicalRecord.getLastName(),
                medicalRecords
        ).orElseThrow(() -> new ResourceNotFoundException("Medical record not found for: " + medicalRecord.getFirstName() + " "
                + medicalRecord.getLastName()));
        // Update the medical record in the list
        medicalRecordToUpdate.setBirthdate(medicalRecord.getBirthdate());
        medicalRecordToUpdate.setMedications(medicalRecord.getMedications());
        medicalRecordToUpdate.setAllergies(medicalRecord.getAllergies());
        //Update file
        updateMedicalRecordInNodeFile(medicalRecords);
        logger.debug("Medical record successfully updated");
        return medicalRecordToUpdate;
    }

    /**
     * Deletes the medical record associated with the specified first name and last name.
     *
     * @param firstName the first name identifying the medical record
     * @param lastName  the last name identifying the medical record
     * @throws ResourceNotFoundException if no medical record exists for the specified person
     */
    public void deleteMedicalRecord(@Nonnull String firstName, @Nonnull String lastName) {
        logger.debug("Deleting a medical record");
        // Read file
        List<MedicalRecord> medicalRecords = readMedicalRecords();

        // Search for the medical record
        MedicalRecord medicalRecord = findMedicalRecord(
                firstName,
                lastName,
                medicalRecords
        ).orElseThrow(() -> new ResourceNotFoundException(
                "Medical record not found for: " + firstName + " " + lastName
        ));
        // Remove the medical record
        medicalRecords.remove(medicalRecord);
        //Update file
        updateMedicalRecordInNodeFile(medicalRecords);
        logger.debug("Medical record successfully deleted");
    }

    /**
     * Searches for a medical record matching the specified first name and last name.
     *
     * @param firstName the first name of the person
     * @param lastName  the last name of the person
     * @return an {@link Optional} containing the matching medical record,
     * or an empty {@link Optional} if no matching record is found
     */
    public Optional<MedicalRecord> findMedicalRecord(String firstName, String lastName) {
        List<MedicalRecord> medicalRecords = readMedicalRecords();
        return findMedicalRecord(firstName, lastName, medicalRecords);
    }

    private Optional<MedicalRecord> findMedicalRecord(
            String firstName,
            String lastName, List<MedicalRecord> medicalRecords) {
        logger.debug("Searching for a medical record");
        Optional<MedicalRecord> result = medicalRecords.stream()
                .filter(m -> Objects.equals(m.getFirstName(), firstName)
                        && Objects.equals(m.getLastName(), lastName))
                .findFirst();

        logger.debug("Medical record search completed. Found: {}", result.isPresent());

        return result;
    }

    private List<MedicalRecord> readMedicalRecords() {
        logger.debug("Reading medical records from data file");
        List<MedicalRecord> medicalRecords;

        // read the file and get the medical records node
        JsonNode rootJson = objectMapper.readTree(dataFile.toFile());
        JsonNode medicalRecordsNode = rootJson.get("medicalrecords");
        if (medicalRecordsNode == null || !medicalRecordsNode.isArray()) {
            logger.debug("Medical records node is missing or is not an array");

            return new ArrayList<>();
        }

        // convert to java objects
        medicalRecords = objectMapper.convertValue(
                medicalRecordsNode,
                new TypeReference<>() {
                }
        );
        logger.debug("Successfully read {} medical records", medicalRecords.size());
        return medicalRecords;
    }

    private void updateMedicalRecordInNodeFile(List<MedicalRecord> medicalRecords) {
        logger.debug("Updating medical records in data file");
        File file = dataFile.toFile();
        JsonNode root = objectMapper.readTree(file);
        ObjectNode rootObject = (ObjectNode) root;
        rootObject.set("medicalrecords", objectMapper.valueToTree(medicalRecords));

        // write in file
        objectMapper
                .writerWithDefaultPrettyPrinter()
                .writeValue(file, root);
        logger.debug("Data file successfully updated");
    }
}
