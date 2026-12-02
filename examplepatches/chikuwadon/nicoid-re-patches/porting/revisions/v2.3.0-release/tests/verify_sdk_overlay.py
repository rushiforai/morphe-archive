"""Verify APK resources after applying the SDK resource overlay."""
from collections import Counter
from pathlib import Path
import re
import subprocess
import sys
from zipfile import ZipFile

aapt2, baseline, additions, *candidates = map(Path, sys.argv[1:])
assert candidates, "Supply at least one patched candidate APK"
introduction = {}
for row in additions.read_text().splitlines():
    resource, value = row.split(" = ")
    introduction[resource.split(":", 1)[1]] = int(value, 16)
assert len(introduction) == 7

def dump(path):
    text = subprocess.check_output([str(aapt2), "dump", "resources", str(path)], text=True)
    blocks = re.split(r"(?m)(?:^    resource |^  type )", text)
    return {block.split()[1]: block.rstrip() for block in blocks if block.startswith("0x7f")}

old = dump(baseline)
assert len(old) == 2825
with ZipFile(baseline) as archive:
    original = {name: archive.read(name) for name in archive.namelist()
                if not re.fullmatch(r"classes\d*\.dex", name) and name != "resources.arsc"}
assert len(original) == 2290

for candidate in candidates:
    new = dump(candidate)
    assert set(new) - set(old) == set(introduction), candidate
    assert {name: new[name] for name in old} == old, candidate
    for name, resource_id in introduction.items():
        assert int(new[name].split()[0], 16) == resource_id
    with ZipFile(candidate) as archive:
        comparable = [name for name in archive.namelist()
                      if not re.fullmatch(r"classes\d*\.dex", name) and name != "resources.arsc"]
        assert Counter(comparable) == Counter(original.keys()), candidate
        assert all(archive.read(name) == original[name] for name in comparable), candidate
    print(f"PASS {candidate.name}: 2,825 prior entries unchanged, 7 added IDs, "
          "2,290 other non-DEX elements equal")
