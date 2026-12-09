package interview;

import static interview.TestSupport.EUR_USD;
import static interview.TestSupport.assertFailure;
import static interview.TestSupport.await;
import static interview.TestSupport.awaitCondition;
import static interview.TestSupport.failure;
import static interview.TestSupport.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interview.TestSupport.MutableClock;
import interview.TestSupport.Provider;
import interview.TestSupport.Worker;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class ConcurrencyExpectedTest {
  @Test
  void TestGetRate_WhenSamePairIsRequestedConcurrently_ShouldShareOneProviderCall() {

    // Arrange
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    Provider provider =
        new Provider(
            (pair, n) -> {
              started.countDown();
              await(release);
              return 1.1;
            });
    Service service = service(provider, new MutableClock());
    List<Worker> workers = new ArrayList<>();

    // Act
    try {
      workers.add(new Worker(() -> service.getRate(EUR_USD)));
      awaitCondition(
          () -> started.getCount() == 0 || workers.getFirst().done(), "Provider did not start");

      // Assert
      assertEquals(0, started.getCount(), "getRate returned before calling the provider");

      // Act
      for (int i = 1; i < 10; i++) {
        workers.add(new Worker(() -> service.getRate(EUR_USD)));
      }

      awaitCondition(
          () -> workers.stream().allMatch(Worker::blockedOrDone), "Requests did not overlap");

      // Assert
      assertEquals(1, provider.calls(), "Concurrent misses caused duplicate provider calls");
    } finally {
      release.countDown();
    }

    // Assert
    for (Worker worker : workers) {
      assertEquals(1.1, worker.get());
    }

    assertEquals(1, provider.calls());
  }

  @Test
  void TestGetRate_WhenOnePairIsWaitingForProvider_ShouldAllowOtherPairsToProceed() {

    // Arrange
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    Provider provider =
        new Provider(
            (pair, n) -> {
              if (pair.to().equals("GBP")) {
                return .85;
              }

              started.countDown();
              await(release);
              return 1.1;
            });
    Service service = service(provider, new MutableClock());

    // Act
    Worker usd = new Worker(() -> service.getRate(EUR_USD));
    try {
      awaitCondition(() -> started.getCount() == 0 || usd.done(), "USD provider did not start");

      // Assert
      assertEquals(0, started.getCount(), "getRate returned before calling the provider");

      // Act
      Worker gbp = new Worker(() -> service.getRate(new Pair("EUR", "GBP")));
      awaitCondition(() -> gbp.done() || gbp.blockedOrDone(), "GBP request did not progress");

      // Assert
      assertTrue(gbp.done(), "EUR/GBP is blocked by EUR/USD, possibly by a global provider lock");
      assertEquals(.85, gbp.get());
      assertEquals(2, provider.calls());
    } finally {
      release.countDown();
    }

    // Assert
    assertEquals(1.1, usd.get());
  }

  @Test
  void TestGetRate_WhenSharedCallFails_ShouldPropagateFailureAndAllowRetry() {

    // Arrange
    CountDownLatch started = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    RateException failure = failure();
    Provider provider =
        new Provider(
            (pair, n) -> {
              if (n == 1) {
                started.countDown();
                await(release);
                throw failure;
              }

              return 1.1;
            });
    Service service = service(provider, new MutableClock());

    // Act
    Worker leader = new Worker(() -> service.getRate(EUR_USD));
    Worker follower;
    try {
      awaitCondition(() -> started.getCount() == 0 || leader.done(), "Provider did not start");

      // Assert
      assertEquals(0, started.getCount(), "getRate returned before calling the provider");

      // Act
      follower = new Worker(() -> service.getRate(EUR_USD));
      awaitCondition(follower::blockedOrDone, "Follower did not overlap");

      // Assert
      assertFalse(follower.done(), "Follower returned before the shared call completed");
      assertEquals(1, provider.calls());
    } finally {
      release.countDown();
    }

    // Assert
    assertFailure(failure, leader::get);
    assertFailure(failure, follower::get);
    assertEquals(1, provider.calls());

    // Act
    double retriedRate = service.getRate(EUR_USD);

    // Assert
    assertEquals(1.1, retriedRate);
    assertEquals(2, provider.calls());
  }
}
