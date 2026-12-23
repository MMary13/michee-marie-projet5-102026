package com.oc.projet5webapp.service;

import com.oc.projet5webapp.dto.MedicalRecordRequest;
import com.oc.projet5webapp.exception.ResourceAlreadyExistsException;
import com.oc.projet5webapp.exception.ResourceNotFoundException;
import com.oc.projet5webapp.mappers.MedicalRecordMapper;
import com.oc.projet5webapp.model.MedicalRecord;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TestMedicalRecordService {

    @TempDir
    Path tempDir;

    private ObjectMapper objectMapper;
    private MedicalRecordMapper medicalRecordMapper;
    private MedicalRecordService medicalRecordService;
    private Path dataFile;

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper();
        medicalRecordMapper = mock(MedicalRecordMapper.class);

        dataFile = tempDir.resolve("data-test.json");

        // Copy test resource into temporary directory
        try (InputStream inputStream = getClass()
                .getResourceAsStream("/data-test.json")) {

            assertThat(inputStream).isNotNull();
            Files.copy(inputStream, dataFile);
        }

        medicalRecordService = new MedicalRecordService(
                objectMapper,
                medicalRecordMapper,
                dataFile.toString()
        );
    }

    @Test
    void should_add_medical_record() {
        // given
        MedicalRecordRequest request = mock(MedicalRecordRequest.class);
        MedicalRecord newRecord = new MedicalRecord("Alice", "Smith",
                LocalDate.of(1990, 5, 15), List.of("medication1:100mg"),
                List.of("allergy1"));
        when(medicalRecordMapper.toMedicalRecord(request)).thenReturn(newRecord);

        // when
        MedicalRecord result = medicalRecordService.addMedicalrecord(request);

        // then
        assertThat(result).isEqualTo(newRecord);
        verify(medicalRecordMapper).toMedicalRecord(request);
    }

    @Test
    void should_throw_exception_when_adding_already_existing_medical_record() {
        // given
        MedicalRecordRequest request = mock(MedicalRecordRequest.class);
        MedicalRecord newRecord = new MedicalRecord("Marie", "Smith",
                LocalDate.of(1990, 5, 15), List.of("medication1:100mg"),
                List.of("allergy1"));
        when(medicalRecordMapper.toMedicalRecord(request)).thenReturn(newRecord);

        // when
        ResourceAlreadyExistsException actual = assertThrows(ResourceAlreadyExistsException.class, ()-> medicalRecordService.addMedicalrecord(request));

        // then
        assertThat(actual).hasMessage("Medical record already exists for: Marie Smith");
        verify(medicalRecordMapper).toMedicalRecord(request);
    }

    @Test
    void should_get_all_medical_records() {
        // when
        List<MedicalRecord> result = medicalRecordService.getMedicalRecords();

        // then
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(MedicalRecord::getFirstName)
                .containsExactlyInAnyOrder("John", "Marie");
    }

    @Test
    void should_get_age_when_medical_record_exists() {
        // given
        Person person = new Person("John", "Doe", "25 rue de Paris", "Paris",
                "75000", "0699999999", "johndoe@example.com");
        List<MedicalRecord> medicalRecords = medicalRecordService.getMedicalRecords();

        // when
        Optional<Integer> result = medicalRecordService.getAge(person, medicalRecords);

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(42);
    }

    @Test
    void should_return_empty_age_when_medical_record_not_found() {
        // given
        Person person = new Person("Unknown", "Person", "30 rue de Paris",
                "Paris", "75000", "0600000000", "unknown@example.com");
        List<MedicalRecord> medicalRecords = medicalRecordService.getMedicalRecords();

        // when
        Optional<Integer> result = medicalRecordService.getAge(person, medicalRecords);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void should_find_medical_record_by_first_name_and_last_name() {
        // when
        Optional<MedicalRecord> result = medicalRecordService.findMedicalRecord("John", "Doe");

        // then
        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("John");
        assertThat(result.get().getLastName()).isEqualTo("Doe");
        assertThat(result.get().getBirthdate())
                .isEqualTo(LocalDate.of(1984, 3, 6));
    }

    @Test
    void should_return_empty_when_medical_record_not_found() {
        Optional<MedicalRecord> result = medicalRecordService.findMedicalRecord("Unknown", "Person");

        assertThat(result).isEmpty();
    }

    @Test
    void should_update_existing_medical_record() {
        // given
        MedicalRecordRequest request = mock(MedicalRecordRequest.class);
        MedicalRecord updatedRecord = new MedicalRecord("John", "Doe", LocalDate.of(1985, 4, 10),
                List.of("newMedication:200mg"), List.of("newAllergy"));
        when(medicalRecordMapper.toMedicalRecord(request)).thenReturn(updatedRecord);

        // when
        MedicalRecord actual = medicalRecordService.updateMedicalRecord(request);

        // then
        assertThat(actual.getFirstName()).isEqualTo("John");
        assertThat(actual.getLastName()).isEqualTo("Doe");
        assertThat(actual.getBirthdate()).isEqualTo(LocalDate.of(1985, 4, 10));
        assertThat(actual.getMedications()).containsExactly("newMedication:200mg");
        assertThat(actual.getAllergies()).containsExactly("newAllergy");
    }

    @Test
    void should_throw_exception_when_updating_non_existing_medical_record() throws IOException {
        // given
        MedicalRecordRequest request = mock(MedicalRecordRequest.class);
        MedicalRecord medicalRecord =  new MedicalRecord("Unknown", "Person",
                LocalDate.of(1990, 1, 1), List.of(), List.of());
        when(medicalRecordMapper.toMedicalRecord(request)).thenReturn(medicalRecord);
        String originalContent = Files.readString(dataFile);

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->medicalRecordService.updateMedicalRecord(request));

        // then
        assertThat(actual).hasMessage("Medical record not found for: Unknown Person");
        // File must remain unchanged
        assertThat(Files.readString(dataFile)).isEqualTo(originalContent);
    }


    @Test
    void should_delete_existing_medical_record() {
        // when
        medicalRecordService.deleteMedicalRecord("John", "Doe");

        // then
        JsonNode savedData = objectMapper.readTree(dataFile.toFile());
        assertThat(savedData.get("medicalrecords").size()).isEqualTo(1);
        assertThat(savedData.get("medicalrecords").toString()).doesNotContain("John");
    }

    @Test
    void should_throw_exception_when_deleting_non_existing_medical_record() throws IOException {
        // given
        String originalContent = Files.readString(dataFile);

        // when
        ResourceNotFoundException actual = assertThrows(ResourceNotFoundException.class, ()->medicalRecordService.deleteMedicalRecord("Unknown", "Person"));

        // then
        assertThat(actual).hasMessage("Medical record not found for: Unknown Person");
        // File must remain unchanged
        assertThat(Files.readString(dataFile)).isEqualTo(originalContent);
    }
}
