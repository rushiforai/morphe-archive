#!/bin/sh
set -eu
HERE=$(cd "$(dirname "$0")" && pwd)
: "${BOOK_ROBO:?Robolectric SDK and runtime cache}" "${BOOK_DEPS:?ECJ and re2j cache}"
CP="$(cat "$BOOK_ROBO/runtime.cp"):$BOOK_ROBO/monitor-1.7.2-classes.jar:$BOOK_ROBO/espresso-idling-resource-3.6.1-classes.jar:$BOOK_DEPS/re2j.jar"
python -B "$HERE/prepare.py" src
find src -name '*.java' >files
java -jar "$BOOK_DEPS/ecj.jar" -8 -proc:none -nowarn -encoding UTF-8 -cp "$CP" -d classes @files
java -Xmx500m -Djava.awt.headless=true -Drobolectric.dependency.dir="$BOOK_ROBO/sdk" -Drobolectric.offline=true -cp "classes:$CP" org.junit.runner.JUnitCore e.e.a.BookmarkTest
