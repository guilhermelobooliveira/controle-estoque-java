#!/bin/sh
set -eu
RAIZ=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$RAIZ"
mkdir -p build/classes
find src/main/java -name '*.java' -print > build/fontes-main.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/fontes-main.txt
if [ "$#" -gt 1 ]; then
  echo "Uso: $0 [caminho-do-arquivo]" >&2
  exit 2
fi
if [ "$#" -eq 1 ]; then
  exec java -cp build/classes br.com.estudo.estoque.Main "$1"
fi
exec java -cp build/classes br.com.estudo.estoque.Main
