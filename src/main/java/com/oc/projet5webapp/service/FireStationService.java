package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.FireStationPerson;
import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.dto.FireStationResponse;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.FireStationMapper;
import com.oc.projet5webapp.model.FireStation;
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
import java.util.*;

@Service
public class FireStationService {

    private static final Logger logger = LogManager.getLogger(FireStationService.class);

    private final ObjectMapper objectMapper;
    private final FireStationMapper fireStationMapper;
    private final PersonService personService;
    private final MedicalRecordService medicalRecordService;
    private final Path dataFile;


    public FireStationService(ObjectMapper objectMapper, FireStationMapper fireStationMapper,
                              PersonService personService,
                              MedicalRecordService medicalRecordService,
                              @Value("${app.data-file}") String dataFilePath) {

        this.objectMapper = objectMapper;
        this.fireStationMapper = fireStationMapper;
        this.personService = personService;
        this.medicalRecordService = medicalRecordService;
        this.dataFile = Path.of(dataFilePath);
    }

    /**
     * Get all persons covered by a fire station, along with the number of adults and children.
     *
     * @param stationNumber the fire station number
     * @return a {@link FireStationResponse} containing the persons covered by the station,
     * the adult count and the child count
     */
    public FireStationResponse getPersonsForOneStation(int stationNumber) {
        logger.debug("Retrieving persons covered by fire station {}", stationNumber);

        // get the addresses from the station number
        List<String> addresses = getStationAddresses(stationNumber);

        // get a list of persons for these addresses
        List<Person> persons = addresses.stream()
                .flatMap(address -> personService.getPersons(address).stream())
                .toList();
        logger.debug("Retrieved {} persons covered by the fire station", persons.size());


        // get all medical records
        List<MedicalRecord> medicalRecords = medicalRecordService.getMedicalRecords();
        List<FireStationPerson> stationPersons = new ArrayList<>();
        logger.debug("Retrieved {} medical records for age calculation", medicalRecords.size());

        int unknownCount = 0;
        int adultCount = 0;
        int childCount = 0;

        for (Person person : persons) {

            stationPersons.add(new FireStationPerson(
                    person.getFirstName(),
                    person.getLastName(),
                    person.getAddress(),
                    person.getPhone()
            ));

            Optional<Integer> age = medicalRecordService.getAge(person, medicalRecords);

            if (age.isEmpty()) {
                unknownCount++;
            } else if (age.get() <= 18) {
                childCount++;
            } else {
                adultCount++;
            }
        }
        logger.debug("Age classification completed - Adults: {}, Children: {}, Unknown: {}", adultCount, childCount, unknownCount);
        return new FireStationResponse(stationPersons, adultCount, childCount, unknownCount);
    }

    /**
     * Adds a fire station to the JSON data file.
     * Existing fire stations and other JSON properties are preserved.
     *
     * @param fireStationRequest the fire station to add
     * @return the added fire station
     * @throws ResourceAlreadyExistsException if fire station already exists
     */
    public FireStation addFirestation(@Nonnull FireStationRequest fireStationRequest) {
        logger.debug("Adding a new fire station");
        // read file
        List<FireStation> fireStations = readFireStations();
        logger.debug("Retrieved {} existing fire stations", fireStations.size());

        // add the fire station
        FireStation fireStation = fireStationMapper.toFireStation(fireStationRequest);
        // check if fire station already exists
        boolean alreadyExists = fireStations.stream()
                .anyMatch(existing ->
                        Objects.equals(existing.getAddress(), fireStation.getAddress())
                                && Objects.equals(existing.getStation(), fireStation.getStation()));

        if (alreadyExists) {
            throw new ResourceAlreadyExistsException("Fire station already exists for address: "
                    + fireStation.getAddress() + " and station number: " + fireStation.getStation());
        }
        // add new fire station
        fireStations.add(fireStation);
        // update dataFile
        updateFireStationInNodeFile(fireStations);
        logger.debug("Fire station successfully added. Total stations: {}", fireStations.size());
        return fireStation;
    }

    /**
     * Updates an existing fire station's number station
     *
     * @param fireStationRequest the fire station containing the updated number station
     * @return the updated fire station
     * @throws ResourceNotFoundException if no fire station found with the specified address and station number
     */
    public FireStation updateFireStation(@Nonnull FireStationRequest fireStationRequest) {
        logger.debug("Updating an existing fire station");
        // Read file
        List<FireStation> fireStations = readFireStations();

        // Mapping
        FireStation fireStation = fireStationMapper.toFireStation(fireStationRequest);
        // Search for the fire station
        FireStation fireStationToUpdate = fireStations.stream()
                .filter(existing -> Objects.equals(
                        existing.getAddress(), fireStation.getAddress()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fire station not found for address: " + fireStation.getAddress()
                ));
        // Update the fire station in the list
        fireStationToUpdate.setStation(fireStation.getStation());
        //Update file
        updateFireStationInNodeFile(fireStations);
        logger.debug("Fire station successfully updated");

        return fireStationToUpdate;
    }

    /**
     * Deletes a fire station identified by its address and station number.
     *
     * @param address       the address of the fire station to delete
     * @param stationNumber the station number of the fire station to delete
     * @throws ResourceNotFoundException if no fire station found with the specified address and station number
     */
    public void deleteFireStation(String address, int stationNumber) {
        logger.debug("Deleting fire station with station number: {}", stationNumber);
        // Read file
        List<FireStation> fireStations = readFireStations();
        // Search for the fire station
        FireStation fireStation = findFireStation(fireStations, address, stationNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fire station not found for address: " + address
                                + " and station number: " + stationNumber)
                );
        // Remove the fire station
        fireStations.remove(fireStation);
        //Update file
        updateFireStationInNodeFile(fireStations);
        logger.debug("Fire station successfully deleted");
    }

    /**
     * Retrieves all distinct addresses associated with the specified fire station.
     *
     * @param stationNumber the fire station number used to retrieve associated addresses
     * @return the list of distinct addresses covered by the specified fire station,
     * or an empty list if no addresses are found
     */
    public List<String> getStationAddresses(int stationNumber) {
        logger.debug("Retrieving addresses for fire station {}", stationNumber);
        List<FireStation> fireStations = readFireStations();

        List<String> addresses = fireStations.stream()
                .filter(f -> Objects.equals(f.getStation(), stationNumber))
                .map(FireStation::getAddress)
                .distinct()
                .toList();
        logger.debug("Found {} distinct addresses for fire station {}", addresses.size(), stationNumber);

        return addresses;
    }

    /**
     * Retrieves the fire station associated with the specified address.
     *
     * @param address the address used to search for a fire station
     * @return an {@link Optional} containing the matching fire station,
     * or an empty {@link Optional} if no fire station is found
     */
    public Optional<FireStation> getFireStation(String address) {
        logger.debug("Searching for fire station by address");
        List<FireStation> fireStations = readFireStations();

        Optional<FireStation> fireStation = fireStations.stream()
                .filter(f -> Objects.equals(f.getAddress(), address))
                .findFirst();
        logger.debug("Fire station search completed. Found: {}", fireStation.isPresent());

        return fireStation;
    }

    private Optional<FireStation> findFireStation(
            List<FireStation> fireStations,
            String address,
            int station) {
        logger.debug("Searching for a fire station");

        return fireStations.stream()
                .filter(f -> Objects.equals(
                        f.getAddress(), address)
                        && Objects.equals(
                        f.getStation(), station))
                .findFirst();
    }

    private List<FireStation> readFireStations() {
        logger.debug("Reading fire stations from data file");
        List<FireStation> fireStations;

        // read the file and get the fire stations node
        JsonNode rootJson = objectMapper.readTree(dataFile.toFile());
        JsonNode fireStationsNode = rootJson.get("firestations");
        if (fireStationsNode == null || !fireStationsNode.isArray()) {
            logger.debug("Fire stations node is missing or is not an array");
            return new ArrayList<>();
        }

        // convert to java objects
        fireStations = objectMapper.convertValue(
                fireStationsNode,
                new TypeReference<>() {
                }
        );
        logger.debug("Successfully read {} fire stations", fireStations.size());
        return fireStations;
    }

    private void updateFireStationInNodeFile(List<FireStation> fireStations) {
        logger.debug("Updating fire stations in data file");
        File file = dataFile.toFile();
        JsonNode root = objectMapper.readTree(file);
        ObjectNode rootObject = (ObjectNode) root;
        rootObject.set("firestations", objectMapper.valueToTree(fireStations));

        // write in file
        objectMapper
                .writerWithDefaultPrettyPrinter()
                .writeValue(file, root);
        logger.debug("Data file successfully updated");
    }

}
