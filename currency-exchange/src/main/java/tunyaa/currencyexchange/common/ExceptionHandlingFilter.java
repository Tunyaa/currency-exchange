package tunyaa.currencyexchange.common;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.exception.DuplicateException;
import tunyaa.currencyexchange.common.exception.ExchangeRateNotFoundException;
import tunyaa.currencyexchange.common.exception.RateNotFoundException;
import tunyaa.currencyexchange.common.exception.RepositoryException;
import tunyaa.currencyexchange.common.util.ErrorResponse;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebFilter("/*")
public class ExceptionHandlingFilter extends HttpFilter {

	@Override
	protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		try {
			chain.doFilter(req, res);
		} catch (DuplicateException e) {
			JsonUtil.write(res, 409, new ErrorResponse(e.getMessage()));
		} catch (CurrencyNotFoundException | ExchangeRateNotFoundException | RateNotFoundException e) {
			JsonUtil.write(res, 404, new ErrorResponse(e.getMessage()));
		} catch (IllegalArgumentException e) {
			JsonUtil.write(res, 400, new ErrorResponse(e.getMessage()));
		} catch (RepositoryException e) {
			req.getServletContext().log("Repository error", e);
			JsonUtil.write(res, 500, new ErrorResponse("Server error"));
		} catch (Exception e) {
			req.getServletContext().log("Unexpected error", e);
			JsonUtil.write(res, 500, new ErrorResponse("Server error"));
		}
	}
}
