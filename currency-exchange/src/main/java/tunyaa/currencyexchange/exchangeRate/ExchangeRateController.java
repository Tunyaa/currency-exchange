package tunyaa.currencyexchange.exchangerate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.exception.DuplicateException;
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

		try {
			if (baseCurrencyCode == null || targetCurrencyCode == null || rate == null) {
				JsonUtil.write(resp, 400,
						new ErrorResponse("Missing form fields: baseCurrencyCode, targetCurrencyCode, rate"));
				return;
			}

			ExchangeRate created = exchangeRateService
					.addExchangeRate(baseCurrencyCode, targetCurrencyCode, new BigDecimal(rate));
			JsonUtil.write(resp, 201, ExchangeRateResponse.from(created));
		} catch (NumberFormatException e) {
			JsonUtil.write(resp, 400, new ErrorResponse("Invalid rate"));
		} catch (DuplicateException e) {
			JsonUtil.write(resp, 409, new ErrorResponse(e.getMessage()));
		} catch (CurrencyNotFoundException e) {
			JsonUtil.write(resp, 404, new ErrorResponse(e.getMessage()));
		} catch (IllegalArgumentException e) {
			JsonUtil.write(resp, 400, new ErrorResponse(e.getMessage()));
		} catch (RuntimeException e) {
			JsonUtil.write(resp, 400, new ErrorResponse(e.getMessage()));
		}
	}

}
