#!/usr/bin/env bash
set -euo pipefail
rev=porting/revisions/v2.6.5-dev.16
src="$rev/java/e/e/a"
cache=$1
# Keep the predecessor's proven non-motion behavior coverage; its original
# classes and assertions are immutable and the new source is exercised below.
bash porting/revisions/v2.6.5-dev.15/test_current.sh "$cache"
python3 -B "$rev/tests/test_playback_icons.py" "$cache/deps/ecj.jar" "$src/PlaybackIconShadow265.java" "$src/PlayerOverlayMotion265.java"
python3 -B "$rev/tests/test_social.py" --cache "$cache/deps" --sources "$src"
python3 -B "$rev/tests/test_tag_motion.py" "$cache/deps/ecj.jar" "$src/TagPress265.java"
python3 -B "$rev/tests/test_neutral16_independent.py" "$src/NeutralHighlight265.java" "$cache/deps/ecj.jar"
python3 -B "$rev/tests/test_results.py" "$cache/deps/ecj.jar" "$src/ResultMotion265.java"
