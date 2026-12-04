#!/usr/bin/env python3
import copy,importlib.util,json,sys,subprocess,tempfile
from pathlib import Path
from zipfile import ZipFile
import hooks274 as h
import back274
root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.42"))
    spec=importlib.util.spec_from_file_location("base269",root/"v2.3.3-dev.42/overlay269.py")
    base269=importlib.util.module_from_spec(spec);spec.loader.exec_module(base269)
finally:sys.path[:]=saved
m=base269.m;prev=base269.prev;p=base269.p
OLD="2.3.3-dev.46";NEW="2.3.3-dev.47"
BASE="f033db640f912cc347849447a186e0206326edcdc3bfde68d6c2277e0469a479"
PATCHES={
 h.I:{"setAlpha(I)V":h.alpha},
 h.U:{"resetThumbnail239(Landroid/widget/ImageView;)V":h.thumbnail},
 h.T:{"findRow246(Ljava/util/ArrayList;Ljava/lang/String;I)I":h.row},
 h.V:{"getUri()Landroid/net/Uri;":h.uri,"close()V":h.close},
}
def build(base,tools,out,report):
    h.test()
    m.require(m.sha(base.read_bytes())==BASE,"Expected exact accepted dev.46")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned smali")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        m.require(len(old)==8909,"Helper inventory")
        changed={}
        for owner,methods in PATCHES.items():
            raw=old[owner][1];orig=prev.methods(raw)
            for sig,fn in methods.items():
                m.require(sig in orig,"Missing exact method "+owner+sig)
                new=fn(orig[sig]);m.require(new!=orig[sig],"Missing intended hook "+sig)
                raw=raw.replace(orig[sig],new,1)
            if owner==h.V:raw=h.fields(raw)
            changed[owner]=raw
        m.require(not set(changed)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper overlaps protected delta")
        for name in prev.VERSIONS:
            raw=old[name][1];m.require(OLD in raw,"Missing version");changed[name]=raw.replace(OLD,NEW)
        for name,raw in changed.items():old[name][0].write_text(raw,encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(set(emitted)==set(old),"Class inventory changed")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=changed.get(name,old[name][1])
            if prev.norm(want)!=prev.norm(actual):
                if name in changed:base269.compare(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode()),"nicoid/resources.zip":back274.patch_resources(a.read("nicoid/resources.zip"))}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            verify_bundle(b,NEW);m.require(b.testzip() is None and b.namelist()==names,"Archive layout")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,"classes":len(emitted),"changed_classes":sorted(changed),"unchanged_members":len(names)-len(updates),"encoding_equivalent":relocations,"back_added":sorted(back274.ADDED),"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.47 exact overlay",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
