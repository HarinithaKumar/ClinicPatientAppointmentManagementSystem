package com.clinic.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
	private static Connection con ;
	 private DBUtil() {
		 try {
				Class.forName("oracle.jdbc.driver.OracleDriver");
				String url="jdbc:oracle:thin:@localhost:1521:xe";
				con = DriverManager.getConnection(url,"clinic_user","clinic_pwd");
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	public static Connection getDBConnection() {
		if(con==null)
			new DBUtil();
		return con;
  }
}
