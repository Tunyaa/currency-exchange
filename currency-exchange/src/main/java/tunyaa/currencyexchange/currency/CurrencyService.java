package tunyaa.currencyexchange.currency;

import java.util.List;
import tunyaa.currencyexchange.common.exception.CurrencyNotFoundException;
import tunyaa.currencyexchange.common.util.CurrencyCodeValidator;

public class CurrencyService {

    private final CurrencyRepository currencyRepository;

    public CurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    public List<Currency> getCurrencies() {
        return currencyRepository.findAll();
    }

    public Currency getCurrency(String code) {
        String normalizeCode = CurrencyCodeValidator.normalizeAndValidate(code);
        return currencyRepository.findByCode(normalizeCode)
                .orElseThrow(() -> new CurrencyNotFoundException(normalizeCode));
    }

    public Currency addCurrency(String name, String code, String sign) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Currency name is required");
        }
        if (sign == null || sign.isBlank()) {
            throw new IllegalArgumentException("Currency sign is required");
        }
        code = CurrencyCodeValidator.normalizeAndValidate(code);
        return currencyRepository.save(name.trim(), code, sign.trim());
    }

}
