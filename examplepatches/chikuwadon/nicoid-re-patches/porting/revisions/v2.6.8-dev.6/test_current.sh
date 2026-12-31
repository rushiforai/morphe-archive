#!/usr/bin/env bash
set -euo pipefail
here="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
bash "$here/../v2.6.7-dev.4/test_current.sh" "$@"
cache="$(realpath "$1")"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
python3 -B - "$here" "$cache" <<'PY'
import sys
from pathlib import Path
sys.path.insert(0,sys.argv[1])
import reproduce
reproduce.ensure(Path(sys.argv[2]),False)
PY
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -cp "$cache/deps/re2j.jar" -d "$work" "$here/java/e/e/a/LiveLinkUri268.java" "$here/java/e/e/a/LocalNgRules268.java" "$here/java/e/e/a/CommentSearch268.java" "$here/java/e/e/a/WatchTime268.java" "$here/tests/"*.java
for test in LiveLinkUri268Test LocalNgRules268Test CommentSearch268Test WatchTime268Test; do
  java -Xverify:all -cp "$work:$cache/deps/re2j.jar" "e.e.a.$test"
done
python3 -B "$here/ui_contract.py"
