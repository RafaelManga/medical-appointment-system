package com.medical.appointment.service;

import com.medical.appointment.dto.DoctorRequest;
import com.medical.appointment.dto.DoctorResponse;
import com.medical.appointment.exception.DuplicateResourceException;
import com.medical.appointment.exception.ResourceNotFoundException;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {
    
    @Mock
    private DoctorRepository doctorRepository;
    
    @InjectMocks
    private DoctorService doctorService;
    
    private DoctorRequest doctorRequest;
    private Doctor doctor;
    
    @BeforeEach
    void setUp() {
        doctorRequest = new DoctorRequest(
                "Jane",
                "Smith",
                "jane.smith@hospital.com",
                "Cardiology",
                "9876543210"
        );
        
        doctor = new Doctor(
                1L,
                "Jane",
                "Smith",
                "jane.smith@hospital.com",
                "Cardiology",
                "9876543210"
        );
    }
    
    @Test
    void registerDoctor_Success() {
        when(doctorRepository.existsByEmail(doctorRequest.getEmail())).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(doctor);
        
        DoctorResponse response = doctorService.registerDoctor(doctorRequest);
        
        assertNotNull(response);
        assertEquals(doctor.getId(), response.getId());
        assertEquals(doctor.getFirstName(), response.getFirstName());
        assertEquals(doctor.getSpecialty(), response.getSpecialty());
        
        verify(doctorRepository).existsByEmail(doctorRequest.getEmail());
        verify(doctorRepository).save(any(Doctor.class));
    }
    
    @Test
    void registerDoctor_DuplicateEmail_ThrowsException() {
        when(doctorRepository.existsByEmail(doctorRequest.getEmail())).thenReturn(true);
        
        assertThrows(DuplicateResourceException.class, 
                () -> doctorService.registerDoctor(doctorRequest));
        
        verify(doctorRepository).existsByEmail(doctorRequest.getEmail());
        verify(doctorRepository, never()).save(any(Doctor.class));
    }
    
    @Test
    void getDoctorById_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        
        DoctorResponse response = doctorService.getDoctorById(1L);
        
        assertNotNull(response);
        assertEquals(doctor.getId(), response.getId());
        
        verify(doctorRepository).findById(1L);
    }
    
    @Test
    void getDoctorById_NotFound_ThrowsException() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, 
                () -> doctorService.getDoctorById(1L));
        
        verify(doctorRepository).findById(1L);
    }
    
    @Test
    void getAllDoctors_Success() {
        List<Doctor> doctors = Arrays.asList(doctor);
        when(doctorRepository.findAll()).thenReturn(doctors);
        
        List<DoctorResponse> responses = doctorService.getAllDoctors();
        
        assertNotNull(responses);
        assertEquals(1, responses.size());
        
        verify(doctorRepository).findAll();
    }
}

