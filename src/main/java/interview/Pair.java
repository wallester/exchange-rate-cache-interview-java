package interview;

import java.util.Locale;

public record Pair(String from, String to) {
    public static Pair parse(String from, String to) {
        String source = normalize(from);
        String target = normalize(to);
        if (!source.matches("[A-Z]{3}") || !target.matches("[A-Z]{3}")) {
            throw new RateException(RateException.Code.INVALID_PAIR, "Use three-letter currency codes");
        }
        return new Pair(source, target);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
