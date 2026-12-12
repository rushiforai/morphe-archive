#!/bin/sh
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
test_classes=$(mktemp -d "${TMPDIR:-/tmp}/morphe-bugfinder.XXXXXX")
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM

javac --release 17 -Xlint:all,-serial -d "$test_classes" "$repo_dir/tests/bugfinder/BugFinder.java"
cd "$repo_dir"
java -cp "$test_classes" BugFinder
