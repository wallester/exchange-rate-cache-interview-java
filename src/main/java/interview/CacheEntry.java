package interview;

import java.time.Instant;

record CacheEntry(double rate, Instant expiresAt) {}
