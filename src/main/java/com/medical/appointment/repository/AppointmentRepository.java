package com.medical.appointment.repository;

import com.medical.appointment.model.Appointment;
import com.medical.appointment.model.Doctor;
import com.medical.appointment.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByPatientAndStatusOrderByAppointmentDateTimeAsc(
            Patient patient, Appointment.AppointmentStatus status);
    
    List<Appointment> findByDoctorAndStatusOrderByAppointmentDateTimeAsc(
            Doctor doctor, Appointment.AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor " +
           "AND a.status = 'SCHEDULED' " +
           "AND ((a.appointmentDateTime <= :endTime AND " +
           "FUNCTION('DATEADD', MINUTE, a.durationMinutes, a.appointmentDateTime) > :startTime))")
    List<Appointment> findDoctorAppointmentConflicts(
            @Param("doctor") Doctor doctor,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor " +
           "AND a.appointmentDateTime >= :startDate " +
           "AND a.appointmentDateTime < :endDate " +
           "AND a.status = 'SCHEDULED' " +
           "ORDER BY a.appointmentDateTime")
    List<Appointment> findDoctorAppointmentsForDateRange(
            @Param("doctor") Doctor doctor,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}

