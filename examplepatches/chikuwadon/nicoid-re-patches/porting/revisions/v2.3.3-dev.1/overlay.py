#!/usr/bin/env python3
"""Bounded action-button ripple overlay on the exact published v2.3.2 MPP."""
import copy
import importlib.util
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast",p)
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
BASE="ac08a83565978efd51194d4f70ded3515d2c7ae7de776dbb8f5f0152096fd48a"
OLD="2.3.2"
NEW="2.3.3-dev.1"
TARGET="Le/e/a/UiDialogs;"
ACTION="actionButton(Landroid/widget/Button;Z)V"
FACTORY="ripple233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/RippleDrawable;"
VERSIONS={"Le/e/a/ModernShorts;","Le/e/a/PatchVersion237;"}
HELPERS="nicoid/helpers.mpe"
MANIFEST="META-INF/MANIFEST.MF"
METHOD=re.compile(r"(?ms)^\.method [^\n]+\n.*?^\.end method(?:\n|$)")
ALLOC="    new-instance v12, Landroid/graphics/drawable/RippleDrawable;"
CTOR="    invoke-direct {v12, v13, v11, v9}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V"
SET="    invoke-virtual {v0, v12}, Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V"
CALL="    invoke-static {v1, v11, v13}, "+TARGET+"->"+FACTORY+"\n\n    move-result-object v12"

def methods(raw):
    result={}
    for match in METHOD.finditer(raw):
        body=match.group()
        signature=body.splitlines()[0].rsplit(" ",1)[1]
        m.require(signature not in result,"Duplicate method: "+signature)
        result[signature]=body
    return result

def norm(raw):
    return m.JUMBO.sub(rb"\1const-string",raw.encode())

def normalize_body(raw):
    labels={}
    def label(match):
        token=match.group()
        if token not in labels:labels[token]=":label_"+str(len(labels))
        return labels[token]
    raw=re.sub(r"(?<![\w$])(?::(?:cond|goto)_[A-Za-z0-9_]+)",label,raw)
    return norm("\n".join(line for line in raw.splitlines() if line.strip()))

def class_header(raw):
    return "\n".join(line for line in METHOD.sub("",raw).splitlines() if line.strip())

def patch_action(raw):
    m.require(raw.startswith(".method public static "+ACTION+"\n"),"Unexpected dialog action ABI")
    for marker in (ALLOC,CTOR,SET):
        m.require(raw.count(marker)==1,"Unexpected action-button instruction: "+marker)
    for marker in ("->primaryAccent(Landroid/content/Context;)I","->actionTextAccent(Landroid/content/Context;)I",
                   "Landroid/graphics/drawable/InsetDrawable;","Landroid/graphics/drawable/ColorDrawable;"):
        m.require(marker in raw,"Unexpected action-button body: "+marker)
    m.require(raw.index(ALLOC)<raw.index(CTOR)<raw.index(SET),"Unexpected ripple instruction order")
    # Preserve the existing debug location, but never allocate an unused object.
    return raw.replace(ALLOC,"    nop",1).replace(CTOR,CALL,1)

def update_class(raw,factory):
    before=methods(raw)
    m.require(ACTION in before and FACTORY not in before,"Unexpected dialog method inventory")
    f=methods(factory)
    m.require(set(f)=={FACTORY} and factory.strip()==f[FACTORY].strip(),"Invalid factory method source")
    return raw.replace(before[ACTION],patch_action(before[ACTION]),1).rstrip()+"\n\n"+factory.strip()+"\n"

def verify_class(original,actual,factory):
    expected=update_class(original,factory)
    a,b=methods(expected),methods(actual)
    m.require(a.keys()==b.keys(),"Unexpected dialog method additions/removals")
    m.require(class_header(expected)==class_header(actual),"Dialog class declaration or fields changed")
    for name in a:
        if name in (ACTION,FACTORY):
            m.require(normalize_body(a[name])==normalize_body(b[name]),"Unexpected ripple implementation: "+name)
        else:
            m.require(norm(a[name])==norm(b[name]),"Unrelated dialog method changed: "+name)

def build(base,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not the exact published v2.3.2 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned smali tools")
    factory=Path(__file__).with_name("ripple233.smali").read_text(encoding="utf-8")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline archive")
        m.require(TARGET not in m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Dialog class overridden by method delta")
        old=m.disassemble(a.read(HELPERS),w/"before",cp)
        m.require(len(old)==8908 and ({TARGET}|VERSIONS)<=old.keys(),"Unexpected helper inventory")
        old[TARGET][0].write_text(update_class(old[TARGET][1],factory),encoding="utf-8")
        for name in VERSIONS:
            path,raw=old[name]
            m.require(OLD in raw,"Missing version marker: "+name)
            path.write_text(raw.replace(OLD,NEW),encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(old.keys()==emitted.keys(),"Helper class inventory changed")
        for name,(_,actual) in emitted.items():
            if name==TARGET:
                verify_class(old[name][1],actual,factory)
            else:
                expected=old[name][1].replace(OLD,NEW) if name in VERSIONS else old[name][1]
                m.require(norm(expected)==norm(actual),"Unexpected helper change: "+name)
        manifest=a.read(MANIFEST);old_version=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(old_version)==1,"Unexpected baseline manifest")
        updates={HELPERS:dest.read_bytes(),MANIFEST:manifest.replace(old_version,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():
                name=info.filename
                z.writestr(copy.copy(info),updates.get(name,a.read(name)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"Candidate archive differs")
            for name in names:
                m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member change: "+name)
        result={"baseline_version":OLD,"baseline_sha256":BASE,"candidate_version":NEW,
                "candidate_sha256":m.sha(out.read_bytes()),"candidate_bytes":out.stat().st_size,
                "identical_members":len(names)-2,"helper_classes":len(old),
                "modified_runtime_class":TARGET,"modified_method":ACTION,"added_method":FACTORY,
                "version_only_classes":sorted(VERSIONS),"checkboxes_unchanged":True,
                "device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8")
    print("PASS v2.3.3-dev.1 exact MPP boundary and dialog ripple overlay:",json.dumps(result),flush=True)

if __name__=="__main__":
    if len(sys.argv)!=5:raise SystemExit("Usage: overlay.py BASE_MPP SMALI_TOOLS CANDIDATE REPORT")
    build(*map(Path,sys.argv[1:]))
