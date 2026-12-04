#!/usr/bin/env python3
"""Verify actual integrated R8 candidate against reviewed dev.3."""
import hashlib
import importlib.util
import io
import json
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
mod=importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
require=mod.require
BASE_SHA="9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5"
MANIFEST="META-INF/MANIFEST.MF"
HELPERS="nicoid/helpers.mpe"
SDK="nicoid/cast-sdk.zip"
VERSION={"e/e/a/ModernShorts.smali","e/e/a/PatchVersion237.smali"}

def compare(base,candidate,tools,report,out):
    require(mod.sha(base.read_bytes())==BASE_SHA,"Not the verified dev.3 MPP")
    audit=json.loads(report.read_text())
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    require(cp,"Missing pinned smali tools")
    with ZipFile(base) as a, ZipFile(candidate) as b:
        names=set(a.namelist())
        require(len(names)==len(a.namelist())==len(b.namelist())==87 and names==set(b.namelist()),"MPP inventory differs")
        require(a.testzip() is None and b.testzip() is None,"MPP CRC failure")
        require(b.read(MANIFEST)==a.read(MANIFEST).replace(b"Version: 2.3.2-dev.3\r\n",b"Version: 2.3.2-dev.4\r\n"),"Manifest changed beyond version")
        for name in sorted(names-{MANIFEST,HELPERS,SDK}):
            require(a.read(name)==b.read(name),"Unexpected MPP member change: "+name)
        with tempfile.TemporaryDirectory() as tmp:
            w=Path(tmp)
            dirs=[]
            for label,z in (("old",a),("new",b)):
                dex=w/(label+".dex")
                dex.write_bytes(z.read(HELPERS))
                folder=w/label
                subprocess.run(["java","-Xmx850m","-cp",cp,"org.jf.baksmali.Main","disassemble","--sequential-labels","-a","28","-o",str(folder),str(dex)],check=True)
                dirs.append({p.relative_to(folder).as_posix():p for p in folder.rglob("*.smali")})
            old,new=dirs
            require(old.keys()==new.keys() and len(old)==8908,"Helper inventory changed")
            changed=set()
            for name in sorted(old):
                before=mod.JUMBO.sub(rb"\1const-string",old[name].read_bytes())
                after=mod.JUMBO.sub(rb"\1const-string",new[name].read_bytes())
                if before!=after:
                    require(name in VERSION and before.replace(b"2.3.2-dev.3",b"2.3.2-dev.4")==after,"Unexpected helper change: "+name)
                    changed.add(name)
            require(changed==VERSION,"Missing version changes")
        before,after=a.read(SDK),b.read(SDK)
        require(mod.sha(after)==audit["candidate_sdk_sha256"],"SDK report hash differs")
        require(mod.sha(b.read("nicoid/resources.zip"))==audit["resource_sha256"],"Resource report hash differs")
        removed=set(audit["removed_classes"])
        added=set(audit["added_classes"])
        with ZipFile(io.BytesIO(before)) as old, ZipFile(io.BytesIO(after)) as new:
            require(old.namelist()==new.namelist()==mod.PARTS,"SDK part inventory differs")
            require(old.testzip() is None and new.testzip() is None,"SDK CRC failure")
            require(old.read(mod.PARTS[0])==new.read(mod.PARTS[0]),"Repaired entrypoints changed")
            all_old,all_new=set(),set()
            old_bytes=new_bytes=0
            for name in mod.PARTS:
                x,y=old.read(name),new.read(name)
                ox,ny=mod.dex_inventory(x),mod.dex_inventory(y)
                require(not all_old & ox["names"] and not all_new & ny["names"],"Duplicate SDK class")
                all_old.update(ox["names"]);all_new.update(ny["names"])
                old_bytes+=len(x);new_bytes+=len(y)
                require(not {t.lstrip("[") for t in ny["types"]} & removed,"Removed SDK type remains")
            require(all_old-all_new==removed and all_new-all_old==added,"SDK class delta differs from audited integration")
            require(len(all_old)==audit["baseline_classes"] and len(all_new)==audit["candidate_classes"],"SDK inventory report mismatch")
            require(old_bytes==audit["before_dex_bytes"] and new_bytes==audit["after_dex_bytes"],"SDK DEX size report mismatch")
        if audit["removed_methods"]:
            require(len(after)<len(before),"No actual SDK size reduction")
        else:
            require(before==after,"SDK changed without audited method removal")
    result={"baseline_mpp_sha256":BASE_SHA,"candidate_mpp_sha256":mod.sha(candidate.read_bytes()),
            "baseline_mpp_bytes":base.stat().st_size,"candidate_mpp_bytes":candidate.stat().st_size,
            "helper_classes":8908,"version_only_helper_changes":sorted(VERSION),
            "sdk_classes_before":len(all_old),"sdk_classes_after":len(all_new),
            "sdk_bytes_saved":len(before)-len(after),
            "cast_entrypoint_preserved":True,"device_verified":False}
    out.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.3 cumulative behavior and Cast repair preserved:",json.dumps(result),flush=True)
if __name__=="__main__":
    require(len(sys.argv)==6,"Usage: verify_candidate.py baseline candidate tools cast-report output")
    compare(*map(Path,sys.argv[1:]))
