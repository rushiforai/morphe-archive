#!/usr/bin/env python3
"""Verify only the reviewed SDK local metadata and two version strings differ from dev.6."""
import json
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile
import optimize_locals as opt

m=opt.m
def verify(base,candidate,tools,report_path,out):
    m.require(m.sha(base.read_bytes())==opt.BASE,"Wrong dev.6 base")
    report=json.loads(report_path.read_text())
    m.require(report["baseline_mpp_sha256"]==opt.BASE and report["improved"],"No verified SDK improvement")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    m.require(cp,"Missing pinned tools")
    with ZipFile(base) as a,ZipFile(candidate) as b,tempfile.TemporaryDirectory() as tmp:
        m.require(a.testzip() is None and b.testzip() is None,"MPP CRC failure")
        names=set(a.namelist())
        m.require(names==set(b.namelist()) and len(names)==len(a.namelist())==len(b.namelist()),"MPP inventory changed")
        special={"META-INF/MANIFEST.MF","nicoid/helpers.mpe","nicoid/cast-sdk.zip"}
        for n in names-special:
            m.require(a.read(n)==b.read(n),"Unrelated MPP member changed: "+n)
        m.require(b.read("META-INF/MANIFEST.MF")==a.read("META-INF/MANIFEST.MF").replace(
            b"Version: 2.3.2-dev.6\r\n",b"Version: 2.3.2-dev.7\r\n"),"Manifest changed beyond version")
        w=Path(tmp)
        x=m.disassemble(a.read("nicoid/helpers.mpe"),w/"helpers-old",cp)
        y=m.disassemble(b.read("nicoid/helpers.mpe"),w/"helpers-new",cp)
        m.require(x.keys()==y.keys() and len(x)==8908,"Helper inventory changed")
        version_changes=set()
        for n in x:
            old,new=opt.norm(x[n][1]),opt.norm(y[n][1])
            if old!=new:
                m.require(n in {"Le/e/a/ModernShorts;","Le/e/a/PatchVersion237;"} and
                          old.replace(b"2.3.2-dev.6",b"2.3.2-dev.7")==new,"Unexpected helper change: "+n)
                version_changes.add(n)
        m.require(len(version_changes)==2,"Missing helper version changes")
        sdk1,sdk2=a.read("nicoid/cast-sdk.zip"),b.read("nicoid/cast-sdk.zip")
        m.require(m.sha(sdk1)==opt.SDK and m.sha(sdk2)==report["candidate_sdk_sha256"],"SDK digest mismatch")
        m.require(len(sdk2)<len(sdk1),"No actual SDK ZIP saving")
        parts1,parts2=opt.unpack(sdk1),opt.unpack(sdk2)
        m.require(parts1[m.PARTS[0]]==parts2[m.PARTS[0]],"Entrypoints changed")
        count=0
        for n in m.PARTS[1:]:
            if parts1[n]!=parts2[n]:
                checked=opt.check_part(parts1[n],parts2[n],w/("verify-"+n.removesuffix(".dex")),cp)
                m.require(checked["removed_local_directives"]==report["parts"][n]["removed_local_directives"],"Audit differs")
                count+=checked["removed_local_directives"]
        m.require(count==report["removed_local_directives"] and count>0,"No verified local record removal")
    before,after=base.stat().st_size,candidate.stat().st_size
    result={"baseline_mpp_sha256":opt.BASE,"candidate_mpp_sha256":m.sha(candidate.read_bytes()),
            "baseline_mpp_bytes":before,"candidate_mpp_bytes":after,"mpp_bytes_saved":before-after,
            "candidate_sdk_sha256":report["candidate_sdk_sha256"],"removed_local_directives":count,
            "unchanged_host_resources_method_delta":True,"device_verified":False,"apk_size_verified":False,
            "deliverable":after<before}
    out.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.7 exact compatibility baseline verification:",json.dumps(result),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=6:raise SystemExit("Usage: verify_candidate.py DEV6_MPP CANDIDATE SMALI_TOOLS AUDIT REPORT")
    verify(*map(Path,sys.argv[1:]))
