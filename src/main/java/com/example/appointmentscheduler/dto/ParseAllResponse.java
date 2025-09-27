package com.example.appointmentscheduler.dto;

public record ParseAllResponse(
        OcrResponse ocr,
        EntitiesResponse entities,
        NormalizationResponse normalization,
        Object final_result // FinalAppointmentResponse or GuardrailResponse
) {}
