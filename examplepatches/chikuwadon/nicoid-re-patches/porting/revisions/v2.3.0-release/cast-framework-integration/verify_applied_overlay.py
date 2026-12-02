"""Verify the resource-only additions in the outputs of each patcher."""
from collections import Counter
from pathlib import Path
import re
import subprocess
import sys
from zipfile import ZipFile

aapt, old_apk, reference_apk, new_files, *candidates = map(Path, sys.argv[1:])
assert candidates

def resources(path):
    text = subprocess.check_output([str(aapt), "dump", "resources", str(path)], text=True)
    blocks = re.split(r"(?m)(?:^    resource |^  type )", text)
    return {block.split()[1]: block.rstrip() for block in blocks if block.startswith("0x7f")}

def non_dex(path):
    with ZipFile(path) as archive:
        assert archive.testzip() is None
        names = [name for name in archive.namelist() if not re.fullmatch(r"classes\d*\.dex", name)]
        assert len(set(names)) == len(names)
        return {name: archive.read(name) for name in names}

old, expected = resources(old_apk), resources(reference_apk)
assert len(old) == 2832 and len(expected.keys() - old.keys()) == 385
assert all(expected.get(name) == entry for name, entry in old.items())
old_entries, expected_entries = non_dex(old_apk), non_dex(reference_apk)
files = new_files.read_text().splitlines()
assert len(files) == 299 and Counter(files) == Counter(expected_entries.keys() - old_entries.keys())
assert {name for name in old_entries if old_entries[name] != expected_entries[name]} == {"resources.arsc"}

for apk in candidates:
    assert resources(apk) == expected, apk
    assert non_dex(apk) == expected_entries, apk
    print(f"PASS {apk.name}: {len(old)} old IDs preserved, {len(expected)-len(old)} additions, "
          f"{len(files)} new files and unchanged manifest")
