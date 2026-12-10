package tunyaa.currencyexchange.currency;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import tunyaa.currencyexchange.common.AppContext;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.util.JsonUtil;

@WebServlet("/currency/*")
public class CurrencyController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            JsonUtil.write(resp, 400, Map.of("message", "Code required"));
            return;
        }

        String code = pathInfo.substring(1);
        try {
            Currency currency = AppContext.CURRENCY_SERVICE.getCurrency(code);
            JsonUtil.write(resp, 200, CurrencyResponseDto.from(currency));
        } catch (CurrencyNotFoundException e) {
            JsonUtil.write(resp, 404, Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            JsonUtil.write(resp, 400, Map.of("message", e.getMessage()));
        }
    }

}
