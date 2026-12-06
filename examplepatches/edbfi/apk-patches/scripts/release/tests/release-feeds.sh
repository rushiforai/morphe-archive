#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail

# ReVanced Manager reads the release attachment. A matching version and timestamp keep
# a refresh from advertising an update to an already installed v0.4.0 bundle.
url=https://github.com/edbfi/apk-patches/releases/download/v0.4.0/patches-0.4.0.rvp
jq -e --arg url "$url" '
    keys == ["created_at", "description", "download_url", "signature_download_url", "version"] and
    .version == "v0.4.0" and .created_at == "2026-11-17T02:39:50" and
    .download_url == $url and .signature_download_url == ($url + ".asc") and
    (.description | contains("https://github.com/edbfi/apk-patches#install"))
' .github/release/patches-bundle.json >/dev/null

# The two signing jobs read the same publisher key in different encodings.
reseam_key=$(cat keys/reseam-signing.pub)
morphe_hex=$(base64 --decode < keys/morphe-signing.pub | od -An -v -tx1 | tr -d '[:space:]')
if [[ ! "$reseam_key" =~ ^[0-9a-f]{64}$ || "$morphe_hex" != "$reseam_key" ]]; then
    echo "The Morphe and Reseam publisher public keys must match." >&2
    exit 1
fi

# Morphe reads the feed from the previous release until the next one is published.
# That feed can still carry the previous signing key during a rotation.
jq -e '
    keys == ["created_at", "description", "download_url", "public_key", "version"] and
    (.version | test("^[0-9]+\\.[0-9]+\\.[0-9]+$")) and
    .download_url == "https://github.com/edbfi/apk-patches/releases/download/v\(.version)/patches-\(.version).mpp" and
    (.description | type == "string") and
    (.created_at | test("^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}$")) and
    (.public_key | test("^[A-Za-z0-9+/]{43}=$"))
' patches-bundle.json >/dev/null

# With a downloaded v0.4.0 release, check its original bytes and signature offline.
if (( $# == 1 )); then
    asset="$1/patches-0.4.0.rvp"
    printf '%s  %s\n' 6a9bff4139f2c11c859516130d2e81a1cad56bd0bb317d8ac73a855def8755c8 "$asset" | sha256sum -c -
    keydir=$(mktemp -d)
    trap 'rm -rf "$keydir"' EXIT
    gpg --homedir "$keydir" --batch --dearmor < keys/release-signing.asc > "$keydir/public.gpg"
    gpgv --homedir "$keydir" --keyring "$keydir/public.gpg" "$asset.asc" "$asset"
elif (( $# != 0 )); then
    echo "Usage: $0 [v0.4.0-release-directory]" >&2
    exit 2
fi
