package interview;

import java.time.Clock;
import java.time.Duration;

public final class Service implements RateGetter {
    private final RateProvider provider;
    private final Clock clock;
    private final Duration ttl;

    // Add cache state and synchronization here.

    // Dependencies are non-null and ttl is positive for this exercise.
    public Service(RateProvider provider, Clock clock, Duration ttl) {
        this.provider = provider;
        this.clock = clock;
        this.ttl = ttl;
    }

    @Override
    public double getRate(Pair pair) {
        // TODO: implement the behavior described in CANDIDATE_TASK.en.txt.
        // You may add fields, constructor initialization, and helper methods.
        throw new RateException(RateException.Code.NOT_IMPLEMENTED, "Not implemented");
    }
}
