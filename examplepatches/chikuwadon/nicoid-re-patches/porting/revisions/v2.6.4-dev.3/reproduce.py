#!/usr/bin/env python3
"""Apply reviewed type-local overlays to the immutable v2.6.3 MPP. Never publishes."""
from __future__ import annotations

import argparse
import copy
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import urllib.request
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
REV = HERE.parent
BASE = "1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69"
VERSION = "2.6.4-dev.3"
OFFICIAL = "https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.6.3/patches-2.6.3.mpp"
HELPER = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"
DISPLAY = "Le/e/a/PatchVersion237;"
LANES = ("playback", "ui")


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def require(value, message):
    if not value:
        raise ValueError(message)


def fetch(arg):
    path, pin = arg
    if path.is_file() and digest(path) == pin["sha256"]:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    source = pin["url"]
    alternatives = [source]
    if source.startswith("https://repo.maven.apache.org/maven2/"):
        alternatives.append(source.replace("repo.maven.apache.org/maven2", "maven-central.storage-download.googleapis.com/maven2"))
    for url in alternatives:
        try:
            with tempfile.NamedTemporaryFile(dir=path.parent, delete=False) as temp:
                tmp = Path(temp.name)
                try:
                    with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent":"nicoid-re-verified-build"}),timeout=100) as body:
                        while chunk := body.read(1 << 20):
                            temp.write(chunk)
                    temp.flush()
                    require(digest(tmp) == pin["sha256"], "input digest mismatch: " + path.name)
                    os.replace(tmp, path)
                    return
                finally:
                    tmp.unlink(missing_ok=True)
        except OSError as error:
            last = error
    raise IOError("could not fetch pinned input: " + path.name) from last


def run(*args):
    subprocess.run([str(x) for x in args], check=True)


def java(heap, *args):
    run("java", "-XX:ActiveProcessorCount=1", "-XX:+UseSerialGC", "-Xmx"+str(heap)+"m", *args)


def build(base, cache, out):
    require(digest(base) == BASE, "not the public v2.6.3 baseline")
    pins = json.loads((REV/"v2.6.3-dev.4/inputs.json").read_text())
    pins = {n:v for n,v in pins.items() if n.startswith("new/") or n == "deps/ecj.jar"}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(fetch, [(cache/n,pin) for n,pin in pins.items()]))
    cp = os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    types = [DISPLAY]
    for lane in LANES:
        lines = (HERE/lane/"types.txt").read_text().splitlines()
        require(lines and all(re.fullmatch(r"L[\w/$]+;",s) for s in lines), "invalid lane type list")
        types.extend(lines)
    require(len(types) == len(set(types)), "duplicate overlay owner")
    out.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as wd, ZipFile(base) as src:
        temp = Path(wd)
        original, donor, patched = [temp/n for n in ("original.dex", "donor.dex", "patched.dex")]
        original.write_bytes(src.read(HELPER))
        smali = temp/"smali"
        java(240, "-cp", cp, "com.android.tools.smali.baksmali.Main", "d", "-a", "28", "-j", "1",
             "--classes", ",".join(types), original, "-o", smali)
        require({p.relative_to(smali).as_posix()[:-6] for p in smali.rglob("*.smali")} == {t[1:-1] for t in types}, "unexpected smali set")
        version_class = smali/(DISPLAY[1:-1]+".smali")
        before = version_class.read_text()
        require(before.count('"2.6.3"') == 1, "unexpected display field")
        version_class.write_text(before.replace('"2.6.3"', '"'+VERSION+'"'))
        for lane in LANES:
            run(sys.executable, HERE/lane/"apply_smali.py", smali)
        java(240, "-cp", cp, "com.android.tools.smali.smali.Main", "a", "-a", "28", "-j", "1", smali, "-o", donor)
        classes = temp/"classes"
        classes.mkdir()
        java(170, "-jar", cache/"deps/ecj.jar", "-17", "-nowarn", "-proc:none", "-cp", cp, "-d", classes,
             REV/"v2.6.3-dev.9/OverlayDex9.java")
        plan = temp/"plan.tsv"
        plan.write_text("".join(t+"\treplace\n" for t in sorted(types)))
        java(510, "-cp", str(classes)+os.pathsep+cp, "OverlayDex9", "28", original, donor, plan, patched)
        data = patched.read_bytes()
        require(data[:8] == b"dex\n039\0" and int.from_bytes(data[88:92],"little") <= 65536-8192, "helper dex reserve")
        old = b"\r\nVersion: 2.6.3\r\n"
        manifest = src.read(MANIFEST)
        require(manifest.count(old)==1, "unexpected manifest")
        updates = {HELPER:data, MANIFEST:manifest.replace(old,b"\r\nVersion: "+VERSION.encode()+b"\r\n")}
        require(len(src.namelist()) == len(set(src.namelist())) == 140, "incorrect baseline structure")
        staging = temp/"candidate.mpp"
        with ZipFile(staging, "w") as dest:
            for entry in src.infolist():
                dest.writestr(copy.copy(entry), updates[entry.filename] if entry.filename in updates else src.read(entry), compresslevel=9)
        with ZipFile(staging) as result:
            require(result.namelist()==src.namelist() and result.testzip() is None, "output archive")
            require({n for n in result.namelist() if result.read(n)!=src.read(n)}==updates.keys(), "overlay member scope")
        # No publication. CI/local callers must use the same candidate-byte contract.
        lock = HERE/"candidate.sha256"
        require(digest(staging)==lock.read_text().split()[0], "candidate digest mismatch")
        os.replace(staging, out)
    print("Built",VERSION,digest(out),out.stat().st_size,flush=True)


if __name__=="__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",type=Path,required=True);p.add_argument("--output",type=Path,required=True)
    p.add_argument("--base",type=Path,help="Local hash-checked public v2.6.3 MPP")
    args=p.parse_args()
    cache=args.cache.resolve()
    base=args.base.resolve() if args.base is not None else cache/"official-v263.mpp"
    if args.base is None:
        fetch((base,{"url":OFFICIAL,"sha256":BASE}))
    require(args.output.resolve()!=base, "refusing to overwrite baseline")
    build(base, cache, args.output.resolve())
