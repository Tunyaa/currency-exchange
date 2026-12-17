package tunyaa.currencyexchange.exchange.findcoefficient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import tunyaa.currencyexchange.exception.RateNotFoundException;
import tunyaa.currencyexchange.exchangerate.ExchangeRate;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;

public class FindCoefficient {
	private final ExchangeRateRepository repository;
	private final static int SCALE = 20;
	private final static RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

	public FindCoefficient(ExchangeRateRepository repository) {
		this.repository = repository;

	}

	public BigDecimal find(String from, String to) {
		return findDirect(from, to)
				.or(() -> findReverse(from, to))
				.or(() -> findTransit(from, to))
				.orElseThrow(() -> new RateNotFoundException(from, to));
	}

	private Optional<BigDecimal> findDirect(String from, String to) {
		return findCoefficientBetween(from, to);
	}

	private Optional<BigDecimal> findReverse(String from, String to) {
		return findCoefficientBetween(to, from)
				.map(rate -> BigDecimal.ONE.divide(rate, SCALE, ROUNDING_MODE));
	}

	private Optional<BigDecimal> findTransit(String from, String to) {
		Optional<BigDecimal> fromToUsd = findReverse(from, "USD");

		Optional<BigDecimal> usdToTarget = findDirect("USD", to);

		return fromToUsd.flatMap(first -> usdToTarget.map(first::multiply));

	}

	private Optional<BigDecimal> findCoefficientBetween(String from, String to) {
		return repository.findByPair(from, to)
				.map(ExchangeRate::getRate);

	}
}
