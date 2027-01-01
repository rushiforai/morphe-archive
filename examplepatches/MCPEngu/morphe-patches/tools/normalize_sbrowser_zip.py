#!/usr/bin/env python3
"""Normalize a Samsung Internet APK's ZIP structure so Morphe's signing step accepts it.

Samsung's build tool writes local file headers with the data-descriptor flag set and
zero sizes, while the central directory carries the real sizes and no descriptor flag.
apksig rejects that mismatch ("Data Descriptor presence mismatch ... LFH: true, CD: false").
Rewriting every entry with consistent headers fixes it. Run once before patching:

    python tools/normalize_sbrowser_zip.py <input.apk> <output.apk>
"""
import sys
import zipfile

def main() -> None:
    if len(sys.argv) != 3:
        sys.exit("usage: normalize_sbrowser_zip.py <input.apk> <output.apk>")
    src, dst = sys.argv[1], sys.argv[2]
    with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, "w") as zout:
        for zi in zin.infolist():
            ni = zipfile.ZipInfo(zi.filename, date_time=zi.date_time)
            ni.compress_type = zi.compress_type
            ni.external_attr = zi.external_attr
            ni.internal_attr = zi.internal_attr
            ni.create_system = 0
            zout.writestr(ni, zin.read(zi.filename))
    print(f"normalized {len(zin.infolist())} entries -> {dst}")

if __name__ == "__main__":
    main()
