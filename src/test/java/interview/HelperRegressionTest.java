package interview;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HelperRegressionTest {
    @Test
    void keyIncludesBothCurrencies() {
        assertNotEquals(Helpers.storageKey(new Pair("EUR", "USD")),
                Helpers.storageKey(new Pair("EUR", "GBP")));
    }

    @Test
    void keyDirectionAndStability() {
        Pair pair = new Pair("EUR", "USD");
        assertNotEquals(Helpers.storageKey(pair), Helpers.storageKey(new Pair("USD", "EUR")));
        assertEquals(Helpers.storageKey(pair), Helpers.storageKey(pair));
    }

    @Test
    void ttlExactExpiry() {
        Instant expiry = Instant.parse("2026-01-01T12:01:00Z");
        assertFalse(Helpers.isFresh(new CacheEntry(1.1, expiry), expiry));
    }

    @Test
    void ttlPositiveAndNegative() {
        Instant expiry = Instant.parse("2026-01-01T12:01:00Z");
        CacheEntry entry = new CacheEntry(1.1, expiry);
        assertTrue(Helpers.isFresh(entry, expiry.minusNanos(1)));
        assertFalse(Helpers.isFresh(entry, expiry.plusNanos(1)));
    }
}
