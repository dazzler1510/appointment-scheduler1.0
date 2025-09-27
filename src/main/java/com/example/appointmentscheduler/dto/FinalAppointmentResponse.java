package com.example.appointmentscheduler.dto;

public record FinalAppointmentResponse(
        Appointment appointment,
        String status
) {
    public static record Appointment(String department, String date, String time, String tz) {}
}
