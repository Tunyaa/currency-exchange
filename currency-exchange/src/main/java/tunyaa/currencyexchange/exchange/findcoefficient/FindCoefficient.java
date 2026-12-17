package tunyaa.currencyexchange.exchange.findcoefficient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import tunyaa.currencyexchange.exception.RateNotFoundException;
import tunyaa.currencyexchange.exchangerate.ExchangeRate;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;

public class FindCoefficient {

	public BigDecimal find(ExchangeRateRepository repository, String from, String to) {
		return findDirect(repository, from, to)
				.or(() -> findReverse(repository, from, to))
				.or(() -> findTransit(repository, from, to))
				.orElseThrow(() -> new RateNotFoundException(from, to));
	}

	private Optional<BigDecimal> findDirect(ExchangeRateRepository repository, String from, String to) {
		return findCoefficientBetween(repository, from, to);
	}

	private Optional<BigDecimal> findReverse(ExchangeRateRepository repository, String from, String to) {
		return findCoefficientBetween(repository, to, from)
				.map(rate -> BigDecimal.ONE.divide(rate, 20, RoundingMode.HALF_UP));
	}

	private Optional<BigDecimal> findTransit(ExchangeRateRepository repository, String from, String to) {
	    /*		Optional<BigDecimal> fromToUsd = findReverse(repository, from, "USD");
		
		Optional<BigDecimal> usdToTarget = findCoefficientBetween(repository, "USD", to);
		
		if (fromToUsd.isPresent() && usdToTarget.isPresent()) {
			return Optional.of(
					fromToUsd.get().multiply(usdToTarget.get()));
		}
		
		return Optional.empty();*/
		findReverse(repository, from, to);
	}

	private Optional<BigDecimal> findCoefficientBetween(ExchangeRateRepository repository, String from, String to) {
		/*
		 * for (ExchangeRate rate : repository) {
		 * if (rate.getBaseCurrency().getCode().equals(from) &&
		 * rate.getTargetCurrency().getCode().equals(to)) {
		 * return Optional.of(rate.getRate());
		 * }
		 * }
		 * return Optional.empty();
		 */
		Optional<ExchangeRate> pair = repository.findByPair(from, to);

		if (!pair.isEmpty()) {
			return Optional.of(pair.get().getRate());
		}
		return Optional.empty();

	}
}
