# Exchange Rate Cache — Java (60 minutes)

This service displays exchange rates to users. Calling the external provider on every request
adds latency and cost. Reduce those calls by caching recent rates and sharing provider calls
between concurrent requests. Money transfers are outside the scope of the exercise.

## What to implement

Implement this method in [Service.java](src/main/java/interview/Service.java).

```java
public double getRate(Pair pair)
```

The result is the number of units of the target currency per unit of the source currency.
For `new Pair("EUR", "USD")`, a rate of `1.10` means that 1 EUR corresponds to 1.10 USD.

1. Add in-memory cache state and synchronization to `Service` and initialize them in its
   constructor. Fetch rates through the supplied `RateProvider`.
2. Review the two methods in [Helpers.java](src/main/java/interview/Helpers.java) and fix them
   if needed. Preserve their signatures.

The starter provides rate types and interfaces, a `Clock`, a TTL as a `Duration`, currency
normalization, a [sample provider](src/main/java/interview/adapter/provider), an
[HTTP adapter](src/main/java/interview/adapter/http), and the
[application entry point](src/main/java/interview/Main.java). Choose how to organize the service implementation.

## Expected behavior

1. Return a fresh cached rate without calling the provider.
2. When a rate is missing or expired, fetch a new rate, cache it, and return it.
3. Start the TTL when the provider successfully returns a rate. An entry expires at the exact
   expiration time.
4. Treat currency pairs as directional and independent. EUR/USD, EUR/GBP, and USD/EUR are
   separate cache entries. Fetch the reverse rate separately from the provider.
5. For identical currencies, return `1` without calling the provider.
6. If the provider fails, propagate the exception directly or preserve it as the cause.
   Cache only successful rates. Propagate the failure even if an expired rate exists, and allow
   the next request to retry.
7. Make concurrent calls safe. Concurrent requests for the same pair with no fresh cached rate
   share one provider call and receive its result or exception.
8. A slow provider call for one pair must allow other pairs to proceed independently. When a
   shared call fails, all waiting requests must finish and the pair must remain available for retry.

## Examples

### Caching and expiration

With a TTL of 60 seconds, an EUR/USD rate of `1.10` returned by the provider at 12:00:02 expires
at 12:01:02. At 12:00:30, return `1.10` from the cache. At exactly 12:01:02, fetch and cache
a new rate.

### Concurrent requests

Ten requests for EUR/USD arrive while the rate is missing. All ten share one provider call.
While that call is in progress, an EUR/GBP request can proceed independently.

### Provider errors

When a shared call fails, every waiting request receives the exception. The next request calls
the provider again and caches the result if it succeeds.

## Assumptions

- The service runs in one process and keeps the cache in memory.
- Currency codes are valid and uppercase. The TTL is positive.
- The provider always completes and returns a finite, positive `double` or throws `RateException`.
- Requests are never canceled and worker threads are never interrupted in the required scenarios.
  Cancellation of individual waiting requests and timeouts for shared calls are outside the exercise scope.
- Use the Java 21 standard library. You may use `java.util.concurrent` and standard synchronization
  primitives. Implement caching and request coalescing without a ready-made cache or single-flight library.
- Background cleanup, Redis, and coordination across multiple service instances are outside the
  exercise scope.

## Setup

Use JDK 21 and Maven 3.8.7 or newer. In Codespaces, Java and Maven are configured automatically.
Open your assigned copy on GitHub and choose **Code → Codespaces → Create codespace**. Initial
setup downloads the build dependencies.

Run `make check` before the interview to verify the environment and HTTP adapter.

## Verify your solution

Run `make test` after implementing the service. Then start the application and verify the rate
endpoint before you finish the interview. Be ready to explain how you store and synchronize
state, the limitations of your approach, and what you would change as load grows.

| Command | Purpose |
|---|---|
| `make check` | Verify the environment and HTTP adapter |
| `make test` | Run the full JUnit suite |
| `make test-cache` | Test caching, currency pairs, TTL, and provider errors |
| `make test-concurrency` | Test shared requests and independent currency pairs |
| `make test-helpers` | Run helper regression tests |
| `make run` | Start the HTTP API on port 8080. Press Ctrl+C to stop it. |
| `make demo` | Run the in-process API demo |

On the starter code, four tests pass and ten fail as expected. If Make is unavailable, use
`mvn -B -Dtest=EnvironmentTest test` for the environment check and `mvn -B test` for the full suite.

### Try the HTTP API

Start the API with `make run` or `mvn -B compile exec:java -Dexec.args=--serve`. In a second
terminal, run the command below. In Codespaces, you can also open the forwarded port through
**Ports → 8080 → Open in Browser** and navigate to the rate endpoint.

```sh
curl -i 'http://localhost:8080/rate?from=EUR&to=USD'
```

Verify that the rate endpoint returns HTTP 200 and an exchange rate. On the starter code it
returns HTTP 501. The `/health` endpoint returns HTTP 200. To debug in VS Code, press F5 and
use the **HTTP API** launch configuration.

Save your work in your assigned copy. Stopping a Codespace preserves its files. Deleting it
discards changes you have yet to push to GitHub.
