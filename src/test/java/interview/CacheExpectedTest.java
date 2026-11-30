package interview;

import static interview.TestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(5)
class CacheExpectedTest {
    @Test
    void cacheAndPairs() {
        Provider provider = new Provider((pair, n) -> new FixtureProvider().getRate(pair));
        Service service = service(provider, new MutableClock());
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(.85, service.getRate(new Pair("EUR", "GBP")));
        assertEquals(.9, service.getRate(new Pair("USD", "EUR")));
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(3, provider.calls());
    }

    @Test
    void sameCurrency() {
        Provider provider = new Provider((pair, n) -> { throw failure(); });
        assertEquals(1, service(provider, new MutableClock()).getRate(new Pair("EUR", "EUR")));
        assertEquals(0, provider.calls());
    }

    @Test
    void ttlFromCompletion() {
        MutableClock clock = new MutableClock();
        Provider provider = new Provider((pair, n) -> {
            clock.advance(Duration.ofSeconds(15));
            return n;
        });
        Service service = service(provider, clock);
        assertEquals(1, service.getRate(EUR_USD));
        clock.advance(Duration.ofMinutes(1).minusNanos(1));
        assertEquals(1, service.getRate(EUR_USD));
        assertEquals(1, provider.calls());
        clock.advance(Duration.ofNanos(1));
        assertEquals(2, service.getRate(EUR_USD));
        assertEquals(2, provider.calls());
    }

    @Test
    void errorRetry() {
        RateException failure = failure();
        Provider provider = new Provider((pair, n) -> {
            if (n == 1) { throw failure; }
            return 1.1;
        });
        Service service = service(provider, new MutableClock());
        assertFailure(failure, () -> service.getRate(EUR_USD));
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(2, provider.calls());
    }

    @Test
    void expiredNoStale() {
        MutableClock clock = new MutableClock();
        RateException failure = failure();
        Provider provider = new Provider((pair, n) -> {
            if (n == 1) { return 1.1; }
            throw failure;
        });
        Service service = service(provider, clock);
        assertEquals(1.1, service.getRate(EUR_USD));
        clock.advance(Duration.ofMinutes(1));
        assertFailure(failure, () -> service.getRate(EUR_USD));
        assertFailure(failure, () -> service.getRate(EUR_USD));
        assertEquals(3, provider.calls());
    }
}
