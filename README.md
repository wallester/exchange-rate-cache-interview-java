# Exchange Rate Cache — Java — 60 minutes

Implement a service that reduces calls to an external exchange rate provider.

1. Read the [interview specification](#interview-specification).
2. Implement `getRate`, state, and synchronization in [Service.java](src/main/java/interview/Service.java).
3. Read the existing methods in [Helpers.java](src/main/java/interview/Helpers.java) and fix them if needed.
4. Run the tests and explain your solution.

The starter provides the HTTP API, currency normalization, rate types and interfaces, a provider
with sample data, a clock, a TTL parameter, and all 14 tests. Runtime dependencies use the Java
standard library.

The exercise and rate interfaces live in `interview`. The [HTTP adapter](src/main/java/interview/adapter/http)
and [fixture provider](src/main/java/interview/adapter/provider) depend on the core.
[`Main.java`](src/main/java/interview/Main.java) wires them together.

## Interview specification

### The problem

Our service displays exchange rates to users. Currently, every request calls an external exchange
rate provider. Responses can be slow, and each call costs money.

Reduce the number of provider calls by reusing recently fetched rates and sharing work between
concurrent requests. The rates are used for display to users. Calculating or executing money
transfers is outside the scope of this service.

### What to implement

Implement `double getRate(Pair pair)` in [Service.java](src/main/java/interview/Service.java).

The method returns the exchange rate from `pair.from()` to `pair.to()`, expressed as units of
the target currency per unit of the source currency. For example, with `new Pair("EUR", "USD")`,
EUR/USD = 1.10 means that 1 EUR corresponds to 1.10 USD.

Implement in-memory rate storage and synchronization. Start with `getRate`, the `Service`
fields, and constructor initialization. Read the two existing methods in `Helpers.java` and fix
them if necessary. Preserve their signatures. Choose the internal organization of your solution.

### Expected behavior

1. If a fresh rate exists for the pair, return it without calling the provider.
2. If the rate is missing or expired, fetch a new rate from the provider, cache it, and return it.
3. TTL starts after a successful provider response. An entry is already expired at the exact
   expiration time.
4. Currency pairs are independent and directional. EUR/USD, EUR/GBP, and USD/EUR are separate
   entries. Fetch the reverse rate separately from the provider.
5. For identical currencies, return 1 without calling the provider.
6. If the provider fails, propagate its exception, either directly or as a preserved cause. Cache
   only successful responses. Propagate the failure even when an expired rate exists, and allow the
   next request to retry.
7. The service must support concurrent calls safely. Concurrent requests for the same pair, with no
   fresh cached rate, share one provider call and receive its result or exception.
8. A slow request for one pair must allow other pairs to proceed independently. After an error, all
   waiting requests finish, and the pair remains available for retry.

### Examples

The examples use a TTL of 60 seconds.

#### Caching and expiration

- First EUR/USD request. The provider returns 1.10 at 12:00:02. The rate is valid until 12:01:02.
- Request at 12:00:30. Return 1.10 from the cache without calling the provider.
- Request at exactly 12:01:02. Fetch the rate again. If the provider returns 1.12, cache and return
  1.12.

#### Concurrent requests

- EUR/USD is missing from the cache. Ten EUR/USD requests arrive concurrently.
- Call the provider once. All ten requests receive the result of that call.
- While EUR/USD is waiting for a response, EUR/GBP can proceed independently.

#### Error handling

- The provider call fails. Every request waiting for that call receives the error.
- The next request calls the provider again. If it succeeds, cache the returned rate.

### Assumptions

- The service runs in one process and keeps its cache in memory.
- Input currency codes are already valid and uppercase, for example EUR and USD. TTL is positive.
- The provider returns a finite, positive rate or throws `RateException` and always completes its
  call. Use `double` for the rate. `Clock` and `Duration` are supplied through the `Service`
  constructor.
- Requests are never canceled and worker threads are never interrupted in the required scenarios.
  Independent cancellation of waiting clients and a timeout for the shared call are outside the
  implementation scope of this interview.
- Use the Java 21 standard library for the implementation. Standard synchronization primitives and
  `java.util.concurrent` are allowed. Implement caching and request coalescing yourself without a
  ready-made cache or single-flight library. The project uses JUnit 5 for tests.
- Background cleanup, Redis, and coordination between multiple service instances are outside the
  required scope.

### Verifying your solution

Demonstrate cache behavior, the TTL boundary, error handling, and concurrent requests. Use the
project tests and add your own if needed. Run `make test` to execute all 14 tests. Explain how your
synchronization prevents races and publishes results to waiting threads.

Be ready to explain your state and synchronization design, its limitations, and what you would
change as load grows.

## Commands

| Command | Purpose |
|---|---|
| `make check` | Environment and HTTP adapter. Two checks pass on the starter. |
| `make test` | All 14 tests |
| `make test-cache` | Cache, pairs, TTL, and errors |
| `make test-concurrency` | Shared calls and independent pairs |
| `make test-helpers` | Helper regression tests |
| `make run` | API on port 8080. Stop with Ctrl+C. |
| `make demo` | In-process API demo |

## Codespaces

Open [a new Codespace](https://codespaces.new/Djenchik/exchange-rate-cache-interview-java)
and choose **Create new codespace**. You need access to this private repository or your assigned copy.
Java 21, Maven, and editor tools are configured automatically. Initial setup downloads the build dependencies.
Open Terminal → New Terminal and run `make check` before the timed interview.

On the starter code, four tests pass and ten fail as expected. Functional failures are the exercise.
Implement the solution during the interview.

After `make run`, choose Ports → 8080 → Open in Browser. `/health` returns 200.
`/rate?from=EUR&to=USD` returns 501 before implementation and 200 with a working service.
From the terminal, run `curl 'http://localhost:8080/rate?from=EUR&to=USD'`.
Use F5 with the **HTTP API** launch configuration for debugging.

Save your work in your assigned project copy. Stopping a Codespace preserves files.
Deleting it removes changes that have not been published to GitHub.

## Local setup

Use JDK 21 and Maven 3.8.7 or newer. Without make, run `mvn -B test` or
`mvn -B -Dtest=EnvironmentTest test` to check the environment.
Tests exercise real threads. Review synchronization as well as the test results.
