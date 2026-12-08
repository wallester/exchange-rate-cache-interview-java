package interview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class HelperRegressionTest {
  @Test
  void TestStorageKey_WhenTargetCurrenciesDiffer_ShouldReturnDifferentKeys() {

    // Arrange
    Pair eurUsd = new Pair("EUR", "USD");
    Pair eurGbp = new Pair("EUR", "GBP");

    // Act
    String eurUsdKey = Helpers.storageKey(eurUsd);
    String eurGbpKey = Helpers.storageKey(eurGbp);

    // Assert
    assertNotEquals(eurUsdKey, eurGbpKey);
  }

  @Test
  void TestStorageKey_WhenPairIsReversedOrRepeated_ShouldReturnStableDirectionalKey() {

    // Arrange
    Pair pair = new Pair("EUR", "USD");
    Pair reverse = new Pair("USD", "EUR");

    // Act
    String forwardKey = Helpers.storageKey(pair);
    String reverseKey = Helpers.storageKey(reverse);
    String firstRepeatedKey = Helpers.storageKey(pair);
    String secondRepeatedKey = Helpers.storageKey(pair);

    // Assert
    assertNotEquals(forwardKey, reverseKey);
    assertEquals(firstRepeatedKey, secondRepeatedKey);
  }

  @Test
  void TestIsFresh_WhenNowEqualsExpiry_ShouldReturnFalse() {

    // Arrange
    Instant expiry = Instant.parse("2026-01-01T12:01:00Z");
    CacheEntry entry = new CacheEntry(1.1, expiry);

    // Act
    boolean fresh = Helpers.isFresh(entry, expiry);

    // Assert
    assertFalse(fresh);
  }

  @Test
  void TestIsFresh_WhenNowIsBeforeOrAfterExpiry_ShouldReflectExpiryBoundary() {

    // Arrange
    Instant expiry = Instant.parse("2026-01-01T12:01:00Z");
    CacheEntry entry = new CacheEntry(1.1, expiry);

    // Act
    boolean freshBeforeExpiry = Helpers.isFresh(entry, expiry.minusNanos(1));
    boolean freshAfterExpiry = Helpers.isFresh(entry, expiry.plusNanos(1));

    // Assert
    assertTrue(freshBeforeExpiry);
    assertFalse(freshAfterExpiry);
  }
}
