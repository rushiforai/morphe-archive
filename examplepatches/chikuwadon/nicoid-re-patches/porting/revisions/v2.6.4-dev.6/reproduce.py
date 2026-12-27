#!/usr/bin/env python3
"""Byte-pinned private backup and WebView candidate from the reviewed dev.5 parent; never publishes."""
from __future__ import annotations

import argparse
import copy
import importlib.util
import json
import os
from pathlib import Path
import shutil
import sys
import tempfile
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
REVISIONS = HERE.parent
OLD = REVISIONS/'v2.6.4-dev.5/reproduce.py'
PARENT = "fa4c6717d4cfacb886ba06e43d6856cfb0d165a23b6b7bf6481c5b7947e03f19"
VERSION = "2.6.4-dev.6"
PARENT_VERSION = "2.6.4-dev.5"
DISPLAY = "Le/e/a/PatchVersion237;"
BACKUP = {"Le/e/a/BackupExport262;", "Le/e/a/BackupExport262$5;", "Le/e/a/PlaylistBackup213;", "Le/e/a/SettingsBackup$Picker;"}
HELPER = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"
spec = importlib.util.spec_from_file_location("pinned_dev5_builder", OLD)
old = importlib.util.module_from_spec(spec)
spec.loader.exec_module(old)
need, sha, run, java = old.need, old.sha, old.run, old.java


def verified_parent(cache):
    base = cache/"verified-2.6.4-dev.5.mpp"
    if base.is_file() and sha(base)==PARENT:
        return base
    cache.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as d:
        fresh=Path(d)/"parent.mpp"
        run(sys.executable,"-B",OLD,"--cache",cache,"--output",fresh)
        need(sha(fresh)==PARENT,"parent reproduction mismatch")
        os.replace(fresh,base)
    return base


def assemble(base,cache,temp,dest):
    need(sha(base)==PARENT,"wrong dev.5 parent")
    pins=json.loads((REVISIONS/"v2.6.3-dev.4/inputs.json").read_text())
    pins={k:v for k,v in pins.items() if k.startswith("new/") or k=="deps/ecj.jar"}
    from concurrent.futures import ThreadPoolExecutor
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(old.old.previous.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    types={DISPLAY}|BACKUP
    need(old.old.descriptors(HERE/"backup/types.txt")==BACKUP,"unexpected backup scope")
    with ZipFile(base) as src:
        need(len(src.namelist())==len(set(src.namelist()))==140 and src.testzip() is None,"parent ZIP structure")
        original,tree=temp/"before.dex",temp/"tree"
        original.write_bytes(src.read(HELPER))
        java(260,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(types)),original,"-o",tree)
        need(old.old.inventory(tree)==types,"missing approved class")
        before={t:sha(old.old.smali_path(tree,t)) for t in BACKUP}
        run(sys.executable,"-B",HERE/"backup/apply_smali.py",tree)
        need(old.old.inventory(tree)==types and all(sha(old.old.smali_path(tree,t))!=before[t] for t in BACKUP),"unexpected backup diff")
        display=old.old.smali_path(tree,DISPLAY)
        text=display.read_text()
        literal='"'+PARENT_VERSION+'"'
        need(text.count(literal)==1,"unexpected parent version")
        display.write_text(text.replace(literal,'"'+VERSION+'"'))
        donor,final,classes=temp/"donor.dex",temp/"after.dex",temp/"classes"
        java(280,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",tree,"-o",donor)
        classes.mkdir()
        java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",classes,REVISIONS/"v2.6.3-dev.9/OverlayDex9.java")
        plan=temp/"types.tsv"
        plan.write_text("".join(t+"\treplace\n" for t in sorted(types)))
        java(530,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","28",original,donor,plan,final)
        helper=final.read_bytes()
        need(helper[:8]==b"dex\n039\0" and int.from_bytes(helper[88:92],"little")<=65536-8192,"helper DEX reserve")
        manifest=src.read(MANIFEST)
        literal=b"\r\nVersion: "+PARENT_VERSION.encode()+b"\r\n"
        need(manifest.count(literal)==1,"parent manifest version")
        changed={MANIFEST:manifest.replace(literal,b"\r\nVersion: "+VERSION.encode()+b"\r\n"),HELPER:helper}
        # Material/loader lane owns exactly its three locked members.
        web_out=temp/"webview"
        web_out.mkdir()
        run(sys.executable,"-B",HERE/"webview/apply.py",base,cache,web_out)
        web_members={"nicoid/material-slider.mpe","classes.dex","app/nicoid/patches/MaterialPilotExtension.class"}
        need({p.relative_to(web_out).as_posix() for p in web_out.rglob("*") if p.is_file()}==web_members,"unexpected WebView lane output")
        for member in sorted(web_members):
            payload=(web_out/member).read_bytes()
            need(payload!=src.read(member),"unmodified WebView member "+member)
            changed[member]=payload
        need(changed["classes.dex"][:8]==b"dex\n038\0","Manager root DEX format")
        need(changed["nicoid/material-slider.mpe"][:8]==src.read("nicoid/material-slider.mpe")[:8],"material DEX format")
        with ZipFile(dest,"w") as result:
            for ent in src.infolist():
                result.writestr(copy.copy(ent),changed.get(ent.filename,src.read(ent)),compresslevel=9)
        with ZipFile(dest) as result:
            need(result.namelist()==src.namelist() and result.testzip() is None,"candidate ZIP structure")
            need({n for n in result.namelist() if result.read(n)!=src.read(n)}==set(changed),"unexpected member diff")


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",required=True,type=Path)
    p.add_argument("--output",required=True,type=Path)
    p.add_argument("--base",type=Path,help="optional verified dev.5 MPP")
    a=p.parse_args()
    cache,out=a.cache.resolve(),a.output.resolve()
    base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out,"refusing to overwrite parent")
    out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        tmp=Path(d); candidate=tmp/"candidate.mpp"
        assemble(base,cache,tmp,candidate)
        digest=sha(candidate)
        need(digest==(HERE/"candidate.sha256").read_text().split()[0],"candidate digest mismatch")
        os.replace(candidate,out)
    print("Built",VERSION,digest,out.stat().st_size,flush=True)

if __name__=="__main__":
    main()
