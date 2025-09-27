package com.example.appointmentscheduler.exception;
public class BadRequestException extends RuntimeException {
    private static final long serialVersionUID = -6029215476224949730L;

	public BadRequestException(String message) { super(message); }
}
