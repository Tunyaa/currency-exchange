package tunyaa.currencyexchange.exchange.findcoefficient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import tunyaa.currencyexchange.common.exception.RateNotFoundException;
import tunyaa.currencyexchange.exchangerate.ExchangeRate;

public class FindCoefficient {

    public BigDecimal find(List<ExchangeRate> rates, String from, String to) {
        return findDirect(rates, from, to)
                .or(() -> findReverse(rates, from, to))
                .or(() -> findTransit(rates, from, to))
                .orElseThrow(() -> new RateNotFoundException(from, to));
    }

    private Optional<BigDecimal> findDirect(List<ExchangeRate> rates, String from, String to) {
        return findCoefficientBetween(rates, from, to);
    }

    private Optional<BigDecimal> findReverse(List<ExchangeRate> rates, String from, String to) {
        return findCoefficientBetween(rates, to, from)
                .map(rate -> BigDecimal.ONE.divide(rate, 20, RoundingMode.HALF_UP));
    }

    private Optional<BigDecimal> findTransit(List<ExchangeRate> rates, String from, String to) {
        Optional<BigDecimal> fromToUsd = findReverse(rates, from, "USD");

        Optional<BigDecimal> usdToTarget = findCoefficientBetween(rates, "USD", to);

        if (fromToUsd.isPresent() && usdToTarget.isPresent()) {
            return Optional.of(
                    fromToUsd.get().multiply(usdToTarget.get()));
        }

        return Optional.empty();
    }

    private Optional<BigDecimal> findCoefficientBetween(List<ExchangeRate> rates, String from, String to) {
        for (ExchangeRate rate : rates) {
            if (rate.getBaseCurrency().getCode().equals(from) && rate.getTargetCurrency().getCode().equals(to)) {
                return Optional.of(rate.getRate());
            }
        }
        return Optional.empty();
    }
}
