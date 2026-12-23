package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.ChildAlertResponse;
import com.oc.projet5webapp.dto.FireResponse;
import com.oc.projet5webapp.dto.PersonInfo;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.model.FireStation;
import com.oc.projet5webapp.model.MedicalRecord;
import com.oc.projet5webapp.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestAlertService {

    @Mock
    private PersonService personService;
    @Mock
    private MedicalRecordService medicalRecordService;
    @Mock
    private FireStationService fireStationService;
    private AlertService alertService;

    @BeforeEach
    void setUp() {
        alertService = new AlertService(
                personService,
                medicalRecordService,
                fireStationService
        );
    }

    @Test
    void should_get_children_and_other_house_members_from_address() {
        // given
        String address = "10 rue de Paris";
        Person child = new Person("Marie", "Smith", address,"Paris",
                "75000", "0600000001", "marie@example.com");
        Person adult = new Person("John", "Doe", address,"Paris",
                "75000", "0600000002", "john@example.com");
        Person unknown = new Person(
                "Peter", "Parker", address,"Paris",
                "75000", "0600000003", "peter@example.com"
        );

        List<Person> persons = List.of(child, adult, unknown);
        List<MedicalRecord> medicalRecords = List.of();
        when(personService.getPersons(address)).thenReturn(persons);
        when(medicalRecordService.getMedicalRecords()).thenReturn(medicalRecords);
        when(medicalRecordService.getAge(child, medicalRecords)).thenReturn(Optional.of(10));
        when(medicalRecordService.getAge(adult, medicalRecords)).thenReturn(Optional.of(35));
        when(medicalRecordService.getAge(unknown, medicalRecords)).thenReturn(Optional.empty());

        // when
        ChildAlertResponse response = alertService.getChildrenFromAddress(address);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getChildrenInfo()).hasSize(1);
        assertThat(response.getChildrenInfo().getFirst().getFirstName()).isEqualTo("Marie");
        assertThat(response.getChildrenInfo().getFirst().getLastName()).isEqualTo("Smith");
        assertThat(response.getChildrenInfo().getFirst().getAge()).isEqualTo(10);
        assertThat(response.getOtherHouseMembers()).containsExactly("John Doe", "Peter Parker");

        verify(personService).getPersons(address);
        verify(medicalRecordService).getMedicalRecords();
    }

    @Test
    void should_throw_exception_when_no_person_is_found_at_address() {
        // given
        String address = "Unknown address";
        when(personService.getPersons(address)).thenReturn(List.of());

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()-> alertService.getChildrenFromAddress(address));

        // then
        assertThat(actual).hasMessage("No persons found for address: Unknown address");
    }

    @Test
    void should_return_empty_children_when_no_person_is_a_child() {
        // given
        String address = "10 rue de Paris";
        Person adult = new Person("John", "Doe", address, "Paris", "75000",
                "0600000001", "john@example.com");
        List<Person> persons = List.of(adult);
        List<MedicalRecord> medicalRecords = List.of();

        when(personService.getPersons(address)).thenReturn(persons);
        when(medicalRecordService.getMedicalRecords()).thenReturn(medicalRecords);
        when(medicalRecordService.getAge(adult, medicalRecords)).thenReturn(Optional.of(35));

        // when
        ChildAlertResponse response = alertService.getChildrenFromAddress(address);

        // then
        assertThat(response.getChildrenInfo()).isEmpty();
        assertThat(response.getOtherHouseMembers()).containsExactly("John Doe");
    }

    @Test
    void should_get_emails_for_people_living_in_city() {
        // given
        String city = "Paris";
        List<Person> persons = List.of(
                new Person("John", "Doe", "10 rue de Paris","Paris",
                        "75000", "0600000001", "john@example.com"),
                new Person("Marie", "Smith", "20 rue de Paris","Paris",
                        "75000", "0600000002", "marie@example.com")
        );
        when(personService.getPersonsByCity(city)).thenReturn(persons);

        // when
        List<String> emails = alertService.getCommunityEmails(city);

        // then
        assertThat(emails).containsExactly("john@example.com", "marie@example.com");
        verify(personService).getPersonsByCity(city);
    }

    @Test
    void should_return_empty_email_list_when_no_person_is_found_in_city() {
        // given
        String city = "Unknown city";
        when(personService.getPersonsByCity(city)).thenReturn(List.of());

        // when
        List<String> emails = alertService.getCommunityEmails(city);

        // then
        assertThat(emails).isEmpty();
    }

    @Test
    void should_get_phone_numbers_for_fire_station() {
        // given
        int stationNumber = 3;
        when(fireStationService.getStationAddresses(stationNumber)).thenReturn(List.of("10 rue de Paris", "20 rue de Paris"));
        when(personService.getPersons("10 rue de Paris")).thenReturn(List.of(
                        new Person("John", "Doe", "10 rue de Paris", "Paris", "75000",
                                "0600000001", "john@example.com")
                ));
        when(personService.getPersons("20 rue de Paris")).thenReturn(List.of(
                        new Person("Marie", "Smith", "20 rue de Paris", "Paris", "75000",
                                "0600000002", "marie@example.com")
                ));

        // when
        List<String> phoneNumbers = alertService.getPhoneNumbers(stationNumber);

        // then
        assertThat(phoneNumbers).containsExactly("0600000001", "0600000002");
        verify(fireStationService).getStationAddresses(stationNumber);
        verify(personService).getPersons("10 rue de Paris");
        verify(personService).getPersons("20 rue de Paris");
    }

    @Test
    void should_throw_exception_when_station_not_found() {
        // given
        int stationNumber = 99;
        when(fireStationService.getStationAddresses(stationNumber)).thenReturn(List.of());

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->alertService.getPhoneNumbers(stationNumber));

        // then
        assertThat(actual).hasMessage("No persons found for fire station: " + stationNumber);
    }

    @Test
    void should_get_persons_and_medical_information_for_address() {
        // given
        String address = "10 rue de Paris";
        Person person = new Person("John", "Doe", address,"Paris", "75000",
                "0600000001", "john@example.com");
        LocalDate birthdate = LocalDate.now().minusYears(35);
        MedicalRecord medicalRecord = new MedicalRecord("John", "Doe", birthdate,
                List.of("medication1:100mg"), List.of("allergy1"));
        FireStation fireStation = new FireStation(address, 3);

        when(fireStationService.getFireStation(address)).thenReturn(Optional.of(fireStation));
        when(personService.getPersons(address)).thenReturn(List.of(person));
        when(medicalRecordService.findMedicalRecord("John", "Doe")).thenReturn(Optional.of(medicalRecord));

        // when
        FireResponse response = alertService.getPersons(address);

        // then
        assertThat(response.getFireStationNumber()).isEqualTo(3);
        assertThat(response.getPersons()).hasSize(1);

        PersonInfo personInfo = response.getPersons().getFirst();
        assertThat(personInfo.getFirstName()).isEqualTo("John");
        assertThat(personInfo.getLastName()).isEqualTo("Doe");
        assertThat(personInfo.getPhone()).isEqualTo("0600000001");
        assertThat(personInfo.getAge()).isEqualTo(35);
        assertThat(personInfo.getMedicalHistory().getMedications()).containsExactly("medication1:100mg");
        assertThat(personInfo.getMedicalHistory().getAllergies()).containsExactly("allergy1");

        verify(fireStationService).getFireStation(address);
        verify(personService).getPersons(address);
        verify(medicalRecordService).findMedicalRecord("John", "Doe");
    }

    @Test
    void should_return_person_without_medical_information_when_record_does_not_exist() {
        // given
        String address = "10 rue de Paris";
        Person person = new Person("John", "Doe", address, "Paris", "75000",
                "0600000001", "john@example.com");
        when(fireStationService.getFireStation(address)).thenReturn(Optional.of(new FireStation(address, 3)));
        when(personService.getPersons(address)).thenReturn(List.of(person));
        when(medicalRecordService.findMedicalRecord("John", "Doe")).thenReturn(Optional.empty());

        // when
        FireResponse response = alertService.getPersons(address);

        assertThat(response.getFireStationNumber()).isEqualTo(3);
        assertThat(response.getPersons()).hasSize(1);
        PersonInfo personInfo = response.getPersons().getFirst();
        assertThat(personInfo.getFirstName()).isEqualTo("John");
        assertThat(personInfo.getLastName()).isEqualTo("Doe");
        assertThat(personInfo.getAge()).isNull();
        assertThat(personInfo.getMedicalHistory()).isNull();
    }

    @Test
    void should_throw_exception_when_fire_station_does_not_exist() {
        // given
        String address = "Unknown address";
        when(fireStationService.getFireStation(address)).thenReturn(Optional.empty());

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->alertService.getPersons(address));

        // then
        assertThat(actual).hasMessage("No fire station found for address: Unknown address");
    }

    @Test
    void should_get_persons_grouped_by_address_for_flood_alert() {
        // given
        Person person1 = new Person("John", "Doe", "10 rue de Paris", "Paris",
                "75000", "0600000001", "john@example.com");
        Person person2 = new Person("Marie", "Smith", "20 rue de Paris", "Paris","75000",
                "0600000002", "marie@example.com");
        List<Integer> stations = List.of(1, 2);
        when(fireStationService.getStationAddresses(1)).thenReturn(List.of("10 rue de Paris"));
        when(fireStationService.getStationAddresses(2)).thenReturn(List.of("10 rue de Paris", "20 rue de Paris"));
        when(personService.getPersons("10 rue de Paris")).thenReturn(List.of(person1));
        when(personService.getPersons("20 rue de Paris")).thenReturn(List.of(person2));
        when(medicalRecordService.findMedicalRecord("John", "Doe")).thenReturn(Optional.empty());
        when(medicalRecordService.findMedicalRecord("Marie", "Smith")).thenReturn(Optional.empty());

        // when
        Map<String, List<PersonInfo>> result = alertService.getPersonsInfoForFloodAlert(stations);

        // then
        assertThat(result).hasSize(2);
        assertThat(result).containsKeys("10 rue de Paris", "20 rue de Paris");
        assertThat(result.get("10 rue de Paris")).hasSize(1);
        assertThat(result.get("10 rue de Paris").getFirst().getFirstName()).isEqualTo("John");
        assertThat(result.get("20 rue de Paris")).hasSize(1);
        assertThat(result.get("20 rue de Paris").getFirst().getFirstName()).isEqualTo("Marie");

        // The address shared by both stations must only be processed once.
        verify(personService, times(1)).getPersons("10 rue de Paris");
        verify(personService, times(1)).getPersons("20 rue de Paris");
    }

    @Test
    void should_throw_exception_when_no_address_is_covered_by_stations() {
        // given
        List<Integer> stations = List.of(99);
        when(fireStationService.getStationAddresses(99)).thenReturn(List.of());

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->alertService.getPersonsInfoForFloodAlert(stations));

        assertThat(actual).hasMessage("No persons found for fire stations: [99]");
    }

    @Test
    void should_get_persons_information_by_last_name() {
        // given
        String lastName = "Doe";
        Person person = new Person("John", lastName, "10 rue de Paris", "Paris", "75000",
                "0600000001", "john@example.com");
        MedicalRecord medicalRecord = new MedicalRecord("John", lastName,
                LocalDate.now().minusYears(35), List.of("medication1:100mg"),
                List.of("allergy1"));
        when(personService.getPersonsByLastName(lastName)).thenReturn(List.of(person));
        when(medicalRecordService.findMedicalRecord("John", lastName)).thenReturn(Optional.of(medicalRecord));

        // when
        List<PersonInfo> result = alertService.getPersonsInfoByLastName(lastName);

        // then
        assertThat(result).hasSize(1);
        PersonInfo personInfo = result.getFirst();
        assertThat(personInfo.getFirstName()).isEqualTo("John");
        assertThat(personInfo.getLastName()).isEqualTo("Doe");
        assertThat(personInfo.getPhone()).isEqualTo("0600000001");
        assertThat(personInfo.getEmail()).isEqualTo("john@example.com");
        assertThat(personInfo.getAge()).isEqualTo(35);
        assertThat(personInfo.getMedicalHistory()).isNotNull();
    }

    @Test
    void should_throw_exception_when_last_name_does_not_exist() {
        // given
        String lastName = "Unknown";
        when(personService.getPersonsByLastName(lastName)).thenReturn(List.of());

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->alertService.getPersonsInfoByLastName(lastName));

        // then
        assertThat(actual).hasMessage("No persons found with last name: Unknown");
    }

}
