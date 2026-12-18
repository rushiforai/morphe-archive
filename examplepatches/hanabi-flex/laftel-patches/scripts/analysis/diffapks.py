# -*- coding: utf-8 -*-
"""Compare two app versions (split bundles or APKs).

  1. per inner APK (matched by file name): entries same / changed (CRC32 or size) / added / removed
  2. Hermes bundle header (sourceHash, function / string counts)
  3. base dex class sets: totals, short (R8-looking) name churn, and - highlighted - added/removed
     classes and changed method signatures under the kept first-party prefixes
     (Llaftel/net/, Lnet/laftel/, Lcom/laftelteam/ + --prefix)

  python -I scripts/analysis/diffapks.py apks/laftel.net.laftel-3.123.0.apks apks/laftel.net.laftel-3.124.0.apks
"""
import argparse
import os
import posixpath
import re
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402
import hermes  # noqa: E402

SIGNING_ARTIFACT = re.compile(r"^(META-INF/|stamp-cert-sha256$)")


def entry_index(zf):
    return {i.filename: (i.file_size, i.CRC, i.compress_type) for i in zf.infolist() if not i.is_dir()}


def version_line(src):
    try:
        root, _ns, _rt = _apk.decode_manifest(src.apk_zip(src.base_name), False)
        f = _apk.manifest_facts(root)
        return "%s %s (versionCode %s)" % (f.get("package"), f.get("versionName"), f.get("versionCode"))
    except Exception as e:  # noqa: BLE001 - informational only
        return "(manifest not decoded: %s)" % e


def looks_obfuscated(desc: str) -> bool:
    parts = desc[1:-1].split("/")
    simple = parts[-1].split("$")[0]
    return len(simple) <= 3 or all(len(p) <= 2 for p in parts[:-1])


def class_map(src):
    """{descriptor: (dex, ClassDef)} for the base APK."""
    out = {}
    for d in _apk.load_dexes(src):
        for cd in d.class_defs:
            out.setdefault(cd.type, (d, cd))
    return out


def method_set(d, cd):
    _f, methods = d.class_members(cd)
    return {d.method_ref(m).split("->", 1)[1] for m, _acc, _code, _dir in methods}


def show(lines, limit, indent="  "):
    for line in lines[:limit] if limit else lines:
        print(indent + line)
    if limit and len(lines) > limit:
        print(indent + "... (+%d more, use --limit 0)" % (len(lines) - limit))


def diff_entries(old, new, limit):
    names_old = {posixpath.basename(n): n for n in old.apk_names}
    names_new = {posixpath.basename(n): n for n in new.apk_names}
    if old.kind == "apk" and new.kind == "apk":
        names_old = {"(apk)": old.apk_names[0]}
        names_new = {"(apk)": new.apk_names[0]}
    for short in sorted(set(names_old) | set(names_new), key=lambda s: (s not in ("base.apk", "(apk)"), s)):
        print("\n#### %s" % short)
        if short not in names_old or short not in names_new:
            print("  only in %s" % ("new" if short in names_new else "old"))
            continue
        ia = entry_index(old.apk_zip(names_old[short]))
        ib = entry_index(new.apk_zip(names_new[short]))
        ka, kb = set(ia), set(ib)
        changed = sorted(k for k in ka & kb if ia[k][:2] != ib[k][:2])
        added, removed = sorted(kb - ka), sorted(ka - kb)
        sig = [k for k in changed if SIGNING_ARTIFACT.match(k)]
        real = [k for k in changed if not SIGNING_ARTIFACT.match(k)]
        print("  entries old=%d new=%d  same=%d changed=%d (signing artifacts %d) added=%d removed=%d" % (
            len(ia), len(ib), len(ka & kb) - len(changed), len(changed), len(sig), len(added), len(removed)))
        rows = []
        for k in real:
            (sa, ca, ma), (sb, cb, mb) = ia[k], ib[k]
            note = "" if ma == mb else "  method %s->%s" % (_apk.COMPRESSION.get(ma, ma), _apk.COMPRESSION.get(mb, mb))
            rows.append("~ %-52s %12s -> %12s  crc %08x -> %08x%s" % (
                k, _apk.human(sa), _apk.human(sb), ca, cb, note))
        show(rows, limit)
        show(["+ %-52s %12s" % (k, _apk.human(ib[k][0])) for k in added], limit)
        show(["- %-52s %12s" % (k, _apk.human(ia[k][0])) for k in removed], limit)
        if sig:
            print("  (changed signing artifacts: %s)" % ", ".join(sig[:8]) + (" ..." if len(sig) > 8 else ""))


def diff_hermes(old, new):
    print("\n#### hermes (%s)" % _apk.BUNDLE_PATH)
    rows = []
    for label, src in (("old", old), ("new", new)):
        try:
            data, _where = _apk.read_bundle(src)
            h = hermes.HBC(data)
            rows.append((label, h))
            print("  %s  v%d  %12s bytes  sourceHash %s  functions %s  strings %s  identifiers %s" % (
                label, h.version, _apk.human(len(data)), h.source_hash, _apk.human(h.h["functionCount"]),
                _apk.human(h.h["stringCount"]), _apk.human(h.h["identifierCount"])))
        except _apk.InputError as e:
            print("  %s  %s" % (label, e))
    if len(rows) == 2:
        same = rows[0][1].data == rows[1][1].data
        print("  bundle bytes %s" % ("IDENTICAL" if same else "differ"))


def string_pool(src):
    out = set()
    for d in _apk.load_dexes(src):
        out.update(d.strings())
    return out


def diff_strings(old, new, limit, redact):
    print("\n#### dex string pool (base)")
    sa, sb = string_pool(old), string_pool(new)
    added, removed = sorted(sb - sa), sorted(sa - sb)
    print("  strings old=%s new=%s  added=%d removed=%d" % (
        _apk.human(len(sa)), _apk.human(len(sb)), len(added), len(removed)))
    show(['+ "%s"' % _apk.quote(redact(s), 160) for s in added], limit)
    show(['- "%s"' % _apk.quote(redact(s), 160) for s in removed], limit)


def diff_classes(old, new, prefixes, limit):
    print("\n#### dex classes (base)")
    ca, cb = class_map(old), class_map(new)
    ka, kb = set(ca), set(cb)
    sig_changed = 0
    sig_changed_short = 0
    for t in ka & kb:
        (da, cda), (db, cdb) = ca[t], cb[t]
        if method_set(da, cda) != method_set(db, cdb):
            sig_changed += 1
            sig_changed_short += 1 if looks_obfuscated(t) else 0
    added, removed = sorted(kb - ka), sorted(ka - kb)
    obf_a = sum(1 for k in added if looks_obfuscated(k))
    obf_r = sum(1 for k in removed if looks_obfuscated(k))
    print("  classes old=%s new=%s  kept-name=%s  added=%d (short/R8-looking %d)  removed=%d (short/R8-looking %d)" % (
        _apk.human(len(ka)), _apk.human(len(kb)), _apk.human(len(ka & kb)), len(added), obf_a, len(removed), obf_r))
    for label, cm in (("old", ca), ("new", cb)):
        per = {}
        for _t, (d, _cd) in cm.items():
            per[d.name] = per.get(d.name, 0) + 1
        print("  %s per dex: %s" % (label, ", ".join("%s=%s" % (k, _apk.human(v)) for k, v in sorted(per.items()))))
    print("  same-name classes whose method signature set changed: %d (short/R8-looking %d)" % (
        sig_changed, sig_changed_short))

    fp = lambda t: t.startswith(prefixes)  # noqa: E731
    fa = sorted(t for t in ka if fp(t))
    fb = sorted(t for t in kb if fp(t))
    print("\n  first-party prefixes: %s" % ", ".join(prefixes))
    print("  first-party classes old=%d new=%d" % (len(fa), len(fb)))
    show(["+ %s" % t for t in added if fp(t)], limit, "    ")
    show(["- %s" % t for t in removed if fp(t)], limit, "    ")
    moved = []
    changed = []
    for t in sorted(set(fa) & set(fb)):
        (da, cda), (db, cdb) = ca[t], cb[t]
        if da.name != db.name:
            moved.append("%s  %s -> %s" % (t, da.name, db.name))
        ma, mb = method_set(da, cda), method_set(db, cdb)
        if ma != mb:
            changed.append((t, sorted(mb - ma), sorted(ma - mb)))
    if moved:
        print("  moved between dex files: %d" % len(moved))
        show(moved, limit, "    ")
    print("  first-party classes with changed method signatures: %d" % len(changed))
    n = 0
    for t, plus, minus in changed:
        if limit and n >= limit:
            print("    ... (+%d more classes, use --limit 0)" % (len(changed) - n))
            break
        n += 1
        print("    %s" % t)
        for m in plus:
            print("      + %s" % m)
        for m in minus:
            print("      - %s" % m)


def main(argv):
    ap = argparse.ArgumentParser(description="Diff two app versions (stdlib only).")
    ap.add_argument("old", help="older .apks/.apk")
    ap.add_argument("new", help="newer .apks/.apk")
    ap.add_argument("--prefix", action="append", default=[],
                    help="extra kept descriptor prefix to highlight (repeatable), e.g. Lexpo/modules/")
    ap.add_argument("--limit", type=int, default=60, help="max rows per list (0 = all)")
    ap.add_argument("--no-classes", action="store_true", help="skip the dex class-set and string-pool diff")
    ap.add_argument("--no-redact", action="store_true", help="do not mask key/token-looking dex strings")
    a = ap.parse_args(argv)

    old, new = _apk.open_input(a.old), _apk.open_input(a.new)
    _apk.require_apk(old)
    _apk.require_apk(new)
    print("old  %s  %s" % (a.old, version_line(old)))
    print("new  %s  %s" % (a.new, version_line(new)))
    print("apks old: %s" % ", ".join(posixpath.basename(n) for n in old.apk_names))
    print("apks new: %s" % ", ".join(posixpath.basename(n) for n in new.apk_names))
    diff_entries(old, new, a.limit)
    diff_hermes(old, new)
    if not a.no_classes:
        diff_classes(old, new, tuple(_apk.FIRST_PARTY_PREFIXES) + tuple(a.prefix), a.limit)
        diff_strings(old, new, a.limit, (lambda s: s) if a.no_redact else _apk.redact)
    return 0


if __name__ == "__main__":
    _apk.run(main)
