package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class TestPersonMapper {

    private PersonMapper personMapper;

    @BeforeEach
    void setUp() {
        personMapper = Mappers.getMapper(PersonMapper.class);
    }

    @Test
    void shouldMapPersonRequestToPerson() {
        // Given
        PersonRequest personRequest = new PersonRequest(
                "John",
                "Doe",
                "10 rue de Paris",
                "Versailles",
                "78000",
                "0612345678",
                "john.doe@email.com"
        );
        // When
        Person person = personMapper.toPerson(personRequest);
        // Then
        assertNotNull(person);
        assertEquals("John", person.getFirstName());
        assertEquals("Doe", person.getLastName());
        assertEquals("10 rue de Paris", person.getAddress());
        assertEquals("Versailles", person.getCity());
        assertEquals("78000", person.getZip());
        assertEquals("0612345678", person.getPhone());
        assertEquals("john.doe@email.com", person.getEmail());
    }

    @Test
    void shouldMapPersonToPersonRequest() {
        // Given
        Person person = new Person(
                "John",
                "Doe",
                "10 rue de Paris",
                "Versailles",
                "78000",
                "0612345678",
                "john.doe@email.com"
        );
        // When
        PersonRequest personRequest = personMapper.toPersonRequest(person);
        // Then
        assertNotNull(personRequest);
        assertEquals("John", personRequest.getFirstName());
        assertEquals("Doe", personRequest.getLastName());
        assertEquals("10 rue de Paris", personRequest.getAddress());
        assertEquals("Versailles", personRequest.getCity());
        assertEquals("78000", personRequest.getZip());
        assertEquals("0612345678", personRequest.getPhone());
        assertEquals("john.doe@email.com", personRequest.getEmail());
    }

    @Test
    void shouldReturnNullWhenPersonRequestIsNull() {
        // When
        Person person = personMapper.toPerson(null);
        // Then
        assertNull(person);
    }

    @Test
    void shouldReturnNullWhenPersonIsNull() {
        // When
        PersonRequest personRequest = personMapper.toPersonRequest(null);
        // Then
        assertNull(personRequest);
    }
}
