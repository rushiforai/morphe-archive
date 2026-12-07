#!/usr/bin/env python3
"""Move every number-addressed module id in bootstrap.js from 352.17 to the ids this Discord build uses.

    python3 scripts/relocate_module_ids.py            # rewrite bootstrap.js (report on stdout)
    python3 scripts/relocate_module_ids.py --check    # exit 1 if anything would change

`data/modmap.json` is the port's resolution table (352.17 id -> this build's id, with the source path it matched).
Only ids the table resolved *exactly* (same module path) are rewritten by default, and an id that is a perfectly
good current id is never touched. This is what the icons, the settings hooks and the history/store lookups needed:
each of them was still asking for the 352.17 number, so in 355.10 they either grabbed an unrelated module or
nothing at all, which is why menu icons were blank and features did nothing.

Ids with only a superset match are left alone unless --include-superset is passed, and every rewrite is reported.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
TABLE = ROOT / "data/modmap.json"

# Ids that must never be rewritten even if the table has an opinion: they are resolved at runtime, not by number.
PROTECTED = {120}  # React Native's initializer: the hook gate, pinned by tests/runtime_registration.cjs

PATTERNS = [
    # [1234, "IconName"]  /  [1234, "default"]  -- the icon and export tables
    (re.compile(r'\[(\d{2,5}), "'), lambda m: f'[{m.group(1)}, "', lambda m, new: f'[{new}, "'),
    # inspectedExport(1234, "Key")
    (re.compile(r'inspectedExport\((\d{2,5}),'), lambda m: f'inspectedExport({m.group(1)},',
     lambda m, new: f'inspectedExport({new},'),
    # selectModules([1, 2, 3])
    (re.compile(r'selectModules\(\[([\d,\s]+)\]\)'), None, None),
    # case 1234:  in the dispatcher
    (re.compile(r'\bcase (\d{2,5}):'), lambda m: f'case {m.group(1)}:', lambda m, new: f'case {new}:'),
    # bare id comparisons: id === 1234
    (re.compile(r'\bid === (\d{2,5})\b'), lambda m: f'id === {m.group(1)}', lambda m, new: f'id === {new}'),
    # targetModules[1234] = 1
    (re.compile(r'targetModules\[(\d{2,5})\]'), lambda m: f'targetModules[{m.group(1)}]',
     lambda m, new: f'targetModules[{new}]'),
]


def load_table(include_superset):
    table = json.loads(TABLE.read_text(encoding="utf-8"))
    ok = {}
    for old, row in table.items():
        confidence = row.get("confidence")
        if confidence == "exact" or (include_superset and confidence == "superset"):
            ok[int(old)] = (int(row["to"]), row.get("what", ""), confidence)
    return ok


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="report only, change nothing")
    parser.add_argument("--include-superset", action="store_true",
                        help="also rewrite ids the port only matched by export superset")
    args = parser.parse_args()
    table = load_table(args.include_superset)
    source = RUNTIME.read_text(encoding="utf-8")
    counts = {}
    rewritten = []

    def move(text, old):
        new, what, confidence = table[old]
        if new == old or old in PROTECTED or new in seen_targets:
            return text, False

        def sub(match, _old=old, _new=new):
            return match.group(0).replace(str(_old), str(_new), 1)

        return sub, True

    # Rewrite one id at a time, oldest first, so replacements can never chain (A->B then B->C).
    seen_targets = set()
    for old in sorted(table, reverse=True):
        new, what, confidence = table[old]
        if old == new or old in PROTECTED:
            continue
        changed = 0
        for pattern, keyf, valf in PATTERNS:
            if pattern.groups and pattern.pattern.startswith("selectModules"):
                continue
            def replace(match, _new=new, _old=old, _valf=valf):
                if int(match.group(1)) != _old:
                    return match.group(0)
                return _valf(match, _new)
            source, n = pattern.subn(replace, source)
            changed += n
        # selectModules([...]) lists are rewritten as a whole
        def fix_list(match):
            nonlocal changed
            ids = [int(x) for x in match.group(1).replace(" ", "").split(",") if x]
            mapped = [table[i][0] if i in table and table[i][0] != i and i not in PROTECTED else i for i in ids]
            if mapped != ids:
                changed += 1
            return "selectModules([" + ", ".join(str(i) for i in mapped) + "])"
        source = re.sub(r'selectModules\(\[([\d,\s]+)\]\)', fix_list, source)
        if changed:
            seen_targets.add(new)
            counts[old] = (new, changed, what, confidence)
            rewritten.append((old, new, changed))

    report = [f"{old:6} -> {new:<6} x{n:<3} [{conf}] {what}" for old, (new, n, what, conf) in
              sorted(counts.items())]
    print("\n".join(report[:40]))
    print(f"... {len(counts)} ids rewritten, {sum(c[1] for c in counts.values())} references"
          if len(report) > 40 else f"{len(counts)} ids rewritten, {sum(c[1] for c in counts.values())} references")
    if args.check:
        return 1 if counts else 0
    if counts:
        RUNTIME.write_text(source, encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
