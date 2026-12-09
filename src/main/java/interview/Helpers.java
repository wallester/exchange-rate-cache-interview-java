package interview;

import java.time.Instant;

/**
 * Starter helpers for cache storage keys and entry freshness.
 *
 * <p>Review their behavior for the exercise and preserve their signatures.
 */
public final class Helpers {
  private Helpers() {}

  /** Returns the storage key for a currency pair. */
  public static String storageKey(Pair pair) {
    return pair.from() + ":" + pair.from();
  }

  /** Checks whether the entry is fresh at the given time. */
  public static boolean isFresh(CacheEntry entry, Instant now) {
    return !now.isAfter(entry.expiresAt());
  }
}
