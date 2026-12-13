"""Gate G0: the extension dex holds only ViolaTV's own classes.

Twitch already ships R8-shrunk copies of the libraries an extension might pull in (the Kotlin standard
library, AndroidX, OkHttp). The app's class loader resolves those names to Twitch's copies, so a second
copy in the extension fails ART verification or calls methods Twitch's copy no longer has.

usage: python -I gates/namespace.py <patches.mpp | extension.mpe> ...
Exit code 1 when any class lies outside the allowed package.
"""
import struct
import sys
import zipfile

ALLOWED = "Lio/github/sabopura/violatv/"


def _uleb128(data, offset):
    result = shift = 0
    while True:
        byte = data[offset]
        offset += 1
        result |= (byte & 0x7F) << shift
        if byte < 0x80:
            return result, offset
        shift += 7


def class_descriptors(dex):
    """Type descriptors of every class the dex defines, such as 'Lkotlin/Pair;'."""
    if dex[:4] != b"dex\n":
        raise ValueError("not a dex file")
    string_ids_off = struct.unpack_from("<I", dex, 0x3C)[0]
    type_ids_off = struct.unpack_from("<I", dex, 0x44)[0]
    class_defs_size, class_defs_off = struct.unpack_from("<II", dex, 0x60)

    def string(index):
        data_off = struct.unpack_from("<I", dex, string_ids_off + 4 * index)[0]
        _, start = _uleb128(dex, data_off)
        end = dex.index(b"\0", start)
        return dex[start:end].decode("utf-8", "replace")

    def type_name(index):
        return string(struct.unpack_from("<I", dex, type_ids_off + 4 * index)[0])

    return [type_name(struct.unpack_from("<I", dex, class_defs_off + 32 * i)[0]) for i in range(class_defs_size)]


def extension_dexes(path):
    """(name, bytes) of each extension dex: the file itself, or every extensions/*.mpe in a patches file."""
    with open(path, "rb") as f:
        data = f.read()
    if data[:4] == b"dex\n":
        return [(path, data)]
    with zipfile.ZipFile(path) as z:
        names = [n for n in z.namelist() if n.startswith("extensions/") and n.endswith(".mpe")]
        if not names:
            raise ValueError(f"{path} holds no extensions/*.mpe")
        return [(f"{path}!{n}", z.read(n)) for n in names]


def foreign_classes(dex):
    return sorted(c for c in class_descriptors(dex) if not c.startswith(ALLOWED))


def main(paths):
    failed = 0
    total_classes = 0
    for path in paths:
        for name, dex in extension_dexes(path):
            classes = class_descriptors(dex)
            total_classes += len(classes)
            foreign = foreign_classes(dex)
            print(f"{name}: {len(classes)} classes, {len(foreign)} outside {ALLOWED}")
            for c in foreign[:50]:
                print(f"  FOREIGN {c}")
            failed += len(foreign)
    if total_classes == 0:
        print("G0: 0 classes in extension dex, so nothing was verified")
        return 2
    print("G0", "FAIL" if failed else "PASS", failed)
    return 1 if failed else 0


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    sys.exit(main(sys.argv[1:]))
