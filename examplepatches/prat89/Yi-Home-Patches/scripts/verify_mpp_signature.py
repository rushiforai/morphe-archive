#!/usr/bin/env python3
"""Verify the MorpheSig1 ZIP comment format used by Gradle plugin 2.1.1."""
import base64
import hashlib
import pathlib
import struct
import subprocess
import sys
import tempfile
import zipfile

def verify(bundle, public_key):
    key_text = public_key.read_text(encoding="ascii").strip()
    key = base64.b64decode(key_text, validate=True)
    if len(key) != 32:
        raise ValueError("Invalid public key length")
    data = bundle.read_bytes()
    with zipfile.ZipFile(bundle) as archive:
        comment = archive.comment
        if archive.testzip() is not None:
            raise ValueError("Corrupted ZIP entry")
    parts = comment.decode("ascii").split(" ")
    if len(parts) != 3 or parts[0] != "MorpheSig1":
        raise ValueError("MPP is unsigned or uses an unexpected signature format")
    if parts[1] != key_text:
        raise ValueError("Embedded signing key does not match the published key")
    signature = base64.b64decode(parts[2], validate=True)
    if len(signature) != 64:
        raise ValueError("Invalid signature length")
    eocd = len(data) - len(comment) - 22
    if eocd < 0 or data[eocd:eocd+4] != b"PK\x05\x06":
        raise ValueError("Invalid ZIP end record")
    if struct.unpack_from("<H", data, eocd + 20)[0] != len(comment):
        raise ValueError("Invalid ZIP comment length")
    unsigned = data[:eocd+20] + b"\x00\x00"
    message = b"MorpheSig1" + hashlib.sha256(unsigned).digest()
    with tempfile.TemporaryDirectory() as tmp:
        tmp = pathlib.Path(tmp)
        (tmp / "public.der").write_bytes(bytes.fromhex("302a300506032b6570032100") + key)
        (tmp / "message").write_bytes(message)
        (tmp / "signature").write_bytes(signature)
        subprocess.run(["openssl", "pkeyutl", "-verify", "-pubin",
                        "-keyform", "DER", "-inkey", str(tmp / "public.der"),
                        "-rawin", "-in", str(tmp / "message"),
                        "-sigfile", str(tmp / "signature")], check=True)
    print("MPP_SIGNATURE_OK")

if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit("Usage: verify_mpp_signature.py BUNDLE PUBLIC_KEY")
    verify(pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2]))
