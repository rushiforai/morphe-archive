#!/usr/bin/env python3
"""Promote the exact device-tested dev.8 bundle; verify all non-version content."""
import copy
import importlib.util
import json
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast",p)
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
BASE="9456572afe84057591c46eed60e39f595194db0787579cce07725ceafcec679e"
OLD="2.3.2-dev.8"
NEW="2.3.2"
VERSIONS={"Le/e/a/ModernShorts;","Le/e/a/PatchVersion237;"}
HELPERS="nicoid/helpers.mpe"
MANIFEST="META-INF/MANIFEST.MF"

def norm(raw):
    return m.JUMBO.sub(rb"\1const-string",raw.encode())

def promote(base,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact approved dev.8 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    m.require(cp,"Missing pinned smali tools")
    with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as a:
        w=Path(tmp)
        names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline archive")
        original=m.disassemble(a.read(HELPERS),w/"before",cp)
        m.require(len(original)==8908 and VERSIONS<=original.keys(),"Unexpected helper inventory")
        changed=set()
        expected={}
        for name,(path,raw) in original.items():
            if OLD in raw:
                m.require(name in VERSIONS,"Unexpected version string in "+name)
                updated=raw.replace(OLD,NEW)
                path.write_text(updated,encoding="utf-8")
                expected[name]=updated
                changed.add(name)
            else:expected[name]=raw
        m.require(changed==VERSIONS,"Missing version marker")
        dest=w/"stable.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28",
                        "-o",str(dest),str(w/"before")],check=True)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(original.keys()==emitted.keys(),"Helper class inventory changed")
        for name,(_,actual) in emitted.items():
            m.require(norm(actual)==norm(expected[name]),"Unexpected helper change: "+name)
        manifest=a.read(MANIFEST)
        old_version=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(old_version)==1,"Unexpected manifest")
        updates={HELPERS:dest.read_bytes(),MANIFEST:manifest.replace(old_version,("Version: "+NEW+"\r\n").encode())}
        m.require(OLD.encode() not in updates[HELPERS],"Development version leaked")
        with ZipFile(out,"x") as z:
            for info in a.infolist():
                name=info.filename
                z.writestr(copy.copy(info),updates.get(name,a.read(name)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"Candidate archive differs")
            for name in names:
                m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP change: "+name)
        result={"baseline_version":OLD,"baseline_sha256":BASE,"candidate_version":NEW,
                "candidate_sha256":m.sha(out.read_bytes()),"candidate_bytes":out.stat().st_size,
                "identical_members":len(names)-2,"helper_classes":len(original),"version_only_classes":sorted(changed),
                "device_tested_baseline":True,"stable_device_retested":False}
    report.write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8")
    print("PASS exact dev.8 to stable version-only comparison:",json.dumps(result),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=5:raise SystemExit("Usage: promote.py DEV8_MPP SMALI_TOOLS STABLE_MPP REPORT")
    promote(*map(Path,sys.argv[1:]))
