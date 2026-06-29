package com.clinic.dao;

import java.sql.*;
import java.util.*;
import com.clinic.bean.Patient;
import com.clinic.util.DBUtil;

public class PatientDAO {
	Connection con = DBUtil.getDBConnection();
	PreparedStatement ps;
	ResultSet rs;

	public Patient findPatient(String patientID) {
		Patient patient = null;
		try {
			ps = con.prepareStatement("select * from patient_tbl where patient_id = ?");
			ps.setString(1, patientID);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				patient = new Patient();
				patient.setPatientID(patientID);
				patient.setAge(rs.getInt("age"));
				patient.setPatientName(rs.getString("patient_name"));
				patient.setGender(rs.getString("gender"));
				patient.setPhone(rs.getString("phone"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return patient;
	}

	public List<Patient> viewAllPatients() {
		List<Patient> allPatients = new ArrayList<>();
		try {
			ps = con.prepareStatement("select * from patient_tbl");
			rs = ps.executeQuery();
			while (rs.next()) {
				Patient patient = new Patient();
				patient.setPatientID(rs.getString("patient_id"));
				patient.setAge(rs.getInt("age"));
				patient.setPatientName(rs.getString("patient_name"));
				patient.setGender(rs.getString("gender"));
				patient.setPhone(rs.getString("phone"));
				allPatients.add(patient);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return allPatients;
	}

	public boolean insertPatient(Patient patient) {
		try {
			ps = con.prepareStatement("insert into patient_tbl values(?,?,?,?,?)");
			ps.setString(1, patient.getPatientID());
			ps.setString(2, patient.getPatientName());
			ps.setInt(3, patient.getAge());
			ps.setString(4, patient.getGender());
			ps.setString(5, patient.getPhone());
			int rows = ps.executeUpdate();
			if (rows == 0)
				return false;
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	public boolean deletePatient(String patientID) {
		try {
			ps = con.prepareStatement("delete from patient_tbl where patient_id=?");
			ps.setString(1, patientID);
			int rows = ps.executeUpdate();
			if (rows == 0)
				return false;
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}
}
