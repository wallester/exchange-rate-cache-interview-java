#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
java -version
mvn -version
make check
# Warm the demo runner so subsequent commands work without downloading plugins.
mvn -B compile exec:java
printf '\nReady. Read the interview specification in README.md.\n'
printf 'Run make test. Functional failures on the starter code are expected.\n'
