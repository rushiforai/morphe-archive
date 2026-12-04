#!/usr/bin/env python3
"""Verify exact stable MPP baseline and emitted ambient-only DEX changes."""
import difflib
import hashlib
import re
import json
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

BASE_SHA = "003c3694a9862c60bf214d91fdd952691185f8f90abf8f8b29f7fc8bc137cad8"
HELPERS = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"
AMBIENT = "e/e/a/AmbientLight$Layer.smali"
VERSION = {"e/e/a/ModernShorts.smali", "e/e/a/PatchVersion237.smali"}

def require(ok, message):
    if not ok:
        raise ValueError(message)

def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()

def normalize_encoding(source):
    # DEX string indices are global. Adding method/field names may push
    # unrelated const-string instructions past the 16-bit index boundary.
    # The /jumbo opcode has identical semantics with a wider index operand.
    # Do not normalize registers, string contents, branches, or any other opcode.
    return re.sub(rb"(?m)^([ \t]+)const-string/jumbo(?=[ \t]+[vp][0-9]+,)", rb"\1const-string", source)


def difference(before, after, name):
    return "".join(difflib.unified_diff(
        before.decode("utf-8").splitlines(True), after.decode("utf-8").splitlines(True),
        fromfile="v2.3.1/" + name, tofile="v2.3.2-dev.1/" + name))


def compare_classes(old, new):
    require(old.keys() == new.keys() and len(old) == 8908, "Helper inventory changed")
    changed, encoding_only = set(), set()
    encoding_diffs = []
    for name in sorted(old):
        a, b = old[name].read_bytes(), new[name].read_bytes()
        if a == b:
            continue
        if normalize_encoding(a) == normalize_encoding(b):
            encoding_only.add(name)
            encoding_diffs.append(difference(a, b, name))
            continue
        if name in VERSION:
            expected = a.replace(b"2.3.1", b"2.3.2-dev.1")
            require(normalize_encoding(expected) == normalize_encoding(b),
                    "Non-version helper change:\n" + difference(expected, b, name))
        elif name != AMBIENT:
            raise ValueError("Unexpected semantic helper change:\n" + difference(a, b, name))
        changed.add(name)
    require(changed == VERSION | {AMBIENT}, "Missing expected changes: "+str(sorted(changed)))
    return changed, encoding_only, encoding_diffs


def compare(stable, candidate, tools, report):
    require(sha(stable) == BASE_SHA, "Wrong published v2.3.1 baseline")
    cp = ":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    require(cp, "Missing smali tools")
    with ZipFile(stable) as a, ZipFile(candidate) as b:
        names = set(a.namelist())
        require(len(a.namelist()) == len(b.namelist()) == len(names) == 87 and names == set(b.namelist()), "MPP inventory differs")
        require(a.testzip() is None and b.testzip() is None, "Invalid MPP")
        require(b.read(MANIFEST) == a.read(MANIFEST).replace(b"Version: 2.3.1\r\n", b"Version: 2.3.2-dev.1\r\n"), "Manifest differs beyond version")
        for name in sorted(names - {HELPERS, MANIFEST}):
            require(a.read(name) == b.read(name), "Non-ambient MPP member changed: " + name)
        with tempfile.TemporaryDirectory() as tmp:
            w = Path(tmp)
            classes = []
            for label, archive in (("old", a), ("new", b)):
                dex = w / (label+".dex")
                dex.write_bytes(archive.read(HELPERS))
                folder = w/label
                subprocess.run(["java", "-Xmx850m", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "--sequential-labels", "-a", "28", "-o", str(folder), str(dex)], check=True)
                classes.append({p.relative_to(folder).as_posix(): p for p in folder.rglob("*.smali")})
            old, new = classes
            changed, encoding_only, encoding_diffs = compare_classes(old, new)
            for diff in encoding_diffs:
                print("PASS encoding-only difference:\n" + diff, flush=True)
            (report.parent / "dex-encoding-only.diff").write_text("".join(encoding_diffs), encoding="utf-8")
            text = new[AMBIENT].read_text()
            require(text.count("->ambient232Read(") == 1 and text.count("->ambient232Schedule(") == 1, "Missing emitted call sites")
            require(text.count("->getBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;") == 1, "Unexpected capture inventory")
    result = {"baseline_sha256": BASE_SHA, "candidate_sha256": sha(candidate), "candidate_size": candidate.stat().st_size,
              "identical_mpp_members": 85, "helper_classes": 8908, "changed_classes": sorted(changed),
              "encoding_only_classes": sorted(encoding_only), "device_verified": False}
    report.write_text(json.dumps(result, indent=2)+"\n", encoding="utf-8")
    print(json.dumps(result, indent=2))
    print("PASS: exact v2.3.1 baseline; only ambient Layer and two version helpers changed semantically; other differences limited to const-string encoding")
if __name__ == "__main__":
    require(len(sys.argv) == 5, "Usage: verify_candidate.py stable.mpp candidate.mpp smali-tools report.json")
    compare(*map(Path,sys.argv[1:]))
