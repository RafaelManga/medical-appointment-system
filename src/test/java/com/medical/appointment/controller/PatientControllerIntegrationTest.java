package com.medical.appointment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.appointment.dto.PatientRequest;
import com.medical.appointment.model.Patient;
import com.medical.appointment.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
    }
    
    @Test
    void registerPatient_Success() throws Exception {
        PatientRequest request = new PatientRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "1234567890",
                LocalDate.of(1990, 1, 1),
                "123 Main St"
        );
        
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }
    
    @Test
    void registerPatient_DuplicateEmail_ReturnsConflict() throws Exception {
        Patient existingPatient = new Patient();
        existingPatient.setFirstName("Jane");
        existingPatient.setLastName("Smith");
        existingPatient.setEmail("test@example.com");
        existingPatient.setPhone("9876543210");
        patientRepository.save(existingPatient);
        
        PatientRequest request = new PatientRequest(
                "John",
                "Doe",
                "test@example.com",
                "1234567890",
                LocalDate.of(1990, 1, 1),
                "123 Main St"
        );
        
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
    
    @Test
    void getPatient_Success() throws Exception {
        Patient patient = new Patient();
        patient.setFirstName("John");
        patient.setLastName("Doe");
        patient.setEmail("john@example.com");
        patient.setPhone("1234567890");
        Patient savedPatient = patientRepository.save(patient);
        
        mockMvc.perform(get("/api/patients/{id}", savedPatient.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedPatient.getId()))
                .andExpect(jsonPath("$.firstName").value("John"));
    }
    
    @Test
    void getPatient_NotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/patients/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void getAllPatients_Success() throws Exception {
        Patient patient = new Patient();
        patient.setFirstName("John");
        patient.setLastName("Doe");
        patient.setEmail("john@example.com");
        patient.setPhone("1234567890");
        patientRepository.save(patient);
        
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"));
    }
}

