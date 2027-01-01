#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/classes
find src -name '*.java' > build/sources.txt
if command -v javac >/dev/null; then
  javac -encoding UTF-8 -d build/classes @build/sources.txt
else
  java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d build/classes @build/sources.txt
fi
