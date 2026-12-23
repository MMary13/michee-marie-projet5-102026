package com.oc.projet5webapp.controller;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.model.Person;
import com.oc.projet5webapp.service.PersonService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/person")
public class PersonController {

    private static final Logger logger = LogManager.getLogger(PersonController.class);

    private final PersonService personService;

    /**
     * Creates a controller for managing persons.
     *
     * @param personService the service responsible for person operations
     */
    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    /**
     * Create a new person.
     *
     * @param person the person to create, provided in the request body
     * @return a {@link ResponseEntity} containing the created person with HTTP status 200 OK
     */
    @PostMapping
    public ResponseEntity<Person> createPerson(@Valid @RequestBody PersonRequest person) {
        logger.info("POST /person - Request received");
        Person newPerson = personService.addPerson(person);
        logger.info("POST /person - Person successfully created");
        return ResponseEntity.ok(newPerson);
    }


    /**
     * Update an existing person's information.
     * The person is identified by their first name and last name.
     * These fields remain unchanged; only the other supported fields
     * are updated.
     *
     * @param person the person containing the identifying information
     *               and the updated values, provided in the request body
     * @return a {@link ResponseEntity} containing the updated person with HTTP status 200 OK
     */
    @PutMapping
    public ResponseEntity<Person> updatePerson(@Valid @RequestBody PersonRequest person) {
        logger.info("PUT /person - Request received");
        Person updatedPerson = personService.updatePerson(person);
        logger.info("PUT /person - Person successfully updated");
        return ResponseEntity.ok(updatedPerson);
    }

    /**
     * Delete a person identified by their first name and last name.
     *
     * @param firstName the first name of the person to delete
     * @param lastName  the last name of the person to delete
     * @return a {@link ResponseEntity} containing an empty response with HTTP status 204 No Content if the person was deleted
     */
    @DeleteMapping("/{firstName}/{lastName}")
    public ResponseEntity<Void> deletePerson(@NotBlank @PathVariable String firstName, @NotBlank @PathVariable String lastName) {
        logger.info("DELETE /person - Request received");
        personService.deletePerson(firstName, lastName);
        logger.info("DELETE /person - Person successfully deleted");
        return ResponseEntity.noContent().build();
    }
}
