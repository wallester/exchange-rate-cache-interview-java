package interview;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

// Synchronization here protects test instrumentation only.
final class TestSupport {
    static final Pair EUR_USD = new Pair("EUR", "USD");

    static Service service(RateProvider provider, Clock clock) {
        return new Service(provider, clock, Duration.ofMinutes(1));
    }

    static RateException failure() {
        return new RateException(RateException.Code.PROVIDER, "Provider unavailable");
    }

    static void assertFailure(RateException expected, Runnable action) {
        Throwable actual = assertThrows(RuntimeException.class, action::run);
        while (actual != expected && actual.getCause() != null) {
            actual = actual.getCause();
        }
        assertSame(expected, actual, "Preserve the provider failure or its cause");
    }

    static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(3, TimeUnit.SECONDS), "Timed out waiting for test coordination");
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new AssertionError(failure);
        }
    }

    static void awaitCondition(BooleanSupplier condition, String message) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (!condition.getAsBoolean()) {
            if (System.nanoTime() >= deadline) {
                fail(message);
            }
            try {
                Thread.sleep(1);
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                throw new AssertionError(failure);
            }
        }
    }

    static final class MutableClock extends Clock {
        private final AtomicReference<Instant> current;
        private final ZoneId zone;

        MutableClock() {
            this(new AtomicReference<>(Instant.parse("2026-01-01T12:00:00Z")), ZoneOffset.UTC);
        }

        private MutableClock(AtomicReference<Instant> current, ZoneId zone) {
            this.current = current;
            this.zone = zone;
        }

        void advance(Duration duration) {
            current.updateAndGet(now -> now.plus(duration));
        }

        @Override public Instant instant() { return current.get(); }
        @Override public ZoneId getZone() { return zone; }
        @Override public Clock withZone(ZoneId zone) { return new MutableClock(current, zone); }
    }

    @FunctionalInterface
    interface Quote {
        double get(Pair pair, int callNumber);
    }

    static final class Provider implements RateProvider {
        private final AtomicInteger count = new AtomicInteger();
        private final Quote quote;

        Provider(Quote quote) { this.quote = quote; }
        int calls() { return count.get(); }

        @Override
        public double getRate(Pair pair) {
            return quote.get(pair, count.incrementAndGet());
        }
    }

    static final class Worker {
        private final FutureTask<Double> result;
        private final Thread thread;
        private final CountDownLatch entered = new CountDownLatch(1);

        Worker(Callable<Double> call) {
            result = new FutureTask<>(() -> {
                entered.countDown();
                return call.call();
            });
            thread = Thread.ofPlatform().daemon().unstarted(result);
            thread.start();
            await(entered);
        }

        boolean done() { return result.isDone(); }

        boolean blockedOrDone() {
            Thread.State state = thread.getState();
            return done() || state == Thread.State.WAITING || state == Thread.State.TIMED_WAITING
                    || state == Thread.State.BLOCKED;
        }

        double get() {
            try {
                return result.get(3, TimeUnit.SECONDS);
            } catch (ExecutionException failure) {
                if (failure.getCause() instanceof RuntimeException runtime) {
                    throw runtime;
                }
                throw new AssertionError(failure.getCause());
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                throw new AssertionError(failure);
            } catch (java.util.concurrent.TimeoutException failure) {
                throw new AssertionError("getRate did not finish", failure);
            }
        }
    }
}
