#!/usr/bin/env python3
"""Exact dev.4 baseline: measured startup ABR and state-only UI feedback."""
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from hooks235 import *
root=Path(__file__).resolve().parents[1]
_saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.4"))
    spec=importlib.util.spec_from_file_location("nicoid_dev4_overlay",root/"v2.3.3-dev.4/overlay.py")
    v4=importlib.util.module_from_spec(spec);spec.loader.exec_module(v4)
finally:
    sys.path[:]=_saved
m=v4.m;prev=v4.prev;p=v4.p;v3=v4.v3
BASE="a9924593f1ffabef779681f7bf391be5e2e5fb8f410049806c0be6e2bc086e16"
OLD="2.3.3-dev.4";NEW="2.3.3-dev.5"
DONORS={
    "Le/e/a/Startup235;":{"estimate235(JJJF)J","headroom235(IIIJF)Z"},
    "Le/e/a/Motion235;":{"motionTime235(Landroid/content/Context;I)I","iconState235(Landroid/view/View;Ljava/lang/String;)V","reveal235(Landroid/widget/HorizontalScrollView;II)V"}
}
ICON="Le/e/a/PlayerIcons;"
TAB="Le/e/a/MultiTabs227$Host;"
def change_method(raw,sig,fn):
    body=prev.methods(raw)[sig]
    return raw.replace(body,fn(body),1)
def changes(old,compiled):
    raw=old[OWNER][1]
    for donor,sigs in DONORS.items():
        source=compiled[donor][1];methods=prev.methods(source)
        m.require(set(methods)==sigs|{"<init>()V"} and not re.search(r"(?m)^\.field ",source),"Unexpected donor ABI "+donor)
        for sig in sorted(sigs):
            m.require(sig not in prev.methods(raw),"Duplicate donor method "+sig)
            raw=raw.rstrip()+"\n\n"+methods[sig].replace(donor,OWNER)
    new={OWNER:raw}
    for name,sig,func,filename in ((METER,METER_SIG,meter_body,"meter235.smali"),(ADAPT,ADAPT_SIG,adaptive_body,"abr235.smali")):
        source=Path(__file__).with_name(filename).read_text(encoding="utf-8")
        methods=prev.methods(source)
        m.require(len(methods)==1 and not set(methods)&prev.methods(old[name][1]).keys(),"Invalid new ABR method")
        new[name]=change_method(old[name][1],sig,func).rstrip()+"\n\n"+source
    new[ICON]=change_method(old[ICON][1],"apply(Landroid/view/View;Ljava/lang/String;)V",icon_body)
    new[TAB]=v3.call_replace(old[TAB][1],"revealSelected(","Landroid/widget/HorizontalScrollView;->smoothScrollTo(II)V","reveal235(Landroid/widget/HorizontalScrollView;II)V")
    return new
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact device-reviewed dev.4")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(set(compiled)==set(DONORS),"Unexpected donor classes")
        new=changes(old,compiled)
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
                "encoding_equivalent":relocations,"startup_policy":"measured-only, bounded first video upgrade","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.5 startup ABR and UI",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
