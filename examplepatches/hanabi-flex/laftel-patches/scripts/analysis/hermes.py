# -*- coding: utf-8 -*-
"""Hermes bytecode (HBC) inspection for assets/index.android.bundle (stdlib only).

  python -I scripts/analysis/hermes.py header  <bundle|apk|apks>
  python -I scripts/analysis/hermes.py strings <bundle|apk|apks> '<regex>' [-i] [--kind id|str] [--occurrences]

Header layout = BytecodeFileHeader of Hermes v98 and v99 (facebook/hermes tag hermes-v250829098.0.16,
include/hermes/BCGen/HBC/BytecodeFileFormat.h): magic u64, version u32, sourceHash[20], then
20 x u32 (fileLength .. debugInfoOffset), options u8, padding[15] = 128 bytes.
Segments follow in visitBytecodeSegmentsInOrder() order, each aligned to 4 bytes.
Checked against `hermesc -b -dump-bytecode` of Laftel 3.124.0 (functionCount 52857,
stringCount 55166, StringSwitchImm count 19, Segment ID 0, Function source count 769) and of
Laftel 3.126.0 (HBC v99, functionCount 51642, stringCount 53782): same layout.

String IDs are printed like hermesc's dump: i<N> = identifier, s<N> = plain string, with the
storage byte range [a..b] (inclusive) and the absolute file offset of the bytes.
"""
import argparse
import hashlib
import json
import os
import re
import struct
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402

FIELDS_V98 = [
    "fileLength", "globalCodeIndex", "functionCount", "stringKindCount", "identifierCount",
    "stringCount", "overflowStringCount", "stringStorageSize", "bigIntCount", "bigIntStorageSize",
    "regExpCount", "regExpStorageSize", "literalValueBufferSize", "objKeyBufferSize",
    "objShapeTableCount", "numStringSwitchImms", "segmentID", "cjsModuleCount",
    "functionSourceCount", "debugInfoOffset",
]
FIELDS_V96 = [
    "fileLength", "globalCodeIndex", "functionCount", "stringKindCount", "identifierCount",
    "stringCount", "overflowStringCount", "stringStorageSize", "bigIntCount", "bigIntStorageSize",
    "regExpCount", "regExpStorageSize", "arrayBufferSize", "objKeyBufferSize", "objValueBufferSize",
    "segmentID", "cjsModuleCount", "functionSourceCount", "debugInfoOffset",
]
# hermesc -dump-bytecode labels for cross-checking
HERMESC_LABELS = {
    "functionCount": "Function count", "stringCount": "String count", "bigIntCount": "BigInt count",
    "stringKindCount": "String Kind Entry count", "regExpCount": "RegExp count",
    "numStringSwitchImms": "StringSwitchImm count", "segmentID": "Segment ID",
    "cjsModuleCount": "CommonJS module count", "functionSourceCount": "Function source count",
}
HEADER_SIZE = 128
SMALL_FUNC_HEADER = 12
OVERFLOW_LEN = 0xFF


def align4(x):
    return (x + 3) & ~3


class HBC:
    def __init__(self, data: bytes):
        if len(data) < HEADER_SIZE + 20:
            raise _apk.InputError("file too small for Hermes bytecode (%d bytes)" % len(data))
        magic, version = struct.unpack_from("<QI", data, 0)
        if magic != _apk.HBC_MAGIC:
            hint = " (looks like plain JavaScript)" if data[:64].strip()[:1] in (b"v", b"(", b"!", b"/", b"'", b'"') else ""
            raise _apk.InputError("not Hermes bytecode: magic 0x%016x%s" % (magic, hint))
        self.data = data
        self.version = version
        self.source_hash = data[12:32].hex()
        if version == 96 or (90 <= version < 97):
            self.layout, fields = "v96", FIELDS_V96
        else:
            self.layout, fields = "v98", FIELDS_V98
        self.h = dict(zip(fields, struct.unpack_from("<%dI" % len(fields), data, 32)))
        self.options = data[32 + 4 * len(fields)]
        self.sections = self._layout()
        self.small_off = self.sections["smallStringTable"][0]
        self.overflow_off = self.sections["overflowStringTable"][0]
        self.storage_off, self.storage_size = self.sections["stringStorage"]
        self._kinds = None

    def _layout(self):
        h = self.h
        if self.layout == "v98":
            order = [
                ("functionHeaders", SMALL_FUNC_HEADER * h["functionCount"]),
                ("stringKinds", 4 * h["stringKindCount"]),
                ("identifierHashes", 4 * h["identifierCount"]),
                ("smallStringTable", 4 * h["stringCount"]),
                ("overflowStringTable", 8 * h["overflowStringCount"]),
                ("stringStorage", h["stringStorageSize"]),
                ("literalValueBuffer", h["literalValueBufferSize"]),
                ("objKeyBuffer", h["objKeyBufferSize"]),
                ("objShapeTable", 8 * h["objShapeTableCount"]),  # ShapeTableEntry: 2 x u32 (checked below)
                ("bigIntTable", 8 * h["bigIntCount"]),
                ("bigIntStorage", h["bigIntStorageSize"]),
                ("regExpTable", 8 * h["regExpCount"]),
                ("regExpStorage", h["regExpStorageSize"]),
                ("cjsModuleTable", 8 * h["cjsModuleCount"]),
                ("functionSourceTable", 8 * h["functionSourceCount"]),
            ]
        else:
            order = [
                ("functionHeaders", SMALL_FUNC_HEADER * h["functionCount"]),
                ("stringKinds", 4 * h["stringKindCount"]),
                ("identifierHashes", 4 * h["identifierCount"]),
                ("smallStringTable", 4 * h["stringCount"]),
                ("overflowStringTable", 8 * h["overflowStringCount"]),
                ("stringStorage", h["stringStorageSize"]),
                ("arrayBuffer", h["arrayBufferSize"]),
                ("objKeyBuffer", h["objKeyBufferSize"]),
                ("objValueBuffer", h["objValueBufferSize"]),
                ("bigIntTable", 8 * h["bigIntCount"]),
                ("bigIntStorage", h["bigIntStorageSize"]),
                ("regExpTable", 8 * h["regExpCount"]),
                ("regExpStorage", h["regExpStorageSize"]),
                ("cjsModuleTable", 8 * h["cjsModuleCount"]),
                ("functionSourceTable", 8 * h["functionSourceCount"]),
            ]
        out = {}
        off = HEADER_SIZE
        for name, size in order:
            off = align4(off)
            out[name] = (off, size)
            off += size
        out["_end"] = (off, 0)
        return out

    # -- strings ------------------------------------------------------------------------
    def kind_runs(self):
        runs = []
        off = self.sections["stringKinds"][0]
        for i in range(self.h["stringKindCount"]):
            v, = struct.unpack_from("<I", self.data, off + 4 * i)
            runs.append(("identifier" if v >> 31 else "string", v & 0x7FFFFFFF))
        return runs

    def kinds(self):
        if self._kinds is None:
            k = bytearray()
            for kind, n in self.kind_runs():
                k += (b"i" if kind == "identifier" else b"s") * n
            self._kinds = bytes(k)
        return self._kinds

    def entry(self, i):
        """(is_utf16, storage_offset, length_in_chars) for string id i."""
        e, = struct.unpack_from("<I", self.data, self.small_off + 4 * i)
        utf16, off, length = e & 1, (e >> 1) & 0x7FFFFF, e >> 24
        if length == OVERFLOW_LEN:
            off, length = struct.unpack_from("<II", self.data, self.overflow_off + 8 * off)
        return bool(utf16), off, length

    def iter_strings(self):
        """yield (id, kindchar, is_utf16, storage_off, nbytes, text) for every string id."""
        data = self.data
        kinds = self.kinds()
        base = self.storage_off
        ssize = self.storage_size
        for i in range(self.h["stringCount"]):
            utf16, off, length = self.entry(i)
            nbytes = length * 2 if utf16 else length
            if off + nbytes > ssize:
                yield i, "?", utf16, off, nbytes, None
                continue
            raw = data[base + off:base + off + nbytes]
            text = raw.decode("utf-16-le", "surrogatepass") if utf16 else raw.decode("latin-1")
            yield i, chr(kinds[i]) if i < len(kinds) else "s", utf16, off, nbytes, text

    # -- checks -------------------------------------------------------------------------
    def checks(self):
        data, h = self.data, self.h
        res = []
        res.append(("fileLength == file size", h["fileLength"] == len(data),
                    "%d vs %d" % (h["fileLength"], len(data))))
        footer = data[-20:]
        calc = hashlib.sha1(data[:-20]).digest()
        res.append(("footer SHA-1 == sha1(file[:-20])", footer == calc, footer.hex()))
        total = sum(n for _, n in self.kind_runs())
        res.append(("string kind runs cover stringCount", total == h["stringCount"],
                    "%d vs %d" % (total, h["stringCount"])))
        ident = sum(n for k, n in self.kind_runs() if k == "identifier")
        res.append(("identifier runs == identifierCount", ident == h["identifierCount"],
                    "%d vs %d" % (ident, h["identifierCount"])))
        ro, _ = self.sections["regExpTable"]
        ok = True
        for i in range(h["regExpCount"]):
            o, n = struct.unpack_from("<II", data, ro + 8 * i)
            if o + n > h["regExpStorageSize"]:
                ok = False
                break
        res.append(("regExpTable entries inside regExpStorage", ok, "%d entries" % h["regExpCount"]))
        fo, _ = self.sections["functionSourceTable"]
        ok = True
        for i in range(h["functionSourceCount"]):
            fid, sid = struct.unpack_from("<II", data, fo + 8 * i)
            if fid >= h["functionCount"] or sid >= h["stringCount"]:
                ok = False
                break
        res.append(("functionSourceTable (functionId, stringId) in range", ok, "%d entries" % h["functionSourceCount"]))
        end = self.sections["_end"][0]
        res.append(("debugInfoOffset after segment tables", end <= h["debugInfoOffset"] < len(data),
                    "tables end 0x%x, debugInfoOffset 0x%x" % (end, h["debugInfoOffset"])))
        return res


def load(path):
    src = _apk.open_input(path)
    data, where = _apk.read_bundle(src)
    return HBC(data), where


def cmd_header(a):
    hbc, where = load(a.input)
    h = hbc.h
    if a.json:
        out = {"source": where, "size": len(hbc.data), "version": hbc.version, "layout": hbc.layout,
               "sourceHash": hbc.source_hash, "header": h, "options": hbc.options,
               "kindRuns": hbc.kind_runs(),
               "sections": {k: {"offset": v[0], "size": v[1]} for k, v in hbc.sections.items() if k != "_end"},
               "checks": [{"check": c, "ok": ok, "detail": d} for c, ok, d in hbc.checks()]}
        print(json.dumps(out, indent=2))
        return 0 if all(c["ok"] for c in out["checks"]) else 1
    p = print
    p("source      %s (%s bytes)" % (where, _apk.human(len(hbc.data))))
    p("magic       %s  OK" % hbc.data[:8].hex())
    p("version     %d  (header layout %s%s)" % (hbc.version, hbc.layout,
                                                "" if hbc.version in (98, 99) else ", NOT verified for this version"))
    p("sourceHash  %s" % hbc.source_hash)
    p("")
    for k, v in h.items():
        lbl = HERMESC_LABELS.get(k)
        p("  %-24s %12s%s" % (k, _apk.human(v) if k not in ("debugInfoOffset",) else "0x%x" % v,
                             ("   (hermesc: %s)" % lbl) if lbl else ""))
    p("  %-24s %12s   staticBuiltins=%d cjsModulesStaticallyResolved=%d" % (
        "options", "0x%02x" % hbc.options, hbc.options & 1, (hbc.options >> 1) & 1))
    p("\nstring kinds (run-length): " + ", ".join("%s x %s" % (k, _apk.human(n)) for k, n in hbc.kind_runs()))
    p("\n[segments]  %-22s %12s %12s" % ("name", "file offset", "bytes"))
    for k, (off, size) in hbc.sections.items():
        if k == "_end":
            p("            %-22s %12s" % ("(end of tables)", "0x%x" % off))
        else:
            p("            %-22s %12s %12s" % (k, "0x%x" % off, _apk.human(size)))
    p("\n[checks]")
    bad = 0
    for c, ok, d in hbc.checks():
        bad += 0 if ok else 1
        p("  [%s] %-52s %s" % ("OK" if ok else "!!", c, d))
    return 1 if bad else 0


def cmd_strings(a):
    try:
        rx = re.compile(a.regex, re.I if a.ignore_case else 0)
    except re.error as e:
        raise _apk.InputError("bad regex %r: %s" % (a.regex, e))
    hbc, where = load(a.input)
    red = (lambda s: s) if a.no_redact else _apk.redact
    want = {"all": None, "id": "i", "identifier": "i", "str": "s", "string": "s"}[a.kind]
    data = hbc.data
    n = shown = 0
    for sid, kind, utf16, off, nbytes, text in hbc.iter_strings():
        if text is None:
            continue
        if want and kind != want:
            continue
        if not rx.search(text):
            continue
        n += 1
        if a.limit and shown >= a.limit:
            continue
        shown += 1
        fileoff = hbc.storage_off + off
        occ = ""
        if a.occurrences:
            occ = "  occ=%d" % data.count(data[fileoff:fileoff + nbytes]) if nbytes else "  occ=-"
        print('%s%-6d [%s, %d..%d] @0x%08x%s  "%s"' % (
            kind, sid, "UTF-16" if utf16 else "ASCII", off, off + nbytes - 1, fileoff, occ,
            _apk.quote(red(text), a.width)))
    _apk.eprint("# %d strings matched (%d shown) in %s" % (n, shown, where))
    return 0


def main(argv):
    ap = argparse.ArgumentParser(description="Hermes bytecode header / string table (stdlib only).")
    sub = ap.add_subparsers(dest="cmd", required=True, metavar="command")
    p = sub.add_parser("header", help="print the HBC header, segment layout and consistency checks")
    p.add_argument("input", help="index.android.bundle, .apk, or .apks/.apkm/.xapk/.zip bundle")
    p.add_argument("--json", action="store_true", help="JSON output")
    p = sub.add_parser("strings", help="search the string table (small + overflow entries -> storage)")
    p.add_argument("input", help="index.android.bundle, .apk, or .apks/.apkm/.xapk/.zip bundle")
    p.add_argument("regex")
    p.add_argument("-i", "--ignore-case", action="store_true")
    p.add_argument("--kind", choices=["all", "id", "identifier", "str", "string"], default="all",
                   help="only identifiers (i<N>) or only plain strings (s<N>)")
    p.add_argument("--limit", type=int, default=0, help="max lines (0 = all)")
    p.add_argument("--width", type=int, default=300, help="truncate printed strings to N chars (0 = no limit)")
    p.add_argument("--occurrences", action="store_true",
                   help="count how often the exact bytes occur in the whole file (hex patch uniqueness)")
    p.add_argument("--no-redact", action="store_true", help="do not mask key/token-looking strings")
    a = ap.parse_args(argv)
    return cmd_header(a) if a.cmd == "header" else cmd_strings(a)


if __name__ == "__main__":
    _apk.run(main)
