package tunyaa.currencyexchange.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DataSourceFactory {

	public static HikariDataSource create() {
		HikariConfig config = new HikariConfig();
		config.setDriverClassName("org.sqlite.JDBC");
		config.setJdbcUrl(DbConfig.getUrl());

		config.setMaximumPoolSize(2);
		config.setMinimumIdle(1);
		config.setConnectionTimeout(5000);

		config.setPoolName("CurrencyExchangePool");

		return new HikariDataSource(config);
	}

}
