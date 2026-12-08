package interview;

import static interview.TestSupport.EUR_USD;
import static interview.TestSupport.assertFailure;
import static interview.TestSupport.failure;
import static interview.TestSupport.service;
import static org.junit.jupiter.api.Assertions.assertEquals;

import interview.TestSupport.MutableClock;
import interview.TestSupport.Provider;
import interview.adapter.provider.FixtureProvider;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(5)
class CacheExpectedTest {
  @Test
  void TestGetRate_WhenRequestsIncludeMultiplePairs_ShouldCacheEachPairIndependently() {

    // Arrange
    Provider provider = new Provider((pair, n) -> new FixtureProvider().getRate(pair));
    Service service = service(provider, new MutableClock());

    // Act
    double eurUsd = service.getRate(EUR_USD);
    double cachedEurUsd = service.getRate(EUR_USD);
    double eurGbp = service.getRate(new Pair("EUR", "GBP"));
    double usdEur = service.getRate(new Pair("USD", "EUR"));
    double eurUsdAfterOtherPairs = service.getRate(EUR_USD);

    // Assert
    assertEquals(1.1, eurUsd);
    assertEquals(1.1, cachedEurUsd);
    assertEquals(.85, eurGbp);
    assertEquals(.9, usdEur);
    assertEquals(1.1, eurUsdAfterOtherPairs);
    assertEquals(3, provider.calls());
  }

  @Test
  void TestGetRate_WhenCurrenciesMatch_ShouldReturnOneWithoutCallingProvider() {

    // Arrange
    Provider provider =
        new Provider(
            (pair, n) -> {
              throw failure();
            });
    Service service = service(provider, new MutableClock());
    Pair pair = new Pair("EUR", "EUR");

    // Act
    double rate = service.getRate(pair);

    // Assert
    assertEquals(1, rate);
    assertEquals(0, provider.calls());
  }

  @Test
  void TestGetRate_WhenProviderResponseIsDelayed_ShouldRefreshAtTtlAfterCompletion() {

    // Arrange
    MutableClock clock = new MutableClock();
    Provider provider =
        new Provider(
            (pair, n) -> {
              clock.advance(Duration.ofSeconds(15));
              return n;
            });
    Service service = service(provider, clock);
    assertEquals(1, service.getRate(EUR_USD));

    // Act
    clock.advance(Duration.ofMinutes(1).minusNanos(1));
    double rateBeforeExpiry = service.getRate(EUR_USD);

    // Assert
    assertEquals(1, rateBeforeExpiry);
    assertEquals(1, provider.calls());

    // Act
    clock.advance(Duration.ofNanos(1));
    double rateAtExpiry = service.getRate(EUR_USD);

    // Assert
    assertEquals(2, rateAtExpiry);
    assertEquals(2, provider.calls());
  }

  @Test
  void TestGetRate_WhenProviderFails_ShouldRetryAndCacheSuccessfulRate() {

    // Arrange
    RateException failure = failure();
    Provider provider =
        new Provider(
            (pair, n) -> {
              if (n == 1) {
                throw failure;
              }

              return 1.1;
            });
    Service service = service(provider, new MutableClock());
    assertFailure(failure, () -> service.getRate(EUR_USD));

    // Act
    double retriedRate = service.getRate(EUR_USD);
    double cachedRate = service.getRate(EUR_USD);

    // Assert
    assertEquals(1.1, retriedRate);
    assertEquals(1.1, cachedRate);
    assertEquals(2, provider.calls());
  }

  @Test
  void TestGetRate_WhenExpiredRateCannotBeRefreshed_ShouldPropagateFailure() {

    // Arrange
    MutableClock clock = new MutableClock();
    RateException failure = failure();
    Provider provider =
        new Provider(
            (pair, n) -> {
              if (n == 1) {
                return 1.1;
              }

              throw failure;
            });
    Service service = service(provider, clock);
    assertEquals(1.1, service.getRate(EUR_USD));

    // Act
    clock.advance(Duration.ofMinutes(1));

    // Assert
    assertFailure(failure, () -> service.getRate(EUR_USD));
    assertFailure(failure, () -> service.getRate(EUR_USD));
    assertEquals(3, provider.calls());
  }
}
