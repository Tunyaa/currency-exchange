package tunyaa.currencyexchange.exchangerate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/exchangeRates")
public class ExchangeRateController extends HttpServlet {

	private ExchangeRateService exchangeRateService;

	@Override
	public void init() throws ServletException {
		super.init();
		this.exchangeRateService = (ExchangeRateService) getServletContext().getAttribute("exchangeRateService");
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		List<ExchangeRateResponse> dtos = exchangeRateService.getExchangeRates()
				.stream()
				.map(ExchangeRateResponse::from)
				.toList();

		JsonUtil.write(resp, 200, dtos);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String baseCurrencyCode = req.getParameter("baseCurrencyCode");
		String targetCurrencyCode = req.getParameter("targetCurrencyCode");
		String rate = req.getParameter("rate");

		if (baseCurrencyCode == null || targetCurrencyCode == null || rate == null) {
			JsonUtil.write(resp, 400,
					new ErrorResponse("Missing form fields: baseCurrencyCode, targetCurrencyCode, rate"));
			return;
		}


		BigDecimal parsedRate;
		try {
			parsedRate =  new BigDecimal(rate);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid rate: " + rate);
		}

		ExchangeRate created = exchangeRateService
				.addExchangeRate(baseCurrencyCode, targetCurrencyCode, parsedRate);
		JsonUtil.write(resp, 201, ExchangeRateResponse.from(created));
	}

}
