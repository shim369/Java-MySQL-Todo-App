package model;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class ConnectionBase {

	private static final String DATA_SOURCE = "java:/comp/env/jdbc/javatododb";

	private ConnectionBase() {
	}

	public static Connection getConnection() throws SQLException {
		try {
			DataSource ds = InitialContext.doLookup(DATA_SOURCE);
			return ds.getConnection();
		} catch (NamingException ex) {
			throw new SQLException("DataSource not found: " + DATA_SOURCE, ex);
		}
	}
}
