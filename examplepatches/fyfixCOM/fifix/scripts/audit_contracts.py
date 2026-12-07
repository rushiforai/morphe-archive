#!/usr/bin/env python3
"""Check every row of Patch Health's contract table against the pristine bundle.

Patch Health & Self-Test is the only place a user can see whether a switch has anything to hold on to, so a wrong
row there is worse than a missing one: 0.1.0 shipped 411 contract pairs of which 79 could never pass on Discord
355.10, and the phone showed "45 issue(s) found" next to FAIL: #584.default missing for features that worked, while
the rows that mattered (a hook on an empty Metro shim) looked healthy. A contract pair is only allowed if the module
really exports that name in this build:

    [504, "default"]      packages/flux, the object Discord dispatches through   -> ok
    [584, "default"]      584 is `module.exports = require(...)` in 355.10       -> rejected, it is a shim
    [1098, "Permissions"]  the token manager; shared/Constants (1083) has it     -> rejected, name missing

Run: python3 scripts/audit_contracts.py
"""
import os
import pickle
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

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
CACHE = ROOT / "work" / "bundle_exports.pkl"
PAIR = re.compile(r'\[(\d+), "([A-Za-z0-9_]+)"\]')


def main():
    if not CACHE.exists():
        print(f"{CACHE} is missing: Patch Health contracts cannot be checked (see verify_runtime_ids.py)")
        return 1
    exports, _ = _module_index()
    source = RUNTIME.read_text(encoding="utf-8")
    match = re.search(r"PATCH_CONTRACTS = \{\n(.*?)\n    \};", source, re.S)
    if not match:
        print("PATCH_CONTRACTS is gone from the runtime")
        return 1
    broken, checked = [], 0
    for key, body in re.findall(r"([A-Za-z0-9_]+):(\[\[.*?\]\])", match.group(1)):
        for mid, name in PAIR.findall(body):
            checked += 1
            names = exports.get(int(mid))
            if names is None:
                broken.append((key, mid, name, "module not in this build"))
            elif names == ["exports"]:
                broken.append((key, mid, name, "empty Metro shim, so it can never pass"))
            elif name not in names:
                broken.append((key, mid, name, "export missing (has: " + ", ".join(names[:5]) + ")"))
    print(f"contract pairs checked: {checked}, cannot pass: {len(broken)}")
    for key, mid, name, why in broken:
        print(f"   {key:24} #{mid}.{name:32} {why}")
    return 1 if broken else 0


if __name__ == "__main__":
    raise SystemExit(main())
