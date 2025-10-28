package com.medical.appointment.service;

import com.medical.appointment.dto.AppointmentRequest;
import com.medical.appointment.dto.AppointmentResponse;
import com.medical.appointment.dto.RescheduleRequest;
import com.medical.appointment.dto.TimeSlotResponse;
import com.medical.appointment.exception.AppointmentConflictException;
import com.medical.appointment.exception.InvalidOperationException;
import com.medical.appointment.exception.ResourceNotFoundException;
import com.medical.appointment.model.Appointment;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.model.Patient;
import com.medical.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;
    private final DoctorService doctorService;
    
    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        Patient patient = patientService.findPatientEntityById(request.getPatientId());
        Doctor doctor = doctorService.findDoctorEntityById(request.getDoctorId());
        
        validateAppointmentTime(request.getAppointmentDateTime());
        validateDoctorAvailability(doctor, request.getAppointmentDateTime(), request.getDurationMinutes(), null);
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(request.getAppointmentDateTime());
        appointment.setDurationMinutes(request.getDurationMinutes());
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment.setReason(request.getReason());
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return mapToResponse(savedAppointment);
    }
    
    @Transactional
    public AppointmentResponse rescheduleAppointment(Long appointmentId, RescheduleRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));
        
        if (appointment.getStatus() != Appointment.AppointmentStatus.SCHEDULED) {
            throw new InvalidOperationException("Only scheduled appointments can be rescheduled");
        }
        
        validateAppointmentTime(request.getNewAppointmentDateTime());
        validateDoctorAvailability(
                appointment.getDoctor(),
                request.getNewAppointmentDateTime(),
                appointment.getDurationMinutes(),
                appointmentId
        );
        
        appointment.setAppointmentDateTime(request.getNewAppointmentDateTime());
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        return mapToResponse(updatedAppointment);
    }
    
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));
        
        if (appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new InvalidOperationException("Appointment is already cancelled");
        }
        
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }
    
    public List<AppointmentResponse> getUpcomingAppointmentsForPatient(Long patientId) {
        Patient patient = patientService.findPatientEntityById(patientId);
        List<Appointment> appointments = appointmentRepository
                .findByPatientAndStatusOrderByAppointmentDateTimeAsc(patient, Appointment.AppointmentStatus.SCHEDULED);
        
        return appointments.stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(LocalDateTime.now()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<AppointmentResponse> getUpcomingAppointmentsForDoctor(Long doctorId) {
        Doctor doctor = doctorService.findDoctorEntityById(doctorId);
        List<Appointment> appointments = appointmentRepository
                .findByDoctorAndStatusOrderByAppointmentDateTimeAsc(doctor, Appointment.AppointmentStatus.SCHEDULED);
        
        return appointments.stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(LocalDateTime.now()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<TimeSlotResponse> getAvailableTimeSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorService.findDoctorEntityById(doctorId);
        
        LocalDateTime startOfDay = date.atTime(9, 0);
        LocalDateTime endOfDay = date.atTime(17, 0);
        
        List<Appointment> scheduledAppointments = appointmentRepository
                .findDoctorAppointmentsForDateRange(doctor, startOfDay, endOfDay);
        
        List<TimeSlotResponse> timeSlots = new ArrayList<>();
        LocalDateTime currentSlot = startOfDay;
        
        while (currentSlot.isBefore(endOfDay)) {
            LocalDateTime slotEnd = currentSlot.plusMinutes(30);
            boolean isAvailable = isSlotAvailable(currentSlot, slotEnd, scheduledAppointments);
            
            timeSlots.add(new TimeSlotResponse(currentSlot, slotEnd, isAvailable));
            currentSlot = slotEnd;
        }
        
        return timeSlots;
    }
    
    private void validateAppointmentTime(LocalDateTime appointmentDateTime) {
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidOperationException("Cannot book appointments in the past");
        }
        
        LocalTime time = appointmentDateTime.toLocalTime();
        if (time.isBefore(LocalTime.of(9, 0)) || time.isAfter(LocalTime.of(17, 0))) {
            throw new InvalidOperationException("Appointments must be between 9:00 AM and 5:00 PM");
        }
    }
    
    private void validateDoctorAvailability(Doctor doctor, LocalDateTime appointmentDateTime, 
                                           Integer durationMinutes, Long excludeAppointmentId) {
        LocalDateTime endTime = appointmentDateTime.plusMinutes(durationMinutes);
        List<Appointment> conflicts = appointmentRepository.findDoctorAppointmentConflicts(
                doctor, appointmentDateTime, endTime);
        
        if (excludeAppointmentId != null) {
            conflicts = conflicts.stream()
                    .filter(a -> !a.getId().equals(excludeAppointmentId))
                    .collect(Collectors.toList());
        }
        
        if (!conflicts.isEmpty()) {
            throw new AppointmentConflictException("Doctor is not available at the requested time");
        }
    }
    
    private boolean isSlotAvailable(LocalDateTime slotStart, LocalDateTime slotEnd, 
                                   List<Appointment> scheduledAppointments) {
        for (Appointment appointment : scheduledAppointments) {
            LocalDateTime appointmentEnd = appointment.getAppointmentDateTime()
                    .plusMinutes(appointment.getDurationMinutes());
            
            if (!(slotEnd.isBefore(appointment.getAppointmentDateTime()) || 
                  slotStart.isAfter(appointmentEnd) || 
                  slotStart.equals(appointmentEnd))) {
                return false;
            }
        }
        return true;
    }
    
    private AppointmentResponse mapToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName(),
                appointment.getAppointmentDateTime(),
                appointment.getDurationMinutes(),
                appointment.getStatus(),
                appointment.getReason()
        );
    }
}

