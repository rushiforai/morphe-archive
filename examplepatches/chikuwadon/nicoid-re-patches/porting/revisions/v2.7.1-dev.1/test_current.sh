#!/usr/bin/env bash
set -euo pipefail
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
bash "$here/../v2.6.8-dev.15/test_current.sh" "$@"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
java -jar "$1/deps/ecj.jar" -8 -nowarn -proc:none -cp "$1/deps/api28.jar" -d "$work" "$here/java/e/e/a/CommentSearch268.java" "$here/tests/"*.java
for f in "$here/tests/"*Test.java; do java -Xverify:all -cp "$work:$1/deps/api28.jar" "e.e.a.$(basename "$f" .java)"; done
