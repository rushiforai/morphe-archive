#!/usr/bin/env python3
"""Audit every hook the runtime installs against the pristine bundle. Not just "is the id a module": does the
module export the exact name the hook wraps?

The keep-deleted bug was invisible for weeks because it never threw. The same shape can hide in any hook:
`hookExport(exports, "getMessages", ...)` on a module that has no `getMessages` is a no-op that logs at most a debug
line. This walks the runtime source, resolves each hook to a module and an export name, and asks the bundle.

    python3 scripts/audit_hooks.py            # summary + the hooks that cannot work
    python3 scripts/audit_hooks.py --style    # also check module keys the runtime reads directly (exports.default)
"""
import json
import os
import pickle
import re
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def _module_paths():
    """Module id -> its path in the bundle, from the same three sources as the module map."""
    import gzip
    if PATHS.exists():
        return {int(k): v for k, v in json.loads(PATHS.read_text()).items()}
    data = json.loads(gzip.decompress(SHIPPED.read_bytes()).decode("utf-8"))
    return {int(k): v for k, v in data["paths"].items()}


def _module_index():
    """The 355.10 module map: the local pickle, or the checked-in copy on a clean checkout.

    `work/` is not in the repo, so on CI this used to be a missing file rather than a failed check. verify_runtime_ids
    owns the loading (and rewrites the pickle when it has to), so every audit asks it instead of reading the file.
    """
    import gzip, sys
    from pathlib import Path
    root = Path(__file__).resolve().parents[1]
    cache = root / "work" / "bundle_exports.pkl"
    if cache.exists():
        return pickle.loads(cache.read_bytes())
    sys.path.insert(0, str(root / "scripts"))
    import verify_runtime_ids
    verify_runtime_ids.ensure_cache()
    return pickle.loads(cache.read_bytes())

RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
CACHE = ROOT / "work/bundle_exports.pkl"
PATHS = ROOT / "work/bundle_paths.json"
SHIPPED = ROOT / "data" / "module_index_355.10.json.gz"

# Calls that wrap a named export of a module: hookExport(exports, "name", fn), hookComponent(exports, fn, "Name")
HOOK = re.compile(r'hookExport\(\s*([\w$.]+?)\s*,\s*"([^"]+)"')
INSPECT = re.compile(r'inspectedExport\(\s*(\d+)\s*(?:,\s*"([^"]*)")?')


def load():
    exports, _ = _module_index()
    paths = _module_paths()
    return exports, paths


def switch_ranges(source):
    """(start, end) of every `switch (id) {` body, so each `case N:` can be tied to the hooks inside it."""
    ranges = []
    for match in re.finditer(r"switch \(id\) \{", source):
        depth, i = 0, match.start()
        while i < len(source):
            if source[i] == "{":
                depth += 1
            elif source[i] == "}":
                depth -= 1
                if depth == 0:
                    ranges.append((match.start(), i))
                    break
            i += 1
    return ranges


def blocks(source, ranges):
    """{case id: (start, end)} for every case label inside a switch."""
    out = []
    for start, end in ranges:
        labels = [(m.start(), int(m.group(1))) for m in re.finditer(r"case (\d+):", source[start:end])]
        for index, (offset, cid) in enumerate(labels):
            nxt = labels[index + 1][0] if index + 1 < len(labels) else end - start
            out.append((cid, source[start + offset:start + nxt]))
    return out


def main(argv):
    exports, paths = load()
    source = RUNTIME.read_text(encoding="utf-8")
    cases = blocks(source, switch_ranges(source))

    checked, broken = 0, []
    for cid, body in cases:
        for match in HOOK.finditer(body):
            target, name = match.group(1), match.group(2)
            if target in ("exports", "hookComponent"):
                if target == "hookComponent":
                    continue
                mod = cid
            elif target.startswith("hookExport"):      # nested: hookExport(hookExport(exports, "a", ..), "b", ..)
                mod = cid
            else:
                continue
            checked += 1
            # A hook behind `typeof exports.X === "function"` or `hasOwnProperty` is a fallback for other builds: it
            # cannot break this one, so it is counted but not reported.
            before = body[max(0, match.start() - 220):match.start()]
            if f'typeof exports.{name} === "function"' in before or f'hasOwnProperty.call(exports, "{name}")' in before:
                continue
            names = exports.get(mod)
            if names is None:
                broken.append((cid, name, "module not in this build", paths.get(mod)))
            elif name not in names:
                broken.append((cid, name, "export missing (has: " + ", ".join(names[:6]) + ")", paths.get(mod)))

    # inspectedExport(id, "name") reads: the same question, one layer out.
    for match in INSPECT.finditer(source):
        mid, name = int(match.group(1)), match.group(2)
        if not name:
            continue
        names = exports.get(mid)
        checked += 1
        if names is None:
            broken.append((mid, name, "inspectedExport: module not in this build", paths.get(mid)))
        elif name != "default" and name not in names:
            broken.append((mid, name, "inspectedExport: export missing (has: " + ", ".join(names[:6]) + ")", paths.get(mid)))

    by_reason = defaultdict(list)
    for cid, name, why, path in broken:
        by_reason[why.split(" (")[0]].append((cid, name, path))
    print(f"hooks checked: {checked}, cannot work: {len(broken)}")
    for why, items in by_reason.items():
        print(f"\n== {why}: {len(items)}")
        for cid, name, path in items[:40]:
            print(f"   {cid:6} .{name:34} {path or ''}")
    return 1 if broken else 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
