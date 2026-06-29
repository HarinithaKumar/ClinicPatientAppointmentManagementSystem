package com.clinic.util;

public class AppointmentSlotUnavailableException extends Exception {
      private String message;
      public AppointmentSlotUnavailableException(String message) {
    	  super(message);
    	  this.message=message;
      }
	@Override
	public String toString() {
		return "AppointmentSlotUnavailableException: " + message;
	}
      
}
