#!/usr/bin/env bash
# Compiles main and test code, runs the unit tests and the before/after behaviour comparison.
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out/test && mkdir -p out/test
javac -encoding UTF-8 -d out/test $(find src/main/java src/test/java -name '*.java')
echo "== Unit tests"
java -cp out/test ir.aut.todo.unit.UnitTests
echo "== Behaviour comparison (initial version v0.1.0 vs current)"
scripts/compare-behavior.sh
