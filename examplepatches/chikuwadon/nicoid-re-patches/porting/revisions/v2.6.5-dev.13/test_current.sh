#!/usr/bin/env bash
set -euo pipefail
rev=porting/revisions/v2.6.5-dev.13
prior=porting/revisions/v2.6.5-dev.12
cache=$1
python3 -B "$rev/tests/test_indicator_host.py" --source "$rev/java/e/e/a/PlayingRows265.java" --cache "$cache/deps"
python3 -B "$prior/tests/test_bridge.py" "$cache/deps/ecj.jar"
classes=$(mktemp -d "${RUNNER_TEMP:-/tmp}/nicoid-current-tests.XXXXXX")
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -d "$classes" "$prior/java/e/e/a/SessionOrder265.java" "$rev/java/e/e/a/DestinationIndex265.java" "$prior/tests/SessionOrder265Test.java" "$prior/qa/IndependentSession265.java" "$rev/tests/DestinationIndex265Test.java"
for suite in SessionOrder265Test IndependentSession265 DestinationIndex265Test; do java -Xverify:all -cp "$classes" "e.e.a.$suite"; done
# Further revision-specific source/host checks are called below once their exact interfaces are frozen.
python3 -B "$rev/tests/test_queue_ui13.py" "$cache/deps/ecj.jar" "$rev/java/e/e/a/QueueDialog265.java" "$prior/java/e/e/a/SessionOrder265.java"
