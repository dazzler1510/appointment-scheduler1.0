package com.example.appointmentscheduler.dto;

public record OcrResponse(
        String raw_text,
        double confidence
) {}
