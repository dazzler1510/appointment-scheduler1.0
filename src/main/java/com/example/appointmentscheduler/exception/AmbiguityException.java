package com.example.appointmentscheduler.exception;
public class AmbiguityException extends RuntimeException {
    private static final long serialVersionUID = 2155875408203070784L;

	public AmbiguityException(String message) { super(message); }
}
