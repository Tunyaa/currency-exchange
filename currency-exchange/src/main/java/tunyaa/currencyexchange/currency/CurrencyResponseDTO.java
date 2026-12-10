package tunyaa.currencyexchange.currency;

public record CurrencyResponseDto(
        long id,
        String name,
        String code,
        String sign
        ) {

    public static CurrencyResponseDto from(Currency currency) {
        return new CurrencyResponseDto(currency.getId(), currency.getName(), currency.getCode(),
                currency.getSign());
    }
}
