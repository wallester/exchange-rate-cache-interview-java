.DEFAULT_GOAL := help
MVN ?= mvn

.PHONY: help check test test-cache test-concurrency test-helpers run demo
help:
	@printf '%s\n' 'make check             Environment and HTTP adapter' 'make test-cache        Cache, pairs, TTL, and errors' 'make test-concurrency  Shared calls and independent pairs' 'make test-helpers      Helper regression tests' 'make test              All 14 tests' 'make run               HTTP API on port 8080' 'make demo              In-process API demo'
check:
	$(MVN) -B -Dtest=EnvironmentTest test
test:
	$(MVN) -B test
test-cache:
	$(MVN) -B -Dtest=CacheExpectedTest test
test-concurrency:
	$(MVN) -B -Dtest=ConcurrencyExpectedTest test
test-helpers:
	$(MVN) -B -Dtest=HelperRegressionTest test
run:
	$(MVN) -B compile exec:java -Dexec.args=--serve
demo:
	$(MVN) -B compile exec:java
