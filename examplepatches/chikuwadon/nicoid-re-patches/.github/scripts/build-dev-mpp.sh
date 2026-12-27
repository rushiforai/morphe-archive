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
# The runtime lane needs only the pinned compiler/Android/host jars and smali.
# Download independent public inputs concurrently; every worker checks its SHA.
mode=${3:-}
case "$mode" in
    ""|--prepare-runtime) ;;
    *) echo "Unknown historical input mode: $mode" >&2; exit 1 ;;
esac
pids=()
get_input https://repo.maven.apache.org/maven2/org/robolectric/android-all/9-robolectric-4913185-2/android-all-9-robolectric-4913185-2.jar \
    cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32 android.jar &
pids+=("$!")
get_input https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar \
    01f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948 ecj.jar &
pids+=("$!")
get_input https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar \
    f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3 r8.jar &
pids+=("$!")
get_input https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar \
    21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628 morphe-desktop-2.6.3-all.jar &
pids+=("$!")
if [[ "$mode" != --prepare-runtime ]]; then
    get_input https://downloads.gradle.org/distributions/gradle-9.9.3-bin.zip \
        4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b gradle-9.9.3-bin.zip &
    pids+=("$!")
fi
python3 "$revisions/v2.3.0-release/tools/prepare_ci.py" "$inputs" --smali-only &
pids+=("$!")
failed=0
for pid in "${pids[@]}"; do
    if ! wait "$pid"; then failed=1; fi
done
test "$failed" = 0
# The earlier serial job installed these verified compatibility links before
# entering the baseline/runtime lanes. Recreate them in each fresh runner.
tools="$inputs/smali/tools"
ln -sfn "$tools/dexlib2.jar" "$tools/guava.jar" "$tools/assemble/"
if [[ "$mode" == --prepare-runtime ]]; then exit 0; fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
# Expired historical development artifacts are no longer an input route.
# Reconstruct from the pinned public base unless a verified local file exists.
dev5=nicoid-re-v2.4.2-dev.5.mpp
dev6=nicoid-re-v2.4.2-dev.6.mpp
dev5_sha=289bde17c422613791b81948d584e1ac3cf9833c0f5be21d8f4635ece5be371a
dev6_sha=12842c45ce28e2ba37d80cac6cd1035d2d9e8927df9acb2d9360ca0ec180a44e
prepare_dev6() {
    if [[ ! -f "$inputs/$dev6" ]]; then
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
echo "30cd2f9c7f38bc875dfee367fc8692f37a1a910f90fcfe19004cb98567d3f583  $output/$candidate.mpp" | sha256sum -c -
python3 "$root/.github/scripts/verify_runtime_inventory.py" "$output/$candidate.mpp" "$version"
if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
    echo "artifact=$candidate-mpp" >> "$GITHUB_OUTPUT"
    echo "path=$output/$candidate.mpp" >> "$GITHUB_OUTPUT"
fi
