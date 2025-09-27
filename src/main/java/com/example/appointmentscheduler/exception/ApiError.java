package com.example.appointmentscheduler.exception;
import java.time.OffsetDateTime;

public record ApiError(String error, String message, int status, OffsetDateTime timestamp) {}
