#!/usr/bin/env bash
# Copyright (C) 2026 lavin33
# Licensed under the GNU General Public License v3.0.
# Written by lavin33, 2026-12-13.
# Modified by lavin33, 2026-12-04.
set -euo pipefail

# Run offline on the completed archive, not in the public builder.
: "${RVX_RUNTIME_KEYSTORE:?Set the runtime PKCS12 keystore path}"
: "${RVX_RUNTIME_PASS_FILE:?Set the password file path}"
module=$(realpath "${1:?Supply a standalone RVX Runtime module ZIP}")
cd "$(dirname "$module")"
archive=${module##*/}
[[ $archive =~ ^rvx-runtime-[0-9]+\.[0-9]+\.[0-9]+\.zip$ ]]
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

read_key() {
    openssl pkcs12 -in "$RVX_RUNTIME_KEYSTORE" -passin "file:$RVX_RUNTIME_PASS_FILE" "$@"
}
read_key -clcerts -nokeys | openssl x509 > "$work/runtime.pem"
cert=$(openssl x509 -in "$work/runtime.pem" -outform der | sha256sum)
[[ ${cert%% *} == e3f986bce143df860c272abf137a0dbcf70e11064efbb8189f35537d8543eb68 ]]
openssl x509 -in "$work/runtime.pem" -pubkey -noout > "$work/public.pem"
read_key -nocerts -nodes | openssl dgst -sha256 -sign /dev/stdin -out "$work/module.sig" "$archive"
openssl dgst -sha256 -verify "$work/public.pem" -signature "$work/module.sig" "$archive"
cp "$work/runtime.pem" runtime.pem
cp "$work/module.sig" "$archive.sig"
sha256sum "$archive" > "$archive.sha256"
