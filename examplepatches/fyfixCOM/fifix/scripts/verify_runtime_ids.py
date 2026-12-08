#!/usr/bin/env python3
"""Check every module id the runtime uses against the pristine bundle, and say which ones cannot possibly work.

A hook can be wrong in three ways, and only the third one is visible from the source:

  * the id is not a module in this build                  -> never called;
  * the module exists but is an empty Metro stub          -> `exports` only, so every read is undefined;
  * the module exists but does not export the hooked name -> hookExport wraps nothing.

Fifix's dispatcher, React and the locale store were all landed on stubs after 355.10 renumbered everything, which is
why switching a feature on did nothing at all. Run: python3 scripts/verify_runtime_ids.py
"""
import json
import os
import pickle
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
# The pristine 355.10 bundle is not in the repo (it is Discord's), so the checked-in index is what CI checks against;
# FIFIX_BUNDLE points at a real bundle when the index has to be rebuilt.
BUNDLE = Path(os.environ.get("FIFIX_BUNDLE", Path.home() / "inspect/assets/index.android.bundle"))
CACHE = ROOT / "work" / "bundle_exports.pkl"
# The checked-in copy of the same table (module id -> exported names), for clean checkouts: CI has no Discord APK and
# `work/` is not in the repo, so without this every audit that needs the module map failed before it could check
# anything. data/module_index_355.10.json.gz is generated from the bundle and is what a tag build trusts.
SHIPPED = ROOT / "data" / "module_index_355.10.json.gz"
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"


def index():
    if CACHE.exists():
        return pickle.loads(CACHE.read_bytes())
    if SHIPPED.is_file():
        import gzip
        data = json.loads(gzip.decompress(SHIPPED.read_bytes()).decode("utf-8"))
        return {int(k): v for k, v in data["exports"].items()}, {int(k): v for k, v in data["paths"].items()}
    if not BUNDLE.is_file():
        raise SystemExit(f"verify-runtime-ids: no bundle at {BUNDLE}, no cached index ({CACHE.relative_to(ROOT)}) and no "
                         f"checked-in index ({SHIPPED.relative_to(ROOT)}); set FIFIX_BUNDLE to a Discord 355.10 bundle")
    sys.path.insert(0, str(ROOT / "scripts/hbc"))
    import hbc
    bundle = hbc.Bundle(str(BUNDLE))
    exports = {m: sorted(set(bundle.exports(m))) for m in bundle.modules}
    paths = {m: bundle.path(m) for m in bundle.modules if bundle.path(m)}
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    CACHE.write_bytes(pickle.dumps((exports, paths)))
    return exports, paths


# Every other audit reads the same table (scripts/audit_hooks.py, audit_coverage.py, audit_contracts.py). Loading the
# index here gives them whatever source this checkout has - the pickle, the checked-in gzip, or a rebuild from the
# bundle - so a clean CI checkout checks the same module map a local build does instead of dying on a missing pickle.
def ensure_cache():
    if CACHE.exists():
        return
    exports, paths = index()
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    CACHE.write_bytes(pickle.dumps((exports, paths)))
    print(f"module index: wrote {CACHE.relative_to(ROOT)} ({len(exports)} modules)", flush=True)


def main():
    ensure_cache()
    exports, paths = index()
    source = RUNTIME.read_text(encoding="utf-8")
    ids = set()
    for pattern in (r"case (\d+):", r"inspectedExport\((\d+)", r"targetModules\[(\d+)\]", r"selectModules\(\[([^\]]*)\]\)"):
        for match in re.finditer(pattern, source):
            for part in match.group(1).split(","):
                part = part.strip()
                if part.isdigit():
                    ids.add(int(part))

    problems = []
    for mid in sorted(ids):
        names = exports.get(mid)
        if names is None:
            problems.append((mid, "not a module in this build", ""))
        elif names == ["exports"]:
            problems.append((mid, "empty Metro stub", paths.get(mid) or ""))
    # A module that is only reached through `case N:` is the dispatcher; report the ones we know the runtime needs by name.
    # A stub only matters where the runtime *hooks into* it. Module 17 is RN's require shim (a real module), and 584 kept
    # as a fallback for older builds is harmless; a `case N:` on a stub is not: the switch turns on and wraps nothing.
    hooked = {int(m.group(1)) for m in re.finditer(r"^\s*case (\d+):", source, re.M)}
    # 17 (RN) and 19 (React) are require shims by design: the runtime binds RN and React from them (Flux Dispatcher is
    # now 572, which exports ["default", "DispatchBand"]). 14677 is the JumpToPresent arrow image asset
    # (module.exports = registerAsset(...)), whose factory writes only `module.exports` and therefore reports
    # ["exports"] in bundle_exports just like a shim. They are expected, not bugs.
    EXPECTED = {17, 19, 14677}
    for m in re.finditer(r"selectModules\(\[([^\]]*)\]\)", source):
        hooked |= {int(x) for x in m.group(1).split(",") if x.strip().isdigit()}
    fatal = [p for p in problems if p[0] in hooked and p[0] not in EXPECTED]
    # Also scan every bcIcon / rowIcon / iconModule call (including multiline ternary expressions)
    # so renumbered icon module IDs cannot slip past single-line regex checks.
    bad_icons = []
    for m in re.finditer(r"\b(?:bcIcon|rowIcon|iconModule)\s*\(", source):
        start = m.end()
        depth = 1
        j = start
        while j < len(source) and j - start < 400 and depth > 0:
            ch = source[j]
            if ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
            j += 1
        if depth != 0:
            continue
        body = source[start:j - 1]
        icon_names = re.findall(r'["\']([A-Z][A-Za-z0-9_]*Icon)["\']', body)
        if not icon_names:
            continue
        mids = [int(n) for n in re.findall(r"\b(\d{3,5})\b", body)]
        line_no = source.count("\n", 0, m.start()) + 1
        for mid in mids:
            ex = exports.get(mid)
            if not ex or not any(name in ex for name in icon_names):
                bad_icons.append((line_no, mid, icon_names, paths.get(mid) or ""))
    print(f"ids used by the runtime: {len(ids)}")
    for mid, why, path in problems:
        print(f"  {mid:6} {why:26} {path}" + ("  <- a hook lands here" if mid in hooked else ""))
    print(f"stub modules: {len(problems)}, of which hooked: {len(fatal)}")
    if bad_icons:
        print(f"invalid icon module refs: {len(bad_icons)}")
        for line_no, mid, icon_names, path in bad_icons:
            print(f"  L{line_no}: {mid} expected one of {icon_names} (got {path or 'missing'})")
    return 1 if (fatal or bad_icons) else 0


if __name__ == "__main__":
    raise SystemExit(main())
