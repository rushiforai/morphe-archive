#!/usr/bin/env python3
"""Fail-closed comparison of the device-tested dev.2 MPP and stable candidate."""
import hashlib
import json
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

BASE = "2.3.1-dev.2"
STABLE = "2.3.1"
BASE_SHA = "e2054bdff1427d635ec1a1cc06f0ec78653e1aa399638e2a8f41203b77e51307"
VERSION_CLASSES = {"e/e/a/ModernShorts.smali", "e/e/a/PatchVersion237.smali"}
HELPERS = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"


def require(ok, message):
    if not ok:
        raise ValueError(message)


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def inventory(archive):
    names = archive.namelist()
    require(len(names) == len(set(names)) == 87, "Unexpected MPP member inventory")
    require(archive.testzip() is None, "MPP CRC failure")
    return set(names)


def compare_smali(before, after):
    a = {p.relative_to(before).as_posix(): p for p in before.rglob("*.smali")}
    b = {p.relative_to(after).as_posix(): p for p in after.rglob("*.smali")}
    require(a.keys() == b.keys() and len(a) == 8908, "Helper class inventory changed")
    changed = set()
    for name in sorted(a):
        original = a[name].read_bytes()
        stable = b[name].read_bytes()
        if original != stable:
            require(name in VERSION_CLASSES, "Unexpected helper change: " + name)
            require(original.replace(BASE.encode(), STABLE.encode()) == stable,
                    "Non-version helper change: " + name)
            changed.add(name)
    require(changed == VERSION_CLASSES, "Missing expected version-only class changes")
    return len(a)


def compare(reviewed, candidate, tools, report):
    require(sha(reviewed) == BASE_SHA, "Not the recorded device-tested dev.2 MPP")
    jars = sorted(tools.rglob("*.jar"))
    require(jars, "Missing pinned smali tools")
    cp = ":".join(map(str, jars))
    with ZipFile(reviewed) as a, ZipFile(candidate) as b:
        names = inventory(a)
        require(names == inventory(b), "MPP member inventory changed")
        old_manifest = a.read(MANIFEST)
        old_version = ("Version: " + BASE + "\r\n").encode()
        require(old_manifest.count(old_version) == 1, "Wrong reviewed version")
        require(b.read(MANIFEST) == old_manifest.replace(
            old_version, ("Version: " + STABLE + "\r\n").encode()), "Unexpected manifest change")
        for name in sorted(names - {HELPERS, MANIFEST}):
            require(a.read(name) == b.read(name), "Unexpected member change: " + name)
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            for label, archive in (("before", a), ("after", b)):
                dex = work / (label + ".dex")
                dex.write_bytes(archive.read(HELPERS))
                subprocess.run(["java", "-Xmx850m", "-cp", cp,
                                "org.jf.baksmali.Main", "disassemble", "-a", "28",
                                "-o", str(work / label), str(dex)], check=True)
            count = compare_smali(work / "before", work / "after")
    result = {"baseline_version": BASE, "baseline_sha256": BASE_SHA,
              "candidate_version": STABLE, "candidate_sha256": sha(candidate),
              "candidate_size": candidate.stat().st_size,
              "identical_members": len(names) - 2, "helper_classes": count,
              "version_only_classes": sorted(VERSION_CLASSES)}
    report.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print("PASS: exact reviewed baseline; 85 identical members; 8908 helper classes; only two version strings changed")
    print(json.dumps(result, indent=2))


if __name__ == "__main__":
    require(len(sys.argv) == 5, "Usage: compare_candidate.py reviewed.mpp stable.mpp smali-tools report.json")
    compare(*map(Path, sys.argv[1:]))
