#!/usr/bin/env bash
# Run the local quality gates: Gradle build/tests/lint, Python tests, generated-doc
# check, and whichever external linters are installed.
set -euo pipefail

cd "$(dirname "$0")/.."

if [ -z "${JAVA_HOME:-}" ]; then
  for candidate in /usr/lib/jvm/java-27-openjdk /usr/lib/jvm/java-27-temurin; do
    if [ -d "$candidate" ]; then
      export JAVA_HOME="$candidate"
      break
    fi
  done
fi

branch="$(git rev-parse --abbrev-ref HEAD 2>/dev/null || echo dev)"
if [ "$branch" != "main" ]; then
  branch=dev
fi

echo "==> Gradle build, tests and lint"
./gradlew :patches:buildAndroid :patches:check \
  :extensions:chesscom:check :extensions:imdb:check :extensions:notesnook:check \
  :extensions:yahoofinance:check

echo "==> Python tests"
python3 -m unittest discover -s tools/tests -t .

echo "==> Generated README/PATCHES check"
python3 .github/scripts/generate_patches_readme.py \
  hyzor/hyzor-morphe-patches "$branch" --check

run_if_available() {
  local tool="$1"
  shift
  if command -v "$tool" >/dev/null 2>&1; then
    echo "==> $tool"
    "$@"
  else
    echo "==> $tool not installed; skipping"
  fi
}

run_if_available ruff ruff check tools .github/scripts
run_if_available typos typos .
run_if_available shellcheck shellcheck tools/*.sh .github/scripts/*.sh
run_if_available actionlint actionlint
run_if_available zizmor zizmor --format plain .github/workflows

echo "All local checks passed."
