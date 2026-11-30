# Exchange Rate Cache — Java — 60 minutes

Implement a service that reduces calls to an external exchange rate provider.

1. Read the specification. [English](CANDIDATE_TASK.en.txt) · [Русский](CANDIDATE_TASK.txt).
2. Implement `getRate`, state, and synchronization in [Service.java](src/main/java/interview/Service.java).
3. Read the existing methods in [Helpers.java](src/main/java/interview/Helpers.java) and fix them if needed.
4. Run the tests and explain your solution.

The HTTP API, currency normalization, provider, clock interface, and all 14 tests are supplied.
You implement the cache and synchronization. Runtime dependencies use the Java standard library.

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
