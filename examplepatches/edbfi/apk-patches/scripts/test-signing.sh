#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
# Sourced by the local patch recipes.
test_key_alias=edbfi-test
test_key_password=edbfi-local-test

test_keytool() {
    "${JAVA_HOME:+$JAVA_HOME/bin/}keytool" "$@"
}

# Pin the provider only needed to read the old BKS format or write it for ReVanced.
bks_keytool() {
    local provider
    provider=$(just _bcprov) || return 1
    test_keytool "$@" -providerclass org.bouncycastle.jce.provider.BouncyCastleProvider -providerpath "$provider"
}

export_revanced_keystore() {
    bks_keytool -importkeystore -noprompt -srckeystore "$1" -srcstoretype PKCS12 \
        -srcstorepass "$test_key_password" -srcalias "$test_key_alias" -destkeystore "$2" \
        -deststoretype BKS -deststorepass "$test_key_password" -destkeypass "$test_key_password" >&2
}

check_signer_digest() {
    # Build Tools 37 reports a signer per signing scheme. All reported certificates must match.
    awk -v expected="$1" '
        /^(Signer #|V[0-9.]+ Signer).*certificate SHA-256 digest/ {
            if ($0 !~ /^(Signer #[0-9]+|V[0-9.]+ Signer):? certificate SHA-256 digest: [0-9a-f]+$/ ||
                length($NF) != 64 || $NF != expected) bad = 1
            seen = 1
        }
        END { exit !(seen && !bad) }
    '
}

verify_test_signer() {
    local expected
    expected=$(test_keytool -exportcert -storetype PKCS12 -keystore "$1" -storepass "$test_key_password" \
        -alias "$test_key_alias" | sha256sum) || return 1
    "$2" verify --print-certs "$3" | check_signer_digest "${expected%% *}" || {
        echo 'Patched APK signature or signer certificate did not verify.' >&2
        return 1
    }
}
