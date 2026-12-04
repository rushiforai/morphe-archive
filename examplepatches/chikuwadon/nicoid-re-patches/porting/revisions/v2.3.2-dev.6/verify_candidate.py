#!/usr/bin/env python3
"""Compare dev.6 with the exact dev.3 MPP; only audited host pruning/migration and version may change."""
import importlib.util
import sys
import tempfile
import json
from pathlib import Path
from zipfile import ZipFile
p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
BASE="9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5"
FAMILY="app/nicoid/patches/LegacyGoogleServicesKt"
# Only the reviewed host sources and their compiler-generated classes may change.
PLAN="app/nicoid/patches/LegacyMethod"
PRUNE="app/nicoid/patches/LegacyOkHttpPrune262"
PATCH="app/nicoid/patches/NicoidModPatchKt"
def host_member(name):
    return name in {PLAN+".class",PRUNE+".class"} or any(
        name==family+".class" or name.startswith(family+"$") and name.endswith(".class")
        for family in (FAMILY,PATCH))
def host_type(name):
    return name in {"L"+PLAN+";","L"+PRUNE+";"} or any(
        name=="L"+family+";" or name.startswith("L"+family+"$")
        for family in (FAMILY,PATCH))
def norm(raw):
    return m.JUMBO.sub(rb"\1const-string",raw.encode())
def compare(base,candidate,tools,out):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact reviewed dev.3 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    m.require(cp,"Missing pinned smali tools")
    with ZipFile(base) as a,ZipFile(candidate) as b,tempfile.TemporaryDirectory() as tmp:
        m.require(a.testzip() is None and b.testzip() is None,"MPP CRC failure")
        an,bn=set(a.namelist()),set(b.namelist())
        m.require(len(an)==len(a.namelist()) and len(bn)==len(b.namelist()),"Duplicate ZIP entries")
        m.require(all(host_member(n) for n in an^bn),"Unrelated MPP member inventory changed")
        special={"META-INF/MANIFEST.MF","nicoid/helpers.mpe","classes.dex"}
        for n in sorted(an&bn-special):
            if not host_member(n):
                m.require(a.read(n)==b.read(n),"Unrelated member changed: "+n)
        m.require(b.read("META-INF/MANIFEST.MF")==a.read("META-INF/MANIFEST.MF").replace(
            b"Version: 2.3.2-dev.3\r\n",b"Version: 2.3.2-dev.6\r\n"),"Manifest changed beyond version")
        w=Path(tmp)
        h1=m.disassemble(a.read("nicoid/helpers.mpe"),w/"helpers-old",cp)
        h2=m.disassemble(b.read("nicoid/helpers.mpe"),w/"helpers-new",cp)
        m.require(h1.keys()==h2.keys() and len(h1)==8908,"Helper inventory changed")
        changed=set()
        for n in sorted(h1):
            x,y=norm(h1[n][1]),norm(h2[n][1])
            if x!=y:
                m.require(n in {"Le/e/a/ModernShorts;","Le/e/a/PatchVersion237;"} and
                          x.replace(b"2.3.2-dev.3",b"2.3.2-dev.6")==y,"Unexpected helper change: "+n)
                changed.add(n)
        m.require(len(changed)==2,"Missing helper version updates")
        d1=m.disassemble(a.read("classes.dex"),w/"host-old",cp)
        d2=m.disassemble(b.read("classes.dex"),w/"host-new",cp)
        m.require(all(host_type(n) for n in d1.keys()^d2.keys()),"Unrelated host class inventory changed")
        host_changed=sorted(n for n in d1.keys()&d2.keys() if norm(d1[n][1])!=norm(d2[n][1]))
        m.require(host_changed and all(host_type(n) for n in host_changed),"Unexpected host changes: "+str(host_changed))
        m.require("L"+FAMILY+";" in host_changed and "L"+PRUNE+";" in host_changed and
                  any(n=="L"+PATCH+";" or n.startswith("L"+PATCH+"$") for n in host_changed),
                  "Prune compatibility or early inventory guard missing from host DEX")
        sdk_sha=m.sha(b.read("nicoid/cast-sdk.zip"))
        m.require(sdk_sha=="8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5","Reviewed SDK changed")
    report={"baseline_mpp_sha256":BASE,"candidate_mpp_sha256":m.sha(candidate.read_bytes()),
            "baseline_mpp_bytes":base.stat().st_size,"candidate_mpp_bytes":candidate.stat().st_size,
            "host_classes_changed":host_changed,"host_classes_added":sorted(d2.keys()-d1.keys()),
            "host_classes_removed":sorted(d1.keys()-d2.keys()),"helper_version_changes":sorted(changed),
            "cast_sdk_sha256":sdk_sha,"resources_and_method_delta_unchanged":True,
            "device_verified":False,"stock_apk_verified":False}
    out.write_text(json.dumps(report,indent=2)+"\n")
    print("PASS dev.6 compatibility-only change:",json.dumps(report),flush=True)
if __name__=="__main__":
    if len(sys.argv)!=5:raise SystemExit("Usage: verify_candidate.py BASE CANDIDATE SMALI_TOOLS REPORT")
    compare(*map(Path,sys.argv[1:]))
