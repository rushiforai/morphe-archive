#!/usr/bin/env bash
# Linux verification only. No installation, device discovery or media requests.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
tasks=(:extensions:youtube:testDebugUnitTest --rerun)
case "${1-}" in
    --help|-h)
        echo "Usage: $0 [--merge | --tests PATTERN] [--apk FILE [--previous FILE] [--api LEVEL]]"
        exit 0 ;;
    --merge) tasks+=(buildAndroid); shift ;;
    --tests) tasks+=(--tests "${2:?missing JUnit pattern}"); shift 2 ;;
esac
if (( $# )); then
    # Resolve user-supplied paths from the caller's working directory.
    python3 -B "$root/scripts/check_apk.py" "$@"
fi
cd "$root"
# The wrapper can download its distribution before Gradle sees --offline.
dist=$(sed -nE 's|^distributionUrl=.*/(gradle-[^/]+)\.zip$|\1|p' gradle/wrapper/gradle-wrapper.properties)
cache=${GRADLE_USER_HOME:-"$HOME/.gradle"}/wrapper/dists
if [[ -z $dist ]] || ! compgen -G "$cache/$dist/*/$dist.zip.ok" >/dev/null; then
    echo "Missing cached $dist. Prepare the Gradle distribution and dependencies first (README, Local tests)." >&2
    exit 1
fi
timeout 30 python3 -B scripts/test_check_apk.py
exec ./gradlew --offline --no-daemon --max-workers=2 "${tasks[@]}"
