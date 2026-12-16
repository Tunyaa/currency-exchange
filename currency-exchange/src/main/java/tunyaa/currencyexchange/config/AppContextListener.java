package tunyaa.currencyexchange.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tunyaa.currencyexchange.currency.CurrencyRepository;
import tunyaa.currencyexchange.currency.CurrencyService;
import tunyaa.currencyexchange.currency.JdbcCurrencyRepository;
import tunyaa.currencyexchange.exchange.Exchange;
import tunyaa.currencyexchange.exchange.ExchangeService;
import tunyaa.currencyexchange.exchange.findcoefficient.FindCoefficient;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;
import tunyaa.currencyexchange.exchangerate.ExchangeRateService;
import tunyaa.currencyexchange.exchangerate.JdbcExchangeRateRepository;

@WebListener
public class AppContextListener implements ServletContextListener {

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		CurrencyRepository currencyRepository = new JdbcCurrencyRepository();
		ExchangeRateRepository exchangeRateRepository = new JdbcExchangeRateRepository();

		CurrencyService currencyService = new CurrencyService(currencyRepository);
		ExchangeRateService exchangeRateService = new ExchangeRateService(exchangeRateRepository,
				currencyRepository);
		ExchangeService exchangeService = new ExchangeService(exchangeRateRepository, currencyRepository,
				new FindCoefficient(), new Exchange());

		ServletContext context = sce.getServletContext();

		context.setAttribute("currencyService", currencyService);
		context.setAttribute("exchangeRateService", exchangeRateService);
		context.setAttribute("exchangeService", exchangeService);

		sce.getServletContext().log("AppContextListener: services initialized");
		
	}

}
