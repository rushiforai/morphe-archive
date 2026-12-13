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
device_serial := "127.0.0.1:5600"
device_cpus := "2"

# Reddit's login page rejects Redroid's WebView (Chromium 128). A Chromium snapshot build replaces it as an update,
# re-signed with AOSP's public test key, which the built-in WebView is signed with. The snapshot bucket isn't an
# archive: if the revision is gone, pin a newer Android_Arm64 one and update all three webview_* values.
webview_revision := "1738657"
webview_version := "159.0.8152.0"
webview_sha256 := "bf4b6bb68f246da2d1a30bd5e531cfe09506927889d8d078702d01fbc66b926c"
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
    bash scripts/dev/test-keystore.sh "$(cd "$(git rev-parse --path-format=absolute --git-common-dir)/.." && pwd)/tmp"

_bcprov:
    @just _fetch "https://repo.maven.apache.org/maven2/org/bouncycastle/bcprov-jdk18on/{{ bcprov_version }}/bcprov-jdk18on-{{ bcprov_version }}.jar" ".tools/bcprov-{{ bcprov_version }}.jar" {{ bcprov_sha256 }}
    @realpath ".tools/bcprov-{{ bcprov_version }}.jar"

# Start the test device (Android 15 in Docker) and connect adb to it on loopback
device:
    #!/usr/bin/env bash
    set -euo pipefail
    serial={{ device_serial }}
    command -v docker >/dev/null && command -v adb >/dev/null || { echo "Install docker and adb first." >&2; exit 1; }
    grep -qw binder /proc/filesystems || { echo "The kernel has no binderfs, which Redroid needs." >&2; exit 1; }
    # Without PSI, Android's low-memory killer exits and every app start stalls on it.
    [[ -e /proc/pressure/memory ]] || { echo "PSI is off: boot the kernel with psi=1." >&2; exit 1; }
    # An existing device keeps the image and boot arguments it was created with; device-reset applies new ones.
    # Keep the container name and data path so the owner's existing login survives.
    if docker container inspect revanced-device >/dev/null 2>&1; then
        docker update --cpus={{ device_cpus }} revanced-device >/dev/null
        docker start revanced-device >/dev/null
        # Docker can restore an older explicit CpuQuota=-1 over NanoCPUs at startup.
        docker update --cpus={{ device_cpus }} revanced-device >/dev/null
    else
        data=${XDG_DATA_HOME:-$HOME/.local/share}/revanced-device
        mkdir -p "$data"
        # DNS is set so a host resolver that filters ad domains can't hide an app's ad requests.
        docker run -d --name revanced-device --privileged --memory=3g --cpus={{ device_cpus }} \
            -v "$data:/data" -p "$serial:5555" \
            {{ device_image }} androidboot.use_memfd=true androidboot.redroid_gpu_mode=guest \
            androidboot.redroid_width=1080 androidboot.redroid_height=2400 androidboot.redroid_dpi=420 \
            androidboot.redroid_net_ndns=1 androidboot.redroid_net_dns1=1.1.1.1 >/dev/null
    fi
    for _ in $(seq 60); do
        adb connect "$serial" >/dev/null 2>&1 || true
        [[ "$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]] && break
        sleep 2
    done
    [[ "$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == 1 ]] ||
        { echo "The device didn't boot within 2 minutes; see docker logs revanced-device." >&2; exit 1; }
    # Bluetooth crash-loops in a container (no real-time scheduling); animations only slow UI checks down.
    adb -s "$serial" shell 'pm disable-user --user 0 com.android.bluetooth >/dev/null
        for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
            settings put global "$scale" 0
        done'
    just _device-webview "$serial"
    echo "ANDROID_SERIAL=$serial"

# Install the pinned WebView on the device unless it already runs it
[positional-arguments]
_device-webview serial:
    #!/usr/bin/env bash
    set -euo pipefail
    serial=$1
    abi=$(adb -s "$serial" shell getprop ro.product.cpu.abi | tr -d '\r')
    if [[ $abi != arm64-v8a ]]; then
        echo "No pinned WebView for $abi: Reddit's login won't load on this device." >&2
        exit 0
    fi
    current=$(adb -s "$serial" shell dumpsys webviewupdate | sed -n 's/.*Current WebView package (name, version): ([^,]*, \(.*\))/\1/p' | tr -d '\r')
    [[ $current == {{ webview_version }} ]] && exit 0
    apk=.tools/webview-{{ webview_version }}.apk
    if [[ ! -f $apk ]]; then
        zip=.tools/chrome-android-{{ webview_revision }}.zip
        just _fetch "https://commondatastorage.googleapis.com/chromium-browser-snapshots/Android_Arm64/{{ webview_revision }}/chrome-android.zip" "$zip" {{ webview_sha256 }}
        key=https://android.googlesource.com/platform/build/+/refs/tags/android-15.0.0_r1/target/product/security/testkey
        curl -fsSL "$key.pk8?format=TEXT" | base64 -d > .tools/testkey.pk8
        curl -fsSL "$key.x509.pem?format=TEXT" | base64 -d > .tools/testkey.x509.pem
        printf '%s  %s\n' {{ aosp_test_pk8_sha256 }} .tools/testkey.pk8 {{ aosp_test_cert_sha256 }} .tools/testkey.x509.pem | sha256sum -c --quiet -
        unzip -p "$zip" chrome-android/apks/SystemWebView.apk > "$apk.unsigned"
        apksigner=$(ls -d "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK}"/build-tools/*/apksigner | sort -V | tail -n 1)
        "$apksigner" sign --v4-signing-enabled false --key .tools/testkey.pk8 --cert .tools/testkey.x509.pem --out "$apk.part" "$apk.unsigned"
        mv "$apk.part" "$apk"
        rm "$apk.unsigned" "$zip"
    fi
    adb -s "$serial" install -r "$apk" >/dev/null
    echo "WebView ${current:-?} replaced by {{ webview_version }}"

# Delete the test device and its data
[confirm("Delete the test device and all its data?")]
device-reset:
    #!/usr/bin/env bash
    set -euo pipefail
    docker info >/dev/null # fail loudly if docker is unreachable, rather than mistake that for "no device"
    if docker container inspect revanced-device >/dev/null 2>&1; then docker rm -f revanced-device >/dev/null; fi
    adb disconnect {{ device_serial }} >/dev/null 2>&1 || true
    data=${XDG_DATA_HOME:-$HOME/.local/share}/revanced-device
    # Android owns the files under /data, so remove them from a container instead of with sudo.
    if [[ -d "$data" ]]; then
        docker run --rm -v "$(dirname "$data"):/parent" \
            alpine:3.24.4@sha256:f59abe656b692d901e184be3445e084786602108599d2a51d229c0f5a48c71bf \
            rm -rf "/parent/$(basename "$data")"
    fi

# Preview morphe-device-test updates with --check or review and apply interactively
[no-exit-message]
[positional-arguments]
skills-update *args:
    @python3 scripts/dev/skills_update.py "$@"

# Restore this worktree's skills and Claude links without installing the shared rea server
skills-install:
    # The published rea-agents tarball exceeds the default download, extraction and file limits.
    DO_NOT_TRACK=1 SKILLS_DOWNLOAD_MAX_BYTES=51000000 SKILLS_EXTRACT_MAX_BYTES=210000000 \
        SKILLS_EXTRACT_MAX_FILES=11500 bunx --bun skills@1.10.1 install --frozen-lockfile -a codex claude-code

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
