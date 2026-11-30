package interview;

@FunctionalInterface
public interface RateProvider {
    double getRate(Pair pair);
}
