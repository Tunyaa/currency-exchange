package tunyaa.currencyexchange.common.util;

public class CurrencyCodeValidator {

    public static String normalizeAndValidate(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Currency code is required");
        }
        String normalizedCode = code.trim().toUpperCase();

        if (normalizedCode.matches("[A-Z]{3}")) {
            return normalizedCode;
        }

        throw new IllegalArgumentException(
                "Invalid currency code '" + code + "': must be 3 Latin letters (e.g. USD)");
    }

    public static boolean isValid(String code) {
        try {
            normalizeAndValidate(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
