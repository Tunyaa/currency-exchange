package tunyaa.currencyexchange.currency;

public record CurrencyResponse(
        long id,
        String name,
        String code,
        String sign
        ) {

    public static CurrencyResponse from(Currency currency) {
        return new CurrencyResponse(currency.getId(), currency.getName(), currency.getCode(),
                currency.getSign());
    }
}
