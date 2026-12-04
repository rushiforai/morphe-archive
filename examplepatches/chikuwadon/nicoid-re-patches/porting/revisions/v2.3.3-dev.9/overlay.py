#!/usr/bin/env python3
"""Exact dev.8 cumulative overlay: visual-only seek and thumbnail feedback."""
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from hooks239 import *
root=Path(__file__).resolve().parents[1]
_saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.8"))
    spec=importlib.util.spec_from_file_location("nicoid_dev8_overlay",root/"v2.3.3-dev.8/overlay.py")
    v8=importlib.util.module_from_spec(spec);spec.loader.exec_module(v8)
finally:
    sys.path[:]=_saved
m=v8.m;prev=v8.prev;p=v8.p;v3=v8.v7.v6.v5.v4.v3
BASE="643724581a2c14d19ba5f70a4b9fe505218d7001ec556e6e5e933fab17734a4d"
OLD="2.3.3-dev.8";NEW="2.3.3-dev.9";DONOR="Le/e/a/Gesture239;"
SIGS={"pixels239(Landroid/view/View;I)I","format239(I)Ljava/lang/String;","hideSeek239(Landroid/view/View;)V","startSeek239(Landroid/widget/SeekBar;)V","progressSeek239(Landroid/widget/SeekBar;IZ)V","touchSeek239(Landroid/view/View;Landroid/view/MotionEvent;)V","fadeTime239(Landroid/content/Context;)I","resetThumbnail239(Landroid/widget/ImageView;)V","cachedBitmap239(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V","cachedDrawable239(Landroid/widget/ImageView;Landroid/graphics/drawable/Drawable;)V","thumbnail233(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V"}
REPLACE="thumbnail233(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V"
def changes(old,donor):
    dm=prev.methods(donor)
    m.require(set(dm)==SIGS|{"<init>()V"} and not re.search(r"(?m)^\.field ",donor),"Unexpected donor inventory")
    raw=old[OWNER][1];methods=prev.methods(raw)
    m.require(REPLACE in methods,"Missing original thumbnail helper")
    raw=raw.replace(methods[REPLACE],dm[REPLACE].replace(DONOR,OWNER),1)
    for sig in sorted(SIGS-{REPLACE}):
        m.require(sig not in methods,"Duplicate helper "+sig)
        raw=raw.rstrip()+"\n\n"+dm[sig].replace(DONOR,OWNER)
    new={OWNER:raw}
    raw=old[SEEK][1]
    for sig in ENTRIES:
        body=prev.methods(raw)[sig]
        raw=raw.replace(body,entry(body,sig),1)
    new[SEEK]=raw
    for name,prefix in (("Le/e/a/ShortImages;","load(Ljava/lang/String;Landroid/widget/ImageView;Landroid/widget/TextView;)"),("Le/e/a/NicoliveBrowser;","image(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/widget/ImageView;)")):
        raw=old[name][1]
        raw=v3.call_replace(raw,prefix,"Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V","cachedBitmap239(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V")
        raw=v3.call_replace(raw,prefix,"Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V","cachedDrawable239(Landroid/widget/ImageView;Landroid/graphics/drawable/Drawable;)V")
        new[name]=raw
    return new
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact device-reviewed dev.8")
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
                "encoding_equivalent":relocations,"visual_feedback":"seek timestamp overlay and thumbnail animation reuse safety","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.9 seek and image feedback",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
