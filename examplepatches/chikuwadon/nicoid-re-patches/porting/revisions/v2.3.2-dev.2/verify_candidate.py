#!/usr/bin/env python3
"""Confirm v2.3.2-dev.1 behavior is retained and audit the actual SDK output."""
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
BASE_SHA="12f07bf23aed3ee17cbc01f1112e913e5f24fd6b88708e8b2c45b74b2ab57f2a"
MANIFEST="META-INF/MANIFEST.MF"
HELPERS="nicoid/helpers.mpe"
SDK="nicoid/cast-sdk.zip"
VERSION={"e/e/a/ModernShorts.smali","e/e/a/PatchVersion237.smali"}

def compare(base,candidate,tools,report,out):
    require(mod.sha(base.read_bytes())==BASE_SHA,"Not the verified dev.1 MPP")
    audit=json.loads(report.read_text())
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    require(cp,"Missing pinned smali tools")
    with ZipFile(base) as a, ZipFile(candidate) as b:
        names=set(a.namelist())
        require(len(names)==len(a.namelist())==len(b.namelist())==87 and names==set(b.namelist()),"MPP inventory differs")
        require(a.testzip() is None and b.testzip() is None,"MPP CRC failure")
        require(b.read(MANIFEST)==a.read(MANIFEST).replace(b"Version: 2.3.2-dev.1\r\n",b"Version: 2.3.2-dev.2\r\n"),"Manifest changed beyond version")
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
                    require(name in VERSION and before.replace(b"2.3.2-dev.1",b"2.3.2-dev.2")==after,"Unexpected helper change: "+name)
                    changed.add(name)
            require(changed==VERSION,"Missing version changes")
        before,after=a.read(SDK),b.read(SDK)
        require(mod.sha(before)==audit["baseline_sdk_sha256"] and mod.sha(after)==audit["candidate_sdk_sha256"],"SDK report hashes differ")
        removed=set(audit["removed_classes"])
        with ZipFile(io.BytesIO(before)) as old, ZipFile(io.BytesIO(after)) as new:
            require(old.namelist()==new.namelist()==mod.PARTS,"SDK part inventory differs")
            require(old.testzip() is None and new.testzip() is None,"SDK CRC failure")
            require(old.read(mod.PARTS[0])==new.read(mod.PARTS[0]),"Repaired entrypoints changed")
            all_old,all_new=set(),set()
            for name in mod.PARTS:
                x,y=old.read(name),new.read(name)
                require(mod.sha(x)==audit["part_sha256_before"][name] and mod.sha(y)==audit["part_sha256_after"][name],"SDK part hash mismatch")
                ox,ny=mod.dex_inventory(x),mod.dex_inventory(y)
                require(not all_old & ox["names"] and not all_new & ny["names"],"Duplicate SDK class")
                all_old.update(ox["names"]);all_new.update(ny["names"])
                require(not {t.lstrip("[") for t in ny["types"]} & removed,"Removed SDK type remains")
            require(all_old-all_new==removed and not all_new-all_old,"SDK class removal mismatch")
            require(len(all_old)==audit["before_classes"] and len(all_new)==audit["after_classes"],"SDK inventory report mismatch")
        require(len(before)-len(after)==audit["bytes_saved"]>=0,"SDK size increased")
        if not removed:
            require(before==after,"SDK changed without any removal")
    result={"baseline_mpp_sha256":BASE_SHA,"candidate_mpp_sha256":mod.sha(candidate.read_bytes()),
            "baseline_mpp_bytes":base.stat().st_size,"candidate_mpp_bytes":candidate.stat().st_size,
            "helper_classes":8908,"version_only_helper_changes":sorted(VERSION),
            "sdk_classes_removed":len(removed),"sdk_bytes_saved":audit["bytes_saved"],
            "cast_entrypoint_preserved":True,"device_verified":False}
    out.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.1 cumulative behavior and Cast repair preserved:",json.dumps(result),flush=True)
if __name__=="__main__":
    require(len(sys.argv)==6,"Usage: verify_candidate.py baseline candidate tools cast-report output")
    compare(*map(Path,sys.argv[1:]))
