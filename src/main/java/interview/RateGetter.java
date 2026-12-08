package interview;

/** Looks up exchange rates for callers of the rate service. */
@FunctionalInterface
public interface RateGetter {
  /** Returns the exchange rate for the requested currency pair. */
  public double getRate(Pair pair);
}
