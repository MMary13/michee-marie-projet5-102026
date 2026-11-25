package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.*;
import com.oc.projet5webapp.model.FireStation;
import com.oc.projet5webapp.model.MedicalRecord;
import com.oc.projet5webapp.model.Person;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlertService {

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
     * @return a ChildAlertResponse containing the children info attached to this address,
     * along with a list of adult living there too.
     */
    public ChildAlertResponse getChildrenFromAddress(String address) {

        List<Person> persons = personService.getPersons(address);
        List<MedicalRecord> medicalRecords = medicalRecordService.getMedicalRecords();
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
        return new ChildAlertResponse(childrenInfos, otherHouseMembers);
    }

    /**
     * Get email list of people living in a city.
     *
     * @param city, the city to search on
     * @return an email list.
     */
    public List<String> getCommunityEmails(String city) {

        return personService.getPersonsByCity(city).stream()
                .map(Person::getEmail)
                .toList();
    }

    /**
     * Get phone number list of people covered by a fire station.
     *
     * @param fireStationNumber, the number of the fire station to search
     * @return a phone number list.
     */
    public List<String> getPhoneNumbers(int fireStationNumber) {
        List<String> phoneNumbers = new ArrayList<>();

        List<String> addresses = fireStationService.getStationAddresses(fireStationNumber);
        // get a list of persons for these addresses
        List<Person> persons = addresses.stream()
                .flatMap(address -> personService.getPersons(address).stream())
                .toList();

        for (Person person : persons) {
            phoneNumbers.add(person.getFirstName() + " " + person.getLastName());
        }
        return phoneNumbers;
    }

    /**
     * Get persons list referred to an address and the associated fire station number.
     *
     * @param address, the address to search
     * @return a FireResponse, containing teh fire station number and a list of people associated to this address.
     */
    public FireResponse getPersons(String address) {
        FireResponse fireResponse = new FireResponse();
        Optional<FireStation> fireStation = fireStationService.getFireStation(address);
        if (fireStation.isPresent()) {
            fireResponse.setFireStationNumber(fireResponse.getFireStationNumber());
            List<Person> persons = personService.getPersons(address);
            List<PersonInfo> personInfos = new ArrayList<>();
            for (Person person : persons) {
                PersonInfo personInfo = new PersonInfo();
                personInfo.setFirstName(person.getFirstName());
                personInfo.setLastName(person.getLastName());
                personInfo.setPhone(person.getPhone());
                Optional<MedicalRecord> medicalRecord = medicalRecordService.findMedicalRecord(person.getFirstName(), person.getLastName());
                if (medicalRecord.isPresent()) {
                    int age = Period.between(medicalRecord.get().getBirthdate(), LocalDate.now()).getYears();
                    personInfo.setAge(age);
                    personInfo.setMedicalHistory(new MedicalHistory(medicalRecord.get().getMedications(), medicalRecord.get().getAllergies()));
                }
                personInfos.add(personInfo);
            }
            fireResponse.setPersons(personInfos);
        }
        return fireResponse;
    }

    public Map<String, List<PersonInfo>> getPersonsInfoForFloodAlert(List<Integer> stationsNumbers) {
        // retrieve all addresses concerned by the stations
        Set<String> allAddresses = new HashSet<>();
        for (Integer stationNumber : stationsNumbers) {
            List<String> addresses = fireStationService.getStationAddresses(stationNumber);
            allAddresses.addAll(addresses);
        }

        // retrieve all persons living at these addresses
        List<Person> persons = allAddresses.stream()
                .flatMap(address -> personService.getPersons(address).stream())
                .toList();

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

    public List<PersonInfo> getPersonsInfoByLastName(String lastName) {

        return personService.getPersonsByLastName(lastName).stream()
                .map(this::mapToPersonAllInfo)
                .toList();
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
