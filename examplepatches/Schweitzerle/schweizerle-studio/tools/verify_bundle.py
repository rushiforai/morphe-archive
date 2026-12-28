"""Check the MorpheSig1 ZIP comment and the catalog for a release build."""
import base64
import hashlib
import json
from pathlib import Path
import sys
import zipfile
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey

root = Path(__file__).resolve().parents[1]
catalog = json.loads((root / "patches-list.json").read_text())
version = catalog["version"]
bundle = Path(sys.argv[1]) if len(sys.argv)>1 else root / "patches/build/libs" / f"patches-{version}.mpp"
data = bundle.read_bytes()
with zipfile.ZipFile(bundle) as archive:
    manifest = archive.read("META-INF/MANIFEST.MF").decode().splitlines()
    if f"Version: {version}" not in manifest or "Name: Schweizerle Patches" not in manifest:
        raise ValueError("Bundle metadata differs from catalog")
    comment = archive.comment
    magic, key, signature = comment.split(b" ")
    if magic != b"MorpheSig1" or key != (root / "morphe-signing.pub").read_bytes().strip():
        raise ValueError("Unexpected signing key or format")
    if not data.endswith(len(comment).to_bytes(2, "little") + comment):
        raise ValueError("Unexpected ZIP trailer")
    # Signing happens before the ZIP comment is set. Restore the empty length field.
    digest = hashlib.sha256(data[:-len(comment)-2] + bytes(2)).digest()
    Ed25519PublicKey.from_public_bytes(base64.b64decode(key,validate=True)).verify(
        base64.b64decode(signature,validate=True), magic + digest)
    if archive.testzip() or "classes.dex" not in archive.namelist():
        raise ValueError("Missing or corrupt Android code")
patches = catalog["patches"]
if not patches or not all(any(app["packageName"]=="com.beeper.android"
        and app["apkFileType"]=="APKM" and any(t["version"]=="4.64.0" for t in app["targets"])
        for app in patch["compatiblePackages"]) for patch in patches):
    raise ValueError("Missing Beeper target")
print(f"MorpheSig1 verified, v{version}, {len(patches)} patches, SHA-256 {hashlib.sha256(data).hexdigest()}")
