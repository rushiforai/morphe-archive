#!/usr/bin/env bash
#
# Static removal gate for the static extension.
#
# The static build injects the extension dex into Gboard and has no external app to talk to:
# no ContentProvider, no BroadcastReceiver, no root publish, no Settings.Global write and no
# Auto Expand hand-off. This gate proves that on the shipped artifact instead of trusting the
# source:
#
#   * select the one dex that defines `ExtensionHooks` (fail closed on zero or several),
#   * reject method references that could open a module IPC, root or liveness path,
#   * reject a `ContentProvider` / `BroadcastReceiver` class defined inside that dex,
#   * reject the module authority, broadcast actions, root paths and AE identifiers left in
#     the dex string pool,
#   * check the patched manifest for module `<provider>` / `<receiver>` / `<service>`
#     components, the one unexported settings activity, and WRITE_SECURE_SETTINGS.
#
# `--self-test` runs the same detection functions over embedded bad and clean fixtures, so a
# zero on the real artifact only counts after the detectors have fired.
#
# Usage: tools/verify-no-ipc.sh <patched-apk>
#        tools/verify-no-ipc.sh --self-test
#
# Exit codes: 0 pass, 1 violation, 2 usage/tool failure. Fully offline; no root, no adb.
# The only writes are under a private mktemp directory, removed on exit.

set -uo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "$SCRIPT_DIR/.." && pwd)"

ANDROID_HOME="${ANDROID_HOME:?ANDROID_HOME must point at an Android SDK}"
REF_APK="$REPO_ROOT/ref/gboard-18.6.7/base.apk"
MODULE_PKG="io.github.kvmy666.gboardplus"
ALLOWED_ACTIVITY="io.github.kvmy666.gboardplus.extension.settings.GbpSettingsActivity"
EXTENSION_HOOKS="Lio/github/kvmy666/gboardplus/extension/ExtensionHooks;"

DEX_METHOD_PATTERNS=(
    'Landroid/provider/Settings$Global;->put'
    'Landroid/provider/Settings$System;->put'
    'Landroid/provider/Settings$Secure;->put'
    'Ljava/lang/Runtime;->exec'
    'Ljava/lang/ProcessBuilder;->'
    'Landroid/content/Context;->registerReceiver'
    'Landroid/content/Context;->sendBroadcast'
    'Landroid/content/Context;->sendOrderedBroadcast'
    'Landroid/content/Context;->bindService'
    'Landroid/content/Context;->startService'
)

# Module IPC, root and AE identities. Case-insensitive entries are marked by the *_CI array.
DEX_TOKENS_CS=(
    'io.github.kvmy666.gboardplus.prefs'
    'GbpPrefsProvider'
    'GbpPrefsReceiver'
    'io.github.kvmy666.gboardplus.PING'
    'io.github.kvmy666.gboardplus.PREFS_REQ'
    'io.github.kvmy666.gboardplus.PREFS_PUSH'
    'gboardplus_prefs.json'
    '/data/local/tmp'
    'tweaks_prefs.json'
    'force-stop'
    'su -c'
)

# `autoexpand` catches the old AutoExpandShot log tag as well as any AE package identity.
DEX_TOKENS_CI=(
    'io.github.kvmy666.autoexpand'
    'ae_kb_toolbar'
    'autoexpand'
)

# ── shared helpers ────────────────────────────────────────────────────────

TMP="$(mktemp -d)" || {
    echo "NO-IPC VIOLATION: could not create a temp directory" >&2
    exit 2
}
cleanup() { rm -rf "$TMP"; }
trap cleanup EXIT

fail_tool() {
    echo "NO-IPC VIOLATION: $*" >&2
    exit 2
}

# Prints the newest executable build-tools tool named $1, or nothing.
find_tool() {
    local name="$1" candidate
    local -a candidates=()
    for candidate in "$ANDROID_HOME"/build-tools/*/"$name"; do
        [[ -x "$candidate" ]] && candidates+=("$candidate")
    done
    (( ${#candidates[@]} > 0 )) || return 1
    printf '%s\n' "${candidates[@]}" | sort -V | tail -n 1
}

# ── detection functions (shared with --self-test) ─────────────────────────
#
# Each function prints one finding per line and never exits. The caller decides whether a
# non-empty result is a violation for the real artifact or a passed assertion for a fixture.

check_dex_methods() {
    local file="$1" pattern
    for pattern in "${DEX_METHOD_PATTERNS[@]}"; do
        if grep -qF -- "$pattern" "$file"; then
            printf '%s\n' "$pattern"
        fi
    done
}

check_dex_classes() {
    local file="$1"
    if grep -qE "^[[:space:]]*Class descriptor[[:space:]]*: 'Landroid/content/ContentProvider;'" "$file"; then
        printf 'defined class Landroid/content/ContentProvider;\n'
    fi
    if grep -qE "^[[:space:]]*Class descriptor[[:space:]]*: 'Landroid/content/BroadcastReceiver;'" "$file"; then
        printf 'defined class Landroid/content/BroadcastReceiver;\n'
    fi
}

# Mode `strings` reads one string per line from `strings`; mode `dump` reads dexdump -d.
check_string_tokens() {
    local file="$1" mode="$2" token

    for token in "${DEX_TOKENS_CS[@]}"; do
        if [[ "$token" == 'su -c' ]]; then
            if grep -qF -- "$token" "$file"; then
                printf '%s\n' "$token"
            fi
            continue
        fi
        if grep -qF -- "$token" "$file"; then
            printf '%s\n' "$token"
        fi
    done

    for token in "${DEX_TOKENS_CI[@]}"; do
        if grep -qFi -- "$token" "$file"; then
            printf '%s\n' "$token"
        fi
    done

    # Root shell: `strings` prints the exact literal `su`; dexdump names it in a const-string.
    if [[ "$mode" == 'strings' ]]; then
        if grep -qxF -- 'su' "$file"; then
            printf 'su\n'
        fi
    else
        if grep -qE 'const-string[^"]*"su"' "$file"; then
            printf 'su\n'
        fi
    fi
}

# aapt xmltree -> `type|name|authorities|exported`, one component per line. `|` is not an
# IFS whitespace character, so an empty authorities field does not collapse.
manifest_component_lines() {
    awk '
        function emit() {
            if (ctype != "") {
                printf "%s|%s|%s|%s\n", ctype, cname, cauth, cexp
            }
        }
        /^[[:space:]]*E: / {
            emit()
            ctype = ""
            cname = ""
            cauth = ""
            cexp = ""
            if ($2 == "activity" || $2 == "activity-alias" || $2 == "provider" ||
                $2 == "receiver" || $2 == "service") {
                ctype = $2
            }
            next
        }
        ctype != "" && /:name\(/ {
            line = $0
            if (match(line, /android:name\([^)]*\)="/)) {
                cname = substr(line, RSTART + RLENGTH)
                sub(/".*/, "", cname)
            }
        }
        ctype != "" && /:authorities\(/ {
            line = $0
            if (match(line, /android:authorities\([^)]*\)="/)) {
                cauth = substr(line, RSTART + RLENGTH)
                sub(/".*/, "", cauth)
            }
        }
        ctype != "" && /:exported\(/ {
            if ($0 ~ /=false/ || $0 ~ /\)0x0/) cexp = "false"
            else if ($0 ~ /=true/ || $0 ~ /\)0x1/) cexp = "true"
            else cexp = "unknown"
        }
        END { emit() }
    ' "$1"
}

# Prints one finding per offending component, or one line when the settings activity is
# missing / duplicated / exported.
check_manifest_tree() {
    local file="$1" ctype cname cauth cexp
    local activity_count=0

    while IFS='|' read -r ctype cname cauth cexp; do
        [[ -z "$ctype" ]] && continue

        if [[ "$ctype" == provider || "$ctype" == receiver || "$ctype" == service ]]; then
            if [[ "$cname" == *"$MODULE_PKG"* || "$cauth" == *"$MODULE_PKG"* ]]; then
                printf 'module %s name=%s authorities=%s\n' "$ctype" "$cname" "$cauth"
            fi
        fi

        if [[ "$cname" == *"$MODULE_PKG"* && "$cname" != "$ALLOWED_ACTIVITY" ]]; then
            printf 'module component %s name=%s\n' "$ctype" "$cname"
        fi

        if [[ "$ctype" == activity && "$cname" == "$ALLOWED_ACTIVITY" ]]; then
            activity_count=$((activity_count + 1))
            if [[ "$cexp" != false ]]; then
                printf 'settings activity exported=%s\n' "${cexp:-missing}"
            fi
        fi
    done < <(manifest_component_lines "$file")

    if (( activity_count != 1 )); then
        printf 'settings activity count=%d\n' "$activity_count"
    fi
}

check_manifest_permission() {
    local file="$1"
    if grep -qF 'android.permission.WRITE_SECURE_SETTINGS' "$file"; then
        printf 'android.permission.WRITE_SECURE_SETTINGS\n'
    fi
}

# ── self-test ─────────────────────────────────────────────────────────────

selftest_fail() {
    echo "NO-IPC SELF-TEST FAILED: $*" >&2
    exit 2
}

selftest() {
    local dir="$TMP/selftest"
    mkdir -p "$dir" || selftest_fail "could not create the fixture directory"

    # Bad dex fixture: put*, Runtime-style shell string, AE package identity, AE tag, and
    # both banned defined classes.
    cat > "$dir/bad.dump.txt" <<'EOF'
Class descriptor  : 'Landroid/content/ContentProvider;'
Class descriptor  : 'Landroid/content/BroadcastReceiver;'
0002: const-string v0, "su -c" // string@0001
0003: const-string v1, "io.github.kvmy666.autoexpand" // string@0002
0004: const-string v2, "su" // string@0003
0040: invoke-static {v2, v3}, Landroid/provider/Settings$Global;->putString:(Landroid/content/ContentResolver;Ljava/lang/String;Ljava/lang/String;)Z // method@0040
EOF
    cat > "$dir/bad.strings.txt" <<'EOF'
su
su -c
io.github.kvmy666.autoexpand
ae_kb_toolbar
tweaks_prefs.json
gboardplus_prefs.json
/data/local/tmp
force-stop
io.github.kvmy666.gboardplus.prefs
GbpPrefsProvider
GbpPrefsReceiver
io.github.kvmy666.gboardplus.PING
io.github.kvmy666.gboardplus.PREFS_REQ
io.github.kvmy666.gboardplus.PREFS_PUSH
EOF

    # Clean controls: only the allowed global read and the adopted module data identities.
    cat > "$dir/clean.dump.txt" <<'EOF'
Class descriptor  : 'Lio/github/kvmy666/gboardplus/extension/ExtensionHooks;'
0002: const-string v0, "gbp_prefs_json" // string@0001
0003: const-string v1, "ae_clipimg" // string@0002
0004: const-string v2, "ae_meta" // string@0003
0005: const-string v3, "ae_clip_foo.webp" // string@0004
0006: const-string v4, "GboardPlus" // string@0005
0040: invoke-static {v2, v3}, Landroid/provider/Settings$Global;->getString:(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String; // method@0040
EOF
    cat > "$dir/clean.strings.txt" <<'EOF'
gbp_prefs_json
ae_clipimg
ae_meta
ae_clip_foo.webp
GboardPlus
success
EOF

    # Bad manifest: a module provider + authority and WRITE_SECURE_SETTINGS.
    cat > "$dir/bad.manifest.xml" <<'EOF'
N: android=http://schemas.android.com/apk/res/android (line=1)
  E: manifest (line=1)
    E: uses-permission (line=2)
      A: http://schemas.android.com/apk/res/android:name(0x01010003)="android.permission.WRITE_SECURE_SETTINGS" (Raw: "android.permission.WRITE_SECURE_SETTINGS")
    E: application (line=3)
      E: provider (line=4)
        A: http://schemas.android.com/apk/res/android:name(0x01010003)="io.github.kvmy666.gboardplus.GbpPrefsProvider" (Raw: "io.github.kvmy666.gboardplus.GbpPrefsProvider")
        A: http://schemas.android.com/apk/res/android:authorities(0x01010018)="io.github.kvmy666.gboardplus.prefs" (Raw: "io.github.kvmy666.gboardplus.prefs")
        A: http://schemas.android.com/apk/res/android:exported(0x01010010)=true (Raw: "true")
EOF
    # Clean manifest: the host provider plus the one unexported settings activity.
    cat > "$dir/clean.manifest.xml" <<'EOF'
N: android=http://schemas.android.com/apk/res/android (line=1)
  E: manifest (line=1)
    E: application (line=2)
      E: activity (line=3)
        A: http://schemas.android.com/apk/res/android:theme(0x01010000)=@0x010302e3
        A: http://schemas.android.com/apk/res/android:name(0x01010003)="io.github.kvmy666.gboardplus.extension.settings.GbpSettingsActivity" (Raw: "io.github.kvmy666.gboardplus.extension.settings.GbpSettingsActivity")
        A: http://schemas.android.com/apk/res/android:exported(0x01010010)=false
      E: provider (line=4)
        A: http://schemas.android.com/apk/res/android:name(0x01010003)="com.google.android.inputmethod.latin.fileprovider" (Raw: "com.google.android.inputmethod.latin.fileprovider")
        A: http://schemas.android.com/apk/res/android:authorities(0x01010018)="com.google.android.inputmethod.latin.fileprovider" (Raw: "com.google.android.inputmethod.latin.fileprovider")
EOF

    local out

    out="$(check_dex_methods "$dir/bad.dump.txt")"
    grep -qxF 'Landroid/provider/Settings$Global;->put' <<< "$out" ||
        selftest_fail "Settings.Global.putString was not detected"
    out="$(check_dex_classes "$dir/bad.dump.txt")"
    grep -qxF 'defined class Landroid/content/ContentProvider;' <<< "$out" ||
        selftest_fail "defined ContentProvider was not detected"
    grep -qxF 'defined class Landroid/content/BroadcastReceiver;' <<< "$out" ||
        selftest_fail "defined BroadcastReceiver was not detected"

    out="$(check_string_tokens "$dir/bad.dump.txt" dump)"
    grep -qxF 'su' <<< "$out" || selftest_fail "const-string su was not detected"
    grep -qxF 'su -c' <<< "$out" || selftest_fail "const-string su -c was not detected"
    grep -qxF 'autoexpand' <<< "$out" || selftest_fail "AE package identity was not detected"

    out="$(check_string_tokens "$dir/bad.strings.txt" strings)"
    for token in 'su' 'su -c' 'io.github.kvmy666.autoexpand' 'ae_kb_toolbar' \
        'tweaks_prefs.json' 'gboardplus_prefs.json' '/data/local/tmp' 'force-stop' \
        'io.github.kvmy666.gboardplus.prefs' 'GbpPrefsProvider' 'GbpPrefsReceiver' \
        'io.github.kvmy666.gboardplus.PING' 'io.github.kvmy666.gboardplus.PREFS_REQ' \
        'io.github.kvmy666.gboardplus.PREFS_PUSH'; do
        grep -qxF -- "$token" <<< "$out" || selftest_fail "string token '$token' was not detected"
    done

    out="$(check_manifest_tree "$dir/bad.manifest.xml")"
    grep -qF 'module provider' <<< "$out" ||
        selftest_fail "manifest module provider was not detected"
    out="$(check_manifest_permission "$dir/bad.manifest.xml")"
    grep -qxF 'android.permission.WRITE_SECURE_SETTINGS' <<< "$out" ||
        selftest_fail "WRITE_SECURE_SETTINGS was not detected"

    # Clean control: every detector must return nothing on the allowed identities.
    [[ -z "$(check_dex_methods "$dir/clean.dump.txt")" ]] ||
        selftest_fail "clean dump produced a method finding"
    [[ -z "$(check_dex_classes "$dir/clean.dump.txt")" ]] ||
        selftest_fail "clean dump produced a class finding"
    [[ -z "$(check_string_tokens "$dir/clean.dump.txt" dump)" ]] ||
        selftest_fail "clean dump produced a string finding"
    [[ -z "$(check_string_tokens "$dir/clean.strings.txt" strings)" ]] ||
        selftest_fail "clean strings produced a string finding"
    [[ -z "$(check_manifest_tree "$dir/clean.manifest.xml")" ]] ||
        selftest_fail "clean manifest produced a component finding"
    [[ -z "$(check_manifest_permission "$dir/clean.manifest.xml")" ]] ||
        selftest_fail "clean manifest produced a permission finding"

    echo "NO-IPC SELF-TEST OK"
}

# ── argument handling ─────────────────────────────────────────────────────

SELF_TEST=0
APK=""
case "${1:-}" in
    --self-test)
        SELF_TEST=1
        (( $# == 1 )) || { echo "NO-IPC VIOLATION: usage: $0 --self-test" >&2; exit 2; }
        ;;
    "")
        echo "NO-IPC VIOLATION: usage: $0 <patched-apk> | --self-test" >&2
        exit 2
        ;;
    *)
        APK="$1"
        (( $# == 1 )) || { echo "NO-IPC VIOLATION: usage: $0 <patched-apk> | --self-test" >&2; exit 2; }
        ;;
esac

if (( SELF_TEST == 1 )); then
    selftest
    exit 0
fi

[[ -f "$APK" ]] || fail_tool "apk not found: $APK"

# ── tools ─────────────────────────────────────────────────────────────────

UNZIP="$(command -v unzip)" || fail_tool "unzip not found"
STRINGS="$(command -v strings)" || fail_tool "strings (binutils) not found"
DEXDUMP="$(find_tool dexdump)" || fail_tool "dexdump not found under $ANDROID_HOME/build-tools"

AAPT2="$(find_tool aapt2 || true)"
AAPT1="$(find_tool aapt || true)"
if [[ -n "$AAPT2" ]]; then
    MANIFEST_TOOL="$AAPT2"
    MANIFEST_TOOL_KIND="aapt2"
elif [[ -n "$AAPT1" ]]; then
    MANIFEST_TOOL="$AAPT1"
    MANIFEST_TOOL_KIND="aapt"
else
    fail_tool "neither aapt2 nor aapt found under $ANDROID_HOME/build-tools"
fi
MANIFEST_TOOL_VERSION="$("$MANIFEST_TOOL" version 2>&1 | head -n 1)"
[[ -n "$MANIFEST_TOOL_VERSION" ]] || MANIFEST_TOOL_VERSION="$MANIFEST_TOOL"

dump_manifest() {
    local apk="$1" out="$2"
    if [[ "$MANIFEST_TOOL_KIND" == "aapt2" ]]; then
        "$MANIFEST_TOOL" dump xmltree --file AndroidManifest.xml "$apk" > "$out" 2> "$out.err"
    else
        "$MANIFEST_TOOL" dump xmltree "$apk" AndroidManifest.xml > "$out" 2> "$out.err"
    fi
}

# Prove the chosen manifest tool on the known-good reference artifact before trusting it.
[[ -f "$REF_APK" ]] || fail_tool "reference apk not found: $REF_APK"
PROOF="$TMP/ref-manifest.xml"
dump_manifest "$REF_APK" "$PROOF" || {
    cat "$PROOF.err" >&2 || true
    fail_tool "manifest tool failed on the reference artifact"
}
[[ -s "$PROOF" ]] || fail_tool "manifest tool produced no tree for the reference artifact"
grep -q 'E: manifest' "$PROOF" || fail_tool "manifest tool produced no manifest element for the reference artifact"
echo "manifest tool: $MANIFEST_TOOL_KIND $MANIFEST_TOOL_VERSION (proved on $REF_APK)"

# ── extension dex selection ───────────────────────────────────────────────

"$UNZIP" -q -o "$APK" 'classes*.dex' -d "$TMP/dex" || fail_tool "could not extract classes*.dex from $APK"
shopt -s nullglob
DEX_FILES=("$TMP"/dex/classes*.dex)
(( ${#DEX_FILES[@]} > 0 )) || fail_tool "no classes*.dex in $APK"

EXT_DEX=""
EXT_HEADER=""
for dex in "${DEX_FILES[@]}"; do
    base="$(basename "$dex")"
    header="$TMP/$base.header.txt"
    "$DEXDUMP" "$dex" > "$header" 2> "$TMP/$base.header.err" || {
        cat "$TMP/$base.header.err" >&2 || true
        fail_tool "dexdump failed on $base"
    }
    if grep -qF -- "$EXTENSION_HOOKS" "$header"; then
        if [[ -n "$EXT_DEX" ]]; then
            echo "NO-IPC VIOLATION: multiple extension dexes ($(basename "$EXT_DEX"), $base) in $APK" >&2
            exit 1
        fi
        EXT_DEX="$dex"
        EXT_HEADER="$header"
    fi
done

if [[ -z "$EXT_DEX" ]]; then
    echo "NO-IPC VIOLATION: no extension dex ($EXTENSION_HOOKS) in $APK" >&2
    exit 1
fi
EXT_NAME="$(basename "$EXT_DEX")"

EXT_DUMP="$TMP/$EXT_NAME.dump.txt"
"$DEXDUMP" -d "$EXT_DEX" > "$EXT_DUMP" 2> "$TMP/$EXT_NAME.dump.err" || {
    cat "$TMP/$EXT_NAME.dump.err" >&2 || true
    fail_tool "dexdump -d failed on $EXT_NAME"
}
EXT_STRINGS="$TMP/$EXT_NAME.strings.txt"
"$STRINGS" "$EXT_DEX" > "$EXT_STRINGS" 2> "$TMP/$EXT_NAME.strings.err" ||
    fail_tool "strings failed on $EXT_NAME"

# ── dex checks ────────────────────────────────────────────────────────────

DEX_FINDINGS=()
add_dex_findings() {
    local line
    while IFS= read -r line; do
        [[ -n "$line" ]] && DEX_FINDINGS+=("$line")
    done
}

add_dex_findings < <(check_dex_methods "$EXT_DUMP")
add_dex_findings < <(check_dex_classes "$EXT_HEADER")
add_dex_findings < <(check_string_tokens "$EXT_STRINGS" strings)
add_dex_findings < <(check_string_tokens "$EXT_DUMP" dump)

VIOLATIONS=0
declare -A SEEN_DEX=()
for finding in "${DEX_FINDINGS[@]}"; do
    [[ -n "${SEEN_DEX[$finding]:-}" ]] && continue
    SEEN_DEX["$finding"]=1
    echo "NO-IPC VIOLATION: $finding in dex"
    VIOLATIONS=$((VIOLATIONS + 1))
done

# ── manifest checks ───────────────────────────────────────────────────────

MANIFEST_TREE="$TMP/$EXT_NAME.manifest.xml"
dump_manifest "$APK" "$MANIFEST_TREE" || {
    cat "$MANIFEST_TREE.err" >&2 || true
    fail_tool "manifest tool failed on $APK"
}
[[ -s "$MANIFEST_TREE" ]] || fail_tool "manifest tool produced no tree for $APK"
grep -q 'E: manifest' "$MANIFEST_TREE" || fail_tool "manifest tool produced no manifest element for $APK"

while IFS= read -r finding; do
    [[ -z "$finding" ]] && continue
    echo "NO-IPC VIOLATION: $finding in manifest"
    VIOLATIONS=$((VIOLATIONS + 1))
done < <(check_manifest_tree "$MANIFEST_TREE")

while IFS= read -r finding; do
    [[ -z "$finding" ]] && continue
    echo "NO-IPC VIOLATION: $finding in manifest"
    VIOLATIONS=$((VIOLATIONS + 1))
done < <(check_manifest_permission "$MANIFEST_TREE")

if (( VIOLATIONS != 0 )); then
    exit 1
fi

echo "NO-IPC GATE OK: $APK"
echo "dex: $EXT_NAME"
echo "dexdump: $DEXDUMP"
