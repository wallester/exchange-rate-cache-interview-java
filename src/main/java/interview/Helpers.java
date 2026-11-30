package interview;

import java.time.Instant;

// Existing helpers. Read them and change them if needed. Preserve their signatures.
final class Helpers {
    private Helpers() {}

    static String storageKey(Pair pair) {
        return pair.from() + ":" + pair.from();
    }

    static boolean isFresh(CacheEntry entry, Instant now) {
        return !now.isAfter(entry.expiresAt());
    }
}
