#!/usr/bin/env python3
"""Promote exact dev.3 and change only menu palette, spinner rows and follow feedback."""
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from popup_palette import update
root=Path(__file__).resolve().parents[1]
# Older revisions import their own adjacent utilities. Scope their lookup
# paths to the explicit load so they cannot shadow this revision afterwards.
_saved_path=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.3"))
    spec=importlib.util.spec_from_file_location("nicoid_dev3_overlay",root/"v2.3.3-dev.3/overlay.py")
    v3=importlib.util.module_from_spec(spec)
    spec.loader.exec_module(v3)
finally:
    sys.path[:]=_saved_path
m=v3.m;prev=v3.prev;p=v3.p;OWNER=v3.OWNER
BASE="feb2266339035584262e9f6d541471b96ca569f82c7213b56f7fe655e6664895"
OLD="2.3.3-dev.3";NEW="2.3.3-dev.4";DONOR="Le/e/a/Surface234;"
REPLACE={"popupColor233(Landroid/content/Context;)I","spinner233(Landroid/widget/Spinner;Landroid/graphics/drawable/Drawable;)V"}
ADD={"spinnerRow234(Landroid/view/View;)V","follow234(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V"}
ROW="Le/e/a/ThemeChoice$ThemedSpinner;"
FOLLOW="Le/e/a/VideoDetails$FollowIcon;"
def change_row(raw):
    sig="getDropDownView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;"
    body=prev.methods(raw)[sig]
    old="Le/e/a/ThemeChoice;->background(Landroid/view/View;)V"
    m.require(body.count(old)==1,"Unexpected dropdown row background call")
    return raw.replace(body,body.replace(old,OWNER+"->spinnerRow234(Landroid/view/View;)V",1),1)
def changes(old,donor):
    dm=prev.methods(donor)
    m.require(set(dm)==REPLACE|ADD|{"<init>()V"} and not re.search(r"(?m)^\.field ",donor),"Unexpected donor inventory")
    raw=old[OWNER][1];methods=prev.methods(raw)
    for sig in sorted(REPLACE):
        m.require(sig in methods,"Missing existing surface method")
        raw=raw.replace(methods[sig],dm[sig].replace(DONOR,OWNER),1)
    for sig in sorted(ADD):
        m.require(sig not in methods,"Duplicate surface method")
        raw=raw.rstrip()+"\n\n"+dm[sig].replace(DONOR,OWNER)
    return {OWNER:raw,ROW:change_row(old[ROW][1]),
            FOLLOW:v3.call_replace(old[FOLLOW][1],"state(",FOLLOW+"->setBackground(Landroid/graphics/drawable/Drawable;)V","follow234(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V")}
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact verified dev.3")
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
        resources,palette=update(a.read("nicoid/resources.zip"))
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode();m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),"nicoid/resources.zip":resources,prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected member "+name)
        result={"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(old),"changed_classes":sorted(new),"unchanged_members":len(names)-3,
                "encoding_equivalent":relocations,"popup_palette":palette,"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.4 surface fixes",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
