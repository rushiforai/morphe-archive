#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
if [[ "$(uname -s)" != Darwin ]]; then
    echo 'Build Gboard Clink on macOS.' >&2
    exit 1
fi
architecture="${1:-arm64}"
case "$architecture" in
    arm64) rust_target=aarch64-apple-darwin ;;
    x86_64) rust_target=x86_64-apple-darwin ;;
    *) echo "Unknown macOS architecture: $architecture" >&2; exit 1 ;;
esac

export MACOSX_DEPLOYMENT_TARGET=13.0
target="$PWD/target"
output="$target/macos-beta/$architecture"
app="$output/Gboard Clink.app"
resources="$app/Contents/Resources"
iconset="$output/Clink.iconset"
executable_name=$(/usr/libexec/PlistBuddy -c 'Print :CFBundleExecutable' macos/Info.plist)
executable="$app/Contents/MacOS/$executable_name"

cargo rustc --locked --release --lib --crate-type staticlib --target-dir "$target" --target "$rust_target"
mkdir -p "$resources" "$app/Contents/MacOS" "$iconset"
xcrun swiftc -swift-version 5 -O -target "$architecture-apple-macosx13.0" \
    -import-objc-header macos/ClinkCore.h \
    macos/*.swift "$target/$rust_target/release/libclink_desktop.a" \
    -framework Security -framework CoreFoundation -o "$executable"

for size in 16 32 128 256 512; do
    sips -z "$size" "$size" ../docs/images/logo.png --out "$iconset/icon_${size}x${size}.png" >/dev/null
    sips -z "$((size * 2))" "$((size * 2))" ../docs/images/logo.png \
        --out "$iconset/icon_${size}x${size}@2x.png" >/dev/null
done
iconutil --convert icns --output "$resources/Clink.icns" "$iconset"
cp LICENSE "$resources/LICENSE"
cargo metadata --locked --filter-platform "$rust_target" --format-version 1 \
    | python3 -c '
import json
from pathlib import Path
import re
import shutil
import sys

destination = Path(sys.argv[1])
for package in json.load(sys.stdin)["packages"]:
    if not (package["source"] or "").startswith("registry+"):
        continue
    notices = destination / "{name}-{version}".format(**package)
    for path in Path(package["manifest_path"]).parent.iterdir():
        if path.is_file() and re.match(r"^(LICENSE|LICENCE|COPYRIGHT|COPYING|NOTICE)([._-]|$)", path.name, re.I):
            notices.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(path, notices / path.name)
' "$resources/third-party-licenses"

cp macos/Info.plist "$app/Contents/Info.plist"
package_id=$(cargo pkgid --locked)
version=${package_id##*#}
version=${version##*@}
for key in CFBundleShortVersionString CFBundleVersion; do
    /usr/libexec/PlistBuddy -c "Set :$key $version" "$app/Contents/Info.plist"
done
plutil -lint "$app/Contents/Info.plist"
rm -f -- "$app/Contents/MacOS/Gboard Clink"
codesign --force --sign - "$app"
codesign --verify --strict "$app"
ditto -c -k --keepParent "$app" "$output/Gboard-Clink-macOS-$architecture.zip"
