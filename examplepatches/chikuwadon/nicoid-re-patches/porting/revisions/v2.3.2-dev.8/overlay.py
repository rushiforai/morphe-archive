#!/usr/bin/env python3
"""Transplant only two compiled PageCache methods into the exact dev.6 MPP."""
import importlib.util
import copy
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast",p)
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
BASE="e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188"
CLASS="Le/e/a/PageCache;"
KEY="key(Ljava/net/HttpURLConnection;)Ljava/lang/String;"
REFRESH="refresh()V"
SIGS=(KEY,REFRESH)
VERSIONS={"Le/e/a/ModernShorts;","Le/e/a/PatchVersion237;"}

def method(raw,signature):
    pattern=re.compile(r"(?ms)^\.method [^\n]* "+re.escape(signature)+r"\n.*?^\.end method(?:\n|$)")
    found=list(pattern.finditer(raw))
    m.require(len(found)==1,"Unexpected method inventory: "+signature)
    return found[0].group()

def norm(raw):
    return m.JUMBO.sub(rb"\1const-string",raw.encode())

def update(original,compiled):
    key=method(original,KEY)
    refresh=method(original,REFRESH)
    m.require("->getRequestProperties()Ljava/util/Map;" in key and "->toString()Ljava/lang/String;" in key
              and "->digest([B)[B" in key,"Unexpected original cache-key implementation")
    m.require("->flights:Ljava/util/Map;" not in refresh,"Refresh already changes flight inventory")
    new_key=method(compiled,KEY);new_refresh=method(compiled,REFRESH)
    m.require("Ljava/io/DataOutputStream;->writeUTF(Ljava/lang/String;)V" in new_key
              and "Ljava/io/DataOutputStream;->writeInt(I)V" in new_key
              and "->digest([B)[B" in new_key and "->flights:Ljava/util/Map;" in new_refresh
              and "Ljava/util/Map;->clear()V" in new_refresh,"Compiled fix missing")
    result=original
    for sig in SIGS:
        before,after=method(original,sig),method(compiled,sig)
        m.require(before.splitlines()[0]==after.splitlines()[0],"Method access/signature changed: "+sig)
        m.require(not (set(m.TYPE.findall(after)) & {x for x in m.TYPE.findall(after) if x.startswith("Le/e/a/") and x!=CLASS}),
                  "Unexpected application helper dependency: "+sig)
        result=result.replace(before,after,1)
    return result

def build(base,compiled,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact reviewed dev.6")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);m.require(a.testzip() is None and len(set(a.namelist()))==len(a.namelist()),"Invalid MPP")
        old=m.disassemble(a.read("nicoid/helpers.mpe"),w/"original",cp)
        replacement=m.disassemble(compiled.read_bytes(),w/"compiled",cp)
        m.require(CLASS in replacement and CLASS in old and len(old)==8908,"Helper class inventory differs")
        expected=update(old[CLASS][1],replacement[CLASS][1])
        old[CLASS][0].write_text(expected,encoding="utf-8")
        for n in VERSIONS:
            raw=old[n][1]
            m.require("2.3.2-dev.6" in raw,"Missing version string: "+n)
            old[n][0].write_text(raw.replace("2.3.2-dev.6","2.3.2-dev.8"),encoding="utf-8")
        target=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28",
                        "-o",str(target),str(w/"original")],check=True)
        emitted=m.disassemble(target.read_bytes(),w/"verify",cp)
        m.require(old.keys()==emitted.keys(),"Helper class inventory changed")
        for n in old:
            want=expected if n==CLASS else old[n][1].replace("2.3.2-dev.6","2.3.2-dev.8") if n in VERSIONS else old[n][1]
            m.require(norm(want)==norm(emitted[n][1]),"Unexpected helper code change: "+n)
        # The method-level inventory and all unaffected helper bodies are equal.
        # Check resource, SDK, root classes.dex, method delta and every host JAR
        # entry again after packaging.
        manifest=a.read("META-INF/MANIFEST.MF")
        old_version=b"Version: 2.3.2-dev.6\r\n";new_version=b"Version: 2.3.2-dev.8\r\n"
        m.require(manifest.count(old_version)==1,"Unexpected manifest version")
        updates={"META-INF/MANIFEST.MF":manifest.replace(old_version,new_version),
                 "nicoid/helpers.mpe":target.read_bytes()}
        with ZipFile(out,"x",compression=ZIP_DEFLATED,compresslevel=9) as z:
            for info in a.infolist():
                name=info.filename
                z.writestr(copy.copy(info),updates.get(name,a.read(name)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==a.namelist(),"Candidate ZIP inventory changed")
            for n in a.namelist():
                m.require(b.read(n)==updates.get(n,a.read(n)),"Unexpected MPP member change: "+n)
        result={"baseline_mpp_sha256":BASE,"candidate_mpp_sha256":m.sha(out.read_bytes()),
                "baseline_mpp_bytes":base.stat().st_size,"candidate_mpp_bytes":out.stat().st_size,
                "helpers":len(emitted),"changed_methods":list(SIGS),"version_classes":sorted(VERSIONS),
                "cast_sdk_sha256":m.sha(a.read("nicoid/cast-sdk.zip")),"unrelated_members_unchanged":True,
                "device_verified":False,"stock_apk_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.8 method-only overlay:",json.dumps(result),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=6:raise SystemExit("Usage: overlay.py BASE COMPILED_DEX SMALI_TOOLS CANDIDATE REPORT")
    build(*map(Path,sys.argv[1:]))
