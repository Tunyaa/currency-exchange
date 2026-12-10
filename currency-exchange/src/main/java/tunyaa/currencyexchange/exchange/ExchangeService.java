package tunyaa.currencyexchange.exchange;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.util.CurrencyCodeValidator;
import tunyaa.currencyexchange.currency.Currency;
import tunyaa.currencyexchange.currency.CurrencyRepository;
import tunyaa.currencyexchange.exchangerate.ExchangeRate;
import tunyaa.currencyexchange.exchangerate.ExchangeRateRepository;
import tunyaa.currencyexchange.exchange.findcoefficient.FindCoefficient;

public class ExchangeService {
    
    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;
    private final FindCoefficient findCoefficient;
    private final Exchange exchange;
    
    public ExchangeService(ExchangeRateRepository exchangeRateRepository, CurrencyRepository currencyRepository, FindCoefficient findCoefficient, Exchange exchange) {
        this.exchangeRateRepository = exchangeRateRepository;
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
        
        List<ExchangeRate> rates = exchangeRateRepository.findAll();
        BigDecimal coef = findCoefficient.find(rates, normalizeBaseCode, normalizeTargetCode);
        BigDecimal convertedAmount = exchange.calculate(amount, coef);
        
        Currency baseCurrency = currencyRepository.findByCode(normalizeBaseCode)
                .orElseThrow(() -> new CurrencyNotFoundException(normalizeBaseCode));
        Currency targetCurrency = currencyRepository.findByCode(normalizeTargetCode)
                .orElseThrow(() -> new CurrencyNotFoundException(normalizeTargetCode));
        
        return ExchangeResponse.from(baseCurrency, targetCurrency, coef.setScale(6, RoundingMode.HALF_UP), amount, convertedAmount);
    }
    
}
