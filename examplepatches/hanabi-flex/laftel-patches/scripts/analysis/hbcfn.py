# -*- coding: utf-8 -*-
"""Disassembly of single Hermes functions with absolute file offsets and bytes (stdlib only).

  python -I scripts/analysis/hbcfn.py ops  <work/<ver>/hermes>
  python -I scripts/analysis/hbcfn.py find <work/<ver>/hermes> '<regex on function name>'
  python -I scripts/analysis/hbcfn.py show <work/<ver>/hermes> <functionId> [--from N] [--to N]
  python -I scripts/analysis/hbcfn.py grep <work/<ver>/hermes> '<regex on an instruction line>'
  python -I scripts/analysis/hbcfn.py at   <work/<ver>/hermes> <absolute offset>

The directory needs index.android.bundle, bundle.hasm (hermesc -b -dump-bytecode) and
bundle.raw.hasm (the same with -pretty=false). hermesc lists functions in id order in both dumps,
so the N-th function of the dump has function header N, which holds its file offset. Every
instruction's opcode byte is checked against the dump by `ops`, which prints name -> opcode/size.
"""
import argparse
import os
import re
import struct
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hermes  # noqa: E402

FUNC = re.compile(r"^(?:NC)?(?:Function|Constructor|Generator\w*|Async\w*)<(.*)>\(\d+ params")
INSN = re.compile(r"^\[@ (\d+)\] (\w+)")


class Dump:
    def __init__(self, folder):
        self.folder = folder
        with open(os.path.join(folder, "index.android.bundle"), "rb") as f:
            self.hbc = hermes.HBC(f.read())
        self.data = self.hbc.data
        self.raw = self._lines("bundle.raw.hasm")
        self.names, self.starts = [], []
        for i, line in enumerate(self.raw):
            m = FUNC.match(line)
            if m:
                self.names.append(m.group(1))
                self.starts.append(i)
        self.starts.append(len(self.raw))
        if len(self.names) != self.hbc.h["functionCount"]:
            sys.exit("%d functions in the dump, %d in the header" % (len(self.names), self.hbc.h["functionCount"]))
        self._pretty = None

    def _lines(self, name):
        with open(os.path.join(self.folder, name), encoding="utf-8", errors="replace") as f:
            return f.read().split("\n")

    def offset(self, fid):
        """Absolute offset of a function's bytecode (small header, or the large one it points to)."""
        base = self.hbc.sections["functionHeaders"][0] + hermes.SMALL_FUNC_HEADER * fid
        w0, w1, w2 = struct.unpack_from("<3I", self.data, base)
        if (w2 >> 24) & 0x20:  # overflowed: offset/infoOffset hold the large header's position
            large = ((w2 & 0xFF0000) << 8) | (w0 & 0x1FFFFFF)
            return struct.unpack_from("<I", self.data, large)[0]
        return w0 & 0x1FFFFFF

    def insns(self, fid):
        """[(offset in function, name, raw line, 1-based raw dump line)]"""
        out = []
        for i in range(self.starts[fid] + 1, self.starts[fid + 1]):
            m = INSN.match(self.raw[i])
            if m:
                out.append((int(m.group(1)), m.group(2), self.raw[i], i + 1))
        return out

    def pretty(self, fid):
        if self._pretty is None:
            lines = self._lines("bundle.hasm")
            starts = [i for i, l in enumerate(lines) if FUNC.match(l)] + [len(lines)]
            self._pretty = lines, starts
        lines, starts = self._pretty
        return [(l.strip(), i + 1) for i, l in enumerate(lines[starts[fid] + 1:starts[fid + 1]], starts[fid] + 1)
                if l.startswith("    ") and l.strip()]


def cmd_ops(d, a):
    ops, bad = {}, 0
    for fid in range(len(d.names)):
        base, insns = d.offset(fid), d.insns(fid)
        for k, (off, name, _, _) in enumerate(insns):
            size = insns[k + 1][0] - off if k + 1 < len(insns) else None
            op = d.data[base + off]
            seen = ops.setdefault(name, [op, size])
            if seen[0] != op:
                bad += 1
            if seen[1] is None:
                seen[1] = size
    print("mismatches: %d" % bad)
    for name, (op, size) in sorted(ops.items(), key=lambda x: x[1][0]):
        print("%02X %-32s %s" % (op, name, size))


def cmd_find(d, a):
    for fid, name in enumerate(d.names):
        if re.search(a.pattern, name):
            print("#%d %s @0x%x raw:%d insns:%d" % (fid, name, d.offset(fid), d.starts[fid] + 1, len(d.insns(fid))))


def show(d, fid, lo=0, hi=1 << 30):
    base, insns, pretty = d.offset(fid), d.insns(fid), d.pretty(fid)
    paired = len(pretty) == len(insns)
    print("#%d %s @0x%x raw:%d%s" % (fid, d.names[fid], base, d.starts[fid] + 1, "" if paired else " (no pretty text)"))
    for k, (off, _, line, _) in enumerate(insns):
        if not lo <= off <= hi:
            continue
        end = insns[k + 1][0] if k + 1 < len(insns) else off + 2
        text = pretty[k][0] if paired else line.split("] ", 1)[1]
        print("%5d 0x%x  %-34s %s" % (off, base + off, d.data[base + off:base + end].hex(" ").upper(), text))


def cmd_show(d, a):
    show(d, a.id, a.lo, a.hi)


def cmd_grep(d, a):
    d.pretty(0)
    lines, starts = d._pretty
    rx, fid = re.compile(a.pattern), -1
    for i, line in enumerate(lines):
        while fid + 1 < len(d.names) and i >= starts[fid + 1]:
            fid += 1
        if fid >= 0 and rx.search(line):
            print("#%d %s hasm:%d %s" % (fid, d.names[fid], i + 1, line.strip()[:200]))


def cmd_at(d, a):
    offs = [d.offset(f) for f in range(len(d.names))]
    fid = max((f for f in range(len(offs)) if offs[f] <= a.offset), key=lambda f: offs[f])
    rel = a.offset - offs[fid]
    show(d, fid, rel - 24, rel + 40)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    for name, fn in (("ops", cmd_ops), ("find", cmd_find), ("show", cmd_show), ("grep", cmd_grep), ("at", cmd_at)):
        p = sub.add_parser(name)
        p.add_argument("folder")
        p.set_defaults(fn=fn)
        if name in ("find", "grep"):
            p.add_argument("pattern")
        if name == "show":
            p.add_argument("id", type=int)
            p.add_argument("--from", dest="lo", type=int, default=0)
            p.add_argument("--to", dest="hi", type=int, default=1 << 30)
        if name == "at":
            p.add_argument("offset", type=lambda s: int(s, 0))
    a = ap.parse_args()
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    a.fn(Dump(a.folder), a)


if __name__ == "__main__":
    main()
