#!/usr/bin/env python3
"""Read the emitted save-sheet guard in a patched Opera 103 or 105 APK."""
import struct
import sys
import zipfile


def guards(data):
    def word(at):
        return struct.unpack_from("<I", data, at)[0]

    def uleb():
        nonlocal cursor
        value = 0
        for shift in range(0, 35, 7):
            byte = data[cursor]
            cursor += 1
            value |= (byte & 127) << shift
            if byte < 128:
                return value
        raise ValueError("invalid DEX ULEB")

    def string(index):
        nonlocal cursor
        cursor = word(word(60) + 4 * index)
        uleb()
        return data[cursor:data.index(b"\0", cursor)]

    cursor = 0
    for base in range(word(100), word(100) + word(96) * 32, 32):
        descriptor = string(word(word(68) + 4 * word(base)))
        if descriptor not in (b"Lqb7;", b"Lpf7;"):
            continue
        cursor = word(base + 24)
        static, instance, direct, virtual = (uleb() for _ in range(4))
        for _ in range(static + instance):
            uleb()
            uleb()
        for count in (direct, virtual):
            method = 0
            for _ in range(count):
                method += uleb()
                uleb()
                code = uleb()
                if not code:
                    continue
                saved = cursor
                name = string(word(word(92) + 8 * method + 4))
                cursor = saved
                if name != b"a":
                    continue
                units = struct.unpack_from("<%dH" % word(code + 12), data, code + 16)
                # iget-object x3, if-eqz v2, invoke-interface, move-result-object,
                # invoke-static, [optional nop], return-object v6.
                for i in range(6, len(units) - 8):
                    if units[i] != 0x238 or units[i+2] & 255 != 0x72 or units[i+6] & 255 != 0x71:
                        continue
                    delta = struct.unpack_from("<h", data, code + 16 + (i+1)*2)[0]
                    if i + delta != len(units) - 1 or units[-1] != 0x611:
                        raise ValueError(f"null guard at {i} targets {i+delta}, expected return at {len(units)-1}")
                    yield descriptor


def verify(path):
    with zipfile.ZipFile(path) as apk:
        found = [g for n in apk.namelist() if n.startswith("classes") and n.endswith(".dex")
                 for g in guards(apk.read(n))]
    if len(found) != 1:
        raise ValueError(f"expected exactly one guarded download sheet, got {found}")
    print("PASS download guard", found[0].decode())


if __name__ == "__main__":
    verify(sys.argv[1])
