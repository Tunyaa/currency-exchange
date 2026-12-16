package tunyaa.currencyexchange.exchangerate;

import java.math.BigDecimal;


import tunyaa.currencyexchange.currency.CurrencyResponse;

public record ExchangeRateResponse(
		long id,
		CurrencyResponse baseCurrency,
		CurrencyResponse targetCurrency,
		BigDecimal rate) {
	public static ExchangeRateResponse from(ExchangeRate exchangeRate) {
		return new ExchangeRateResponse(
				exchangeRate.getId(),
				CurrencyResponse.from(exchangeRate.getBaseCurrency()),
				CurrencyResponse.from(exchangeRate.getTargetCurrency()),
				exchangeRate.getRate()
		);
	}
}
