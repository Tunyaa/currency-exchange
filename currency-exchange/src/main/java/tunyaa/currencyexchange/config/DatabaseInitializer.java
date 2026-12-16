package tunyaa.currencyexchange.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@WebListener
public class DatabaseInitializer implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		sce.getServletContext().log("DB init START, URL = " + DbConfig.getUrl());

		try {
			Class.forName("org.sqlite.JDBC");
		} catch (ClassNotFoundException e) {
			throw new RuntimeException("SQLite driver not found", e);
		}

		String schema = loadSchema();

		try (Connection conn = DriverManager.getConnection(DbConfig.getUrl());
				Statement stmt = conn.createStatement()) {

			for (String sql : schema.split(";")) {
				String trimmed = sql.trim();
				if (!trimmed.isEmpty()) {
					stmt.executeUpdate(trimmed);
				}
			}

			sce.getServletContext().log("DB init: schema applied");

		} catch (SQLException e) {
			throw new RuntimeException("Failed to initialize database schema", e);
		}
	}

	private String loadSchema() {
		try (InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
			if (is == null) {
				throw new RuntimeException("schema.sql not found in classpath");
			}
			return new String(is.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new RuntimeException("Failed to read schema.sql", e);
		}
	}

}
