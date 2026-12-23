package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.*;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.model.FireStation;
import com.oc.projet5webapp.model.MedicalRecord;
import com.oc.projet5webapp.model.Person;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertService {

    private static final Logger logger = LogManager.getLogger(AlertService.class);

    private final PersonService personService;
    private final MedicalRecordService medicalRecordService;
    private final FireStationService fireStationService;


    public AlertService(PersonService personService, MedicalRecordService medicalRecordService, FireStationService fireStationService) {
        this.personService = personService;
        this.medicalRecordService = medicalRecordService;
        this.fireStationService = fireStationService;
    }

    /**
     * Get all children covered by an address, along with a list of other people attached to this address.
     *
     * @param address the address to search
     * @return a {@link ChildAlertResponse} containing the children info attached to this address,
     * along with a list of adult living there too.
     * @throws ResourceNotFoundException if no residents are found with the specified address
     *
     */
    public ChildAlertResponse getChildrenFromAddress(String address) {
        logger.info("Retrieving children and members of a house");
        List<Person> persons = personService.getPersons(address);
        if (persons.isEmpty()) {
            logger.debug("No persons found for this address");
            throw new ResourceNotFoundException("No persons found for address: " + address);
        }
        List<MedicalRecord> medicalRecords = medicalRecordService.getMedicalRecords();

        logger.debug("Found {} persons at the requested address", persons.size());

        List<ChildInfo> childrenInfos = new ArrayList<>();
        List<String> otherHouseMembers = new ArrayList<>();

        for (Person person : persons) {
            Optional<Integer> age = medicalRecordService.getAge(person, medicalRecords);

            if (age.isPresent() && age.get() <= 18) {

                ChildInfo child = new ChildInfo(
                        person.getFirstName(),
                        person.getLastName(),
                        age.get()
                );
                childrenInfos.add(child);
            } else {
                otherHouseMembers.add(person.getFirstName() + " " + person.getLastName());
            }
        }
        logger.debug("Child alert completed: {} children and {} other household members",
                childrenInfos.size(), otherHouseMembers.size());
        return new ChildAlertResponse(childrenInfos, otherHouseMembers);
    }

    /**
     * Get email list of people living in a city.
     *
     * @param city, the city to search on
     * @return an email list.
     */
    public List<String> getCommunityEmails(String city) {
        logger.info("Retrieving community emails");
        List<String> emails = personService.getPersonsByCity(city).stream()
                .map(Person::getEmail)
                .toList();

        logger.debug("Community email retrieval completed: {} emails found", emails.size());

        return emails;
    }

    /**
     * Get phone number list of people covered by a fire station.
     *
     * @param fireStationNumber, the number of the fire station to search
     * @return a phone number list.
     */
    public List<String> getPhoneNumbers(int fireStationNumber) {
        logger.info("Retrieving phone numbers for fire station {}", fireStationNumber);
        List<String> phoneNumbers = new ArrayList<>();
        List<String> addresses = fireStationService.getStationAddresses(fireStationNumber);

        logger.debug("Found {} addresses covered by fire station {}", addresses.size(), fireStationNumber);

        // get a list of persons for these addresses
        List<Person> persons = addresses.stream()
                .flatMap(address -> personService.getPersons(address).stream())
                .toList();
        if (persons.isEmpty()) {
            logger.debug("No persons found for fire station {}", fireStationNumber);
            throw new ResourceNotFoundException("No persons found for fire station: " + fireStationNumber);
        }
        for (Person person : persons) {
            phoneNumbers.add(person.getPhone());
        }
        logger.debug("Phone number retrieval completed: {} numbers found", phoneNumbers.size());
        return phoneNumbers;
    }

    /**
     * Get persons list referred to an address and the associated fire station number.
     *
     * @param address, the address to search
     * @return a {@link FireResponse}, containing the fire station number and a list of people associated to this address.
     * @throws ResourceNotFoundException if no fire station found with the specified address
     */
    public FireResponse getPersons(String address) {
        logger.info("Retrieving persons and fire station information");
        FireStation fireStation = fireStationService.getFireStation(address)
                .orElseThrow(() -> new ResourceNotFoundException("No fire station found for address: " + address));
        List<Person> persons = personService.getPersons(address);
        logger.debug("Found {} persons at the requested address", persons.size());

        List<PersonInfo> personInfos = new ArrayList<>();
        for (Person person : persons) {
            PersonInfo personInfo = new PersonInfo();
            personInfo.setFirstName(person.getFirstName());
            personInfo.setLastName(person.getLastName());
            personInfo.setPhone(person.getPhone());
            personInfo.setEmail(person.getEmail());
            Optional<MedicalRecord> medicalRecord = medicalRecordService.findMedicalRecord(person.getFirstName(), person.getLastName());
            if (medicalRecord.isPresent()) {
                int age = Period.between(medicalRecord.get().getBirthdate(), LocalDate.now()).getYears();
                personInfo.setAge(age);
                personInfo.setMedicalHistory(new MedicalHistory(medicalRecord.get().getMedications(), medicalRecord.get().getAllergies()));
            } else {
                logger.debug("No medical record found for a person");
            }
            personInfos.add(personInfo);
        }
        FireResponse fireResponse = new FireResponse();
        fireResponse.setFireStationNumber(fireStation.getStation());
        fireResponse.setPersons(personInfos);
        logger.debug("Fire response retrieval completed");
        return fireResponse;
    }

    /**
     * Retrieves the personal and medical information of residents living at addresses
     * covered by the specified fire stations for a flood alert.
     * Groups the results by address.
     *
     * @param stationsNumbers the list of fire station numbers to consider
     * @return a map associating each address with the corresponding list of residents' information
     * @throws ResourceNotFoundException if no residents are found for the specified fire stations
     */
    public Map<String, List<PersonInfo>> getPersonsInfoForFloodAlert(List<Integer> stationsNumbers) {
        logger.info("Retrieving persons for flood alert for {} fire stations", stationsNumbers.size());
        // retrieve all addresses concerned by the stations
        Set<String> allAddresses = new HashSet<>();
        for (Integer stationNumber : stationsNumbers) {
            List<String> addresses = fireStationService.getStationAddresses(stationNumber);
            allAddresses.addAll(addresses);
        }
        logger.debug("Found {} distinct addresses for flood alert", allAddresses.size());

        // retrieve all persons living at these addresses
        List<Person> persons = allAddresses.stream()
                .flatMap(address -> personService.getPersons(address).stream())
                .toList();

        if (persons.isEmpty()) {
            logger.debug("No persons found for the requested fire stations");
            throw new ResourceNotFoundException(
                    "No persons found for fire stations: " + stationsNumbers
            );
        }
        logger.debug("Found {} persons concerned by flood alert", persons.size());

        // group persons by address and map them to PersonInfo
        return persons.stream()
                .collect(Collectors.groupingBy(
                        Person::getAddress,
                        Collectors.mapping(
                                this::mapToPersonInfo,
                                Collectors.toList()
                        )
                ));
    }

    /**
     * Retrieves the complete personal and medical information of residents matching
     * the specified last name.
     *
     * @param lastName the last name used to search for residents
     * @return the list of matching residents' personal and medical information
     * @throws ResourceNotFoundException if no residents are found with the specified last name
     */
    public List<PersonInfo> getPersonsInfoByLastName(String lastName) {
        logger.info("Retrieving persons information by last name");
        List<PersonInfo> personsInfo = personService.getPersonsByLastName(lastName).stream()
                .map(this::mapToPersonAllInfo)
                .toList();
        if (personsInfo.isEmpty()) {
            logger.debug("No persons found for last name: {}", lastName);
            throw new ResourceNotFoundException("No persons found with last name: " + lastName);
        }
        logger.info("Person information retrieval completed: {} persons found", personsInfo.size());
        return personsInfo;
    }

    private PersonInfo mapToPersonInfo(Person person) {
        PersonInfo personInfo = new PersonInfo();
        personInfo.setFirstName(person.getFirstName());
        personInfo.setLastName(person.getLastName());
        personInfo.setPhone(person.getPhone());

        Optional<MedicalRecord> medicalRecordOptional = medicalRecordService.findMedicalRecord(person.getFirstName(), person.getLastName());

        if (medicalRecordOptional.isPresent()) {
            MedicalRecord medicalRecord = medicalRecordOptional.get();
            MedicalHistory medicalHistory = new MedicalHistory(medicalRecord.getMedications(), medicalRecord.getAllergies());
            int age = Period.between(medicalRecord.getBirthdate(), LocalDate.now()).getYears();
            personInfo.setAge(age);
            personInfo.setMedicalHistory(medicalHistory);
        }
        return personInfo;
    }

    private PersonInfo mapToPersonAllInfo(Person person) {
        PersonInfo personInfo = mapToPersonInfo(person);
        personInfo.setEmail(person.getEmail());
        return personInfo;
    }

}
