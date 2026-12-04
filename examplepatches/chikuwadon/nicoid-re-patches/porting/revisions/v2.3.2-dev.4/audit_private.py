#!/usr/bin/env python3
"""Audit relocated class counterparts; prune only provably unreferenced private synthetic methods."""
import collections
import importlib.util
import io
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
BASE_SHA="9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5"
VENDOR=m.VENDOR
METHOD=re.compile(r"(?ms)^\.method ([^\n]+)\n.*?^\.end method(?:\n|$)")
TOKEN=re.compile(r"[A-Za-z0-9_$-]+")
# Do not touch native, reflective/dynamic entry points, constructors, named
# APIs, public/protected members, or any method without compiler provenance.
CANDIDATE=re.compile(r"(?:lambda\$[A-Za-z0-9_$-]+|[A-Za-z0-9_$-]+\$lambda\$[A-Za-z0-9_$-]+)")
def definitions(raw):
    for match in METHOD.finditer(raw):
        decl=match[1].split()
        if not decl:continue
        sig=decl[-1]
        if "(" not in sig:continue
        yield match,sig.split("(",1)[0],set(decl[:-1])
def candidate_methods(classes):
    out=[]
    for owner,raw in classes.items():
        if not owner.startswith(VENDOR):
            continue
        if re.search(r"(?m)^\.class\b[^\n]*\b(?:annotation|enum)\b|^\.method\b[^\n]*\bnative\b",raw):
            continue
        for match,name,flags in definitions(raw):
            if ({"private","static","synthetic"}<=flags and
                not flags&{"native","abstract","constructor","synchronized","declared-synchronized"} and
                CANDIDATE.fullmatch(name) and ".annotation " not in match[0]):
                out.append((owner,name,match[0]))
    return out

def select(classes,external,resources):
    candidates=candidate_methods(classes)
    names={n for _,n,_ in candidates}
    counts=collections.Counter()
    # Count any occurrence of the candidate name, not just invoke instructions.
    # This catches method handles, annotations, literal reflection names, and
    # references in other methods, even if they do not use the same descriptor.
    for raw in [*classes.values(),*external.values()]:
        for match in TOKEN.finditer(raw):
            if match[0] in names:counts[match[0]]+=1
    # Also exclude substring matches (names in reflection/metadata strings).
    blocked=set()
    if names:
        pattern=re.compile("|".join(re.escape(n) for n in sorted(names,key=lambda n:(-len(n),n))))
        for name in sorted(names):
            if counts[name]!=1:blocked.add(name)
        for raw in resources:
            for enc,blob in (("utf-8",raw),("utf-16le",raw),("utf-16le",raw[1:])):
                blocked.update(x[0] for x in pattern.finditer(blob.decode(enc,errors="ignore")))
        # A name must occur only in its own definition, including substring
        # occurrences in other definitions or strings. Use a bounded literal
        # search for the remaining few candidates.
        for owner,name,block in candidates:
            if name in blocked:continue
            if block.count(name)!=1 or any(name in text for k,text in classes.items() if k!=owner) or name in classes[owner].replace(block,"",1) or any(name in text for text in external.values()):
                blocked.add(name)
    return candidates,[(o,n,b) for o,n,b in candidates if n not in blocked]

def counterpart_inventory(classes,external):
    out=[]
    for n,text in sorted(classes.items()):
        if not n.startswith(VENDOR):continue
        old="L"+n[len(VENDOR):]
        if old not in external:continue
        # Compare code after reversing only the known namespace prefix;
        # differences in access, field values or instructions remain differences.
        normalized=text.replace(VENDOR,"L").replace("app.nicoid.castvendor.","")
        a=m.JUMBO.sub(rb"\1const-string",normalized.encode())
        b=m.JUMBO.sub(rb"\1const-string",external[old].encode())
        out.append({"cast":n,"app":old,"normalized_smali_equal":a==b,"cast_sha256":m.sha(a),"app_sha256":m.sha(b)})
    return out

def audit(base,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE_SHA,"Not exact reviewed dev.3 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    m.require(cp,"Missing pinned smali tools")
    with ZipFile(base) as z:
        sdk=z.read("nicoid/cast-sdk.zip")
        resources=z.read("nicoid/resources.zip")
        others={n:z.read(n) for n in ("nicoid/helpers.mpe","nicoid/method-delta.dex")}
    with ZipFile(io.BytesIO(sdk)) as z:
        m.require(z.namelist()==m.PARTS and z.testzip() is None,"Invalid SDK")
        parts={n:z.read(n) for n in m.PARTS}
    with ZipFile(io.BytesIO(resources)) as z:
        resource_data=[n.encode() for n in z.namelist()]+[z.read(n) for n in z.namelist()]
    with tempfile.TemporaryDirectory() as tmp:
        w=Path(tmp)
        classes={};paths={};owners={};external={}
        for n,data in parts.items():
            items=m.disassemble(data,w/n.removesuffix(".dex"),cp)
            if n==m.PARTS[0]:
                external.update({k:v[1] for k,v in items.items()})
                continue
            m.require(not classes.keys()&items.keys(),"Duplicate SDK class")
            classes.update({k:v[1] for k,v in items.items()})
            paths.update({k:v[0] for k,v in items.items()})
            owners.update({k:n for k in items})
        for n,data in others.items():
            items=m.disassemble(data,w/Path(n).name,cp)
            # Helper and method-delta may contain the same class; retain both
            # for reference counting, and use full helper for code comparison.
            for k,v in items.items():
                if k in external:external[n+":"+k]=v[1]
                else:external[k]=v[1]
        overlaps=counterpart_inventory(classes,external)
        eligible,removed=select(classes,external,resource_data)
        expected=dict(classes)
        for owner,name,block in removed:
            m.require(expected[owner].count(block)==1,"Ambiguous method body")
            expected[owner]=expected[owner].replace(block,"",1)
        result=dict(parts)
        for owner in {o for o,_,_ in removed}:
            paths[owner].write_text(expected[owner],encoding="utf-8")
        for n in sorted({owners[o] for o,_,_ in removed}):
            target=w/("pruned-"+n)
            subprocess.run(["java","-Xmx1000m","-cp",cp,"org.jf.smali.Main","assemble","-a","28","-j","1","-o",str(target),str(w/n.removesuffix(".dex"))],check=True)
            result[n]=target.read_bytes()
            emitted=m.disassemble(result[n],w/("verify-"+n.removesuffix(".dex")),cp)
            exp={k for k in classes if owners[k]==n}
            m.require(emitted.keys()==exp,"Class inventory changed")
            for k in exp:
                a=m.JUMBO.sub(rb"\1const-string",expected[k].encode())
                b=m.JUMBO.sub(rb"\1const-string",emitted[k][1].encode())
                m.require(a==b,"Unexpected retained code change: "+k)
        if removed:
            removed_names={name for _,name,_ in removed}
            for data in [*result.values(),*others.values()]:
                info=m.dex_inventory(data)
                m.require(not removed_names&set(info["strings"]),"Removed method name remains in DEX")
            buf=io.BytesIO()
            with ZipFile(buf,"w") as z:
                for n in m.PARTS:
                    item=ZipInfo(n,(2026,12,2,0,0,0))
                    item.compress_type=ZIP_DEFLATED
                    item.external_attr=0o100644<<16
                    z.writestr(item,result[n],compresslevel=9)
            new=buf.getvalue()
            if len(new)>=len(sdk):
                # A byte-level reduction is not guaranteed to compress smaller.
                result=dict(parts);removed=[];new=sdk
        else:new=sdk
        out.write_bytes(new)
        names_before=set().union(*(m.dex_inventory(v)["names"] for v in parts.values()))
        names_after=set().union(*(m.dex_inventory(v)["names"] for v in result.values()))
        m.require(names_before==names_after and parts[m.PARTS[0]]==result[m.PARTS[0]],"SDK API inventory changed")
        stats={"mode":"private synthetic method audit; no cross-namespace class merging",
               "baseline_mpp_sha256":BASE_SHA,"candidate_sdk_sha256":m.sha(new),"resource_sha256":m.sha(resources),
               "baseline_classes":len(names_before),"candidate_classes":len(names_after),
               "removed_classes":[],"added_classes":[],"eligible_methods":len(eligible),
               "removed_methods":[{"owner":o,"name":n} for o,n,_ in removed],
               "before_dex_bytes":sum(map(len,parts.values())),"after_dex_bytes":sum(map(len,result.values())),
               "before_sdk_zip_bytes":len(sdk),"after_sdk_zip_bytes":len(new),
               "relocated_counterparts":len(overlaps),"normalized_smali_equal":sum(x["normalized_smali_equal"] for x in overlaps),
               "counterpart_inventory":overlaps,"device_verified":False,"stock_apk_verified":False}
        report.write_text(json.dumps(stats,indent=2)+"\n")
        print("PASS dev.4 private method and counterpart audit:",json.dumps({k:v for k,v in stats.items() if k!="counterpart_inventory"}),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=5:raise SystemExit("Usage: audit_private.py DEV3_MPP SMALI_TOOLS SDK_ZIP REPORT")
    audit(*map(Path,sys.argv[1:]))
