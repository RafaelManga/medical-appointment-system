package com.medical.appointment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.appointment.dto.DoctorRequest;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DoctorControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @BeforeEach
    void setUp() {
        doctorRepository.deleteAll();
    }
    
    @Test
    void registerDoctor_Success() throws Exception {
        DoctorRequest request = new DoctorRequest(
                "Jane",
                "Smith",
                "jane.smith@hospital.com",
                "Cardiology",
                "9876543210"
        );
        
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));
    }
    
    @Test
    void registerDoctor_DuplicateEmail_ReturnsConflict() throws Exception {
        Doctor existingDoctor = new Doctor();
        existingDoctor.setFirstName("Jane");
        existingDoctor.setLastName("Smith");
        existingDoctor.setEmail("test@hospital.com");
        existingDoctor.setSpecialty("Cardiology");
        existingDoctor.setPhone("9876543210");
        doctorRepository.save(existingDoctor);
        
        DoctorRequest request = new DoctorRequest(
                "John",
                "Doe",
                "test@hospital.com",
                "Neurology",
                "1234567890"
        );
        
        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
    
    @Test
    void getDoctor_Success() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setFirstName("Jane");
        doctor.setLastName("Smith");
        doctor.setEmail("jane@hospital.com");
        doctor.setSpecialty("Cardiology");
        doctor.setPhone("9876543210");
        Doctor savedDoctor = doctorRepository.save(doctor);
        
        mockMvc.perform(get("/api/doctors/{id}", savedDoctor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedDoctor.getId()))
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }
    
    @Test
    void getDoctor_NotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/doctors/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void getAllDoctors_Success() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setFirstName("Jane");
        doctor.setLastName("Smith");
        doctor.setEmail("jane@hospital.com");
        doctor.setSpecialty("Cardiology");
        doctor.setPhone("9876543210");
        doctorRepository.save(doctor);
        
        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Jane"));
    }
}

