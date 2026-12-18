# -*- coding: utf-8 -*-
"""Search the classes*.dex of the base APK (or a single APK / .dex) without jadx.

All names are smali descriptors (Lpkg/Cls;->name(params)ret), ready for fingerprints.

  python -I scripts/analysis/dexsearch.py <apks|apk|dex> classes    '<regex>'        [-v]
  python -I scripts/analysis/dexsearch.py <apks|apk|dex> strings    '<regex>'        [-v]
  python -I scripts/analysis/dexsearch.py <apks|apk|dex> methods    '<classRegex>'   [--fields]
  python -I scripts/analysis/dexsearch.py <apks|apk|dex> strxref    '<regex>'        [--in '<classRegex>']
  python -I scripts/analysis/dexsearch.py <apks|apk|dex> callers    '<methodRefRegex>' [--in '<classRegex>']
  python -I scripts/analysis/dexsearch.py <apks|apk|dex> subclasses '<regex>'

strxref : methods whose code contains const-string / const-string/jumbo of a matching string
callers : methods whose code contains invoke-* (virtual/super/direct/static/interface, /range,
          polymorphic) of a method reference matching the regex
Common options: -i (ignore case), --limit N (0 = all), --no-redact (strings are masked by default
when they look like keys/tokens). Counts go to stderr.
"""
import argparse
import collections
import os
import re
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402


def compile_rx(pattern, ignore_case):
    try:
        return re.compile(pattern, re.I if ignore_case else 0)
    except re.error as e:
        raise _apk.InputError("bad regex %r: %s" % (pattern, e))


def emit_limited(lines, limit):
    n = 0
    for line in lines:
        if limit and n >= limit:
            break
        print(line)
        n += 1
    return n


def cmd_classes(dexes, a, rx):
    hits = []
    for d in dexes:
        if a.verbose:
            for cd in d.class_defs:
                if rx.search(cd.type):
                    hits.append((cd.type, "%s  [%s] %s extends %s%s" % (
                        cd.type, d.name, _apk.access_str(cd.access, "class") or "-", cd.super,
                        (" implements " + ", ".join(cd.interfaces)) if cd.interfaces else "")))
        else:
            hits.extend((t, t) for t in d.class_types() if rx.search(t))
    hits.sort()
    shown = emit_limited((line for _, line in hits), a.limit)
    _apk.eprint("# %d classes matched (%d shown)" % (len(hits), shown))


def cmd_subclasses(dexes, a, rx):
    hits = []
    for d in dexes:
        for cd in d.class_defs:
            sup = cd.super or ""
            if rx.search(sup) or any(rx.search(i) for i in cd.interfaces):
                hits.append("%s  [%s] extends %s%s" % (
                    cd.type, d.name, sup, (" implements " + ", ".join(cd.interfaces)) if cd.interfaces else ""))
    hits.sort()
    shown = emit_limited(hits, a.limit)
    _apk.eprint("# %d classes matched (%d shown)" % (len(hits), shown))


def cmd_strings(dexes, a, rx):
    where = collections.OrderedDict()
    for d in dexes:
        for s in d.strings():
            if rx.search(s):
                where.setdefault(s, []).append(d.name)
    red = (lambda s: s) if a.no_redact else _apk.redact
    lines = []
    for s in sorted(where):
        txt = '"%s"' % _apk.quote(red(s), a.width)
        lines.append("%s  [%s]" % (txt, ",".join(where[s])) if a.verbose else txt)
    shown = emit_limited(lines, a.limit)
    _apk.eprint("# %d distinct strings matched (%d shown)" % (len(where), shown))


def cmd_methods(dexes, a, rx):
    nclass = nmeth = 0
    out = []
    for d in dexes:
        for cd in d.class_defs:
            if not rx.search(cd.type):
                continue
            nclass += 1
            out.append("%s  [%s] %s extends %s%s" % (
                cd.type, d.name, _apk.access_str(cd.access, "class") or "-", cd.super,
                (" implements " + ", ".join(cd.interfaces)) if cd.interfaces else ""))
            fields, methods = d.class_members(cd)
            if a.fields:
                for fidx, acc, _static in fields:
                    out.append("    field   %-28s %s" % (_apk.access_str(acc, "field"), d.field_ref(fidx)))
            for midx, acc, code, _direct in methods:
                nmeth += 1
                extra = "" if code else "  (no code)"
                out.append("    method  %-28s %s%s" % (_apk.access_str(acc), d.method_ref(midx), extra))
            out.append("")
    if a.limit:
        out = out[:a.limit]
    for line in out:
        print(line)
    _apk.eprint("# %d classes, %d methods" % (nclass, nmeth))


def scan(dexes, a, kind, rx):
    """{(dex, caller_ref): [targets]} for strxref ('s') or callers ('m')."""
    cls_rx = compile_rx(a.in_, a.ignore_case) if a.in_ else None
    cls_filter = cls_rx.search if cls_rx else None
    found = collections.OrderedDict()
    for d in dexes:
        if kind == "s":
            want = {i for i, s in enumerate(d.strings()) if rx.search(s)}
            it = d.scan_refs(want_strings=want, class_filter=cls_filter) if want else ()
        else:
            want = {i for i in range(d.method_ids_size) if rx.search(d.method_ref(i))}
            it = d.scan_refs(want_methods=want, class_filter=cls_filter) if want else ()
        for midx, _k, tidx in it:
            key = (d.name, d.method_ref(midx))
            tgt = d.string(tidx) if kind == "s" else d.method_ref(tidx)
            lst = found.setdefault(key, [])
            if tgt not in lst:
                lst.append(tgt)
    return found


def cmd_xref(dexes, a, rx, kind):
    found = scan(dexes, a, kind, rx)
    red = (lambda s: s) if a.no_redact else _apk.redact
    items = sorted(found.items(), key=lambda kv: kv[0][1])
    if a.limit:
        items = items[:a.limit]
    for (dn, caller), targets in items:
        print("%s  [%s]" % (caller, dn))
        for t in targets:
            if kind == "s":
                print('    "%s"' % _apk.quote(red(t), a.width))
            else:
                print("    -> %s" % t)
    ntargets = len({t for v in found.values() for t in v})
    _apk.eprint("# %d methods reference %d matching %s" % (
        len(found), ntargets, "strings" if kind == "s" else "methods"))


def main(argv):
    common = argparse.ArgumentParser(add_help=False)
    common.add_argument("-i", "--ignore-case", action="store_true", help="case-insensitive regex")
    common.add_argument("--limit", type=int, default=0, help="max output items (0 = all)")
    common.add_argument("--width", type=int, default=300, help="truncate printed strings to N chars (0 = no limit)")
    common.add_argument("--no-redact", action="store_true", help="do not mask key/token-looking strings")
    common.add_argument("-v", "--verbose", action="store_true", help="show dex file / class details")

    ap = argparse.ArgumentParser(description="Search classes*.dex (stdlib only).")
    ap.add_argument("input", help=".apks/.apkm/.xapk/.zip bundle (base.apk is used), .apk or .dex")
    sub = ap.add_subparsers(dest="cmd", required=True, metavar="command")
    p = sub.add_parser("classes", parents=[common], help="defined classes whose descriptor matches")
    p.add_argument("regex")
    p = sub.add_parser("strings", parents=[common], help="dex string pool entries that match")
    p.add_argument("regex")
    p = sub.add_parser("methods", parents=[common], help="methods (and --fields) of classes whose descriptor matches")
    p.add_argument("regex")
    p.add_argument("--fields", action="store_true", help="also list fields")
    p = sub.add_parser("strxref", parents=[common], help="methods that load a matching string (const-string)")
    p.add_argument("regex")
    p.add_argument("--in", dest="in_", metavar="CLASS_REGEX", help="only scan classes whose descriptor matches")
    p = sub.add_parser("callers", parents=[common], help="methods that invoke a matching method reference")
    p.add_argument("regex")
    p.add_argument("--in", dest="in_", metavar="CLASS_REGEX", help="only scan classes whose descriptor matches")
    p = sub.add_parser("subclasses", parents=[common], help="classes whose superclass or an interface matches")
    p.add_argument("regex")
    a = ap.parse_args(argv)

    rx = compile_rx(a.regex, a.ignore_case)
    src = _apk.open_input(a.input)
    dexes = _apk.load_dexes(src)
    if a.cmd == "classes":
        cmd_classes(dexes, a, rx)
    elif a.cmd == "subclasses":
        cmd_subclasses(dexes, a, rx)
    elif a.cmd == "strings":
        cmd_strings(dexes, a, rx)
    elif a.cmd == "methods":
        cmd_methods(dexes, a, rx)
    elif a.cmd == "strxref":
        cmd_xref(dexes, a, rx, "s")
    elif a.cmd == "callers":
        cmd_xref(dexes, a, rx, "m")
    return 0


if __name__ == "__main__":
    _apk.run(main)
