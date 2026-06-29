package com.clinic.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import com.clinic.bean.Appointment;
import com.clinic.bean.Patient;
import com.clinic.dao.AppointmentDAO;
import com.clinic.dao.PatientDAO;
import com.clinic.util.ActiveAppointmentException;
import com.clinic.util.DBUtil;
import com.clinic.util.ValidationException;

public class ClinicService {
	PatientDAO patientDAO = new PatientDAO();
	AppointmentDAO appointmentDAO = new AppointmentDAO();
	Connection con;

	public Patient viewPatientDetails(String patientID) throws ValidationException {
		if (patientID == null || !patientID.matches("^PT\\d{1,10}$"))
			throw new ValidationException("Invalid PatientID");
		return patientDAO.findPatient(patientID);
	}

	public List<Patient> viewAllPatients() {
		return patientDAO.viewAllPatients();
	}

	public boolean addNewPatient(Patient patient) throws ValidationException {
		if (patient.getPatientID() == null || !patient.getPatientID().matches("^PT\\d{1,10}$"))
			throw new ValidationException("PatientID should be in proper format(eg.,PTxxxx");
		if (patient.getPatientName() == null || patient.getPatientName().isBlank())
			throw new ValidationException("Patient Name cannot be empty");
		if (patient.getAge() < 0 || patient.getAge() > 120)
			throw new ValidationException("Provide valid age");
		String regex = "^(0|91)?[6-9][0-9]{9}$";
		Pattern pattern = Pattern.compile(regex);
		if (patient.getPhone() == null || !pattern.matcher(patient.getPhone()).matches())
			throw new ValidationException("Invalid Phone Number");
		Patient duplicatePatient = patientDAO.findPatient(patient.getPatientID());
		if (duplicatePatient != null)
			throw new ValidationException("Patient ID already exists");
		return patientDAO.insertPatient(patient);
	}

	public boolean removePatient(String patientID) throws ValidationException, ActiveAppointmentException {
		List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
		if (patientID == null || !patientID.matches("^PT\\d{1,10}$"))
			throw new ValidationException("PatientID should be in proper format(eg.,PTxxxx");
		for (Appointment a : allAppointments)
			if (a.getPatientID().equals(patientID) && a.getStatus().equalsIgnoreCase("active"))
				throw new ActiveAppointmentException("Patient with active appointment cannot be removed!");
		return patientDAO.deletePatient(patientID);
	}

	public boolean bookAppointment(String patientID, String doctorID, Date date, String time)
			throws ValidationException, ActiveAppointmentException, SQLException {
		List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
		if (patientID == null || patientID.trim().isEmpty() || !patientID.matches("^PT\\d{1,10}$"))
			throw new ValidationException("PatientID should be in proper format(eg.,PTxxxx");
		if (doctorID == null || doctorID.trim().isEmpty())
			throw new ValidationException("Invalid DoctorID");
		if (date == null)
			throw new ValidationException("Date cannot be empty");
		if (time == null || time.isEmpty() || time.isBlank())
			throw new ValidationException("Invalid time");
		LocalDate lDate = date.toLocalDate();
		LocalDate current = LocalDate.now();
		if (lDate.isBefore(current))
			throw new ValidationException("Date must be a valid future or same-day date");
		if (patientDAO.findPatient(patientID) == null)
			return false;
		for (Appointment a : allAppointments) {
			if (a.getDoctorID().equals(doctorID) && a.getAppointmentDate().toLocalDate().equals(date.toLocalDate())
					&& a.getAppointmentTime().equals(time) && a.getStatus().equalsIgnoreCase("active")) {
				throw new ActiveAppointmentException("Slot Not available");
			}
		}
		try {
			con = DBUtil.getDBConnection();
			con.setAutoCommit(false);

			int appointmentID = appointmentDAO.generateAppointmentID();
			Appointment appointment = new Appointment();
			appointment.setAppointmentID(appointmentID);
			appointment.setAppointmentDate(date);
			appointment.setAppointmentTime(time);
			appointment.setPatientID(patientID);
			appointment.setDoctorID(doctorID);
			appointment.setStatus("ACTIVE");
			boolean booked = appointmentDAO.recordAppointment(appointment);
			if (booked) {
				con.commit();
				return true;
			} else {
				con.rollback();
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;

		} finally {
			con.setAutoCommit(true);
		}
	}

	public boolean cancelAppointment(int appointmentID) throws ValidationException, SQLException {
		List<Appointment> allAppointments = appointmentDAO.getAllAppointments();
		if (appointmentID <= 0)
			throw new ValidationException("Appointment cannot be negative");
		Appointment appointment = null;
		for (Appointment a : allAppointments)
			if (a.getAppointmentID() == appointmentID) {
				appointment = a;
				break;
			}
		if (appointment == null)
			return false;
		try {
			con = DBUtil.getDBConnection();
			con.setAutoCommit(false);
			boolean cancelled = appointmentDAO.cancelAppointment(appointmentID);
			if (cancelled) {
				con.commit();
				return true;
			} else {
				con.rollback();
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			con.setAutoCommit(true);
		}
	}

}
