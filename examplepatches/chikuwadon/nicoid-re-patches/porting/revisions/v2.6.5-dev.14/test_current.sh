#!/usr/bin/env bash
set -euo pipefail
rev=porting/revisions/v2.6.5-dev.14
prior=porting/revisions/v2.6.5-dev.13
base=porting/revisions/v2.6.5-dev.12
cache=$1
# Badge sources and original order model are unchanged; the actual new
# QueueSession handoff and registration implementation are exercised below.
python3 -B "$prior/tests/test_indicator_host.py" --source "$prior/java/e/e/a/PlayingRows265.java" --cache "$cache/deps"
classes=$(mktemp -d "${RUNNER_TEMP:-/tmp}/nicoid-ui14-tests.XXXXXX")
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -d "$classes" "$base/java/e/e/a/SessionOrder265.java" "$rev/java/e/e/a/DestinationIndex265.java" "$base/tests/SessionOrder265Test.java" "$base/qa/IndependentSession265.java" "$prior/tests/DestinationIndex265Test.java"
for suite in SessionOrder265Test IndependentSession265 DestinationIndex265Test; do java -Xverify:all -cp "$classes" "e.e.a.$suite"; done
python3 -B "$rev/tests/test_queue_ui14.py" "$cache/deps/ecj.jar" "$rev/java/e/e/a/QueueDialog265.java" "$base/java/e/e/a/SessionOrder265.java" "$rev/java/e/e/a/QueueMetadata265.java"
python3 -B "$rev/tests/test_bridge14.py" "$cache/deps/ecj.jar" "$rev/java/e/e/a/QueueSession265.java" "$base/java/e/e/a/SessionOrder265.java" "$base/java/e/e/a/CastQueue265.java"
