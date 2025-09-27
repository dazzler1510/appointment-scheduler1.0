package com.example.appointmentscheduler.dto;

public record NormalizationResponse(
        Normalized normalized,
        double normalization_confidence
) {
    public static record Normalized(String date, String time, String tz) {}
}
