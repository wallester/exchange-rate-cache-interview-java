package interview;

import java.time.Instant;

/** A cached exchange rate and its expiration timestamp. */
public record CacheEntry(double rate, Instant expiresAt) {}
