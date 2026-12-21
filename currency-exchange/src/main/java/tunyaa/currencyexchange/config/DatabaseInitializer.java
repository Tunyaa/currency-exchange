package tunyaa.currencyexchange.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

public class DatabaseInitializer {

	private final DataSource dataSource;

	public DatabaseInitializer(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void initialize() {

		String schema = loadSchema();

		try (Connection connection = dataSource.getConnection();
				Statement stmt = connection.createStatement()) {

			for (String sql : schema.split(";")) {
				String trimmed = sql.trim();

				if (!trimmed.isEmpty()) {
					stmt.executeUpdate(trimmed);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException(
					"Failed to initialize database schema", e);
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
