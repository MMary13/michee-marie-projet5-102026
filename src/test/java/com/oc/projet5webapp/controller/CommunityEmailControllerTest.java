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
class CommunityEmailControllerTest {
    private final MockMvc mockMvc;

    //Constructor
    CommunityEmailControllerTest(MockMvc mockMvc) {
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
    void should_get_email_for_a_city() throws Exception {
        String city = "Paris";
        mockMvc.perform(get("/communityEmail").param("city", city))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty())
                .andExpect(jsonPath("$[0]").value("johndoe@example.com"));
    }

    @Test
    void should_fail_get_email_for_a_city() throws Exception {
        String city = "Rennes";
        mockMvc.perform(get("/communityEmail").param("city", city))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
