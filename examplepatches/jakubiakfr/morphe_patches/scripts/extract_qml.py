#!/usr/bin/env python3
"""Recover the Qt resources (QML, JS, qmldir) embedded in the app's native libraries.

rcc compiles three arrays into a library: the data, the names and the tree. This finds
each tree, locates the names and data arrays it refers to, and writes every file under
OUT/<lib>/<resource path>. OUT/index.csv records where each file is stored, which is what
a binary patch needs.

Usage: python3 -I extract_qml.py LIB_DIR OUT_DIR
"""
import csv, pathlib, re, struct, sys, zlib

try:
    from compression import zstd  # Python 3.14+
except ImportError:
    zstd = None

NODE = 22  # Size of a tree node in rcc format version 2 and 3.
ROOT = re.compile(rb"(?=\x00\x00\x00\x00\x00\x02\x00\x00..\x00\x00\x00\x01)", re.S)


def qt_hash(raw):
    h = 0
    for (c,) in struct.iter_unpack(">H", raw):
        h = ((h << 4) + c) & 0xFFFFFFFF
        h ^= (h & 0xF0000000) >> 23
        h &= 0x0FFFFFFF
    return h


def read_name(d, p):
    if p < 0 or p + 6 > len(d):
        return None
    n, h = struct.unpack_from(">HI", d, p)
    raw = d[p + 6:p + 6 + 2 * n]
    if not 0 < n < 256 or len(raw) != 2 * n or qt_hash(raw) != h:
        return None
    return raw.decode("utf-16-be", "replace")


def read_tree(d, start):
    """Returns [(parents, name_offset, flags, data_offset)] for the files of a tree."""
    files, queue, seen = [], [(0, ())], set()
    while queue:
        i, parents = queue.pop()
        p = start + i * NODE
        if i in seen or i > 20000 or p + NODE > len(d):
            return None
        seen.add(i)
        name, flags = struct.unpack_from(">IH", d, p)
        path = parents + (name,) if i else ()
        if flags & 2:
            count, first = struct.unpack_from(">II", d, p + 6)
            if count > 5000 or first <= i:
                return None
            queue += [(first + k, path) for k in range(count)]
        else:
            files.append((path, flags, struct.unpack_from(">I", d, p + 10)[0]))
    return files


def find_names(d, files, tree):
    offsets = sorted({o for path, _, _ in files for o in path})
    # The names array follows the tree.
    for base in range(tree + NODE, min(len(d) - offsets[-1] - 6, tree + 2_000_000)):
        if read_name(d, base + offsets[0]) and all(read_name(d, base + o) for o in offsets):
            return base
    return None


def payload(d, p, flags):
    """Returns (bytes, stored size, compression) of the data entry at p, or None."""
    if p < 0 or p + 4 > len(d):
        return None
    n = struct.unpack_from(">I", d, p)[0]
    raw = d[p + 4:p + 4 + n]
    if len(raw) != n:
        return None
    try:
        if flags & 1:  # qCompress: uncompressed size, then a zlib stream.
            out = zlib.decompress(raw[4:])
            return (out, n, "zlib") if len(out) == struct.unpack_from(">I", raw)[0] else None
        if flags & 4:
            return (zstd.decompress(raw), n, "zstd") if zstd else None
    except Exception:
        return None
    return raw, n, "none"


def find_data(d, files, names):
    """Finds the data array, after the names array, for which every file of the tree decodes."""
    compressed = [(f, o) for _, f, o in files if f & 5]
    if compressed:
        flags, off = max(compressed, key=lambda x: x[1])
        magic = re.compile(rb"\x78[\x01\x5e\x9c\xda]" if flags & 1 else rb"\x28\xb5\x2f\xfd")
        skew = 8 if flags & 1 else 4
        bases = (m.start() - skew - off for m in magic.finditer(d, names + skew + off))
    else:
        bases = range(names, min(len(d), names + 200_000))
    for base in bases:
        if all(payload(d, base + o, f) for _, f, o in files):
            return base
    return None


def main(lib_dir, out_dir):
    out = pathlib.Path(out_dir)
    out.mkdir(parents=True, exist_ok=True)
    rows, missed = [], 0
    for lib in sorted(pathlib.Path(lib_dir).glob("*.so")):
        if lib.name.startswith(("libQt6", "libqml_", "libplugins_")):
            continue
        d = lib.read_bytes()
        for m in ROOT.finditer(d):
            files = read_tree(d, m.start())
            if not files:
                continue
            names = find_names(d, files, m.start())
            data = find_data(d, files, names) if names is not None else None
            if data is None:
                missed += 1
                continue
            for path, flags, off in files:
                parts = [read_name(d, names + o) for o in path]
                if any(p in (".", "..") or "/" in p or "\0" in p for p in parts):
                    continue
                blob, stored, kind = payload(d, data + off, flags)
                target = out / lib.stem / pathlib.Path(*parts)
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(blob)
                rows.append((lib.name, "/".join(parts), f"0x{data + off:08x}", kind, stored, len(blob)))
    with open(out / "index.csv", "w", newline="") as f:
        w = csv.writer(f)
        w.writerow(("library", "path", "entry_offset", "compression", "stored_size", "size"))
        w.writerows(sorted(rows))
    print(f"{len(rows)} files recovered, {missed} candidate trees not resolved")


if __name__ == "__main__":
    main(*sys.argv[1:3])
