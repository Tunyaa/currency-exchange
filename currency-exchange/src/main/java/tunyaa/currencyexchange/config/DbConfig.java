package tunyaa.currencyexchange.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DbConfig {

	private static final String URL;
	static {
		String url = null;
		try (InputStream is = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
			Properties prop = new Properties();
			if (is != null) {
				prop.load(is);
				url = prop.getProperty("db.url");
			}
		} catch (IOException e) {
			throw new RuntimeException("Failed to load db.properties", e);
		}

		String envUrl = System.getenv("DB_URL");
		if (envUrl != null && !envUrl.isBlank()) {
			url = envUrl;
		}

		if (url == null) {
			throw new RuntimeException("Database URL not configured");
		}

		URL = url;
	}

	public static String getUrl() {
		return URL;
	}
}
