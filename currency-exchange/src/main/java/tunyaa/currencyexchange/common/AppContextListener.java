package tunyaa.currencyexchange.common;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import tunyaa.currencyexchange.currency.CurrencyRepository;
import tunyaa.currencyexchange.currency.CurrencyService;
import tunyaa.currencyexchange.currency.JdbcCurrencyRepository;
import tunyaa.currencyexchange.exchange.Exchange;
import tunyaa.currencyexchange.exchange.ExchangeService;
import tunyaa.currencyexchange.exchange.findcoefficient.FindCoefficient;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;
import tunyaa.currencyexchange.exchangerate.ExchangeRateService;
import tunyaa.currencyexchange.exchangerate.JdbcExchangeRateRepository;

public class AppContextListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		CurrencyRepository CURRENCY_REPOSITORY = new JdbcCurrencyRepository();
		ExchangeRateRepository EXCHANGE_RATE_REPOSITORY = new JdbcExchangeRateRepository();

		CurrencyService CURRENCY_SERVICE = new CurrencyService(CURRENCY_REPOSITORY);
		ExchangeRateService EXCHANGE_RATE_SERVICE = new ExchangeRateService(EXCHANGE_RATE_REPOSITORY,
				CURRENCY_REPOSITORY);
		ExchangeService EXCHANGE_SERVICE = new ExchangeService(EXCHANGE_RATE_REPOSITORY, CURRENCY_REPOSITORY,
				new FindCoefficient(), new Exchange());

		ServletContext context = sce.getServletContext();

		context.setAttribute("CURRENCY_SERVICE", CURRENCY_SERVICE);
		context.setAttribute("EXCHANGE_RATE_SERVICE", EXCHANGE_RATE_SERVICE);
		context.setAttribute("EXCHAGE_SERVICE", EXCHANGE_SERVICE);
		
	}

}
