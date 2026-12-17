package tunyaa.currencyexchange.exchange;

import java.math.BigDecimal;
import java.math.RoundingMode;

import tunyaa.currencyexchange.currency.Currency;
import tunyaa.currencyexchange.currency.CurrencyRepository;
import tunyaa.currencyexchange.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.exchange.findcoefficient.FindCoefficient;
import tunyaa.currencyexchange.util.CurrencyCodeValidator;

public class ExchangeService {

	private final CurrencyRepository currencyRepository;
	private final FindCoefficient findCoefficient;
	private final Exchange exchange;

	public ExchangeService(CurrencyRepository currencyRepository,
			FindCoefficient findCoefficient, Exchange exchange) {
		this.currencyRepository = currencyRepository;
		this.findCoefficient = findCoefficient;
		this.exchange = exchange;
	}

	public ExchangeResponse exchange(String baseCode, String targetCode, BigDecimal amount) {
		if (amount.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Amount cannot be negative.");
		}

		String normalizeBaseCode = CurrencyCodeValidator.normalizeAndValidate(baseCode);
		String normalizeTargetCode = CurrencyCodeValidator.normalizeAndValidate(targetCode);

		if (normalizeBaseCode.equals(normalizeTargetCode)) {
			throw new IllegalArgumentException("Cannot exchange currency to itself");
		}

		Currency baseCurrency = currencyRepository.findByCode(normalizeBaseCode)
				.orElseThrow(() -> new CurrencyNotFoundException(normalizeBaseCode));
		Currency targetCurrency = currencyRepository.findByCode(normalizeTargetCode)
				.orElseThrow(() -> new CurrencyNotFoundException(normalizeTargetCode));

		BigDecimal coef = findCoefficient.find(normalizeBaseCode, normalizeTargetCode);
		BigDecimal convertedAmount = exchange.calculate(amount, coef);

		return ExchangeResponse.from(baseCurrency, targetCurrency, coef.setScale(6, RoundingMode.HALF_UP), amount,
				convertedAmount);
	}

}
