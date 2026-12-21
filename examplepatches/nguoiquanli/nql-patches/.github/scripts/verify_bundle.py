"""Verify the exact bundle before publication."""
import base64
import hashlib
import pathlib
import subprocess
import sys
import tempfile
import zipfile

bundle = pathlib.Path("patches/build/libs") / f"patches-{sys.argv[1]}.mpp"
with zipfile.ZipFile(bundle) as archive:
    comment = archive.comment
    magic, public, signature = comment.split(b" ")
if magic != b"MorpheSig1" or public != pathlib.Path("morphe-signing.pub").read_bytes().strip():
    sys.exit("Unexpected Morphe signature or public key")

# Restore the unsigned ZIP end record for the digest.
data = bundle.read_bytes()
unsigned = data[:-len(comment)-2] + b"\0\0"
with tempfile.TemporaryDirectory() as directory:
    root = pathlib.Path(directory)
    # SubjectPublicKeyInfo prefix for Ed25519 (RFC 8410).
    (root / "public.der").write_bytes(bytes.fromhex("302a300506032b6570032100") + base64.b64decode(public))
    (root / "signature").write_bytes(base64.b64decode(signature))
    (root / "message").write_bytes(magic + hashlib.sha256(unsigned).digest())
    subprocess.run([
        "openssl", "pkeyutl", "-verify", "-pubin", "-keyform", "DER", "-inkey", "public.der",
        "-rawin", "-in", "message", "-sigfile", "signature",
    ], cwd=root, check=True)
