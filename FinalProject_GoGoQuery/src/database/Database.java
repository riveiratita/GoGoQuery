package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
	private final String DATABASE = "GoGoQuery-DB";
	private final String USERNAME = "root";
	private final String PASSWORD = "";
	private final String HOST = "localhost:3308" ;
	private final String CONNECTION = String.format("jdbc:mysql://%s/%s", HOST, DATABASE);
		
	private Connection conn;
	private static Database connect;
	private Statement st;

	private Database() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			conn = DriverManager.getConnection(CONNECTION, USERNAME, PASSWORD );
			st = conn.createStatement();
		} catch (Exception e ) {
			e.printStackTrace();
		}
	}
	
	public static Database getInstance() {
		if (connect == null) {
			connect = new Database();
		}
		return connect;
	
	
	}
	
	public PreparedStatement getPrepareStatement(String query) {
		
		PreparedStatement ps = null;
		
		try {
			ps = conn.prepareStatement(query);
		}catch (SQLException e ) {
			e.printStackTrace();
		}
		return ps;
				
	}
	

}
