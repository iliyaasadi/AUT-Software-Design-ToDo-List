#!/usr/bin/env bash
# Builds (if needed) and starts the command line application.
set -euo pipefail
cd "$(dirname "$0")"
[ -d out/classes ] || ./build.sh
exec java -Dfile.encoding=UTF-8 -cp out/classes ir.aut.todo.bootstrap.Main "$@"
