package com.oc.projet5webapp.controller;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.data-file=src/test/resources/data-test.json"
})
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class FloodControllerTest {

    private final MockMvc mockMvc;
    //Constructor
    FloodControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @BeforeEach
    void setUp() throws IOException {
        Files.copy(
                Path.of("src/test/resources/data-test-initial.json"),
                Path.of("src/test/resources/data-test.json"),
                StandardCopyOption.REPLACE_EXISTING
        );
    }


    @Test
    void should_get_persons_for_address() throws Exception {
        mockMvc.perform(get("/flood/stations").param("stations", "2", "4"))
            .andExpect(status().isOk())
                .andExpect(jsonPath("$").isMap())
                .andExpect(jsonPath("$['25 rue de Paris']").isArray())
                .andExpect(jsonPath("$['25 rue de Paris'][0].firstName").value("John"))
                .andExpect(jsonPath("$['25 rue de Paris'][0].lastName").value("Doe"));
    }

    @Test
    void should_fail_get_persons_for_address() throws Exception {
        mockMvc.perform(get("/flood/stations").param("stations", "12", "6"))
                .andExpect(status().isNotFound());
    }
}
