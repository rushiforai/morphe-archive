#!/usr/bin/env python3
"""Strict dev.5 cumulative overlay; retain the entire ABR implementation."""
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from hooks236 import *
root=Path(__file__).resolve().parents[1]
_saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.5"))
    spec=importlib.util.spec_from_file_location("nicoid_dev5_overlay",root/"v2.3.3-dev.5/overlay.py")
    v5=importlib.util.module_from_spec(spec);spec.loader.exec_module(v5)
finally:
    sys.path[:]=_saved
m=v5.m;prev=v5.prev;p=v5.p
BASE="5fae597e0d0ca9732604dd7f17cd41b883d1f5a2868bdd98fa07402e38631683"
OLD="2.3.3-dev.5";NEW="2.3.3-dev.6";DONOR="Le/e/a/Feedback236;"
SIGS={"playerBackground236(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V","dp236(Landroid/view/View;I)I","lineShape236(Landroid/view/View;I)Landroid/graphics/drawable/GradientDrawable;","duration236(Landroid/content/Context;)I","indicator233(Landroid/view/View;I)V","tabPress236(Landroid/view/View;)V"}
def changes(old,donor):
    dm=prev.methods(donor)
    m.require(set(dm)==SIGS|{"<init>()V"} and not re.search(r"(?m)^\.field ",donor),"Unexpected donor inventory")
    raw=old[OWNER][1];methods=prev.methods(raw)
    for sig in sorted(SIGS):
        body=dm[sig].replace(DONOR,OWNER)
        if sig=="indicator233(Landroid/view/View;I)V":
            raw=raw.replace(methods[sig],body,1)
        else:
            m.require(sig not in methods,"Duplicate feedback method")
            raw=raw.rstrip()+"\n\n"+body
    new={OWNER:raw}
    for name,sig,fn in (
        ("Le/e/a/PlayerIcons;","apply(Landroid/view/View;Ljava/lang/String;)V",player),
        ("Le/e/a/MultiTabs227$Host;","bar()V",main_bar),
        ("Le/e/a/Ui110$Tabs;","<init>(Landroid/content/Context;[Ljava/lang/String;Ljava/util/function/IntConsumer;)V",settings_tabs)):
        raw=old[name][1];body=prev.methods(raw)[sig]
        new[name]=raw.replace(body,fn(body),1)
    return new
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact CI-verified dev.5")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(set(compiled)=={DONOR},"Unexpected donor classes")
        new=changes(old,compiled[DONOR][1])
        m.require(len(old)==8908 and not set(new)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper override/inventory")
        for name,raw in new.items():old[name][0].write_text(raw,encoding="utf-8")
        for name in prev.VERSIONS:
            path,raw=old[name];m.require(OLD in raw,"Missing version marker");path.write_text(raw.replace(OLD,NEW),encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(old.keys()==emitted.keys(),"Helper inventory")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=new[name] if name in new else old[name][1].replace(OLD,NEW) if name in prev.VERSIONS else old[name][1]
            if prev.norm(want)!=prev.norm(actual):p.compare_class(want,actual,name,relocations)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode();m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected member "+name)
        result={"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(old),"changed_classes":sorted(new),"unchanged_members":len(names)-2,
                "encoding_equivalent":relocations,"visual_feedback":"white play/pause ripple and rounded tab underline","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.6 visual feedback",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
