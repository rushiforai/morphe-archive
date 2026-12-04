#!/usr/bin/env python3
"""Exact dev.23 artifact; add only bounded public-search cache hooks."""
import copy,importlib.util,json,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
from page251 import *
root=Path(__file__).resolve().parents[1]
saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.11"))
    spec=importlib.util.spec_from_file_location("base_overlay",root/"v2.3.3-dev.11/overlay.py")
    v11=importlib.util.module_from_spec(spec);spec.loader.exec_module(v11)
finally:sys.path[:]=saved
m=v11.m;prev=v11.prev;p=v11.p
spec=importlib.util.spec_from_file_location("startup250",root/"v2.3.3-dev.23/startup250.py")
st=importlib.util.module_from_spec(spec);spec.loader.exec_module(st)
spec=importlib.util.spec_from_file_location("prune_scope244",root/"v2.3.3-dev.17/prune_scope244.py")
scope=importlib.util.module_from_spec(spec);spec.loader.exec_module(scope)
BASE="7d571d50a2c85f577a3a6f287fbcacc971b54ea9826c0e546ca33395c9ddd81b"
OLD="2.3.3-dev.23";NEW="2.3.3-dev.24"
def compare(want,actual,name,relocations):
    st.compare_meter(want,actual,name,relocations,prev.methods,v11.v10.normalized_debug_positions,p.compare_class)
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact approved dev.23")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")
    scope.require_unprotected([CACHE+"->"+INPUT,CACHE+"->"+REFRESH,TEMP+"->"+CLEAR])
    with tempfile.TemporaryDirectory() as temp,ZipFile(base) as a:
        w=Path(temp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)=={OWNER},"Unexpected helper/donor inventory")
        old_owner=old[OWNER][1];new_owner=compiled[OWNER][1]
        old_methods=prev.methods(old_owner);new_methods=prev.methods(new_owner)
        m.require(set(old_methods)<=set(new_methods),"Existing motion/playback method removed")
        # Retain the old class header, fields and constructor, compare the
        # existing method bodies with the newly compiled donor using the
        # strict established relocation-aware comparator.
        retained=old_owner
        for sig,body in old_methods.items():
            if sig!="<clinit>()V":
                retained=retained.replace(body,new_methods[sig],1)
        compare(old_owner,retained,OWNER,[])
        old_fields=set(re.findall(r"(?m)^\.field [^\n]+",old_owner))
        new_fields=set(re.findall(r"(?m)^\.field [^\n]+",new_owner))
        m.require(old_fields<=new_fields,"Existing helper field removed")
        for field in ("NATIVE_LISTS248","RESTORE_TOUCH249"):
            m.require(new_methods["<clinit>()V"].count("->"+field+":")==1,"Missing previous initializer")
        raw=old[CACHE][1]
        m.require("epoch251()J" not in raw and "fetchDiskBridge251(" not in raw,"Unexpected existing bridges")
        changed={OWNER:new_owner,CACHE:v11.edit(v11.edit(raw,INPUT,input251),REFRESH,refresh251).rstrip()+"\n\n"+BRIDGES,
                 TEMP:v11.edit(old[TEMP][1],CLEAR,clear251)}
        m.require(not set(changed)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper overrides protected delta")
        for name in prev.VERSIONS:
            raw=old[name][1];m.require(OLD in raw,"Missing existing version");changed[name]=raw.replace(OLD,NEW)
        for name,raw in changed.items():old[name][0].write_text(raw,encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(set(emitted)==set(old),"Class inventory changed")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=changed.get(name,old[name][1])
            if prev.norm(want)!=prev.norm(actual):
                if name in changed:compare(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        for name,sig,marker in ((CACHE,INPUT,"->fetch251("),(CACHE,INPUT,"->cacheTime251("),(CACHE,REFRESH,"->invalidate251("),(TEMP,CLEAR,"->refresh()V")):
            m.require(prev.methods(emitted[name][1])[sig].count(marker)==1,"Missing emitted cache hook "+marker)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(emitted),"changed_classes":sorted(changed),"unchanged_members":len(names)-len(updates),
                "encoding_equivalent":relocations,"public_cache":"anonymous search/tag only, 30s, eight bounded pages, exact age and refresh epoch","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.24 public list cache and exact payload audit",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
