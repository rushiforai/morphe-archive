#!/usr/bin/env python3
"""Point the plugin dispatcher at the modules this Discord build uses. Decided by file identity, never by export names.

Discord renumbers its Metro modules every release. `activatePlugins` is one switch over module ids, so a stale label
compiles, patches, passes verification and boots - it just never runs, and the feature behind it silently does nothing,
which is exactly what "the features don't do what their names say" looks like on a phone.

For every `case N:` label (and every id in selectModules([...])) this checks, against the pristine bundle:

  * does module N still sit at the file data/modmap.json recorded for it?  -> keep it;
  * otherwise is the table's replacement sitting at that exact file?        -> move to it;
  * otherwise exactly one module in this build carries that file?          -> move to it;
  * otherwise there is nothing to stand on: keep the label and report it.

Why not export names: empty module ids are real modules (Metro's define calls itself module 1), and generic names like
`can` belong to dozens of modules, so name evidence both lies and misses. A file path is unique per module here
(0 duplicates in 12,643 path-bearing modules), so it is the honest signal.

    python3 scripts/relocate_hook_ids.py --check   # report only
    python3 scripts/relocate_hook_ids.py           # rewrite in place
"""
import json
import os
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
PATHS = ROOT / "work" / "bundle_paths.json"
BUNDLE = Path(os.environ.get("FIFIX_BUNDLE", "/home/user/inspect/assets/index.android.bundle"))
START = "function activatePlugins(id, exports) {"
END = "const INSTRUMENT_HOOK_KEYS"
TRUSTED = {"exact", "superset"}
SELECT = re.compile(r"selectModules\(\[([^\]]*)\]\)") if (re := __import__("re")) else None


def module_paths():
    """{module id: bundle path} for this Discord build, cached so repeated runs stay instant."""
    if PATHS.exists():
        return {int(k): v for k, v in json.loads(PATHS.read_text()).items()}
    sys.path.insert(0, str(ROOT / "scripts/hbc"))
    import hbc
    paths = hbc.Bundle(str(BUNDLE)).paths()
    PATHS.write_text(json.dumps(paths))
    return paths


def main(check):
    table = json.loads((ROOT / "data/modmap.json").read_text(encoding="utf-8"))
    paths = module_paths()
    at_path = {}
    for module, path in paths.items():
        at_path.setdefault(path, []).append(module)

    source = RUNTIME.read_text(encoding="utf-8")
    head, rest = source[:source.index(START)], source[source.index(START):]
    body, tail = rest[:rest.index(END)], rest[rest.index(END):]

    def resolve(old):
        row = table.get(str(old))
        if not row or row.get("confidence") not in TRUSTED:
            return old, "not in the map", False
        want = row["path"]
        if paths.get(old) == want:
            return old, "already this build's module", True
        if paths.get(int(row["to"])) == want:
            return int(row["to"]), "table", True
        candidates = at_path.get(want, [])
        if len(candidates) == 1:
            return candidates[0], "unique path", True
        return old, f"no module sits at {want}", False

    moved, confirmed, unresolved, seen = {}, [], [], set()

    def label(match):
        old = int(match.group(1))
        seen.add(old)
        new, why, proved = resolve(old)
        if new != old:
            moved[old] = (new, why)
            return f"case {new}:"
        (confirmed if proved else unresolved).append(old)
        return match.group(0)

    body = re.sub(r"case (\d+):", label, body)

    def select(match):
        out = []
        for old in (x.strip() for x in match.group(1).split(",") if x.strip()):
            new, why, _ = resolve(int(old))
            if int(new) != int(old):
                moved.setdefault(int(old), (int(new), "selectModules: " + why))
            out.append(str(new))
        return "selectModules([" + ", ".join(out) + "])"
    head, body, tail = (SELECT.sub(select, part) for part in (head, body, tail))

    print(f"hooks: {len(seen)} cases -> {len(moved)} moved, {len(confirmed)} already correct, "
          f"{len(unresolved)} with no evidence", flush=True)
    for old, (new, why) in sorted(moved.items())[:6]:
        print(f"  {old} -> {new}  ({why})")
    if unresolved:
        print("  unresolved: " + ", ".join(map(str, unresolved)))
    if check:
        return
    RUNTIME.write_text(head + body + tail, encoding="utf-8")


if __name__ == "__main__":
    main("--check" in sys.argv)
