package tunyaa.currencyexchange.currency;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.exception.DuplicateException;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/currencies")
public class CurrencyListController extends HttpServlet {

	private CurrencyService currencyService;

	@Override
	public void init() throws ServletException {
		super.init();
		currencyService = (CurrencyService) getServletContext().getAttribute("currencyService");
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		List<CurrencyResponse> dtos = currencyService.getCurrencies()
				.stream()
				.map(CurrencyResponse::from)
				.toList();

		JsonUtil.write(resp, 200, dtos);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		String name = req.getParameter("name");
		String code = req.getParameter("code");
		String sign = req.getParameter("sign");

		if (name == null || code == null || sign == null) {
			JsonUtil.write(resp, 400, new ErrorResponse("Missing form fields: name, code, sign"));
			return;
		}

		try {
			Currency created = currencyService.addCurrency(name, code, sign);
			JsonUtil.write(resp, 201, CurrencyResponse.from(created));
		} catch (DuplicateException e) {
			JsonUtil.write(resp, 409, new ErrorResponse(e.getMessage()));
		} catch (RuntimeException e) {
			JsonUtil.write(resp, 400, new ErrorResponse(e.getMessage()));
		}
	}

}
