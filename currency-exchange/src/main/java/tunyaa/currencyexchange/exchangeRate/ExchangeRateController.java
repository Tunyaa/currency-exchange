package tunyaa.currencyexchange.exchangerate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import tunyaa.currencyexchange.common.AppContext;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.exception.DuplicateException;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/exchangeRates")
public class ExchangeRateController extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		List<ExchangeRateResponse> dtos = AppContext.EXCHANGE_RATE_SERVICE.getExchangeRates()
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
			ExchangeRate created = AppContext.EXCHANGE_RATE_SERVICE.addExchangeRate(baseCurrencyCode,
					targetCurrencyCode, new BigDecimal(rate));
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
