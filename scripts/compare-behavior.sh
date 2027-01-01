#!/usr/bin/env bash
# Runs every CLI scenario in tests/scenarios against a baseline version (default: the last
# commit of the initial implementation) and against the current working tree, then diffs the transcripts.
# Usage: scripts/compare-behavior.sh [baseline-ref]
# The initial implementation ends with the commit "chore: add build and run scripts";
# it is found by that message, so no tag is needed.
set -euo pipefail
cd "$(dirname "$0")/.."
BASELINE="${1:-$(git log --all --format='%H %s' | grep -m1 ' chore: add build and run scripts$' | cut -d' ' -f1)}"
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
