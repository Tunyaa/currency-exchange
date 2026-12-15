package tunyaa.currencyexchange.exchangerate;

import java.io.IOException;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.util.CurrencyCodeValidator;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/exchangeRate/*")
public class ExchangeRatePairController extends HttpServlet {

	private ExchangeRateService exchangeRateService;

	@Override
	public void init() throws ServletException {
		super.init();
		this.exchangeRateService = (ExchangeRateService) getServletContext().getAttribute("exchangeRateService");
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String baseCurrencyCode;
		String targetCurrencyCode;

		String[] pair = parsePair(req.getPathInfo());
		baseCurrencyCode = pair[0];
		targetCurrencyCode = pair[1];

		ExchangeRate rate = exchangeRateService.getExchangeRate(baseCurrencyCode, targetCurrencyCode);
		JsonUtil.write(resp, 200, ExchangeRateResponse.from(rate));
	}

	@Override
	protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		String baseCurrencyCode;
		String targetCurrencyCode;

		String[] pair = parsePair(req.getPathInfo());
		baseCurrencyCode = pair[0];
		targetCurrencyCode = pair[1];

		String rate = req.getParameter("rate");

		if (rate == null) {
			JsonUtil.write(resp, 400, new ErrorResponse("Missing form field: rate"));
			return;
		}

		BigDecimal parsedRate;
		try {
			parsedRate = new BigDecimal(rate);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid rate: " + rate);
		}

		ExchangeRate updateExchangeRate = exchangeRateService.updateExchangeRate(baseCurrencyCode,
				targetCurrencyCode, parsedRate);
		JsonUtil.write(resp, 200, ExchangeRateResponse.from(updateExchangeRate));

	}

	private String[] parsePair(String pathInfo) {
		String[] codes = new String[2];

		if (pathInfo == null || pathInfo.equals("/")) {
			throw new IllegalArgumentException("Pair required");
		}

		String pair = pathInfo.substring(1);

		if (pair.length() != 6) {
			throw new IllegalArgumentException("Pair must be 6 chars, e.g. USDRUB");
		}

		codes[0] = CurrencyCodeValidator.normalizeAndValidate(pair.substring(0, 3));
		codes[1] = CurrencyCodeValidator.normalizeAndValidate(pair.substring(3));
		return codes;
	}

}
