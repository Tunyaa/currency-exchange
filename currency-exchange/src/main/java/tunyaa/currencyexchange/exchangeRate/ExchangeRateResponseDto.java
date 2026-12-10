package tunyaa.currencyexchange.exchangerate;

import java.math.BigDecimal;
import java.util.Currency;

import tunyaa.currencyexchange.currency.CurrencyResponseDto;

public record ExchangeRateResponseDto(
		Long id,
		CurrencyResponseDto baseCurrency,
		CurrencyResponseDto targetCurrency,
		BigDecimal rate) {
	public static ExchangeRateResponseDto from(ExchangeRate exchangeRate) {
		return new ExchangeRateResponseDto(
				exchangeRate.getId(),
				CurrencyResponseDto.from(exchangeRate.getBaseCurrency()),
				CurrencyResponseDto.from(exchangeRate.getTargetCurrency()),
				exchangeRate.getRate()
		);
	}
}
