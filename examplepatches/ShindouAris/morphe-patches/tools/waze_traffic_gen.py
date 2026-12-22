"""Regenerate the Waze 5.27.90.900 ARM64 traffic resources from wazemod527 (3fb2764)."""
from hashlib import sha256
from pathlib import Path
from shutil import copyfile
from struct import pack
from tempfile import TemporaryDirectory
import sys

root = Path(sys.argv[1]).resolve()
sys.path.insert(0, str(root / "gw_native"))
import build_traffic_mesh_cache as native

out = Path(__file__).resolve().parents[1] / "patches/src/main/resources/waze/lib/arm64-v8a"
with TemporaryDirectory() as tmp:
    work = Path(tmp)
    payload, symbols = native.build_payload(native.DEFAULT_NDK, work)
    from zipfile import ZipFile
    with ZipFile(root / "original_apk/5.27.90.900" / native.ARM64_SPLIT) as split:
        stock = split.read(native.BINARY_MODULE)
    patched = native.patch_library(stock, payload, symbols)
    if sha256(patched).hexdigest() != "4abb573ce75c6f93755104d5d139c540fd9cde6a8494e301888429254ca43409":
        raise ValueError("Unexpected native output. Review the toolchain and WazeAssetsPatch first.")
    delta = bytearray()
    for page in range(0, len(stock), 4096):
        if stock[page:page+4096] == patched[page:page+4096]:
            continue
        for offset in range(page, min(page+4096, len(stock)), 4):
            if stock[offset:offset+4] != patched[offset:offset+4]:
                delta.extend(pack(">I", offset) + patched[offset:offset+4])
    (out / "traffic.delta").write_bytes(delta)
    copyfile(work / "libgwtraffic.so", out / "libgwtraffic.so")
