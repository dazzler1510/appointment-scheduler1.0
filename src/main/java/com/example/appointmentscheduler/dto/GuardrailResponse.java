package com.example.appointmentscheduler.dto;

public record GuardrailResponse(
        String status,
        String message
) {
    public static GuardrailResponse needsClarification(String msg) {
        return new GuardrailResponse("needs_clarification", msg);
    }
}
