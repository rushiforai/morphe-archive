#!/usr/bin/env bash
#
# Static insertion-pattern gate for the P1 lifecycle hooks.
#
# The P1 device crash was an ART VerifyError: a post-return `invoke-static/range` named `p0`
# after Gboard had overwritten that parameter register. This gate decodes the patched artifact
# and proves the new shape instead:
#
#   * the first executable instruction of each lifecycle method is `invoke-static/range` into
#     `ExtensionHooks.onXEnter` (parameter registers are valid there),
#   * every `ExtensionHooks.onXAfter` call is `invoke-static {}` (no operand) and comes after the
#     entry call,
#   * no later instruction in those methods is an `invoke-static/range` into ExtensionHooks,
#   * the original-manifest `SettingsActivity.onCreate` calls
#     `GbpSettingsHost.onSettingsActivityCreate` exactly once, `invoke-static {p0}`-shaped,
#     immediately after its `invoke-super` to the settings superclass.
#
# The P0 added methods `setInputView` and `getCurrentInputConnection` still call ExtensionHooks
# immediately. Their bodies are added by the patch, not Gboard code, so there is no intervening
# Gboard write to invalidate a register: `setInputView` calls the extension at instruction 1 and
# `getCurrentInputConnection` at instruction 2 (after `move-result-object`), with no host code
# between the parameter use and the call.
#
# Usage: tools/verify-insertion-pattern.sh <patched-apk>
# Fully offline; it only reads the APK and writes a temp directory.

set -euo pipefail

APK="${1:-}"
if [[ -z "$APK" || ! -f "$APK" ]]; then
    echo "INSERTION PATTERN VIOLATION: usage: $0 <patched-apk>" >&2
    exit 2
fi

ANDROID_HOME="${ANDROID_HOME:?ANDROID_HOME must point at an Android SDK}"
DEXDUMP=""
for candidate in "$ANDROID_HOME"/build-tools/*/dexdump; do
    if [[ -x "$candidate" ]]; then
        DEXDUMP="$candidate"
        break
    fi
done
if [[ -z "$DEXDUMP" ]]; then
    echo "INSERTION PATTERN VIOLATION: dexdump not found under $ANDROID_HOME/build-tools" >&2
    exit 2
fi

TMP="$(mktemp -d)"
cleanup() { rm -rf "$TMP"; }
trap cleanup EXIT

if ! unzip -q -o "$APK" 'classes*.dex' -d "$TMP"; then
    echo "INSERTION PATTERN VIOLATION: could not extract classes*.dex from $APK" >&2
    exit 2
fi

shopt -s nullglob
DEX_FILES=("$TMP"/classes*.dex)
if (( ${#DEX_FILES[@]} == 0 )); then
    echo "INSERTION PATTERN VIOLATION: no classes*.dex in $APK" >&2
    exit 2
fi

DUMPS=()
for dex in "${DEX_FILES[@]}"; do
    dump="$TMP/$(basename "$dex").dump"
    if ! "$DEXDUMP" -d "$dex" > "$dump" 2> "$TMP/dexdump.err"; then
        echo "INSERTION PATTERN VIOLATION: dexdump failed on $(basename "$dex")" >&2
        cat "$TMP/dexdump.err" >&2 || true
        exit 2
    fi
    DUMPS+=("$dump")
done

# The 18.6.7 IME is pbk and the application base class is esb (measured).
find_dump() {
    local needle="$1"
    local dump
    for dump in "${DUMPS[@]}"; do
        if grep -qF "] $needle:" "$dump"; then
            printf '%s\n' "$dump"
            return 0
        fi
    done
    return 1
}

IME_DUMP="$(find_dump 'pbk.onStartInput')" || {
    echo "INSERTION PATTERN VIOLATION: IME class pbk.onStartInput not found in dexdump" >&2
    exit 1
}
APP_DUMP="$(find_dump 'esb.onCreate')" || {
    echo "INSERTION PATTERN VIOLATION: application base class esb.onCreate not found in dexdump" >&2
    exit 1
}

# Prints the instruction text of one method, one per line, without the offset or comment.
extract_method() {
    local dump="$1" cls="$2" meth="$3"
    awk -v cls="$cls" -v meth="$meth" '
        index($0, "] " cls "." meth ":") { inside=1; next }
        inside && /^[[:space:]]*catches/ { inside=0; exit }
        inside && /\|/ {
            line=$0
            sub(/^.*\|/, "", line)
            sub(/^[0-9a-f]+: /, "", line)
            sub(/ \/\/.*$/, "", line)
            print line
        }
    ' "$dump"
}

FAILURES=0
MATCHED=()

fail() {
    echo "INSERTION PATTERN VIOLATION: $*" >&2
    FAILURES=$((FAILURES + 1))
}

# check_hook <dump> <class> <method> <entry marker> <after marker> <expected after> <label>
check_hook() {
    local dump="$1" cls="$2" meth="$3" entry="$4" after="$5" expected="$6" label="$7"
    local -a insns=()
    mapfile -t insns < <(extract_method "$dump" "$cls" "$meth")

    if (( ${#insns[@]} == 0 )); then
        fail "$label: method $cls.$meth not found in dexdump"
        return
    fi

    local first="${insns[0]}"
    case "$first" in
        invoke-static/range*"$entry"*) ;;
        *) fail "$label: entry $entry is not the first instruction; first is: $first" ;;
    esac

    local entry_count=0
    local after_count=0
    local i line
    for i in "${!insns[@]}"; do
        line="${insns[$i]}"
        if [[ "$line" == *"$entry"* ]]; then
            entry_count=$((entry_count + 1))
            if (( i != 0 )); then
                fail "$label: duplicate entry call at instruction $i: $line"
            fi
        fi
        if [[ "$line" == *"$after"* ]]; then
            after_count=$((after_count + 1))
            if (( i == 0 )); then
                fail "$label: after call at the entry instruction: $line"
            fi
            case "$line" in
                "invoke-static {}, "*"$after"*) ;;
                *) fail "$label: after call names a register: $line" ;;
            esac
        fi
        if (( i > 0 )); then
            case "$line" in
                invoke-static/range*ExtensionHooks*)
                    fail "$label: invoke-static/range to ExtensionHooks after entry: $line"
                    ;;
            esac
        fi
    done

    if (( entry_count != 1 )); then
        fail "$label: entry count $entry_count, expected 1"
    fi
    if (( after_count != expected )); then
        fail "$label: after count $after_count, expected $expected"
    fi

    if (( FAILURES == 0 )); then
        MATCHED+=("$label entry: $first")
        for i in "${!insns[@]}"; do
            if [[ "${insns[$i]}" == *"$after"* ]]; then
                MATCHED+=("$label after: ${insns[$i]}")
            fi
        done
    fi
}

check_hook "$APP_DUMP" esb onCreate \
    "ExtensionHooks;.onAppEnter:" \
    "ExtensionHooks;.onAppAfter:()V" \
    1 "esb.onCreate"

check_hook "$IME_DUMP" pbk onStartInput \
    "ExtensionHooks;.onStartInputEnter:" \
    "ExtensionHooks;.onStartInputAfter:()V" \
    1 "pbk.onStartInput"

check_hook "$IME_DUMP" pbk onUpdateSelection \
    "ExtensionHooks;.onUpdateSelectionEnter:" \
    "ExtensionHooks;.onUpdateSelectionAfter:()V" \
    1 "pbk.onUpdateSelection"

check_hook "$IME_DUMP" pbk onStartInputView \
    "ExtensionHooks;.onStartInputViewEnter:" \
    "ExtensionHooks;.onStartInputViewAfter:()V" \
    1 "pbk.onStartInputView"

check_hook "$IME_DUMP" pbk onFinishInputView \
    "ExtensionHooks;.onFinishInputViewEnter:" \
    "ExtensionHooks;.onFinishInputViewAfter:()V" \
    2 "pbk.onFinishInputView"

# P0 added-method bodies: the extension call is immediate, with no host code in between.
check_immediate_p0() {
    local meth="$1" marker="$2" expected_index="$3"
    local -a insns=()
    mapfile -t insns < <(extract_method "$IME_DUMP" pbk "$meth")
    if (( ${#insns[@]} == 0 )); then
        fail "pbk.$meth: method not found in dexdump"
        return
    fi
    if [[ "${insns[$expected_index]:-}" != *"$marker"* ]]; then
        fail "pbk.$meth: expected $marker at instruction $expected_index, found: ${insns[$expected_index]:-<missing>}"
        return
    fi
    if (( FAILURES == 0 )); then
        MATCHED+=("pbk.$meth: ${insns[$expected_index]}")
    fi
}

check_immediate_p0 setInputView "ExtensionHooks;.onSetInputView:" 1
check_immediate_p0 getCurrentInputConnection "ExtensionHooks;.onGetIc:" 2

# P1 mount-safe settings host: SettingsActivity.onCreate must call the host exactly once,
# `invoke-static {p0}`-shaped, immediately after its invoke-super to the settings super.
SETTINGS_CLASS="com.google.android.apps.inputmethod.latin.preference.SettingsActivity"
HOST_HOOK="Lio/github/kvmy666/gboardplus/extension/settings/GbpSettingsHost;.onSettingsActivityCreate:(Landroid/app/Activity;)V"

check_settings_host() {
    local dump="$1" cls="$2"
    local -a insns=()
    mapfile -t insns < <(extract_method "$dump" "$cls" onCreate)
    if (( ${#insns[@]} == 0 )); then
        fail "settings host: method $cls.onCreate not found in dexdump"
        return
    fi

    local super_idx=-1 i line
    for i in "${!insns[@]}"; do
        line="${insns[$i]}"
        if [[ "$line" == invoke-super*".onCreate:(Landroid/os/Bundle;)V"* ]]; then
            if (( super_idx >= 0 )); then
                fail "settings host: more than one onCreate super in $cls"
                return
            fi
            super_idx=$i
        fi
    done
    if (( super_idx < 0 )); then
        fail "settings host: no invoke-super onCreate(Landroid/os/Bundle;)V in $cls"
        return
    fi

    local p0
    p0="$(sed -n 's/.*{\([^,}]*\).*/\1/p' <<< "${insns[$super_idx]}")"
    if [[ -z "$p0" ]]; then
        fail "settings host: could not read p0 from super: ${insns[$super_idx]}"
        return
    fi

    local host_count=0
    for i in "${!insns[@]}"; do
        if [[ "${insns[$i]}" == *"$HOST_HOOK"* ]]; then
            host_count=$((host_count + 1))
        fi
    done
    if (( host_count != 1 )); then
        fail "settings host: GbpSettingsHost count $host_count in $cls.onCreate, expected 1"
        return
    fi

    local expected="invoke-static {${p0}}, ${HOST_HOOK}"
    local next="${insns[$((super_idx + 1))]:-<missing>}"
    if [[ "$next" != "$expected" ]]; then
        fail "settings host: expected '$expected' immediately after the super; found: $next"
        return
    fi

    if (( FAILURES == 0 )); then
        MATCHED+=("settings host: $next")
    fi
}

if SETTINGS_DUMP="$(find_dump "$SETTINGS_CLASS.onCreate")"; then
    check_settings_host "$SETTINGS_DUMP" "$SETTINGS_CLASS"
else
    fail "settings host: SettingsActivity.onCreate not found in dexdump"
fi

if (( FAILURES != 0 )); then
    exit 1
fi

echo "INSERTION PATTERN OK: $APK"
echo "dexdump: $DEXDUMP"
for line in "${MATCHED[@]}"; do
    echo "  $line"
done
