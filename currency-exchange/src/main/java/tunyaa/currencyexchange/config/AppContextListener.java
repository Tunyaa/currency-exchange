package tunyaa.currencyexchange.config;

import com.zaxxer.hikari.HikariDataSource;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tunyaa.currencyexchange.currency.CurrencyRepository;
import tunyaa.currencyexchange.currency.CurrencyService;
import tunyaa.currencyexchange.currency.JdbcCurrencyRepository;
import tunyaa.currencyexchange.exchange.ExchangeService;
import tunyaa.currencyexchange.exchange.findcoefficient.FindCoefficient;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;
import tunyaa.currencyexchange.exchangerate.ExchangeRateService;
import tunyaa.currencyexchange.exchangerate.JdbcExchangeRateRepository;

@WebListener
public class AppContextListener implements ServletContextListener {

	private HikariDataSource dataSource;

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		dataSource = DataSourceFactory.create();

		try {
			sce.getServletContext().log("DB init START");

			DatabaseInitializer initializer = new DatabaseInitializer(dataSource);

			initializer.initialize();

			sce.getServletContext().log("DB init: schema applied");

			CurrencyRepository currencyRepository = new JdbcCurrencyRepository(dataSource);
			ExchangeRateRepository exchangeRateRepository = new JdbcExchangeRateRepository(dataSource);

			CurrencyService currencyService = new CurrencyService(currencyRepository);
			ExchangeRateService exchangeRateService = new ExchangeRateService(exchangeRateRepository,
					currencyRepository);
			ExchangeService exchangeService = new ExchangeService(currencyRepository,
					new FindCoefficient(exchangeRateRepository));

			ServletContext context = sce.getServletContext();

			context.setAttribute("currencyService", currencyService);
			context.setAttribute("exchangeRateService", exchangeRateService);
			context.setAttribute("exchangeService", exchangeService);

			sce.getServletContext().log("AppContextListener: services initialized");

		} catch (RuntimeException | Error e) {
			dataSource.close();
			throw e;
		}

	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		if (dataSource != null) {
			dataSource.close();
		}
	}

}
