#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
git archive initial-version | tar -x -C "$tmp"
mkdir -p "$tmp/build"
(cd "$tmp"; find src -name '*.java' > build/sources.txt
 if command -v javac >/dev/null; then javac -encoding UTF-8 -d build @build/sources.txt
 else java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build @build/sources.txt; fi
 java -cp build todo.AcceptanceTest) > "$tmp/before.txt"
bash scripts/build.sh
java -cp build/classes todo.AcceptanceTest > "$tmp/after.txt"
diff -u "$tmp/before.txt" "$tmp/after.txt"
cat "$tmp/after.txt"
echo "Initial and refactored acceptance outputs are identical."
