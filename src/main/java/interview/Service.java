package interview;

import java.time.Clock;
import java.time.Duration;

/** Exchange-rate service for the interview exercise. */
public final class Service implements RateGetter {
  private final RateProvider provider;
  private final Clock clock;
  private final Duration ttl;

  // Add cache state and synchronization here.

  /** Creates a service with non-null dependencies and a positive TTL. */
  public Service(RateProvider provider, Clock clock, Duration ttl) {
    this.provider = provider;
    this.clock = clock;
    this.ttl = ttl;
  }

  @Override
  public double getRate(Pair pair) {
    // TODO: README.md - Implement the lookup behavior.
    // You may add fields, constructor initialization, and helper methods.
    throw new RateException(RateException.Code.NOT_IMPLEMENTED, "Not implemented");
  }
}
