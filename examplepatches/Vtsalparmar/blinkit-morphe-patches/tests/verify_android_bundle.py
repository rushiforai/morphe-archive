"""Reject JVM-only jars masquerading as Android patch bundles."""
import hashlib
import struct
import sys
import zipfile
import zlib
from pathlib import Path

path = Path(sys.argv[1])
version = sys.argv[2]
lit_target = sys.argv[3] if len(sys.argv) > 3 else '18.43.0'
main_settings_version = sys.argv[4] if len(sys.argv) > 4 else version
with zipfile.ZipFile(path) as archive:
    assert archive.testzip() is None, "Corrupt ZIP"
    manifest = archive.read("META-INF/MANIFEST.MF").decode()
    assert f"Version: {version}" in manifest.splitlines(), "Unexpected version"
    assert "Patcher-Version: 2.8.2" in manifest.splitlines(), "Unexpected patcher"
    def read_dex(name):
        data = archive.read(name)
        assert len(data) >= 112 and data.startswith(b"dex\n") and data[7] == 0, name
        assert struct.unpack_from("<I", data, 32)[0] == len(data), name
        assert hashlib.sha1(data[32:]).digest() == data[12:32], name
        assert zlib.adler32(data[12:]) == struct.unpack_from("<I", data, 8)[0], name
        return data
    dex = read_dex("classes.dex")
    ext = read_dex("extensions/extension.mpe")
    for cls in ("BrandingPatchesKt", "ComfortPatchesKt", "ExperiencePatchesKt",
                "OptionalUpdatePatchKt", "OrderHistoryPatchKt", "PrivacyPatchesKt",
                "SystemAppearancePatchKt"):
        assert ("Ldev/vtsal/blinkit/patches/" + cls + ";").encode() in dex, cls
    for marker in (b"com.grofers.customerapp", b"18.45.1", b"com.grofers.customerapp.lit", lit_target.encode()):
        assert marker in dex, marker
    assert ("morphe blinkit " + main_settings_version).encode() in ext, "Settings version"
    assert ("morphe blinkit lit " + version).encode() in ext, "Lit settings version"
    assert b"Ldev/vtsal/blinkitlit/patches/ExperiencePatchesKt;" in dex
    assert b"Ldev/vtsal/blinkitlit/extension/LiveCartValue;" in ext
    print("Android patch DEX and extension verified:", len(dex), len(ext))
print("Bundle SHA-256:", hashlib.sha256(path.read_bytes()).hexdigest())
