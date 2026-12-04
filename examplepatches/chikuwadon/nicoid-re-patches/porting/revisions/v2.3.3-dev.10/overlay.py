#!/usr/bin/env python3
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from hooks240 import *
root=Path(__file__).resolve().parents[1]
_saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.9"))
    spec=importlib.util.spec_from_file_location("nicoid_dev9_overlay",root/"v2.3.3-dev.9/overlay.py")
    v9=importlib.util.module_from_spec(spec);spec.loader.exec_module(v9)
finally:
    sys.path[:]=_saved
m=v9.m;prev=v9.prev;p=v9.p
BASE="525c8c740d75d7a642b3a132681ca3fc0fed6fa2530e788729d5e457b8e5cd9d"
OLD="2.3.3-dev.9";NEW="2.3.3-dev.10";DONOR="Le/e/a/Polish240;"
SIGS={"seekEnabled240(Landroid/view/View;)Z","seekSetting240(Landroid/preference/PreferenceActivity;)V","seekCategory240(Landroid/preference/Preference;)[I","seekBackup240(Ljava/util/Map;)V","dialogExit240(Landroid/app/Dialog;)V","markNetwork240(Landroid/graphics/Bitmap;)V","takeNetwork240(Landroid/graphics/Bitmap;)Z","clearStock240(Landroid/widget/ImageView;)V","stockImage240(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V","stockPlaceholder240(Landroid/widget/ImageView;I)V"}
def edit(raw,sig,fn):
    body=prev.methods(raw)[sig]
    return raw.replace(body,fn(body),1)
def changes(old,donor):
    dm=prev.methods(donor)
    m.require(set(dm)==SIGS|{"<init>()V"},"Unexpected donor methods")
    fields=re.findall(r"(?m)^\.field [^\n]+",donor)
    m.require(fields==[".field private static networkBitmap240:Ljava/util/WeakHashMap;"],"Unexpected donor fields")
    raw=old[OWNER][1];methods=prev.methods(raw)
    marker=re.search(r"(?m)^\.method ",raw)
    m.require(marker and "networkBitmap240" not in raw,"Unexpected original owner")
    raw=raw[:marker.start()]+fields[0]+"\n\n"+raw[marker.start():]
    for sig in sorted(SIGS):
        m.require(sig not in methods,"Duplicate helper "+sig)
        raw=raw.rstrip()+"\n\n"+dm[sig].replace(DONOR,OWNER)
    raw=edit(raw,"startSeek239(Landroid/widget/SeekBar;)V",seek_guard)
    raw=edit(raw,"window(Landroid/app/Dialog;)V",lambda b:before_return(b,"    invoke-static/range {p0 .. p0}, "+OWNER+"->dialogExit240(Landroid/app/Dialog;)V"))
    new={OWNER:raw}
    name="Le/e/a/DetailSettings;"
    new[name]=edit(old[name][1],"install(Landroid/preference/PreferenceActivity;)V",lambda b:before_return(b,"    invoke-static/range {p0 .. p0}, "+OWNER+"->seekSetting240(Landroid/preference/PreferenceActivity;)V"))
    name="Le/e/a/SettingsCategories241;"
    new[name]=edit(edit(old[name][1],"locate(Landroid/preference/Preference;)[I",category),"updateLanguage(Landroid/preference/PreferenceActivity;)V",language)
    name="Le/e/a/SettingsBackupData;"
    new[name]=edit(old[name][1],"<clinit>()V",lambda b:before_return(b,"    sget-object v0, Le/e/a/SettingsBackupData;->TYPES:Ljava/util/Map;\n\n    invoke-static {v0}, "+OWNER+"->seekBackup240(Ljava/util/Map;)V"))
    return new
def compare_edited(want,actual,name,relocations):
    # Other classes continue using the prior strict comparator unchanged.
    for sig,body in prev.methods(want).items():
        want=want.replace(body,normalized_debug_positions(normalized_labels(body)),1)
    for sig,body in prev.methods(actual).items():
        actual=actual.replace(body,normalized_debug_positions(normalized_labels(body)),1)
    p.compare_class(want,actual,name,relocations)
def build_delta(data,w,cp):
    old=m.disassemble(data,w/"delta-before",cp)
    worker="Le/e/a/y0$b;";callback="Le/e/a/y0$d;"
    m.require(callback not in old and worker in old,"Unexpected delta inventory")
    changed=edit(old[worker][1],"run()V",network)
    old[worker][0].write_text(changed,encoding="utf-8")
    newpath=w/"delta-before/e/e/a/y0$d.smali"
    m.require(not newpath.exists(),"Existing stock callback")
    newpath.write_text(Path(__file__).with_name("stock_callback.smali").read_text(encoding="utf-8"),encoding="utf-8")
    out=w/"delta.dex"
    subprocess.run(["java","-Xmx900m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(out),str(w/"delta-before")],check=True,timeout=90)
    emitted=m.disassemble(out.read_bytes(),w/"delta-after",cp)
    m.require(set(emitted)==set(old)|{callback},"Unexpected delta class inventory")
    for name,(_,actual) in emitted.items():
        if name==callback:
            m.require(set(prev.methods(actual))=={"run()V"} and actual.count("->stockImage240(")==1 and actual.count("->stockPlaceholder240(")==1,"Unexpected callback inventory")
            m.require(actual.count(".field public ")==3 and ".implements Ljava/lang/Runnable;" in actual,"Unexpected stock field/interface inventory")
            compare_edited(newpath.read_text(encoding="utf-8"),actual,name,[])
        else:
            want=changed if name==worker else old[name][1]
            if prev.norm(want)!=prev.norm(actual):
                if name==worker:compare_edited(want,actual,name,[])
                else:p.compare_class(want,actual,name,[])
    return out.read_bytes()
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact verified dev.9")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(set(compiled)=={DONOR},"Unexpected donor classes")
        new=changes(old,compiled[DONOR][1])
        m.require(len(old)==8908 and not set(new)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper override/inventory")
        delta=build_delta(a.read("nicoid/method-delta.dex"),w,cp)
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
            if prev.norm(want)!=prev.norm(actual):
                if name in new:compare_edited(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode();m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),"nicoid/method-delta.dex":delta,prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected member "+name)
        result={"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(old),"changed_classes":sorted(new),"unchanged_members":len(names)-3,
                "encoding_equivalent":relocations,"visual_feedback":"seek checkbox, native dialog exit fallback, stock network thumbnail fade","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.10 settings and stock image feedback",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
