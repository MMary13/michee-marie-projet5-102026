package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.PersonMapper;
import com.oc.projet5webapp.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TestPersonService {

    @TempDir
    Path tempDir;

    private ObjectMapper objectMapper;
    private PersonMapper personMapper;
    private PersonService personService;
    private Path dataFile;

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper();
        personMapper = mock(PersonMapper.class);

        dataFile = tempDir.resolve("data-test.json");
        // Copy test resource into temporary directory
        try (InputStream inputStream = getClass()
                .getResourceAsStream("/data-test.json")) {

            assertThat(inputStream).isNotNull();
            Files.copy(inputStream, dataFile);
        }

        personService = new PersonService(
                objectMapper,
                personMapper,
                dataFile.toString()
        );
    }


    @Test
    void should_add_person() {
        // given
        PersonRequest request = mock(PersonRequest.class);
        Person newPerson = new Person(
                "Alice", "Smith", "30 rue de Paris",
                "Paris", "75002", "0600000004", "alice.smith@gmail.com");
        when(personMapper.toPerson(request)).thenReturn(newPerson);

        // when
        Person result = personService.addPerson(request);

        // then
        assertThat(result).isEqualTo(newPerson);
        verify(personMapper).toPerson(request);
    }

    @Test
    void should_throw_exception_when_adding_already_existing_person() {
        PersonRequest request = new PersonRequest(
                "Marie", "Smith", "30 rue de Paris",
                "Paris", "75002", "0600000004", "alice.smith@gmail.com");

        ResourceAlreadyExistsException actual = assertThrows(ResourceAlreadyExistsException.class, () -> personService.addPerson(request));

        assertThat(actual).hasMessage("Person already exists: Marie Smith");
        verifyNoInteractions(personMapper);
    }

    @Test
    void should_get_persons_by_address() {
        List<Person> result = personService.getPersons("10 RUE DE PARIS");

        assertThat(result).hasSize(1);
        assertThat(result)
                .extracting(Person::getFirstName)
                .containsExactlyInAnyOrder("Marie");
    }

    @Test
    void should_return_empty_list_when_address_not_found() {
        List<Person> result = personService.getPersons("Unknown address");

        assertThat(result).isEmpty();
    }


    @Test
    void should_get_persons_by_last_name() {
        List<Person> result = personService.getPersonsByLastName("DOE");

        assertThat(result).hasSize(1);
        assertThat(result)
                .extracting(Person::getFirstName)
                .containsExactlyInAnyOrder("John");
    }

    @Test
    void should_return_empty_list_when_last_name_not_found() {
        List<Person> result = personService.getPersonsByLastName("Unknown");

        assertThat(result).isEmpty();
    }


    @Test
    void should_get_persons_by_city() {
        List<Person> result = personService.getPersonsByCity("PARIS");

        assertThat(result).hasSize(1);
        assertThat(result)
                .extracting(Person::getFirstName)
                .containsExactlyInAnyOrder("John");
    }

    @Test
    void should_return_empty_list_when_city_not_found() {
        List<Person> result = personService.getPersonsByCity("Unknown");

        assertThat(result).isEmpty();
    }

    @Test
    void should_update_existing_person() {
        // given
        PersonRequest request = mock(PersonRequest.class);
        Person updatedPerson = new Person(
                "John", "Doe", "50 rue de Paris",
                "Marseille", "13001", "0611111111","john.doe@gmail.com");
        when(personMapper.toPerson(request)).thenReturn(updatedPerson);

        // when
        Person result = personService.updatePerson(request);

        // then
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getAddress()).isEqualTo("50 rue de Paris");
        assertThat(result.getCity()).isEqualTo("Marseille");
        assertThat(result.getZip()).isEqualTo("13001");
        assertThat(result.getPhone()).isEqualTo("0611111111");
        assertThat(result.getEmail()).isEqualTo("john.doe@gmail.com");
    }

    @Test
    void should_throw_notFound_exception_when_updating_non_existing_person() throws IOException {
        // given
        PersonRequest request = mock(PersonRequest.class);
        Person unknownPerson = new Person(
                "Unknown", "Person", "30 rue de Paris",
                "Paris", "75002", "0600000004", "unknown@gmail.com");
        when(personMapper.toPerson(request)).thenReturn(unknownPerson);
        String originalContent = Files.readString(dataFile);

        // when
        ResourceNotFoundException exception =assertThrows(ResourceNotFoundException.class, ()-> personService.updatePerson(request));

        // then
        assertThat(exception.getMessage()).isEqualTo("Person not found: Unknown Person");
        // File must remain unchanged
        assertThat(Files.readString(dataFile)).isEqualTo(originalContent);
    }

    @Test
    void should_delete_existing_person() {
        // when
        personService.deletePerson("John", "Doe");

        // then
        JsonNode savedData = objectMapper.readTree(dataFile.toFile());
        assertThat(savedData.get("persons").size()).isEqualTo(1);
        assertThat(savedData.get("persons").toString()).doesNotContain("John");

    }

    @Test
    void should_throw_notFound_exception_when_deleting_non_existing_person() throws IOException {
        // given
        String originalContent = Files.readString(dataFile);

        // when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, ()-> personService.deletePerson("Unknown", "Person"));

        // then
        assertThat(exception).hasMessage("Person not found: Unknown Person");
        // File must remain unchanged
        assertThat(Files.readString(dataFile)).isEqualTo(originalContent);
    }
}
