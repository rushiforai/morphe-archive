#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail

root=$(mktemp -d)
trap 'rm -rf "$root"' EXIT
source scripts/dev/test-signing.sh

# Two worktrees may create the first key at the same time. Both callers must find the same published store.
race() {
    local dir=$1
    bash scripts/dev/test-keystore.sh "$dir" > "$root/first" &
    local first=$!
    bash scripts/dev/test-keystore.sh "$dir" > "$root/second" &
    local second=$!
    wait "$first"
    wait "$second"
    cmp "$root/first" "$root/second"
    test "$(cat "$root/first")" = "$dir/test-signing.p12"
}

reject() {
    if "$@"; then
        echo "Unexpected success: $*" >&2
        exit 1
    fi
}

race "$root/fresh"
fresh=$root/fresh/test-signing.p12
sha256sum "$fresh" > "$root/fresh.sha256"
test "$(bash scripts/dev/test-keystore.sh "$root/fresh")" = "$fresh"
sha256sum -c "$root/fresh.sha256"
pkcs12=(-storetype PKCS12 -storepass "$test_key_password" -alias "$test_key_alias")
test_keytool -exportcert -keystore "$fresh" "${pkcs12[@]}" > "$root/original.der"

mkdir -p "$root/migrate"
legacy=$root/migrate/test-signing.keystore
printf 'incomplete store\n' > "$legacy"
reject bash scripts/dev/test-keystore.sh "$root/migrate"
test ! -e "$root/migrate/test-signing.p12"
"${JAVA_HOME:+$JAVA_HOME/bin/}java" -cp "$(just _bcprov)" scripts/dev/tests/LegacyTestKeystore.java \
    "$fresh" "$legacy" "$test_key_password" "$test_key_alias"
sha256sum "$legacy" > "$root/legacy.sha256"
imported=$(bash scripts/dev/test-keystore.sh "$root/import" "$root/migrate")
test ! -e "$root/migrate/test-signing.p12"
test_keytool -exportcert -keystore "$imported" "${pkcs12[@]}" > "$root/imported.der"
cmp "$root/original.der" "$root/imported.der"
race "$root/migrate"
migrated=$root/migrate/test-signing.p12
sha256sum "$migrated" > "$root/migrated.sha256"
# The unchanged pair can be reused offline without starting keytool.
test "$(JAVA_HOME="$root/no-jdk" bash scripts/dev/test-keystore.sh "$root/migrate")" = "$migrated"
sha256sum -c "$root/legacy.sha256" "$root/migrated.sha256"
test_keytool -exportcert -keystore "$migrated" "${pkcs12[@]}" > "$root/migrated.der"
cmp "$root/original.der" "$root/migrated.der"

# Reuse the checkout key in durable storage, including when a new checkout has no tmp/ directory.
persistent=$(bash scripts/dev/test-keystore.sh "$root/signing" "$root/migrate")
cmp "$persistent" "$migrated"
test "$(bash scripts/dev/test-keystore.sh "$root/signing" "$root/new-checkout")" = "$persistent"
cmp "$persistent" "$migrated"

digest=$(sha256sum "$root/original.der")
digest=${digest%% *}
wrong=$(printf '%064d' 1)
old="Signer #1 certificate SHA-256 digest: $digest"
new="V3.0 Signer: certificate SHA-256 digest: $digest"
check_signer_digest "$digest" <<< "$old"
check_signer_digest "$digest" <<< "$new"
printf '%s\n' "$old" "$new" | check_signer_digest "$digest"
reject check_signer_digest "$digest" <<< ""
reject check_signer_digest "$digest" <<< "Signer #1 public key SHA-256 digest: $digest"
reject check_signer_digest "$digest" <<< "${old%?}"
reject check_signer_digest "$digest" <<< "V3.0 Signer: certificate SHA-256 digest: $wrong"
printf '%s\n' "$new" "V2 Signer: certificate SHA-256 digest: $wrong" | reject check_signer_digest "$digest"
printf '%s\n' "$old" "Signer #2 certificate SHA-256 digest: $wrong" | reject check_signer_digest "$digest"

# Exercise the verifier with a signed ZIP and the binary manifest from the SDK's own android.jar.
apksigner=$(find "${ANDROID_HOME:?}/build-tools" -name apksigner | sort -V | tail -n 1)
platform=$(find "$ANDROID_HOME/platforms" -name android.jar | sort -V | tail -n 1)
unzip -p "$platform" AndroidManifest.xml > "$root/AndroidManifest.xml"
"${JAVA_HOME:+$JAVA_HOME/bin/}jar" --create --no-manifest --file "$root/unsigned.apk" -C "$root" AndroidManifest.xml
"$apksigner" sign --ks "$migrated" --ks-key-alias "$test_key_alias" --ks-pass "pass:$test_key_password" --v4-signing-enabled false \
    --out "$root/signed.apk" "$root/unsigned.apk"
verify_test_signer "$fresh" "$apksigner" "$root/signed.apk"
reject verify_test_signer "$fresh" "$apksigner" "$root/unsigned.apk"
other=$(bash scripts/dev/test-keystore.sh "$root/other")
reject bash scripts/dev/test-keystore.sh "$root/signing" "$root/other"
cmp "$persistent" "$migrated"
reject verify_test_signer "$other" "$apksigner" "$root/signed.apk"
cp "$legacy" "$root/other/test-signing.keystore"
sha256sum "$other" > "$root/other.sha256"
reject bash scripts/dev/test-keystore.sh "$root/other"
sha256sum -c "$root/other.sha256"

printf 'damaged store\n' > "$migrated"
reject bash scripts/dev/test-keystore.sh "$root/migrate"
