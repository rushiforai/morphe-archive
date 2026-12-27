# SPDX-License-Identifier: AGPL-3.0-or-later
set shell := ["bash", "-euo", "pipefail", "-c"]

mod morphe "ecosystems/morphe/recipes.just"
mod reseam "ecosystems/reseam/recipes.just"

alias morphe-build := morphe::build
alias morphe-check := morphe::check
alias morphe-patch := morphe::patch
alias reseam-build := reseam::build
alias reseam-check := reseam::check
alias reseam-patch := reseam::patch
alias _reseam-cli := reseam::_cli
alias _reseam-sign-local := reseam::_sign-local

bcprov_version := "1.87"
bcprov_sha256 := "12d2d3dd82a9ec15e92ec7c7943ee64f6097c6dc12c07e984f1693b77565b9aa"
jadx_sha256 := "4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372"

# Redroid (Android in a container, no VM). Android 15: Redroid's 16 image needs ashmem, which new kernels lack.
device_image := "redroid/redroid:15.0.0_64only-latest@sha256:b51bde9cef80f7bd7581148192f2b2f4d41f23c6344cfe88eceeb8ddd67490ee"

# Reddit's login page rejects Redroid's WebView (Chromium 128). A Chromium snapshot build replaces it as an update,
# re-signed with AOSP's public test key, which the built-in WebView is signed with. The snapshot bucket isn't an
# archive: if the revision is gone, update the revision, version and both archive checksums.
webview_revision := "1738657"
webview_version := "159.0.8152.0"
webview_x64_sha256 := "139e03e26f63f34bba6ae6ebe8817d13c15c9b2f95dcadef02b20f640c3e69bc"
webview_arm64_sha256 := "bf4b6bb68f246da2d1a30bd5e531cfe09506927889d8d078702d01fbc66b926c"
aosp_test_pk8_sha256 := "495675d32e89a149d5abe191f4e9c0e218b9068714e9b53a7c91e164a0741a23"
aosp_test_cert_sha256 := "a4384ba815b9499a5ce349b4e33c1755278873fe2eac150a068823f526e6dbde"

# List the recipes
default:
    @just --list

# Install this repository's Git hooks
hooks-install:
    prek install

# Run the local checks that CI runs, including the offline release-feed fixture
check: && morphe::check reseam::check
    prek run --all-files --hook-stage manual
    bash scripts/release/tests/release-feeds.sh

# Build every bundle
build: morphe::build reseam::build

# Print the shared test keystore path, creating the key once if needed
test-keystore:
    #!/usr/bin/env bash
    set -euo pipefail
    main=$(cd "$(git rev-parse --path-format=absolute --git-common-dir)/.." && pwd)
    bash scripts/dev/test-keystore.sh "${XDG_DATA_HOME:-$HOME/.local/share}/apk-patches/signing" "$main/tmp"

_bcprov:
    @just _fetch "https://repo.maven.apache.org/maven2/org/bouncycastle/bcprov-jdk18on/{{ bcprov_version }}/bcprov-jdk18on-{{ bcprov_version }}.jar" ".tools/bcprov-{{ bcprov_version }}.jar" {{ bcprov_sha256 }}
    @realpath ".tools/bcprov-{{ bcprov_version }}.jar"

# Start the persistent Android 15 device on loopback port 5600
device:
    @bash scripts/dev/device.sh primary {{ device_image }}

# Start an isolated Android 15 device on loopback port 5601
device-guest:
    @bash scripts/dev/device.sh guest {{ device_image }}

# Sign rif or sync in to Reddit on the guest with the test account's saved web session
device-login app:
    @python3 scripts/dev/device_login.py login {{ quote(app) }}

# Save the web session of a login just made by hand in rif on the guest
device-login-save:
    @python3 scripts/dev/device_login.py save

# Check that the guest, or ANDROID_SERIAL, plays video
device-video-check:
    @bash scripts/dev/video-check.sh

# Delete only the guest container and its disposable Android data
device-guest-remove:
    @bash scripts/dev/device.sh remove-guest {{ device_image }}

# Delete the primary device and its data
[confirm("Delete the primary test device and all its data, including the owner's login?")]
device-reset:
    @bash scripts/dev/device.sh reset {{ device_image }}

# Install the pinned WebView on the device unless it already runs it
[positional-arguments]
_device-webview serial:
    #!/usr/bin/env bash
    set -euo pipefail
    serial=$1
    abi=$(adb -s "$serial" shell getprop ro.product.cpu.abi | tr -d '\r')
    case "$abi" in
        arm64-v8a) platform=Android_Arm64 stem=chrome-android hash={{ webview_arm64_sha256 }} ;;
        x86_64) platform=AndroidDesktop_x64 stem=chrome-android-desktop hash={{ webview_x64_sha256 }} ;;
        *) echo "No pinned WebView for $abi." >&2; exit 1 ;;
    esac
    current=$(adb -s "$serial" shell dumpsys webviewupdate | sed -n 's/.*Current WebView package (name, version): ([^,]*, \(.*\))/\1/p' | tr -d '\r')
    [[ $current == {{ webview_version }} ]] && exit 0
    apk=.tools/webview-$abi-{{ webview_version }}.apk
    if [[ ! -f $apk ]]; then
        zip=.tools/$stem-{{ webview_revision }}.zip
        just _fetch "https://commondatastorage.googleapis.com/chromium-browser-snapshots/$platform/{{ webview_revision }}/$stem.zip" "$zip" "$hash"
        key=https://android.googlesource.com/platform/build/+/refs/tags/android-15.0.0_r1/target/product/security/testkey
        curl -fsSL "$key.pk8?format=TEXT" | base64 -d > .tools/testkey.pk8
        curl -fsSL "$key.x509.pem?format=TEXT" | base64 -d > .tools/testkey.x509.pem
        printf '%s  %s\n' {{ aosp_test_pk8_sha256 }} .tools/testkey.pk8 {{ aosp_test_cert_sha256 }} .tools/testkey.x509.pem | sha256sum -c --quiet -
        unzip -p "$zip" "$stem/apks/SystemWebView.apk" > "$apk.unsigned"
        apksigner=$(ls -d "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK}"/build-tools/*/apksigner | sort -V | tail -n 1)
        "$apksigner" sign --v4-signing-enabled false --key .tools/testkey.pk8 --cert .tools/testkey.x509.pem --out "$apk.part" "$apk.unsigned"
        mv "$apk.part" "$apk"
        rm "$apk.unsigned" "$zip"
    fi
    adb -s "$serial" install -r "$apk" >/dev/null
    echo "WebView ${current:-?} replaced by {{ webview_version }}"

# Preview morphe-device-test updates with --check or review and apply interactively
[no-exit-message]
[positional-arguments]
skills-update *args:
    @uv run --no-project python scripts/dev/skills_update.py "$@"

# Restore this worktree's skills and Claude links without installing the shared rea server
skills-install:
    # The published rea-agents tarball exceeds the default download, extraction and file limits.
    DO_NOT_TRACK=1 SKILLS_DOWNLOAD_MAX_BYTES=53000000 SKILLS_EXTRACT_MAX_BYTES=225000000 \
        SKILLS_EXTRACT_MAX_FILES=12000 bunx --bun skills@1.12.1 install --frozen-lockfile -a codex claude-code

# Install this checkout's rea pin where every worktree finds it, restore project skills and check Ghidra and JADX
setup-rea:
    #!/usr/bin/env bash
    set -euo pipefail
    # Check the skill before replacing the runtime shared by all worktrees.
    archive=$(jq -er '.packages["node_modules/rea-agents"].resolved' .rea/package-lock.json)
    if [[ $(jq -er '.skills["reverse-engineer-anything"].sourceUrl' skills-lock.json) != "$archive" ]]; then
        echo "REA archive mismatch between skills-lock.json and .rea/package-lock.json" >&2
        exit 1
    fi
    just skills-install
    install=$(cd "$(git rev-parse --path-format=absolute --git-common-dir)/.." && pwd)/.rea/install
    mkdir -p "$install"
    cp .rea/package.json .rea/package-lock.json "$install/"
    npm ci --prefix "$install" --no-audit --no-fund
    just _fetch https://github.com/1013503897/jadx-headless-mcp/releases/download/v0.8.0/jadx-headless-mcp-0.8.0-all.jar "$install/jadx-headless-mcp-0.8.0-all.jar" {{ jadx_sha256 }}
    diff -r "$install/node_modules/rea-agents/skills/reverse-engineer-anything" .agents/skills/reverse-engineer-anything
    scripts/dev/rea.sh doctor --provider ghidra --provider jadx --json \
        | jq -e '[.scope_checks[] | select(.ok | not)] as $failed | if $failed == [] then "rea: Ghidra and JADX ready" else ($failed | error) end'

# Download a pinned file unless it is already there with the right SHA-256
[positional-arguments]
_fetch url path sha256 kind="data":
    #!/usr/bin/env bash
    set -euo pipefail
    url=$1 path=$2 sha256=$3
    if [[ -f "$path" ]] && echo "$sha256  $path" | sha256sum -c --status -; then
        if [[ "$4" == executable && ! -x "$path" ]]; then chmod u+x "$path"; fi
        exit 0
    fi
    mkdir -p "$(dirname "$path")"
    scratch=$(mktemp "$path.part.XXXXXXXX")
    trap 'rm -f "$scratch"' EXIT
    curl -fsSL --retry 3 -o "$scratch" "$url"
    printf '%s  %s\n' "$sha256" "$scratch" | sha256sum -c --quiet -
    if [[ "$4" == executable ]]; then chmod u+x "$scratch"; fi
    mv -f "$scratch" "$path"
