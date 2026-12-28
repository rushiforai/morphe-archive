#!/usr/bin/env bash
set -euo pipefail
rev=porting/revisions/v2.6.5-dev.17
old=porting/revisions/v2.6.5-dev.16
src="$rev/java/e/e/a"
cache=$1
# All unchanged predecessor owners and archival cumulative inputs were checked
# by their own pinned recipe, mandatory CI and actual-applied comparison.
python3 -B "$rev/tests/test_playback_icons17.py" "$cache/deps/ecj.jar" "$old/java/e/e/a/PlaybackIconShadow265.java" "$src/PlayerOverlayMotion265.java"
python3 -B "$rev/tests/test_tag_motion.py" "$cache/deps/ecj.jar" "$src/TagPress265.java"
python3 -B "$rev/tests/test_social17.py" --cache "$cache/deps" --sources "$src"
