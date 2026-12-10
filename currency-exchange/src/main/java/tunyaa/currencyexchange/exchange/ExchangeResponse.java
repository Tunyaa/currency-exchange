package tunyaa.currencyexchange.exchange;

import java.math.BigDecimal;

import tunyaa.currencyexchange.currency.Currency;
import tunyaa.currencyexchange.currency.CurrencyResponse;

public record ExchangeResponse(
		CurrencyResponse baseCurrency,
		CurrencyResponse targetCurrency,
		BigDecimal rate,
		BigDecimal amount,
		BigDecimal convertedAmount) {
	public static ExchangeResponse from(
			Currency base,
			Currency target,
			BigDecimal rate,
			BigDecimal amount,
			BigDecimal convertedAmount

	) {
		return new ExchangeResponse(
				CurrencyResponse.from(base),
				CurrencyResponse.from(target),
				rate, amount, convertedAmount);
	}
}
