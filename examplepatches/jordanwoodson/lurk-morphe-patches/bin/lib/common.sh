# Shared setup for bin/* scripts. Source it; don't run it.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# Regenerable output (decompiled code, patched APKs, logs) lives outside the repo. $SHARED_WORK is the
# one place every checkout uses; $WORK is where this checkout writes (the same, except in a git worktree).
SHARED_WORK="${MORPHE_WORK:-$HOME/build/lurk-morphe-patches}"
WORK="$SHARED_WORK"
TOOLS="$ROOT/tools"
APKS="$ROOT/apks"
PATCHES_SRC="$ROOT/patches/src/main/kotlin/io/github/jordanwoodson/patches"
# Two lines for a linked git worktree: its own git directory (.git/worktrees/<name>) and the main checkout's.
git_dirs="$(git -C "$ROOT" rev-parse --path-format=absolute --git-dir --git-common-dir 2>/dev/null || true)"
git_dir="${git_dirs%%$'\n'*}" git_common="${git_dirs##*$'\n'}"
if [[ -n "$git_dir" && "$git_dir" != "$git_common" ]]; then
    # A git worktree has neither apks/ nor tools/ of its own: share the main checkout's.
    main_root="${git_common%/.git}"
    [[ -d "$APKS" || ! -d "$main_root/apks" ]] || APKS="$main_root/apks"
    [[ -d "$TOOLS" || ! -d "$main_root/tools" ]] || TOOLS="$main_root/tools"
    # And it gets a work directory of its own, $SHARED_WORK/worktrees/<name>, so that worktrees working
    # in parallel don't overwrite each other's patched APKs (out/), bump results, compiled probes, test
    # fixtures and scratch files. What is big and the same for every checkout stays shared through links:
    # each app's decompiled versions, the reference repos, apktool's framework, the emulators, the
    # function tables of bin/hermes-find. An explicit MORPHE_WORK is used as it is.
    if [[ -z "${MORPHE_WORK:-}" ]]; then
        WORK="$SHARED_WORK/worktrees/$(basename "$git_dir")"
        mkdir -p "$WORK"
        for shared in "$PATCHES_SRC"/*/shared/Constants.kt refs apktool-framework avd hermes-find; do
            [[ "$shared" != */Constants.kt ]] || shared="$(basename "$(dirname "$(dirname "$shared")")")"
            if [[ ! -e "$WORK/$shared" && ! -L "$WORK/$shared" && "$shared" != "*" ]]; then
                mkdir -p "$SHARED_WORK/$shared"
                ln -s "$SHARED_WORK/$shared" "$WORK/$shared" 2>/dev/null || true  # another script got there first
            fi
        done
    fi
fi
# Morphe Desktop keeps its signing keystore here. Keep it: Android only installs an update
# over a patched app when it is signed with the same key.
export MORPHE_DATA_DIR="${MORPHE_DATA_DIR:-${XDG_DATA_HOME:-$HOME/.local/share}/morphe}"

MORPHE_DESKTOP_VERSION=2.8.0
MORPHE_DESKTOP_SHA256=75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0
APKTOOL_VERSION=3.0.3
APKTOOL_SHA256=dbf930b076c6b9be08d57c449cacefc3bdd6b71ebd59b3066fc0e1f5b14f9423

MORPHE_DESKTOP_JAR="$TOOLS/morphe-desktop-$MORPHE_DESKTOP_VERSION-all.jar"
APKTOOL_JAR="$TOOLS/apktool_$APKTOOL_VERSION.jar"

die() { echo "error: $*" >&2; exit 1; }
note() { echo ">> $*" >&2; }

# The Kick chat page checks need Chrome: without an installed one, use a Chrome for Testing unpacked in $SHARED_WORK.
find_chrome() {
    local unpacked="$SHARED_WORK/chrome-for-testing/chrome-linux64/chrome"
    if [[ -z "${CHROME:-}" && -x "$unpacked" ]] && ! command -v google-chrome chromium chromium-browser >/dev/null; then
        export CHROME="$unpacked"
    fi
}

# Says so when the disk under $WORK has less than <MB> free, before a step that writes a lot there:
# nothing prunes $WORK, and a full disk shows up as a tool failing halfway (Morphe, jadx, the emulator).
# Usage: low_space_note <MB> "<what needs the room>"
low_space_note() {
    local free stale="" dir
    free="$(df -Pm "$WORK" 2>/dev/null | awk 'NR == 2 { print $4 }')"
    [[ "$free" =~ ^[0-9]+$ ]] && (( free < $1 )) || return 0
    note "only $free MB free on the disk under $WORK ($2). Patched APKs pile up in out/ of $SHARED_WORK and of"
    note "each directory under $SHARED_WORK/worktrees; old decompiled versions are in $SHARED_WORK/<app>/."
    for dir in "$SHARED_WORK"/worktrees/*/; do
        [[ -d "$dir" && -n "${git_common:-}" && ! -d "$git_common/worktrees/$(basename "$dir")" ]] && stale+=" $(basename "$dir")"
    done
    [[ -z "$stale" ]] || note "Left by worktrees that are gone, safe to delete under $SHARED_WORK/worktrees:$stale"
}

# Absolute path of a mise-managed tool pinned in mise.toml (jadx, apkeep, hbc-*).
tool() { (cd "$ROOT" && mise which "$1") || die "$1 missing: run bin/bootstrap"; }

# Newest Android build-tools binary (aapt2, apksigner).
build_tool() {
    local dir
    dir="$(ls -d "${ANDROID_HOME:?ANDROID_HOME is not set}"/build-tools/*/ 2>/dev/null | sort -V | tail -1)"
    [[ -x "$dir$1" ]] || die "$1 not found in $ANDROID_HOME/build-tools"
    echo "$dir$1"
}

apk_py() { python3 -I "$ROOT/bin/lib/apk.py" "$@"; }

# Apps are the folders under $PATCHES_SRC that have a shared/Constants.kt.
app_slugs() {
    local f
    for f in "$PATCHES_SRC"/*/shared/Constants.kt; do
        [[ -e "$f" ]] && basename "$(dirname "$(dirname "$f")")"
    done
}

app_constants() {
    local f="$PATCHES_SRC/$1/shared/Constants.kt"
    [[ -f "$f" ]] || die "unknown app '$1' (known: $(app_slugs | tr '\n' ' '))"
    echo "$f"
}

app_package() { sed -n 's/.*packageName = "\([^"]*\)".*/\1/p' "$(app_constants "$1")" | head -1; }

slug_for_package() {
    local slug
    for slug in $(app_slugs); do
        [[ "$(app_package "$slug")" == "$1" ]] && { echo "$slug"; return; }
    done
    return 1
}

# Newest stored version of an app, or the one asked for.
app_version() {
    local slug="$1" version="${2:-}"
    if [[ -z "$version" ]]; then
        version="$(ls "$APKS/$slug" 2>/dev/null | sort -V | tail -1)"
        [[ -n "$version" ]] || die "no APKs stored for $slug: download one, then bin/apk-add <file>"
    fi
    [[ -d "$APKS/$slug/$version" ]] || die "no apks/$slug/$version (have: $(ls "$APKS/$slug" 2>/dev/null | tr '\n' ' '))"
    echo "$version"
}

# Every stored file (apk/apkm/apks/xapk) of an app version, sorted. Several variants of one version
# can sit side by side: the phone's arm64-v8a build and an x86_64 one for the emulator.
app_inputs() {
    find "$APKS/$1/$2" -maxdepth 1 -type f \( -name '*.apk' -o -name '*.apkm' -o -name '*.apks' -o -name '*.xapk' \) | sort
}

# The stored file for an app version: the first one, or with an ABI the one that has native
# libraries for it (a file with no native code at all runs anywhere). Fails when none fits.
app_input() {
    local slug="$1" version="$2" abi="${3:-}" files f abis
    files="$(app_inputs "$slug" "$version")"
    [[ -n "$files" ]] || die "apks/$slug/$version has no apk/apkm/apks/xapk file"
    if [[ -z "$abi" ]]; then
        head -1 <<<"$files"
        return
    fi
    while IFS= read -r f; do
        abis="$(apk_py abis "$f")"
        if [[ "$abis" == none || " $abis " == *" $abi "* ]]; then
            echo "$f"
            return
        fi
    done <<<"$files"
    return 1
}

# Takes one of this machine's Gradle build slots until the script ends. The slots are those of scripts/verify in the
# app repos next to this one (three at a time, VERIFY_MAX_BUILDS changes it, 0 is no limit), so that builds of
# several repos and worktrees together don't run the machine out of memory. Without flock (macOS) it does nothing.
build_slot() {
    local limit="${VERIFY_MAX_BUILDS:-3}" dir i told="" holder
    [[ "$limit" =~ ^[0-9]+$ ]] || die "VERIFY_MAX_BUILDS must be a number, not '$limit'"
    (( limit > 0 )) && command -v flock >/dev/null || return 0
    dir="${XDG_RUNTIME_DIR:-$HOME/.cache}/gradle-verify"
    (umask 077 && mkdir -p "$dir")
    exec 8>>"$dir/scan"
    while :; do
        flock 8
        for (( i = 1; i <= limit; i++ )); do
            # Opened without truncating it: it names whoever holds the slot now.
            exec 9<>"$dir/slot-$i"
            if flock -n 9; then
                printf '%s (pid %s)\n' "$(basename "$ROOT")" "$$" >"$dir/slot-$i"
                exec 8>&-
                return 0
            fi
            if [[ -z "$told" ]]; then
                IFS= read -r holder <&9 || holder="slot $i"
                note "waiting for a build slot; slot $i is held by $holder"
            fi
            exec 9>&-
        done
        told=1
        flock -u 8
        sleep 1
    done
}

# GitHub Packages credentials for Morphe's Gradle plugin. ~/.gradle/gradle.properties
# (gpr.user/gpr.key) wins; otherwise borrow the gh CLI token, which needs read:packages.
github_packages_env() {
    if grep -qs '^gpr.key' "$HOME/.gradle/gradle.properties"; then
        return
    fi
    command -v gh >/dev/null || die "no gpr.key in ~/.gradle/gradle.properties and no gh CLI"
    export GITHUB_ACTOR="${GITHUB_ACTOR:-$(gh api user --jq .login)}"
    export GITHUB_TOKEN="${GITHUB_TOKEN:-$(gh auth token)}"
}

latest_mpp() {
    ls -t "$ROOT"/patches/build/libs/patches-*.mpp 2>/dev/null | grep -v -e sources -e javadoc | head -1
}
