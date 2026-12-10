package tunyaa.currencyexchange.currency;

public record CurrencyResponseDTO(
        long id,
        String name,
        String code,
        String sign
        ) {

    public static CurrencyResponseDTO from(Currency currency) {
        return new CurrencyResponseDTO(currency.getId(), currency.getName(), currency.getCode(),
                currency.getSign());
    }
}
