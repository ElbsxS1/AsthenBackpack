#!/usr/bin/env bash
# Tests of the backpack storage (JDK only). The Paper layer (bukkit/) needs the server API and is not compiled here.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT="${TMPDIR:-/tmp}/ab-test-classes"
rm -rf "$OUT" && mkdir -p "$OUT"
SOURCES=$(find src/main/java -name '*.java' ! -path '*/bukkit/*')
javac -Xlint:all,-serial --release 21 -d "$OUT" $SOURCES src/test/java/br/asthen/backpack/TestMain.java
java -cp "$OUT" br.asthen.backpack.TestMain
