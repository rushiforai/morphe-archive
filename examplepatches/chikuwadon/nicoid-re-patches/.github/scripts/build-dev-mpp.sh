#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd -P)
inputs=$(realpath -m "$1")
output=$(realpath -m "$2")
revisions="$root/porting/revisions"
mkdir -p "$inputs" "$output"
get_input() {
    local url=$1 expected=$2 path="$inputs/$3"
    if [[ ! -f "$path" ]]; then
        local -a sources=("$url")
        local source
        if [[ "$url" == https://repo.maven.apache.org/maven2/* ]]; then
            sources+=("https://repo1.maven.org/maven2/${url#https://repo.maven.apache.org/maven2/}")
        fi
        for source in "${sources[@]}"; do
            rm -f "$path.part"
            if curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --retry-max-time 90 --connect-timeout 15 --max-time 180 "$source" -o "$path.part" &&
                    echo "$expected  $path.part" | sha256sum -c -; then
                mv "$path.part" "$path"
                break
            fi
            rm -f "$path.part"
        done
        if [[ ! -f "$path" ]]; then
            echo "All approved download sources failed: $url" >&2
            return 1
        fi
    fi
    echo "$expected  $path" | sha256sum -c -
}
get_input https://repo.maven.apache.org/maven2/org/robolectric/android-all/9-robolectric-4913185-2/android-all-9-robolectric-4913185-2.jar \
    cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32 android.jar
get_input https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar \
    01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948 ecj.jar
get_input https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar \
    f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3 r8.jar
get_input https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar \
    21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628 morphe-desktop-2.6.3-all.jar
get_input https://downloads.gradle.org/distributions/gradle-9.9.3-bin.zip \
    4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b gradle-9.9.3-bin.zip
python3 "$revisions/v2.3.0-release/tools/prepare_ci.py" "$inputs" --smali-only
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
fetch_baseline() {
    local file=$1 checksum=$2 artifact=$3
    if [[ ! -f "$inputs/$file" && -n "${GH_TOKEN:-}" && -n "${GITHUB_REPOSITORY:-}" ]] &&
            gh api "repos/$GITHUB_REPOSITORY/actions/artifacts/$artifact/zip" > "$work/base.zip"; then
        python3 - "$work/base.zip" "$work/$file" <<'PYCODE'
from pathlib import Path
from sys import argv
from zipfile import ZipFile

output = Path(argv[2])
with ZipFile(argv[1]) as archive:
    if archive.namelist() != [output.name]:
        raise ValueError("Unexpected development baseline artifact")
    output.write_bytes(archive.read(output.name))
PYCODE
        echo "$checksum  $work/$file" | sha256sum -c -
        mv "$work/$file" "$inputs/$file"
    fi
}
dev5=nicoid-re-v2.4.2-dev.5.mpp
dev6=nicoid-re-v2.4.2-dev.6.mpp
dev5_sha=289bde17c422613791b81948d584e1ac3cf9833c0f5be21d8f4635ece5be371a
dev6_sha=12842c45ce28e2ba37d80cac6cd1035d2d9e8927df9acb2d9360ca0ec180a44e
prepare_dev6() {
    fetch_baseline "$dev6" "$dev6_sha" 16036057302
    if [[ ! -f "$inputs/$dev6" ]]; then
        fetch_baseline "$dev5" "$dev5_sha" 16033928649
        if [[ ! -f "$inputs/$dev5" ]]; then
            get_input https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.4.1/patches-2.4.1.mpp \
                28f7fdf06165b6e06393bf74be2dc12a5063379fabd7c5063062ed5f0ea2ca4f patches-2.4.1.mpp
            bash "$revisions/v2.4.2-dev.1/build_candidate.sh" "$inputs/patches-2.4.1.mpp" "$inputs" "$work/base.mpp" 2.4.2-dev.3
            python3 "$revisions/v2.4.2-dev.5/build_candidate.py" "$work/base.mpp" "$inputs" \
                "$inputs/gradle-9.9.3-bin.zip" "$work/$dev5"
            echo "$dev5_sha  $work/$dev5" | sha256sum -c -
            mv "$work/$dev5" "$inputs/$dev5"
        fi
        echo "$dev5_sha  $inputs/$dev5" | sha256sum -c -
        python3 "$revisions/v2.4.2-dev.6/build_candidate.py" "$inputs/$dev5" "$inputs" "$work/$dev6"
        echo "$dev6_sha  $work/$dev6" | sha256sum -c -
        mv "$work/$dev6" "$inputs/$dev6"
    fi
    echo "$dev6_sha  $inputs/$dev6" | sha256sum -c -
}

dev7=nicoid-re-v2.4.2-dev.7.mpp
dev7_sha=38f7653f85dfa2d10d9e0b8f6490b3a7c8bc3484373953384073daff89987e26
prepare_dev7() {
    fetch_baseline "$dev7" "$dev7_sha" 16038585621
    if [[ ! -f "$inputs/$dev7" ]]; then
        prepare_dev6
        python3 "$revisions/v2.4.2-dev.7/build_candidate.py" "$inputs/$dev6" "$inputs" "$work/$dev7"
        echo "$dev7_sha  $work/$dev7" | sha256sum -c -
        mv "$work/$dev7" "$inputs/$dev7"
    fi
    echo "$dev7_sha  $inputs/$dev7" | sha256sum -c -
}

dev8=nicoid-re-v2.4.2-dev.8.mpp
dev8_sha=60a39acc29af63f4ef6f2cbcfc5a0bdfcf23b0a2f70bcbb01ef4b5edecdd990a
fetch_baseline "$dev8" "$dev8_sha" 16055775068
if [[ ! -f "$inputs/$dev8" ]]; then
    prepare_dev7
    python3 "$revisions/v2.4.2-dev.8/build_candidate.py" "$inputs/$dev7" "$inputs" "$work/$dev8"
    echo "$dev8_sha  $work/$dev8" | sha256sum -c -
    mv "$work/$dev8" "$inputs/$dev8"
fi
baseline="$inputs/$dev8"
echo "$dev8_sha  $baseline" | sha256sum -c -
version=2.4.2-dev.9
candidate="nicoid-re-v$version"
python3 "$revisions/v$version/build_candidate.py" "$baseline" "$inputs" "$output/$candidate.mpp"
python3 "$root/.github/scripts/verify_runtime_inventory.py" "$output/$candidate.mpp" "$version"
if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
    echo "artifact=$candidate-mpp" >> "$GITHUB_OUTPUT"
    echo "path=$output/$candidate.mpp" >> "$GITHUB_OUTPUT"
fi
