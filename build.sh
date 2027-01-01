#!/usr/bin/env bash
# Compiles the application into out/classes (JDK 17 or newer).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out/classes
mkdir -p out/classes
javac -encoding UTF-8 -d out/classes $(find src/main/java -name '*.java')
echo "Build finished: out/classes"
