# SPDX-License-Identifier: AGPL-3.0-or-later
set shell := ["bash", "-euo", "pipefail", "-c"]
set working-directory := "../.."

reseam_sdk_version := "1.7.0"
reseam_cli_sha256 := "b109d62044c0353e147fc077bd82301ee71b24cd2f1d444cdf511940db627995"

# Build the unsigned Reseam bundle with the pinned release CLI and SDK
build version="0.0.0":
    #!/usr/bin/env bash
    set -euo pipefail
    sdk_version={{ quote(reseam_sdk_version) }}
    {{ reseam_environment }}
    cd ecosystems/reseam
    # Reseam takes every folder here for a module. Git leaves a removed one's build output, which would fail the build.
    for module in shared/*/patch shared/* apps/*/extensions/*; do
        [[ -e "$module/src" || -e "$module/build.gradle.kts" || ! -d "$module/build" ]] ||
            { rm -r "$module/build"; rmdir "$module"; rmdir -p --ignore-fail-on-non-empty "$(dirname "$module")"; }
    done
    RESEAM_BIN="$cli" RESEAM_RELEASE_VERSION={{ quote(version) }} ./gradlew unsignedBundle

# Build the Reseam bundle and inspect it with a temporary test signature
check: build
    #!/usr/bin/env bash
    set -euo pipefail
    sdk_version={{ quote(reseam_sdk_version) }}
    {{ reseam_environment }}
    scratch=$(mktemp -d)
    trap 'rm -rf "$scratch"' EXIT
    (cd ecosystems/reseam && RESEAM_BIN="$cli" ./gradlew test)
    just _reseam-sign-local "$cli" "$scratch"
    "$cli" bundle pubkey --key "$scratch/bundle.key" > "$scratch/bundle.pub"
    printf 'Local verification build.\n' > "$scratch/notes.md"
    script=ecosystems/reseam/scripts/reseam-release.sh
    # The release's signing job fetches that script alone, so it repeats the CLI's pin.
    grep -qF "/v$sdk_version/reseam-linux-x64" "$script" && grep -qF {{ reseam_cli_sha256 }} "$script" ||
        { echo "$script downloads another Reseam CLI than recipes.just" >&2; exit 1; }
    bash "$script" index "$cli" "$scratch/edbfi-patches.reseam" v0.0.0 \
        http://127.0.0.1:18765 "$scratch/notes.md" "$scratch/site" "$scratch/bundle.pub"
    "$cli" bundle keygen --out "$scratch/wrong.key"
    "$cli" bundle pubkey --key "$scratch/wrong.key" > "$scratch/wrong.pub"
    if bash "$script" index "$cli" "$scratch/edbfi-patches.reseam" v0.0.0 \
            http://127.0.0.1:18765 "$scratch/notes.md" "$scratch/wrong-site" "$scratch/wrong.pub"; then
        echo "Reseam bundle verification accepted an unrelated key." >&2
        exit 1
    fi
    test ! -e "$scratch/wrong-site/patches.json"
    uv run --no-project python scripts/catalog/parity.py reseam ecosystems/reseam/build/reseam/unsigned/edbfi-patches.reseam

# Apply the local Reseam bundle to a clean APK and sign with the shared test certificate
[positional-arguments]
patch apk *args: build
    #!/usr/bin/env bash
    set -euo pipefail
    apk=$1
    shift
    sdk_version={{ quote(reseam_sdk_version) }}
    {{ reseam_environment }}
    keystore=$(just test-keystore)
    source scripts/dev/test-signing.sh
    mkdir -p tmp/out
    scratch=$(mktemp -d tmp/out/reseam.XXXXXXXX)
    trap 'rm -rf "$scratch"' EXIT
    just _reseam-sign-local "$cli" "$scratch"
    password=reseam-local-test
    "${JAVA_HOME:+$JAVA_HOME/bin/}keytool" -genkeypair -storetype PKCS12 -keyalg EC -groupname secp256r1 \
        -alias disposable -dname "CN=Reseam Local Test" -validity 1 -storepass "$password" \
        -keystore "$scratch/disposable.p12"
    RESEAM_KEYSTORE_PASSWORD="$password" nice -n 10 "$cli" patch \
        --bundle "$scratch/edbfi-patches.reseam" --trust "$("$cli" bundle pubkey --key "$scratch/bundle.key")" \
        --keystore "$scratch/disposable.p12" --output "$scratch/reseam.apk" "$@" -- "$apk"
    apksigner=$(find "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK}/build-tools" -name apksigner | sort -V | tail -n 1)
    [[ -x "$apksigner" ]] || { echo "Install Android SDK Build Tools." >&2; exit 1; }
    "$apksigner" sign --ks "$keystore" --ks-key-alias "$test_key_alias" --ks-pass "pass:$test_key_password" --v4-signing-enabled false \
        --out "$scratch/final.apk" "$scratch/reseam.apk"
    verify_test_signer "$keystore" "$apksigner" "$scratch/final.apk"
    output="tmp/out/$(basename "$apk" .apk)-reseam.apk"
    mv -f "$scratch/final.apk" "$output"
    echo "$output"

[positional-arguments]
_sign-local cli scratch:
    @ "$1" bundle keygen --out "$2/bundle.key"
    @ "$1" bundle sign --key "$2/bundle.key" --out "$2/edbfi-patches.reseam" ecosystems/reseam/build/reseam/unsigned/edbfi-patches.reseam

reseam_environment := """
    cli=$(just _reseam-cli)
    if [[ -z "${RESEAM_BIN:-}" && "$(uname -sm)" == "Linux aarch64" ]]; then
        export RESEAM_X64_BIN="$cli"
        export RESEAM_X64_JAVA_HOME=${RESEAM_X64_JAVA_HOME:-"${cli%/inputs/*}/inputs/temurin-17-x64"}
        cli="$PWD/ecosystems/reseam/scripts/reseam-arm64.sh"
    fi
    version=$("$cli" --version)
    [[ "$version" == "reseam $sdk_version" ]] ||
        { echo "Expected Reseam $sdk_version, got: $version" >&2; exit 1; }
    """

_cli:
    #!/usr/bin/env bash
    set -euo pipefail
    if [[ -n "${RESEAM_BIN:-}" ]]; then
        resolved=$(command -v -- "$RESEAM_BIN") ||
            { echo "RESEAM_BIN is not executable: $RESEAM_BIN" >&2; exit 1; }
        [[ -f "$resolved" && -x "$resolved" ]] ||
            { echo "RESEAM_BIN is not executable: $RESEAM_BIN" >&2; exit 1; }
        printf '%s/%s\n' "$(cd "$(dirname "$resolved")" && pwd -P)" "$(basename "$resolved")"
        exit 0
    fi
    case "$(uname -sm)" in
        'Linux x86_64'|'Linux aarch64')
            asset=reseam-linux-x64
            hash={{ reseam_cli_sha256 }}
            ;;
        'MSYS_NT'*' x86_64'|'MINGW64_NT'*' x86_64'|'CYGWIN_NT'*' x86_64')
            asset=reseam-windows-x64.exe
            hash=a239638b1da429049705c9e85ec67923c4992ab32d0cbe88c169d27f2bd6994a
            ;;
        *)
            echo "No pinned Reseam {{ reseam_sdk_version }} CLI asset for $(uname -sm). Set RESEAM_BIN to a compatible executable." >&2
            exit 1
            ;;
    esac
    executable=${asset/reseam-linux-x64/reseam}
    cli=$(cd "$(git rev-parse --path-format=absolute --git-common-dir)/.." && pwd)/tmp/inputs/reseam-{{ reseam_sdk_version }}/"$executable"
    just _fetch "https://github.com/Reseam/reseam/releases/download/v{{ reseam_sdk_version }}/$asset" "$cli" "$hash" executable
    echo "$cli"
