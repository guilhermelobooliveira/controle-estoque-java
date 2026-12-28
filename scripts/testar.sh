#!/bin/sh
set -eu
RAIZ=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$RAIZ"
mkdir -p build/classes build/test-classes
find src/main/java -name '*.java' -print > build/fontes-main.txt
find src/test/java -name '*.java' -print > build/fontes-test.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/fontes-main.txt
javac --release 17 -encoding UTF-8 -cp build/classes -d build/test-classes @build/fontes-test.txt
java -cp build/classes:build/test-classes br.com.estudo.estoque.EstoqueTest
