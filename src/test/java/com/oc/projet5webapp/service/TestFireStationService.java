package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.FireStationPerson;
import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.dto.FireStationResponse;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.FireStationMapper;
import com.oc.projet5webapp.model.FireStation;
import com.oc.projet5webapp.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestFireStationService {

    @Mock
    private FireStationMapper fireStationMapper;
    @Mock
    private PersonService personService;
    @Mock
    private MedicalRecordService medicalRecordService;
    private ObjectMapper objectMapper;
    private FireStationService fireStationService;

    @TempDir
    Path tempDir;

    private Path dataFile;

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper();
        dataFile = tempDir.resolve("data-test.json");

        try (InputStream input = getClass().getResourceAsStream("/data-test.json")) {
            assertThat(input).isNotNull();
            Files.copy(input, dataFile);
        }

        fireStationService = new FireStationService(
                objectMapper,
                fireStationMapper,
                personService,
                medicalRecordService,
                dataFile.toString()
        );
    }

    @Test
    void should_get_addresses_for_station_number() {
        List<String> addresses = fireStationService.getStationAddresses(3);

        assertThat(addresses).containsExactly("1509 Culver St");
    }

    @Test
    void should_return_empty_list_when_station_number_does_not_exist() {
        List<String> addresses = fireStationService.getStationAddresses(99);

        assertThat(addresses).isEmpty();
    }

    @Test
    void should_get_fire_station_by_address() {
        Optional<FireStation> result = fireStationService.getFireStation("1509 Culver St");

        assertThat(result).isPresent();
        assertThat(result.get().getAddress()).isEqualTo("1509 Culver St");
        assertThat(result.get().getStation()).isEqualTo(3);
    }

    @Test
    void should_return_empty_when_fire_station_does_not_exist() {
        Optional<FireStation> result = fireStationService.getFireStation("Unknown address");

        assertThat(result).isEmpty();
    }

    @Test
    void should_add_fire_station() {
        // given
        FireStationRequest request = new FireStationRequest("50 rue de Paris", 4);
        FireStation fireStation = new FireStation("50 rue de Paris", 4);
        when(fireStationMapper.toFireStation(request)).thenReturn(fireStation);

        // when
        FireStation result = fireStationService.addFirestation(request);

        // then
        assertThat(result).isEqualTo(fireStation);
    }

    @Test
    void should_throw_exception_when_adding_already_existing_fire_station() {
        // given
        FireStationRequest request = new FireStationRequest("1509 Culver St", 3);
        FireStation fireStation = new FireStation("1509 Culver St", 3);
        when(fireStationMapper.toFireStation(request)).thenReturn(fireStation);
        // when
        ResourceAlreadyExistsException actual = assertThrows(ResourceAlreadyExistsException.class, () ->  fireStationService.addFirestation(request));
        // then
        assertThat(actual).hasMessage("Fire station already exists for address: 1509 Culver St and station number: 3");
    }

    @Test
    void should_update_existing_fire_station() {
        // given
        FireStationRequest request = new FireStationRequest("1509 Culver St", 5);
        FireStation fireStation = new FireStation("1509 Culver St", 5);
        when(fireStationMapper.toFireStation(request)).thenReturn(fireStation);

        // when
        FireStation result = fireStationService.updateFireStation(request);

        // then
        assertThat(result.getAddress()).isEqualTo("1509 Culver St");
        assertThat(result.getStation()).isEqualTo(5);
    }

    @Test
    void should_return_exception_when_updating_non_existing_fire_station() {
        // given
        FireStationRequest request = new FireStationRequest("Unknown address", 5);
        FireStation fireStation = new FireStation("Unknown address", 5);
        when(fireStationMapper.toFireStation(request)).thenReturn(fireStation);

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->fireStationService.updateFireStation(request));

        // then
        assertThat(actual).hasMessage("Fire station not found for address: Unknown address");
    }

    @Test
    void should_delete_existing_fire_station() {
        fireStationService.deleteFireStation("1509 Culver St", 3);

        // then
        JsonNode savedData = objectMapper.readTree(dataFile.toFile());
        assertThat(savedData.get("firestations").size()).isEqualTo(2);
        assertThat(savedData.get("firestations").toString()).doesNotContain("1509 Culver St");

    }

    @Test
    void should_return_false_when_deleting_non_existing_fire_station() {
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->fireStationService.deleteFireStation("Unknown address", 99));

        assertThat(actual).hasMessage("Fire station not found for address: Unknown address and station number: 99");
    }

    @Test
    void should_get_persons_and_count_adults_children_and_unknown_ages() {
        // given
        Person adult = new Person("John", "Doe", "1509 Culver St",
                "Culver", "90001", "0600000001", "john@example.com");

        Person child = new Person("Marie", "Smith", "1509 Culver St",
                "Culver", "90001", "0600000002", "marie@example.com");

        Person unknown = new Person("Peter", "Parker", "1509 Culver St",
                "Culver", "90001", "0600000003", "peter@example.com");

        List<Person> persons = List.of(adult, child, unknown);
        List<com.oc.projet5webapp.model.MedicalRecord> medicalRecords =
                List.of();
        when(personService.getPersons("1509 Culver St")).thenReturn(persons);
        when(medicalRecordService.getMedicalRecords()).thenReturn(medicalRecords);
        when(medicalRecordService.getAge(adult, medicalRecords)).thenReturn(Optional.of(35));
        when(medicalRecordService.getAge(child, medicalRecords)).thenReturn(Optional.of(10));
        when(medicalRecordService.getAge(unknown, medicalRecords)).thenReturn(Optional.empty());

        // when
        FireStationResponse response = fireStationService.getPersonsForOneStation(3);

        // then
        assertThat(response.getAdultCount()).isEqualTo(1);
        assertThat(response.getChildCount()).isEqualTo(1);
        assertThat(response.getUnknownCount()).isEqualTo(1);

        List<FireStationPerson> stationPersons = response.getPersons();
        assertThat(stationPersons).hasSize(3);
        assertThat(stationPersons)
                .extracting(FireStationPerson::getFirstName)
                .containsExactly("John", "Marie", "Peter");

        verify(personService).getPersons("1509 Culver St");
        verify(medicalRecordService).getMedicalRecords();
    }

    @Test
    void should_return_empty_person_list_when_station_has_no_persons() {
        // given
        when(personService.getPersons("1509 Culver St")).thenReturn(List.of());
        when(medicalRecordService.getMedicalRecords()).thenReturn(List.of());

        // when
        FireStationResponse response = fireStationService.getPersonsForOneStation(3);

        assertThat(response.getPersons()).isEmpty();
        assertThat(response.getAdultCount()).isZero();
        assertThat(response.getChildCount()).isZero();
        assertThat(response.getUnknownCount()).isZero();
    }
}
