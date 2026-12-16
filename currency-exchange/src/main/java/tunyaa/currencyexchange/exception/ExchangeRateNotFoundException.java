package tunyaa.currencyexchange.exception;

public class ExchangeRateNotFoundException extends RuntimeException {

    public ExchangeRateNotFoundException(String code) {
        super(code);
    }

}
