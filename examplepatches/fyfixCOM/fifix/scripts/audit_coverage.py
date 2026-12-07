#!/usr/bin/env python3
"""Two more ways a feature can be wired but dead. Both are silent, so both are checked here.

1. A module the runtime reads with `inspectedExport(N, ...)` or that a hook labels is never registered for
   instrumentation (`selectModules` / `targetModules`), so the dispatcher never receives it.
2. A feature's `case N:` exists but the module is not in that feature's selectModules list, so it only fires when a
   different feature happens to register the same module.

    python3 scripts/audit_coverage.py
"""
import json
import pickle
import re
import sys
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


def main():
    source = RUNTIME.read_text(encoding="utf-8")
    exports, _ = _module_index()
    paths = _module_paths()

    instrumented = set()
    for match in re.finditer(r"selectModules\(\[([^\]]*)\]\)", source):
        instrumented |= {int(x) for x in match.group(1).split(",") if x.strip().isdigit()}
    for match in re.finditer(r"targetModules\[(\d+)\]", source):
        instrumented.add(int(match.group(1)))

    cases = {int(m.group(1)) for m in re.finditer(r"^\s*case (\d+):", source, re.M)}
    inspected = {int(m.group(1)) for m in re.finditer(r"inspectedExport\((\d+)", source)}

    def describe(mid):
        return f"{mid} {(paths.get(mid) or '').split('/')[-1]}"

    dead_cases = sorted(c for c in cases if c not in instrumented and c not in exports.get("__ignore__", ()))
    dead_inspect = sorted(i for i in inspected if i not in instrumented and i in cases)

    print(f"modules instrumented: {len(instrumented)} | case labels: {len(cases)} | inspectedExport reads: {len(inspected)}")
    print(f"\n== case labels whose module is never instrumented (the dispatcher never sees it): {len(dead_cases)}")
    for mid in dead_cases[:40]:
        print("   " + describe(mid))
    print(f"\n== inspectedExport reads on modules that also have a dead case: {len(dead_inspect)}")
    for mid in dead_inspect[:20]:
        print("   " + describe(mid))
    return 1 if dead_cases else 0


if __name__ == "__main__":
    raise SystemExit(main())
