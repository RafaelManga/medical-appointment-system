package com.medical.appointment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medical.appointment.dto.AppointmentRequest;
import com.medical.appointment.dto.RescheduleRequest;
import com.medical.appointment.model.Appointment;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.model.Patient;
import com.medical.appointment.repository.AppointmentRepository;
import com.medical.appointment.repository.DoctorRepository;
import com.medical.appointment.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    private Patient patient;
    private Doctor doctor;
    
    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        patientRepository.deleteAll();
        doctorRepository.deleteAll();
        
        patient = new Patient();
        patient.setFirstName("John");
        patient.setLastName("Doe");
        patient.setEmail("john@example.com");
        patient.setPhone("1234567890");
        patient = patientRepository.save(patient);
        
        doctor = new Doctor();
        doctor.setFirstName("Jane");
        doctor.setLastName("Smith");
        doctor.setEmail("jane@hospital.com");
        doctor.setSpecialty("Cardiology");
        doctor.setPhone("9876543210");
        doctor = doctorRepository.save(doctor);
    }
    
    @Test
    void bookAppointment_Success() throws Exception {
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        
        AppointmentRequest request = new AppointmentRequest(
                patient.getId(),
                doctor.getId(),
                appointmentTime,
                30,
                "Regular checkup"
        );
        
        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patient.getId()))
                .andExpect(jsonPath("$.doctorId").value(doctor.getId()))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }
    
    @Test
    void bookAppointment_PastDateTime_ReturnsBadRequest() throws Exception {
        LocalDateTime pastTime = LocalDateTime.now().minusDays(1);
        
        AppointmentRequest request = new AppointmentRequest(
                patient.getId(),
                doctor.getId(),
                pastTime,
                30,
                "Regular checkup"
        );
        
        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void rescheduleAppointment_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        appointment.setDurationMinutes(30);
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment = appointmentRepository.save(appointment);
        
        LocalDateTime newTime = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0);
        RescheduleRequest request = new RescheduleRequest(newTime);
        
        mockMvc.perform(put("/api/appointments/{id}/reschedule", appointment.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
    
    @Test
    void cancelAppointment_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        appointment.setDurationMinutes(30);
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment = appointmentRepository.save(appointment);
        
        mockMvc.perform(delete("/api/appointments/{id}", appointment.getId()))
                .andExpect(status().isNoContent());
    }
    
    @Test
    void getPatientAppointments_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        appointment.setDurationMinutes(30);
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);
        
        mockMvc.perform(get("/api/appointments/patient/{patientId}", patient.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientId").value(patient.getId()));
    }
    
    @Test
    void getDoctorAppointments_Success() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        appointment.setDurationMinutes(30);
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);
        
        mockMvc.perform(get("/api/appointments/doctor/{doctorId}", doctor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].doctorId").value(doctor.getId()));
    }
    
    @Test
    void getAvailableTimeSlots_Success() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        
        mockMvc.perform(get("/api/appointments/available-slots")
                .param("doctorId", String.valueOf(doctor.getId()))
                .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}

