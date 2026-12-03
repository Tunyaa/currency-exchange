package tunyaa.currencyexchange.exchange.findcoefficient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import tunyaa.currencyexchange.common.exception.RateNotFoundException;
import tunyaa.currencyexchange.exchangerate.ExchangeRate;

public class FindCoefficient {

    public BigDecimal find(List<ExchangeRate> rates, String from, String to) {
        BigDecimal direct = findDirect(rates, from, to);
        if (direct != null) {
            return direct;
        }

        BigDecimal reverse = findReverse(rates, from, to);
        if (reverse != null) {
            return reverse;
        }

        BigDecimal transit = findTransit(rates, from, to);
        if (transit != null) {
            return transit;
        }

        throw new RateNotFoundException(from, to);
    }

    private BigDecimal findDirect(List<ExchangeRate> rates, String from, String to) {
        for (ExchangeRate exchangeRate : rates) {
            if (exchangeRate.getBaseCurrency().getCode().equals(from) && exchangeRate.getTargetCurrency().getCode().equals(to)) {
                return exchangeRate.getRate();
            }
        }
        return null;
    }

    private BigDecimal findReverse(List<ExchangeRate> rates, String from, String to) {
        for (ExchangeRate exchangeRate : rates) {
            if (exchangeRate.getTargetCurrency().getCode().equals(from) && exchangeRate.getBaseCurrency().getCode().equals(to)) {
                return BigDecimal.ONE.divide(exchangeRate.getRate(), 20, RoundingMode.HALF_UP);

            }
        }
        return null;
    }

    private BigDecimal findTransit(List<ExchangeRate> rates, String from, String to) {
        BigDecimal fromToUsd = findCoefficientBetween(rates, from, "USD");
        if (fromToUsd == null) {
            return null;
        }

        BigDecimal usdToTarget = findCoefficientBetween(rates, "USD", to);
        if (usdToTarget == null) {
            return null;
        }

        return fromToUsd.multiply(usdToTarget);
    }

    private BigDecimal findCoefficientBetween(List<ExchangeRate> rates, String from, String to) {
        for (ExchangeRate rate : rates) {
            if (rate.getBaseCurrency().equals(from) && rate.getTargetCurrency().equals(to)) {
                return rate.getRate();
            }
        }
        throw new RateNotFoundException(from, to);
    }
}
