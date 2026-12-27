#!/usr/bin/env python3
"""Rebuild the private Views candidate from its pinned dev.3 parent; never publishes."""
from __future__ import annotations

import argparse
import copy
import importlib.util
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
REVISIONS = HERE.parent
OLD = REVISIONS / "v2.6.4-dev.3" / "reproduce.py"
PARENT = "800dc7b2afba1991e844eeb8de6a51fc27600a25a2e5aa954b0ffb9c24b7e2b1"
VERSION = "2.6.4-dev.4"
PARENT_VERSION = "2.6.4-dev.3"
LANES = ("controls", "motion")
DISPLAY = "Le/e/a/PatchVersion237;"
HELPER = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"
spec = importlib.util.spec_from_file_location("pinned_dev3_builder", OLD)
previous = importlib.util.module_from_spec(spec)
spec.loader.exec_module(previous)
need, sha, run, java = previous.require, previous.digest, previous.run, previous.java


def descriptors(file, optional=False):
    if optional and not file.exists():
        return set()
    lines = file.read_text(encoding="utf-8").splitlines()
    need(len(lines) == len(set(lines)) and all(re.fullmatch(r"L(?:[A-Za-z0-9_$]+/)+[A-Za-z0-9_$]+;", x) for x in lines), "invalid class scope: " + str(file.name))
    return set(lines)


def smali_path(root, typ):
    return root / (typ[1:-1] + ".smali")


def inventory(root):
    return {"L" + p.relative_to(root).as_posix()[:-6] + ";" for p in root.rglob("*.smali")}


def verified_parent(cache):
    base = cache / "verified-2.6.4-dev.3.mpp"
    if base.is_file() and sha(base) == PARENT:
        return base
    cache.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as tmp:
        fresh = Path(tmp) / "parent.mpp"
        run(sys.executable, "-B", OLD, "--cache", cache, "--output", fresh)
        need(sha(fresh) == PARENT, "parent reproduction mismatch")
        os.replace(fresh, base)
    return base


def assemble(base, cache, temp, dest):
    need(sha(base) == PARENT, "unrecognized dev.3 parent bytes")
    pins = json.loads((REVISIONS / "v2.6.3-dev.4/inputs.json").read_text())
    pins = {k:v for k,v in pins.items() if k.startswith("new/") or k == "deps/ecj.jar"}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(previous.fetch, [(cache/k,v) for k,v in pins.items()]))
    cp = os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    scopes, owners = {}, {DISPLAY}
    existing, added = {DISPLAY}, set()
    for lane in LANES:
        repl = descriptors(HERE/lane/"types.txt")
        extra = descriptors(HERE/lane/"additions.txt", optional=True)
        need((repl or extra) and not repl & extra and not owners & (repl | extra), "empty or overlapping lane: "+lane)
        existing |= repl
        added |= extra
        owners |= repl | extra
        scopes[lane] = repl, extra
    with ZipFile(base) as src:
        need(len(src.namelist()) == len(set(src.namelist())) == 140 and src.testzip() is None, "parent ZIP structure")
        original, extracted, merged = temp/"before.dex", temp/"before", temp/"donor"
        original.write_bytes(src.read(HELPER))
        java(260, "-cp", cp, "com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(existing)),original,"-o",extracted)
        need(inventory(extracted)==existing, "missing approved input class")
        for lane,(repl,extra) in scopes.items():
            workspace=temp/lane
            workspace.mkdir()
            for typ in repl:
                target=smali_path(workspace,typ)
                target.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(smali_path(extracted,typ),target)
            run(sys.executable, "-B", HERE/lane/"apply_smali.py", workspace)
            need(inventory(workspace)==(repl | extra), "lane changed its declared inventory: "+lane)
            for typ in sorted(repl|extra):
                changed = smali_path(workspace,typ)
                if typ in repl:
                    need(sha(changed)!=sha(smali_path(extracted,typ)), "unmodified declared type: "+typ)
                out=smali_path(merged,typ)
                out.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(changed,out)
        display = smali_path(extracted,DISPLAY).read_text()
        old_literal = '"'+PARENT_VERSION+'"'
        need(display.count(old_literal)==1, "unexpected parent version field")
        display_file=smali_path(merged,DISPLAY)
        display_file.parent.mkdir(parents=True,exist_ok=True)
        display_file.write_text(display.replace(old_literal,'"'+VERSION+'"'))
        donor, final, classes = temp/"donor.dex", temp/"after.dex", temp/"classes"
        java(280,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",merged,"-o",donor)
        classes.mkdir()
        java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",classes,REVISIONS/"v2.6.3-dev.9/OverlayDex9.java")
        plan=temp/"types.tsv"
        plan.write_text("".join(t+"\t"+("add" if t in added else "replace")+"\n" for t in sorted(owners)))
        java(530,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9", "28", original, donor, plan, final)
        helper=final.read_bytes()
        need(helper[:8]==b"dex\n039\0" and int.from_bytes(helper[88:92],"little")<=65536-8192, "helper DEX reserve")
        manifest=src.read(MANIFEST)
        old=b"\r\nVersion: "+PARENT_VERSION.encode()+b"\r\n"
        need(manifest.count(old)==1, "parent manifest version")
        changed={MANIFEST:manifest.replace(old,b"\r\nVersion: "+VERSION.encode()+b"\r\n"),HELPER:helper}
        # A valid old compiled loader rejects even one additional application class.
        # Keep its exact inventory checks in BOTH Manager/DEX and Desktop/JVM.
        gate_out=temp/"loader"
        gate_out.mkdir()
        run(sys.executable, "-B", HERE/"gate/apply.py", base, cache, gate_out)
        gate_scope={"classes.dex", "app/nicoid/patches/LegacyOkHttpPrune262.class"}
        need({p.relative_to(gate_out).as_posix() for p in gate_out.rglob("*") if p.is_file()} == gate_scope, "unexpected loader outputs")
        for member in sorted(gate_scope):
            value=(gate_out / member).read_bytes()
            need(value != src.read(member), "unmodified required loader " + member)
            changed[member]=value
        need(changed["classes.dex"][:8]==b"dex\n038\0","Manager root must remain API26 DEX038")
        with ZipFile(dest,"w") as result:
            for ent in src.infolist():
                result.writestr(copy.copy(ent), changed[ent.filename] if ent.filename in changed else src.read(ent), compresslevel=9)
        with ZipFile(dest) as result:
            need(result.namelist()==src.namelist() and result.testzip() is None, "candidate ZIP structure")
            need({n for n in result.namelist() if result.read(n)!=src.read(n)}==set(changed), "unexpected candidate members")


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",required=True,type=Path)
    p.add_argument("--output",required=True,type=Path)
    p.add_argument("--base",type=Path,help="optional verified dev.3 MPP")
    a=p.parse_args()
    cache,out=a.cache.resolve(),a.output.resolve()
    base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out, "refusing to overwrite parent")
    out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as directory:
        tmp=Path(directory); candidate=tmp/"candidate.mpp"
        assemble(base,cache,tmp,candidate)
        digest=sha(candidate)
        need(digest==(HERE/"candidate.sha256").read_text().split()[0], "candidate digest mismatch")
        os.replace(candidate,out)
    print("Built",VERSION,digest,out.stat().st_size,flush=True)

if __name__=="__main__":
    main()
