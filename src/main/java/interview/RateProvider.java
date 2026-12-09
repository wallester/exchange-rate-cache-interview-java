package interview;

/** Supplies exchange rates to the rate service. */
@FunctionalInterface
public interface RateProvider {
  /** Fetches the exchange rate for the requested currency pair. */
  public double getRate(Pair pair);
}
