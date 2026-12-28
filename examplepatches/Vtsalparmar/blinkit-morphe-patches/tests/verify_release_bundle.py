"""Verify Android-ready MPP and generated metadata before semantic-release publishes."""
import json
import struct
import hashlib
import sys
import zipfile
import zlib
from pathlib import Path

version = sys.argv[1]
bundle = Path(f"patches/build/libs/patches-{version}.mpp")
metadata = json.loads(Path("patches-list.json").read_text())
assert metadata["version"] == version, "Patch-list version mismatch"
assert len(metadata["patches"]) == 32 and all("Fixed Order Again tab" not in p["name"] for p in metadata["patches"])
assert json.loads(Path("patches-bundle.json").read_text())["version"] == version
packages = {c["packageName"] for p in metadata["patches"] for c in p.get("compatiblePackages") or []}
assert {"com.grofers.customerapp", "com.grofers.customerapp.lit"} <= packages
with zipfile.ZipFile(bundle) as z:
    assert z.testzip() is None
    ext = z.read("extensions/extension.mpe")
    for prefix in ("morphe blinkit ", "morphe blinkit lit "):
        assert (prefix + version).encode() in ext
    manifest = z.read("META-INF/MANIFEST.MF").decode()
    assert f"Version: {version}" in manifest.splitlines()
    for name in ("classes.dex", "extensions/extension.mpe"):
        data = z.read(name)
        assert data.startswith(b"dex\n") and len(data) >= 112, name
        assert struct.unpack_from("<I", data, 32)[0] == len(data), name
        assert hashlib.sha1(data[32:]).digest() == data[12:32], name
        assert zlib.adler32(data[12:]) == struct.unpack_from("<I", data, 8)[0], name
    for asset in ("index.html", "map.js", "maplibre-gl.js", "maplibre-gl.css", "LICENSE.txt"):
        name = f"blinkit/osm/{asset}"
        assert z.read(name) == (Path("patches/src/main/resources") / name).read_bytes(), name
print(f"Verified Android bundle and generated metadata for {version}")
