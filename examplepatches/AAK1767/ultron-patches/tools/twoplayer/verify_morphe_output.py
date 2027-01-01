#!/usr/bin/env python3
"""Compare actual Morphe output with the intention log and verify INTERNET is absent."""
import argparse
import json
import re
import struct
import zipfile
from pathlib import Path

def xml_permissions(data):
    def u16(p): return struct.unpack_from("<H", data, p)[0]
    def u32(p): return struct.unpack_from("<I", data, p)[0]
    def len8(p):
        n = data[p]
        return (((n & 127) << 8) | data[p + 1], p + 2) if n & 128 else (n, p + 1)
    def len16(p):
        n = u16(p)
        return (((n & 32767) << 16) | u16(p + 2), p + 4) if n & 32768 else (n, p + 2)
    assert u16(0) == 3, "Expected binary Android XML"
    p = u16(2)
    strings = []
    permissions = []
    while p + 8 <= len(data):
        kind, head, size = struct.unpack_from("<HHI", data, p)
        assert size >= head >= 8 and p + size <= len(data)
        if kind == 1:
            count, _, flags, start, _ = struct.unpack_from("<5I", data, p + 8)
            for i in range(count):
                q = p + start + u32(p + head + i * 4)
                if flags & 0x100:
                    _, q = len8(q)
                    n, q = len8(q)
                    strings.append(data[q:q+n].decode("utf-8", errors="replace"))
                else:
                    n, q = len16(q)
                    strings.append(data[q:q+n*2].decode("utf-16-le", errors="replace"))
        elif kind == 0x0102:
            ext = p + head
            _, name = struct.unpack_from("<2I", data, ext)
            attr_start, attr_size, attr_count = struct.unpack_from("<3H", data, ext + 8)
            if strings[name] in ("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m"):
                for i in range(attr_count):
                    a = ext + attr_start + i * attr_size
                    ns, name_index, raw = struct.unpack_from("<3I", data, a)
                    if strings[name_index] != "name":
                        continue
                    if raw != 0xffffffff:
                        permissions.append(strings[raw])
                    elif data[a + 15] == 3:
                        permissions.append(strings[u32(a + 16)])
        p += size
    return set(permissions)

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("original_base_apk")
    parser.add_argument("original_native")
    parser.add_argument("patched_apk")
    parser.add_argument("resolver_log")
    args = parser.parse_args()
    with zipfile.ZipFile(args.original_base_apk) as z:
        original_permissions = xml_permissions(z.read("AndroidManifest.xml"))
    with zipfile.ZipFile(args.patched_apk) as z:
        patched_permissions = xml_permissions(z.read("AndroidManifest.xml"))
        patched_native = z.read("lib/arm64-v8a/libil2cpp.so")
    assert "android.permission.INTERNET" in original_permissions
    assert "android.permission.INTERNET" not in patched_permissions
    assert "android.permission.ACCESS_NETWORK_STATE" in patched_permissions
    assert "android.permission.ACCESS_WIFI_STATE" in patched_permissions
    expected = bytearray(Path(args.original_native).read_bytes())
    edits = []
    for match in re.finditer(r"0x([0-9a-f]{8}) ([0-9a-f]{8}) -> ([0-9a-f]{8})", Path(args.resolver_log).read_text()):
        offset, old, new = (int(n, 16) for n in match.groups())
        assert struct.unpack_from("<I", expected, offset)[0] == old
        struct.pack_into("<I", expected, offset, new)
        edits.append(offset)
    assert len(edits) == len(set(edits)) == 43
    assert expected == patched_native
    print("PASS: INTERNET permission removed; ACCESS_NETWORK_STATE and ACCESS_WIFI_STATE preserved.")
    print("PASS: Output native library matches all 43 intended ARM64 instruction edits, with no unintended differences.")
    print("Other permission changes:", sorted((original_permissions ^ patched_permissions) - {"android.permission.INTERNET"}))

if __name__ == "__main__":
    main()
