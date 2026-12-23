package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.PersonMapper;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class PersonService {

    private static final Logger logger = LogManager.getLogger(PersonService.class);

    private final ObjectMapper objectMapper;

    private final PersonMapper personMapper;

    private final Path dataFile;

    public PersonService(ObjectMapper objectMapper, PersonMapper personMapper, @Value("${app.data-file}") String dataFilePath) {
        this.objectMapper = objectMapper;
        this.personMapper = personMapper;
        this.dataFile = Path.of(dataFilePath);
    }

    /**
     * Adds a new person to the JSON data file.
     * Existing persons and other JSON properties are preserved.
     *
     * @param personRequest the personal information of the person to add
     * @return the newly created person
     * @throws ResourceAlreadyExistsException if a person with the same first name and last name already exists
     */
    public Person addPerson(@Nonnull PersonRequest personRequest) {
        logger.debug("Adding a person");
        // read file
        List<Person> persons = readPersons();
        logger.debug("Number of existing persons: {}", persons.size());

        // check if the person doesn't already exist
        boolean alreadyExists = persons.stream()
                .anyMatch(person ->
                        person.getFirstName().equalsIgnoreCase(personRequest.getFirstName())
                                && person.getLastName().equalsIgnoreCase(personRequest.getLastName()));
        if (alreadyExists) {
            throw new ResourceAlreadyExistsException(
                    "Person already exists: " + personRequest.getFirstName() + " " + personRequest.getLastName());
        }

        // add the new person
        Person person = personMapper.toPerson(personRequest);
        persons.add(person);
        // Update file
        updatePersonsNodeInFile(persons);
        logger.debug("Person successfully added. Total persons: {}", persons.size());

        return person;
    }

    /**
     * Retrieves all persons living at the specified address.
     * The address comparison is case-insensitive.
     *
     * @param address the address used to search for persons
     * @return the list of persons living at the specified address,
     * or an empty list if no persons are found
     */
    public List<Person> getPersons(String address) {
        logger.debug("Retrieving persons by address");
        List<Person> persons = readPersons();
        List<Person> result = persons.stream()
                .filter(person -> person.getAddress().equalsIgnoreCase(address))
                .toList();
        logger.debug("Number of persons found: {} for the address: {}", result.size(), address);
        return result;
    }

    /**
     * Retrieves all persons matching the specified last name.
     * The last name comparison is case-insensitive.
     *
     * @param lastName the last name used to search for persons
     * @return the list of matching persons, or an empty list if none are found
     */
    public List<Person> getPersonsByLastName(String lastName) {
        logger.debug("Retrieving persons by last name");
        List<Person> persons = readPersons();
        List<Person> result = persons.stream()
                .filter(person -> person.getLastName().equalsIgnoreCase(lastName))
                .toList();
        logger.debug("Number of persons found: {} for the last name: {}", result.size(), lastName);
        return result;
    }

    /**
     * Retrieves all persons living in the specified city.
     * The city comparison is case-insensitive.
     *
     * @param city the city used to filter persons
     * @return the list of persons living in the specified city,
     * or an empty list if no persons are found
     */
    public List<Person> getPersonsByCity(String city) {
        logger.debug("Retrieving persons by city");
        List<Person> persons = readPersons();
        List<Person> result = persons.stream()
                .filter(person -> person.getCity().equalsIgnoreCase(city))
                .toList();
        logger.debug("Number of persons found: {} for the city: {}", result.size(), city);
        return result;
    }

    /**
     * Updates an existing person's address, city, zip code, phone number, and email.
     * The first name and last name are used to identify the person and remain unchanged.
     *
     * @param personRequest the person containing the updated information
     * @return the updated person
     * @throws ResourceNotFoundException if no person exists with the specified first name and last name
     */
    public Person updatePerson(@Nonnull PersonRequest personRequest) {
        logger.debug("Updating a person");
        // Read file
        List<Person> persons = readPersons();

        // Mapping
        Person person = personMapper.toPerson(personRequest);
        // Search for the person
        Person personToUpdate = findPerson(
                persons,
                person.getFirstName(),
                person.getLastName()
        ).orElseThrow(() -> new ResourceNotFoundException(
                "Person not found: " + person.getFirstName()
                        + " " + person.getLastName()
        ));

        // Update the person in the list
        personToUpdate.setAddress(person.getAddress());
        personToUpdate.setCity(person.getCity());
        personToUpdate.setZip(person.getZip());
        personToUpdate.setPhone(person.getPhone());
        personToUpdate.setEmail(person.getEmail());

        //Update file
        updatePersonsNodeInFile(persons);
        logger.debug("Person successfully updated");
        return personToUpdate;
    }


    /**
     * Deletes a person identified by their first name and last name from the JSON data file.
     *
     * @param firstName the first name identifying the person to delete
     * @param lastName  the last name identifying the person to delete
     * @throws ResourceNotFoundException if no person exists with the specified first name and last name
     */
    public void deletePerson(String firstName, String lastName) {
        logger.debug("Deleting a person");
        // Read file
        List<Person> persons = readPersons();

        // Search for the person
        Person existingPerson = findPerson(persons, firstName, lastName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Person not found: " + firstName + " " + lastName
                ));

        // Remove the person
        persons.remove(existingPerson);
        //Update file
        updatePersonsNodeInFile(persons);
        logger.debug("Person successfully deleted");
    }


    private Optional<Person> findPerson(List<Person> persons, String firstName, String lastName) {

        return persons.stream()
                .filter(p -> Objects.equals(
                        p.getFirstName(), firstName)
                        && Objects.equals(
                        p.getLastName(), lastName))
                .findFirst();
    }


    private List<Person> readPersons() {
        logger.debug("Reading persons from data file");
        List<Person> persons;
        // read the file and get the persons node
        JsonNode rootJson = objectMapper.readTree(dataFile.toFile());
        JsonNode personsNode = rootJson.get("persons");
        if (personsNode == null || !personsNode.isArray()) {
            logger.debug("Persons node is missing or is not an array");
            return new ArrayList<>();
        }

        // convert to java objects
        persons = objectMapper.convertValue(
                personsNode,
                new TypeReference<>() {
                }
        );
        logger.debug("Number of persons read: {}", persons.size());
        return persons;
    }

    private void updatePersonsNodeInFile(List<Person> persons) {
        logger.debug("Updating persons in data file");
        File file = dataFile.toFile();
        JsonNode root = objectMapper.readTree(file);
        ObjectNode rootObject = (ObjectNode) root;
        rootObject.set("persons", objectMapper.valueToTree(persons));

        // write in file
        objectMapper
                .writerWithDefaultPrettyPrinter()
                .writeValue(file, root);
        logger.debug("Persons successfully saved to data file");
    }

}
