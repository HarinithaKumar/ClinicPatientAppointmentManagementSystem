package com.clinic.dao;

import java.sql.*;
import java.util.*;
import com.clinic.bean.Appointment;
import com.clinic.util.DBUtil;

public class AppointmentDAO {
	Connection con = DBUtil.getDBConnection();
	PreparedStatement ps;
	ResultSet rs;

	public int generateAppointmentID() {
		int appointmentID = 0;
		try {
			ps = con.prepareStatement("select appointment_seq.nextval from dual");
			rs = ps.executeQuery();
			if (rs.next()) {
				appointmentID = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return appointmentID;
	}

	public List<Appointment> getAllAppointments() {
		List<Appointment> allAppointments = new ArrayList<>();
		try {
			ps = con.prepareStatement("select * from appointment_tbl");
			rs = ps.executeQuery();
			while (rs.next()) {
				Appointment appointment = new Appointment();
				appointment.setAppointmentID(rs.getInt("appointment_id"));
				appointment.setAppointmentDate(rs.getDate("appointment_date"));
				appointment.setAppointmentTime(rs.getString("appointment_time"));
				appointment.setDoctorID(rs.getString("doctor_id"));
				appointment.setPatientID(rs.getString("patient_id"));
				appointment.setStatus(rs.getString("status"));
				allAppointments.add(appointment);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return allAppointments;
	}

	public boolean recordAppointment(Appointment appt) {
		try {
			ps = con.prepareStatement("insert into appointment_tbl values(?,?,?,?,?,?)");
			ps.setInt(1, appt.getAppointmentID());
			ps.setString(2, appt.getPatientID());
			ps.setString(3, appt.getDoctorID());
			ps.setDate(4, appt.getAppointmentDate());
			ps.setString(5, appt.getAppointmentTime());
			ps.setString(6, appt.getStatus());
			int rows = ps.executeUpdate();
			if (rows == 0)
				return false;
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public boolean cancelAppointment(int appointmentID) {
	   
	    String sql = "update appointment_tbl set status = 'CANCELLED' where appointment_id = ?";
	    
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setInt(1, appointmentID);
	        
	        int rows = ps.executeUpdate();
	        return rows > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}

}
