package tunyaa.currencyexchange.exchange;

import java.io.IOException;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.exception.RateNotFoundException;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/exchange")
public class ExchangeController extends HttpServlet {

	private ExchangeService exchangeService;

	@Override
	public void init() throws ServletException {
		super.init();
		this.exchangeService = (ExchangeService) getServletContext().getAttribute("exchangeService");
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String baseCurrencyCode = req.getParameter("from");
		String targetCurrencyCode = req.getParameter("to");
		String amountStr = req.getParameter("amount");

		if (baseCurrencyCode == null || targetCurrencyCode == null || amountStr == null) {
			JsonUtil.write(resp, 400, new ErrorResponse("Missing parameters"));
			return;
		}

		try {
			BigDecimal amount = new BigDecimal(amountStr);

			ExchangeResponse exchangeResponse = exchangeService.exchange(baseCurrencyCode, targetCurrencyCode, amount);
			JsonUtil.write(resp, 200, exchangeResponse);
		} catch (NumberFormatException e) {
			JsonUtil.write(resp, 400, new ErrorResponse("Invalid amount"));
		} catch (IllegalArgumentException e) {
			JsonUtil.write(resp, 400, new ErrorResponse(e.getMessage()));
		} catch (RateNotFoundException e) {
			JsonUtil.write(resp, 404, new ErrorResponse(e.getMessage()));
		}

	}

}
