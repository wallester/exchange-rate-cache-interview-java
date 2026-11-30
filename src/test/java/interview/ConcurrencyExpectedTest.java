package interview;

import static interview.TestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class ConcurrencyExpectedTest {
    @Test
    void samePairOneCall() {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Provider provider = new Provider((pair, n) -> {
            started.countDown();
            await(release);
            return 1.1;
        });
        Service service = service(provider, new MutableClock());
        List<Worker> workers = new ArrayList<>();
        try {
            workers.add(new Worker(() -> service.getRate(EUR_USD)));
            awaitCondition(() -> started.getCount() == 0 || workers.getFirst().done(), "Provider did not start");
            assertEquals(0, started.getCount(), "getRate returned before calling the provider");
            for (int i = 1; i < 10; i++) {
                workers.add(new Worker(() -> service.getRate(EUR_USD)));
            }
            awaitCondition(() -> workers.stream().allMatch(Worker::blockedOrDone), "Requests did not overlap");
            assertEquals(1, provider.calls(), "Concurrent misses caused duplicate provider calls");
        } finally {
            release.countDown();
        }
        for (Worker worker : workers) { assertEquals(1.1, worker.get()); }
        assertEquals(1, provider.calls());
    }

    @Test
    void differentPairs() {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Provider provider = new Provider((pair, n) -> {
            if (pair.to().equals("GBP")) { return .85; }
            started.countDown();
            await(release);
            return 1.1;
        });
        Service service = service(provider, new MutableClock());
        Worker usd = new Worker(() -> service.getRate(EUR_USD));
        try {
            awaitCondition(() -> started.getCount() == 0 || usd.done(), "USD provider did not start");
            assertEquals(0, started.getCount(), "getRate returned before calling the provider");
            Worker gbp = new Worker(() -> service.getRate(new Pair("EUR", "GBP")));
            awaitCondition(() -> gbp.done() || gbp.blockedOrDone(), "GBP request did not progress");
            assertTrue(gbp.done(), "EUR/GBP is blocked by EUR/USD, possibly by a global provider lock");
            assertEquals(.85, gbp.get());
            assertEquals(2, provider.calls());
        } finally {
            release.countDown();
        }
        assertEquals(1.1, usd.get());
    }

    @Test
    void sharedErrorAndRetry() {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        RateException failure = failure();
        Provider provider = new Provider((pair, n) -> {
            if (n == 1) {
                started.countDown();
                await(release);
                throw failure;
            }
            return 1.1;
        });
        Service service = service(provider, new MutableClock());
        Worker leader = new Worker(() -> service.getRate(EUR_USD));
        Worker follower;
        try {
            awaitCondition(() -> started.getCount() == 0 || leader.done(), "Provider did not start");
            assertEquals(0, started.getCount(), "getRate returned before calling the provider");
            follower = new Worker(() -> service.getRate(EUR_USD));
            awaitCondition(follower::blockedOrDone, "Follower did not overlap");
            assertFalse(follower.done(), "Follower returned before the shared call completed");
            assertEquals(1, provider.calls());
        } finally {
            release.countDown();
        }
        assertFailure(failure, leader::get);
        assertFailure(failure, follower::get);
        assertEquals(1, provider.calls());
        assertEquals(1.1, service.getRate(EUR_USD));
        assertEquals(2, provider.calls());
    }
}
