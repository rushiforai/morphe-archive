#!/usr/bin/env bash
set -euo pipefail
rev=porting/revisions/v2.6.5-dev.15
prior=porting/revisions/v2.6.5-dev.14
base13=porting/revisions/v2.6.5-dev.13
base12=porting/revisions/v2.6.5-dev.12
cache=$1
python3 -B "$rev/tests/test_feed_pref.py" --source "$rev/java/e/e/a/NicoRepoPrefs265.java" --cache "$cache/deps"
python3 -B "$base13/tests/test_indicator_host.py" --source "$base13/java/e/e/a/PlayingRows265.java" --cache "$cache/deps"
classes=$(mktemp -d "${RUNNER_TEMP:-/tmp}/nicoid-ui15-tests.XXXXXX")
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -d "$classes" "$base12/java/e/e/a/SessionOrder265.java" "$rev/java/e/e/a/DestinationIndex265.java" "$base12/tests/SessionOrder265Test.java" "$base12/qa/IndependentSession265.java" "$base13/tests/DestinationIndex265Test.java"
for suite in SessionOrder265Test IndependentSession265 DestinationIndex265Test; do java -Xverify:all -cp "$classes" "e.e.a.$suite"; done
python3 -B "$prior/tests/test_bridge14.py" "$cache/deps/ecj.jar" "$prior/java/e/e/a/QueueSession265.java" "$base12/java/e/e/a/SessionOrder265.java" "$base12/java/e/e/a/CastQueue265.java"
python3 -B "$rev/tests/test_queue_ui15.py" "$cache/deps/ecj.jar" "$rev/java/e/e/a/QueueDialog265.java" "$base12/java/e/e/a/SessionOrder265.java" "$prior/java/e/e/a/QueueMetadata265.java" "$rev/java/e/e/a/NeutralHighlight265.java"
python3 -B "$rev/tests/test_neutral_independent.py" "$rev/java/e/e/a/NeutralHighlight265.java" "$cache/deps/ecj.jar"
