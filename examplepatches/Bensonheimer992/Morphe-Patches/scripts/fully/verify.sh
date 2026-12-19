#!/usr/bin/env bash
# Apply both Fully 62 configurations and compare the rebuilt DEX with the vendor APK.
set -euo pipefail
if [[ $# != 3 ]]; then
    echo "Usage: $0 morphe-desktop.jar patches.mpp Fully-Kiosk-Browser-v62.apk" >&2
    exit 2
fi

desktop=$1
bundle=$2
apk=$3
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
echo "dd47a8056fd3c8c7dc476189f599df90e94de89c4bfe6fa29aa8bca8a7be7ec4  $apk" | sha256sum --check

patch_fully() {
    local output=$1
    shift
    java -jar "$desktop" patch --validate --save-original=OFF -p "$bundle" "$@" -o "$output" "$apk"
}

patch_fully "$work/plus.apk"
patch_fully "$work/all.apk" -e "Disable crash reporting" -e "Block third-party cookies" \
    -e "Require tap for media" -e "Restrict local file pages"

java -cp "$desktop" "$(dirname "$0")/Verify.java" "$apk" "$work/plus.apk" "$work/all.apk"
