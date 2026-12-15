package tunyaa.currencyexchange.exchangerate;

import java.math.BigDecimal;
import java.util.List;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.exception.ExchangeRateNotFoundException;
import tunyaa.currencyexchange.common.util.CurrencyCodeValidator;
import tunyaa.currencyexchange.currency.Currency;
import tunyaa.currencyexchange.currency.CurrencyRepository;

public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;

    public ExchangeRateService(ExchangeRateRepository exchangeRateRepository, CurrencyRepository currencyRepository) {
        this.exchangeRateRepository = exchangeRateRepository;
        this.currencyRepository = currencyRepository;
    }

    public List<ExchangeRate> getExchangeRates() {
        return exchangeRateRepository.findAll();
    }

    public ExchangeRate getExchangeRate(String baseCode, String targetCode) {
        String normalizeBaseCode = CurrencyCodeValidator.normalizeAndValidate(baseCode);
        String normalizeTargetCode = CurrencyCodeValidator.normalizeAndValidate(targetCode);
        return exchangeRateRepository.findByPair(normalizeBaseCode, normalizeTargetCode)
                .orElseThrow(() -> new ExchangeRateNotFoundException("ExchangeRate not found! " + normalizeBaseCode + " - " + normalizeTargetCode + "."));
    }

    public ExchangeRate addExchangeRate(String baseCode, String targetCode, BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rate must be positive");
        }

        String normalizeBaseCode = CurrencyCodeValidator.normalizeAndValidate(baseCode);
        String normalizeTargetCode = CurrencyCodeValidator.normalizeAndValidate(targetCode);

        if (normalizeBaseCode.equals(normalizeTargetCode)) {
            throw new IllegalArgumentException("Cannot create a exchange rate to itself");
        }

        Currency baseCurrency = currencyRepository.findByCode(normalizeBaseCode).orElseThrow(() -> new CurrencyNotFoundException(normalizeBaseCode));
        Currency targetCurrency = currencyRepository.findByCode(normalizeTargetCode).orElseThrow(() -> new CurrencyNotFoundException(normalizeTargetCode));
        ExchangeRate exchangeRate = new ExchangeRate(baseCurrency, targetCurrency, rate);
        return exchangeRateRepository.save(exchangeRate);
    }

    public ExchangeRate updateExchangeRate(String baseCode, String targetCode, BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rate must be positive");
        }

        String normalizeBaseCode = CurrencyCodeValidator.normalizeAndValidate(baseCode);
        String normalizeTargetCode = CurrencyCodeValidator.normalizeAndValidate(targetCode);

        if (normalizeBaseCode.equals(normalizeTargetCode)) {
            throw new IllegalArgumentException("Base currency matches the target currency");
        }

        ExchangeRate existing = getExchangeRate(
                normalizeBaseCode,
                normalizeTargetCode);

        ExchangeRate updated = new ExchangeRate(
                existing.getId(),
                existing.getBaseCurrency(),
                existing.getTargetCurrency(),
                rate);

        return exchangeRateRepository.update(updated);
    }
}
