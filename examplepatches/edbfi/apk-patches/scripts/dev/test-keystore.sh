#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail
source "$(dirname "$0")/test-signing.sh"
umask 077
dir=$1
store=$dir/test-signing.p12
legacy=${2:-$dir}/test-signing.keystore
pkcs12=(-storetype PKCS12 -storepass "$test_key_password" -alias "$test_key_alias")
expected=
stamp=$dir/test-signing.verified
mkdir -p "$dir"
# Only read the old checkout. Import BKS directly when no PKCS#12 was created there.
previous=
previous_hash=absent
if [[ -n ${2:-} && ( -e $2/test-signing.p12 || -L $2/test-signing.p12 ) ]]; then
    previous=$2/test-signing.p12
    previous_hash=$(sha256sum < "$previous")
fi
# Bind the validation result to the exact input bytes, including the absence of a legacy store.
legacy_hash=absent
if [[ -e "$legacy" || -L "$legacy" ]]; then legacy_hash=$(sha256sum < "$legacy"); fi
if [[ -f "$store" && -f "$stamp" ]]; then
    store_hash=$(sha256sum < "$store")
    if [[ $(cat "$stamp") == "$store_hash $legacy_hash $previous_hash" ]]; then
        printf '%s\n' "$store"
        exit 0
    fi
fi
if [[ $legacy_hash != absent ]]; then
    expected=$(bks_keytool -exportcert -keystore "$legacy" -storetype BKS -storepass '' -alias 'ReVanced Key' | sha256sum)
fi

if [[ -n $previous ]]; then
    checkout_cert=$(test_keytool -exportcert -keystore "$previous" "${pkcs12[@]}" | sha256sum)
    if [[ -n $expected && $expected != "$checkout_cert" ]]; then
        echo "$previous and $legacy have different certificates." >&2
        exit 1
    fi
    expected=$checkout_cert
fi

validate_store() {
    local actual
    store_hash=$(sha256sum < "$1")
    test_keytool -certreq -keystore "$1" "${pkcs12[@]}" >/dev/null
    if [[ -n $expected ]]; then
        actual=$(test_keytool -exportcert -keystore "$1" "${pkcs12[@]}" | sha256sum)
        [[ "$actual" == "$expected" ]] || { echo "$1 and ${previous:-$legacy} have different certificates." >&2; exit 1; }
    fi
}
scratch=$(mktemp -d "$dir/test-signing.XXXXXXXX")
trap 'rm -rf "$scratch"' EXIT
if [[ ! -e "$store" && ! -L "$store" ]]; then
    if [[ -n $previous ]]; then
        cp "$previous" "$scratch/key.p12"
    elif [[ -n $expected ]]; then
        bks_keytool -importkeystore -noprompt -srckeystore "$legacy" -srcstoretype BKS \
            -srcstorepass '' -srckeypass '' -srcalias 'ReVanced Key' -destalias "$test_key_alias" \
            -destkeystore "$scratch/key.p12" -deststoretype PKCS12 -deststorepass "$test_key_password" \
            -destkeypass "$test_key_password" >&2
    else
        test_keytool -genkeypair -keyalg RSA -keysize 3072 -dname 'CN=edbfi local test' \
            -validity 10000 -keystore "$scratch/key.p12" "${pkcs12[@]}" >&2
    fi
    validate_store "$scratch/key.p12"
    # Publish a complete store without replacing a concurrent creator's key.
    if ! ln "$scratch/key.p12" "$store"; then
        validate_store "$store"
    fi
else
    validate_store "$store"
fi
printf '%s %s %s\n' "$store_hash" "$legacy_hash" "$previous_hash" > "$scratch/verified"
mv -f "$scratch/verified" "$stamp"
printf '%s\n' "$store"
