package tunyaa.currencyexchange.exchange;

import java.math.BigDecimal;

import tunyaa.currencyexchange.currency.Currency;
import tunyaa.currencyexchange.currency.CurrencyResponseDto;

public record ExchangeResponse(
		CurrencyResponseDto baseCurrency,
		CurrencyResponseDto targetCurrency,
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
				CurrencyResponseDto.from(base),
				CurrencyResponseDto.from(target),
				rate, amount, convertedAmount);
	}
}
