#!/usr/bin/env bash
# Runs every CLI scenario in tests/scenarios against a baseline version (default: tag v0.1.0,
# the initial implementation) and against the current working tree, then diffs the transcripts.
# Usage: scripts/compare-behavior.sh [baseline-ref]
# Without the tag (for example in a fresh clone), the last commit of the initial
# implementation is found by its commit message.
set -euo pipefail
cd "$(dirname "$0")/.."
BASELINE="${1:-v0.1.0}"
if ! git rev-parse -q --verify "$BASELINE^{commit}" >/dev/null; then
  BASELINE=$(git log --all --format='%H %s' | grep -m1 ' chore: add build and run scripts$' | cut -d' ' -f1)
fi
WORK=out/compare
rm -rf "$WORK"
mkdir -p "$WORK/before-src" "$WORK/before" "$WORK/after"

# Sources of the baseline version
git archive "$BASELINE" src/main/java | tar -x -C "$WORK/before-src"

build() { # $1 = main source dir, $2 = classes dir
  javac -encoding UTF-8 -d "$2" $(find "$1" -name '*.java') \
        $(find src/test/java/ir/aut/todo/scenario -name '*.java')
}
build "$WORK/before-src/src/main/java" "$WORK/before"
build src/main/java "$WORK/after"

java -cp "$WORK/before" ir.aut.todo.scenario.ScenarioRunner tests/scenarios tests/expected >/dev/null
java -cp "$WORK/after"  ir.aut.todo.scenario.ScenarioRunner tests/scenarios "$WORK/actual" >/dev/null

echo "Baseline: $(git log -1 --format='%h %s' "$BASELINE")   Current: working tree"
status=0
for expected in tests/expected/*.out; do
  name=$(basename "$expected")
  if diff -u "$expected" "$WORK/actual/$name" > "$WORK/$name.diff"; then
    printf '%-24s SAME\n' "$name"
  else
    printf '%-24s DIFFERENT (see %s)\n' "$name" "$WORK/$name.diff"
    status=1
  fi
done
exit $status
