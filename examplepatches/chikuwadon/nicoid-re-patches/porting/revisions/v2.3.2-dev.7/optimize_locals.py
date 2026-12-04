#!/usr/bin/env python3
"""Remove only relocated SDK local-variable debug records, retaining lines and executable code."""
import importlib.util
import io
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
BASE="e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188"
SDK="8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5"
# Only method-local debug directives emitted by baksmali. Do not remove .line,
# .param, .source, .prologue, .epilogue, annotations, labels, or instructions.
LOCAL=re.compile(r"(?m)^[ \t]+\.(?:local|end[ \t]+local|restart[ \t]+local)[ \t]+[vp][0-9]+(?=[ \t,]|$)[^\n]*(?:\n|$)")
METHOD=re.compile(r"(?ms)^\.method [^\n]+\n.*?^\.end method(?:\n|$)")

def strip_local(raw):
    count=0
    def method(match):
        nonlocal count
        text,n=LOCAL.subn("",match[0])
        count+=n
        return text
    return METHOD.sub(method,raw),count

def norm(raw):
    # Empty formatting lines may change when debug records are no longer
    # emitted. No normalization of actual instruction operands or line records.
    raw=m.JUMBO.sub(rb"\1const-string",raw.encode("utf-8"))
    return b"\n".join(line for line in raw.splitlines() if line.strip())

def package(parts):
    out=io.BytesIO()
    with ZipFile(out,"w") as z:
        for n in m.PARTS:
            item=ZipInfo(n,(2026,12,2,0,0,0))
            item.compress_type=ZIP_DEFLATED
            item.external_attr=0o100644<<16
            z.writestr(item,parts[n],compresslevel=9)
    return out.getvalue()

def unpack(raw):
    with ZipFile(io.BytesIO(raw)) as z:
        m.require(z.namelist()==m.PARTS and z.testzip() is None,"Invalid Cast SDK archive")
        return {n:z.read(n) for n in m.PARTS}

def check_part(before,after,work,cp):
    work.mkdir(parents=True,exist_ok=False)
    original=m.disassemble(before,work/"old",cp)
    emitted=m.disassemble(after,work/"new",cp)
    m.require(original.keys()==emitted.keys(),"SDK class inventory changed")
    changed=[]
    count=0
    for name,(_,raw) in original.items():
        actual=emitted[name][1]
        if not name.startswith(m.VENDOR):
            m.require(norm(raw)==norm(actual),"Unrelocated SDK class changed: "+name)
            continue
        if norm(raw)==norm(actual):
            continue
        expected,n=strip_local(raw)
        m.require(n>0 and norm(expected)==norm(actual),"Unexpected code/debug change: "+name)
        count+=n
        changed.append(name)
    m.require(count>0,"Reassembled DEX has no verified local-record change")
    # Class definitions and all runtime metadata are also checked by the full
    # smali comparison above. Preserve instruction/member/annotation semantics.
    return {"removed_local_directives":count,"changed_classes":sorted(changed)}

def optimize(base,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact device-reviewed dev.6 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    m.require(cp,"Missing pinned smali tools")
    with ZipFile(base) as z:
        m.require(z.testzip() is None,"Baseline MPP CRC failure")
        initial=z.read("nicoid/cast-sdk.zip")
    m.require(m.sha(initial)==SDK,"Unexpected baseline SDK")
    parts=unpack(initial)
    result=dict(parts)
    rows={}
    with tempfile.TemporaryDirectory() as tmp:
        w=Path(tmp)
        for n in m.PARTS[1:]:
            root=w/n.removesuffix(".dex")
            original=m.disassemble(parts[n],root,cp)
            count=0
            for name,(path,raw) in original.items():
                if name.startswith(m.VENDOR):
                    changed,removed=strip_local(raw)
                    if removed:
                        path.write_text(changed,encoding="utf-8")
                        count+=removed
            row={"eligible_local_directives":count,"before_bytes":len(parts[n]),
                 "after_bytes":len(parts[n]),"removed_local_directives":0,"changed_classes":[]}
            if count:
                target=w/("candidate-"+n)
                subprocess.run(["java","-Xmx1000m","-cp",cp,"org.jf.smali.Main","assemble",
                                "-a","28","-j","1","-o",str(target),str(root)],check=True)
                data=target.read_bytes()
                checked=check_part(parts[n],data,w/("verify-"+n.removesuffix(".dex")),cp)
                m.require(checked["removed_local_directives"]==count,"Debug-local audit count differs")
                trial=dict(result);trial[n]=data
                if len(data)<len(parts[n]) and len(package(trial))<len(package(result)):
                    result=trial
                    row.update(checked)
                    row["after_bytes"]=len(data)
                else:
                    row["decision"]="No raw and compressed improvement; retain original DEX"
            rows[n]=row
    final=package(result) if result!=parts else initial
    if len(final)>=len(initial):
        final=initial
        result=dict(parts)
        for n,row in rows.items():
            row.update({"after_bytes":len(parts[n]),"removed_local_directives":0,"changed_classes":[]})
    m.require(unpack(final)==result and result[m.PARTS[0]]==parts[m.PARTS[0]],"Entry point or SDK ZIP mismatch")
    before_count=sum(len(m.dex_inventory(x)["names"]) for x in parts.values())
    after_count=sum(len(m.dex_inventory(x)["names"]) for x in result.values())
    m.require(before_count==after_count,"Total SDK class count differs")
    out.write_bytes(final)
    stats={"baseline_mpp_sha256":BASE,"baseline_sdk_sha256":SDK,"candidate_sdk_sha256":m.sha(final),
           "baseline_sdk_bytes":len(initial),"candidate_sdk_bytes":len(final),
           "baseline_dex_bytes":sum(map(len,parts.values())),"candidate_dex_bytes":sum(map(len,result.values())),
           "sdk_classes":before_count,"parts":rows,"entrypoints_unchanged":True,
           "removed_local_directives":sum(x["removed_local_directives"] for x in rows.values()),
           "improved":len(final)<len(initial),"apk_size_verified":False,"device_verified":False}
    report.write_text(json.dumps(stats,indent=2)+"\n")
    print("Cast debug-local audit:",json.dumps({k:v for k,v in stats.items() if k!="parts"}),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=5:raise SystemExit("Usage: optimize_locals.py DEV6_MPP SMALI_TOOLS SDK_ZIP REPORT")
    optimize(*map(Path,sys.argv[1:]))
