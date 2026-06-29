package com.clinic.util;

public class ActiveAppointmentException extends Exception{
	private String message;
	public ActiveAppointmentException(String message) {
		super(message);
		this.message=message;
	}
	@Override
	public String toString() {
		return "ActiveAppointmentException: " + message;
	}
}
