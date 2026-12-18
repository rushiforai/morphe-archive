"""Emulator-only helper: copy an APK with android:extractNativeLibs flipped to true.

Usage: python -I scripts/emulator/extractlibs.py <in.apk> <out-unsigned.apk>
Called by scripts/emulator-apk.ps1. Never use the output on a real device or distribute it.

x86_64 emulators run arm64 apps through native bridge, but SoLoader's DirectApkSoSource
looks in lib/x86_64 inside the APK, so an arm64-only APK with extractNativeLibs=false
fails with "couldn't find DSO". Extracting libs to lib/arm64 avoids that.
Output is unsigned and unaligned: run zipalign and apksigner afterwards.
"""
import struct
import sys
import zipfile

sys.dont_write_bytecode = True

ATTR_RES_ID = 0x010104EA  # android:extractNativeLibs


def flip(axml: bytes) -> bytes:
    data = bytearray(axml)
    # Resource map chunk (type 0x0180) gives the string index for the attribute.
    pos = 8
    idx = None
    while pos < len(data):
        ctype, hsize, csize = struct.unpack_from("<HHI", data, pos)
        if ctype == 0x0180:
            ids = struct.unpack_from("<%dI" % ((csize - hsize) // 4), data, pos + hsize)
            idx = ids.index(ATTR_RES_ID)
            break
        pos += csize
    if idx is None:
        raise SystemExit("resource map has no extractNativeLibs")
    # Attribute: ns, name, rawValue(-1), size=8, res0=0, type=0x12 (boolean), data
    pat = struct.pack("<IiHBBI", idx, -1, 8, 0, 0x12, 0)
    hits = []
    start = 0
    while True:
        i = data.find(pat, start)
        if i < 0:
            break
        hits.append(i)
        start = i + 1
    if len(hits) != 1:
        raise SystemExit("expected one extractNativeLibs=false attribute, found %d" % len(hits))
    struct.pack_into("<I", data, hits[0] + 12, 0xFFFFFFFF)  # name(4) raw(4) size/res0/type(4) -> data
    return bytes(data)


def main(src, dst):
    with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, "w") as zout:
        for info in zin.infolist():
            if info.filename.startswith("META-INF/"):
                continue
            body = zin.read(info)
            if info.filename == "AndroidManifest.xml":
                body = flip(body)
            zi = zipfile.ZipInfo(info.filename, info.date_time)
            zi.compress_type = info.compress_type
            zi.external_attr = info.external_attr
            zout.writestr(zi, body)
    print("wrote", dst)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("usage: extractlibs.py <in.apk> <out-unsigned.apk>")
    main(sys.argv[1], sys.argv[2])
