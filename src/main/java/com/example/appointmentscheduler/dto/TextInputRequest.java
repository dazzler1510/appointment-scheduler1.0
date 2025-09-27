package com.example.appointmentscheduler.dto;

import jakarta.validation.constraints.NotBlank;

public record TextInputRequest(
        @NotBlank(message = "text is required") String text
) {}
