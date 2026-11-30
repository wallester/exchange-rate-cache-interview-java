package interview;

import java.util.Map;

// Immutable sample data. No cache or request coalescing is implemented here.
public final class FixtureProvider implements RateProvider {
    private static final Map<Pair, Double> QUOTES = Map.of(
            new Pair("EUR", "USD"), 1.10,
            new Pair("EUR", "GBP"), 0.85,
            new Pair("USD", "EUR"), 0.90);

    @Override
    public double getRate(Pair pair) {
        Double rate = QUOTES.get(pair);
        if (rate == null) {
            throw new RateException(RateException.Code.UNSUPPORTED_PAIR, "Unsupported currency pair");
        }
        return rate;
    }
}
