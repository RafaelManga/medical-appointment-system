package com.medical.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RescheduleRequest {
    
    @NotNull(message = "New appointment date and time is required")
    private LocalDateTime newAppointmentDateTime;
}

