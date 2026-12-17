#!/usr/bin/env bash
# Run every offline regression check: the Python release and README checks, and the plain-Java
# checks for theme presets, Library backup files, restore plans, tab policy and font files.
#
# Use before committing and in CI. Needs Python 3 and a JDK (javac and java on PATH, or JAVA_HOME).
# Takes seconds; builds nothing with Gradle and touches no device. Prints one line per check;
# a failing check prints its output and the script exits non-zero.
set -euo pipefail
cd "$(dirname "$0")/.."

java_bin() { if [[ -n "${JAVA_HOME:-}" ]]; then echo "$JAVA_HOME/bin/$1"; else echo "$1"; fi; }
JAVAC=$(java_bin javac)
JAVA=$(java_bin java)
EXT=extensions/extension/src/main/java/app/saketh/extension
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
failed=0

run() {
    local name=$1; shift
    if output=$("$@" 2>&1); then
        echo "PASS: $name"
    else
        echo "FAIL: $name"; echo "$output" | sed 's/^/  /'; failed=1
    fi
}

# Compiles the given sources into their own directory, then runs the named main class.
java_check() {
    local name=$1 main=$2; shift 2
    local out="$WORK/$name"
    mkdir -p "$out"
    "$JAVAC" -nowarn -d "$out" "$@" && "$JAVA" -Xmx256m -cp "$out" "$main"
}

run "release tooling" python3 scripts/check_release.py
run "README generator" python3 scripts/check_readme_generator.py
run "community theme presets" java_check theme CommunityThemeCheck \
    "$EXT/theme/CommunityTheme.java" scripts/CommunityThemeCheck.java
run "Library backup file" java_check backup app.saketh.extension.library.LibraryBackupFileCheck \
    "$EXT/library/LibraryBackupFile.java" scripts/LibraryBackupFileCheck.java
run "Library restore plan" java_check restore app.saketh.extension.library.LibraryRestorePlanCheck \
    "$EXT/library/LibraryBackupFile.java" "$EXT/library/LibraryRestorePlan.java" scripts/LibraryRestorePlanCheck.java
run "navigation policy" java_check navigation NavigationPolicyCheck \
    "$EXT/navigation/NavigationPolicy.java" scripts/NavigationPolicyCheck.java
run "font file" java_check font app.saketh.extension.fonts.FontFileCheck \
    "$EXT/fonts/FontFile.java" scripts/FontFileCheck.java

exit $failed
