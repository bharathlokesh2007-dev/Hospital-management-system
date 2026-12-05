package com.example.hospital;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.hospital.Repository.PatientRepository;

@SpringBootTest
class HospitalApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PatientRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void fullPatientCrudWorkflow() throws Exception {
        String createPayload = """
                {
                  "patientName": "Aarav Sharma",
                  "age": 34,
                  "gender": "Male",
                  "phone": "9876543210",
                  "disease": "Viral Fever",
                  "admissionDate": "2026-12-05"
                }
                """;

        // POST /api/patients
        MvcResult createdResult = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").isNumber())
                .andExpect(jsonPath("$.patientName", is("Aarav Sharma")))
                .andExpect(jsonPath("$.age", is(34)))
                .andExpect(jsonPath("$.gender", is("Male")))
                .andExpect(jsonPath("$.phone", is("9876543210")))
                .andExpect(jsonPath("$.disease", is("Viral Fever")))
                .andExpect(jsonPath("$.admissionDate", is("2026-12-05")))
                .andReturn();

        String body = createdResult.getResponse().getContentAsString();
        String idStr = body.replaceAll(".*\"patientId\":(\\d+).*", "$1");

        // GET /api/patients
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].patientName", is("Aarav Sharma")));

        // GET /api/patients/{id}
        mockMvc.perform(get("/api/patients/" + idStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientName", is("Aarav Sharma")));

        // GET /api/patients/disease/{disease} & /gender/{gender}
        mockMvc.perform(get("/api/patients/disease/Fever"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/patients/gender/male"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // PUT /api/patients/{id}
        String updatePayload = """
                {
                  "patientName": "Aarav Sharma",
                  "age": 35,
                  "gender": "Male",
                  "phone": "9876543211",
                  "disease": "Recovered",
                  "admissionDate": "2026-12-05"
                }
                """;

        mockMvc.perform(put("/api/patients/" + idStr)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age", is(35)))
                .andExpect(jsonPath("$.phone", is("9876543211")))
                .andExpect(jsonPath("$.disease", is("Recovered")));

        // DELETE /api/patients/{id}
        mockMvc.perform(delete("/api/patients/" + idStr))
                .andExpect(status().isOk());

        // GET missing -> 404
        mockMvc.perform(get("/api/patients/" + idStr))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationRejectsBlankPatientName() throws Exception {
        String invalidPayload = """
                {
                  "patientName": "",
                  "age": 25,
                  "gender": "Female",
                  "phone": "9876543210",
                  "disease": "Migraine",
                  "admissionDate": "2026-12-05"
                }
                """;

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }
}
