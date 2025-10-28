package com.medical.appointment.service;

import com.medical.appointment.dto.PatientRequest;
import com.medical.appointment.dto.PatientResponse;
import com.medical.appointment.exception.DuplicateResourceException;
import com.medical.appointment.exception.ResourceNotFoundException;
import com.medical.appointment.model.Patient;
import com.medical.appointment.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    
    @Mock
    private PatientRepository patientRepository;
    
    @InjectMocks
    private PatientService patientService;
    
    private PatientRequest patientRequest;
    private Patient patient;
    
    @BeforeEach
    void setUp() {
        patientRequest = new PatientRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "1234567890",
                LocalDate.of(1990, 1, 1),
                "123 Main St"
        );
        
        patient = new Patient(
                1L,
                "John",
                "Doe",
                "john.doe@example.com",
                "1234567890",
                LocalDate.of(1990, 1, 1),
                "123 Main St"
        );
    }
    
    @Test
    void registerPatient_Success() {
        when(patientRepository.existsByEmail(patientRequest.getEmail())).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);
        
        PatientResponse response = patientService.registerPatient(patientRequest);
        
        assertNotNull(response);
        assertEquals(patient.getId(), response.getId());
        assertEquals(patient.getFirstName(), response.getFirstName());
        assertEquals(patient.getEmail(), response.getEmail());
        
        verify(patientRepository).existsByEmail(patientRequest.getEmail());
        verify(patientRepository).save(any(Patient.class));
    }
    
    @Test
    void registerPatient_DuplicateEmail_ThrowsException() {
        when(patientRepository.existsByEmail(patientRequest.getEmail())).thenReturn(true);
        
        assertThrows(DuplicateResourceException.class, 
                () -> patientService.registerPatient(patientRequest));
        
        verify(patientRepository).existsByEmail(patientRequest.getEmail());
        verify(patientRepository, never()).save(any(Patient.class));
    }
    
    @Test
    void getPatientById_Success() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        
        PatientResponse response = patientService.getPatientById(1L);
        
        assertNotNull(response);
        assertEquals(patient.getId(), response.getId());
        
        verify(patientRepository).findById(1L);
    }
    
    @Test
    void getPatientById_NotFound_ThrowsException() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, 
                () -> patientService.getPatientById(1L));
        
        verify(patientRepository).findById(1L);
    }
    
    @Test
    void getAllPatients_Success() {
        List<Patient> patients = Arrays.asList(patient);
        when(patientRepository.findAll()).thenReturn(patients);
        
        List<PatientResponse> responses = patientService.getAllPatients();
        
        assertNotNull(responses);
        assertEquals(1, responses.size());
        
        verify(patientRepository).findAll();
    }
}

