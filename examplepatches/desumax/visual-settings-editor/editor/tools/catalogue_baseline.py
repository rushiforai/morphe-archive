#!/usr/bin/env python3
"""Find the catalogue the editor's previews were last reviewed against, for the third argument of
extract_catalogue.py (its "New" tags list what came after it).

Usage: catalogue_baseline.py <catalogue.json> <out.json>

The current catalogue names that review in newSince.source ("MorpheApp/morphe-patches@<sha> <date>").
This looks back through the git history of the catalogue file for the version made from that source
and writes it to <out.json>, so a fresh extraction keeps every setting not reviewed yet tagged New,
not only the ones of the newest release. Without a newSince list (everything reviewed), or if no
version of the file matches, the current catalogue is the baseline.

Used by the daily Morphe release watcher (.github/workflows/morphe-catalogue-watch.yml).
"""
import json
import subprocess
import sys
from pathlib import Path

cur_path, out = Path(sys.argv[1]), Path(sys.argv[2])
cur = json.loads(cur_path.read_text(encoding="utf-8"))
want = (cur.get("newSince") or {}).get("source")
base = cur
if want:
    rel = subprocess.run(["git", "ls-files", "--full-name", str(cur_path)], capture_output=True, encoding="utf-8", check=True).stdout.strip()
    revs = subprocess.run(["git", "log", "--format=%H", "--", str(cur_path)], capture_output=True, encoding="utf-8", check=True).stdout.split()
    for rev in revs:
        try:
            old = json.loads(subprocess.run(["git", "show", f"{rev}:{rel}"], capture_output=True, encoding="utf-8", check=True).stdout)
        except (subprocess.CalledProcessError, json.JSONDecodeError):
            continue
        if old.get("source") == want:
            base = old
            print(f"baseline: {want} (catalogue at {rev[:7]})")
            break
    else:
        print(f"baseline: no version of the catalogue from {want}; using the current one")
else:
    print("baseline: the current catalogue (nothing waits for review)")
out.write_text(json.dumps(base, ensure_ascii=False), encoding="utf-8")
