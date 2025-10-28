package com.medical.appointment.service;

import com.medical.appointment.dto.AppointmentRequest;
import com.medical.appointment.dto.AppointmentResponse;
import com.medical.appointment.dto.RescheduleRequest;
import com.medical.appointment.exception.AppointmentConflictException;
import com.medical.appointment.exception.InvalidOperationException;
import com.medical.appointment.model.Appointment;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.model.Patient;
import com.medical.appointment.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    
    @Mock
    private AppointmentRepository appointmentRepository;
    
    @Mock
    private PatientService patientService;
    
    @Mock
    private DoctorService doctorService;
    
    @InjectMocks
    private AppointmentService appointmentService;
    
    private Patient patient;
    private Doctor doctor;
    private AppointmentRequest appointmentRequest;
    private Appointment appointment;
    
    @BeforeEach
    void setUp() {
        patient = new Patient(1L, "John", "Doe", "john@example.com", 
                "1234567890", LocalDate.of(1990, 1, 1), "123 Main St");
        
        doctor = new Doctor(1L, "Jane", "Smith", "jane@hospital.com", 
                "Cardiology", "9876543210");
        
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        
        appointmentRequest = new AppointmentRequest(
                1L,
                1L,
                appointmentTime,
                30,
                "Regular checkup"
        );
        
        appointment = new Appointment(
                1L,
                patient,
                doctor,
                appointmentTime,
                30,
                Appointment.AppointmentStatus.SCHEDULED,
                "Regular checkup"
        );
    }
    
    @Test
    void bookAppointment_Success() {
        when(patientService.findPatientEntityById(1L)).thenReturn(patient);
        when(doctorService.findDoctorEntityById(1L)).thenReturn(doctor);
        when(appointmentRepository.findDoctorAppointmentConflicts(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        
        AppointmentResponse response = appointmentService.bookAppointment(appointmentRequest);
        
        assertNotNull(response);
        assertEquals(appointment.getId(), response.getId());
        assertEquals(Appointment.AppointmentStatus.SCHEDULED, response.getStatus());
        
        verify(appointmentRepository).save(any(Appointment.class));
    }
    
    @Test
    void bookAppointment_PastDateTime_ThrowsException() {
        AppointmentRequest pastRequest = new AppointmentRequest(
                1L,
                1L,
                LocalDateTime.now().minusDays(1),
                30,
                "Regular checkup"
        );
        
        when(patientService.findPatientEntityById(1L)).thenReturn(patient);
        when(doctorService.findDoctorEntityById(1L)).thenReturn(doctor);
        
        assertThrows(InvalidOperationException.class, 
                () -> appointmentService.bookAppointment(pastRequest));
        
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
    
    @Test
    void bookAppointment_DoctorNotAvailable_ThrowsException() {
        when(patientService.findPatientEntityById(1L)).thenReturn(patient);
        when(doctorService.findDoctorEntityById(1L)).thenReturn(doctor);
        when(appointmentRepository.findDoctorAppointmentConflicts(any(), any(), any()))
                .thenReturn(Arrays.asList(appointment));
        
        assertThrows(AppointmentConflictException.class, 
                () -> appointmentService.bookAppointment(appointmentRequest));
        
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
    
    @Test
    void rescheduleAppointment_Success() {
        LocalDateTime newTime = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0);
        RescheduleRequest rescheduleRequest = new RescheduleRequest(newTime);
        
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.findDoctorAppointmentConflicts(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        
        AppointmentResponse response = appointmentService.rescheduleAppointment(1L, rescheduleRequest);
        
        assertNotNull(response);
        verify(appointmentRepository).save(any(Appointment.class));
    }
    
    @Test
    void rescheduleAppointment_CancelledAppointment_ThrowsException() {
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        RescheduleRequest rescheduleRequest = new RescheduleRequest(
                LocalDateTime.now().plusDays(2).withHour(14).withMinute(0)
        );
        
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        
        assertThrows(InvalidOperationException.class, 
                () -> appointmentService.rescheduleAppointment(1L, rescheduleRequest));
        
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
    
    @Test
    void cancelAppointment_Success() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);
        
        appointmentService.cancelAppointment(1L);
        
        verify(appointmentRepository).save(any(Appointment.class));
    }
    
    @Test
    void getUpcomingAppointmentsForPatient_Success() {
        when(patientService.findPatientEntityById(1L)).thenReturn(patient);
        when(appointmentRepository.findByPatientAndStatusOrderByAppointmentDateTimeAsc(
                eq(patient), eq(Appointment.AppointmentStatus.SCHEDULED)))
                .thenReturn(Arrays.asList(appointment));
        
        List<AppointmentResponse> responses = appointmentService.getUpcomingAppointmentsForPatient(1L);
        
        assertNotNull(responses);
        assertFalse(responses.isEmpty());
        
        verify(appointmentRepository).findByPatientAndStatusOrderByAppointmentDateTimeAsc(
                eq(patient), eq(Appointment.AppointmentStatus.SCHEDULED));
    }
}

