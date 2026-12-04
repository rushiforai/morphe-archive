#!/usr/bin/env python3
"""Exact device-accepted dev.32; retain surface geometry and modern thumbnail binding."""
import copy,importlib.util,json,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
OWNER="Le/e/a/FlatUi191;"
DONOR="Le/e/a/Surface260;"
CHANGED={"replaceBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V","menu233(Landroid/widget/PopupWindow;)V","thumbnail233(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V"}
ADDED={"samePadding260(ZIIIIIIIIZ)Z","restorePadding260(Landroid/view/View;ZIIII)V"}
KEEP={"popupColor233(Landroid/content/Context;)I","time233(Landroid/content/Context;I)I","round233(Landroid/view/View;II)Landroid/graphics/drawable/GradientDrawable;","reuseStock259(ZZZZZZ)Z"}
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
BASE="1b462e1b36faaa04bb78a0f0d5d41b87e71078c0035f0008caa51f742bcd61b2"
OLD="2.3.3-dev.32";NEW="2.3.3-dev.33"
def compare(want,actual,name,relocations):
    st.compare_meter(want,actual,name,relocations,prev.methods,v11.v10.normalized_debug_positions,p.compare_class)
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact approved dev.32")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")

    with tempfile.TemporaryDirectory() as temp,ZipFile(base) as a:
        w=Path(temp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)=={DONOR},"Unexpected helper/donor inventory")
        old_owner=old[OWNER][1];new_owner=compiled[DONOR][1].replace(DONOR,OWNER)
        old_methods=prev.methods(old_owner);new_methods=prev.methods(new_owner)
        m.require(set(new_methods)==CHANGED|ADDED|KEEP|{"<init>()V"} and CHANGED|KEEP<=set(old_methods) and not ADDED&set(old_methods),"Unexpected method inventory")
        m.require(not re.search(r"(?m)^\.field ",new_owner),"Unexpected donor fields")
        expected=old_owner
        for sig in sorted(CHANGED):
            m.require(old_methods[sig].splitlines()[0]==new_methods[sig].splitlines()[0],"Method access changed "+sig)
            m.require(prev.norm(old_methods[sig])!=prev.norm(new_methods[sig]),"Missing intended change "+sig)
            expected=expected.replace(old_methods[sig],new_methods[sig],1)
        for sig in sorted(ADDED):
            expected=expected.rstrip()+"\n\n"+new_methods[sig]
        changed={OWNER:expected}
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
        for sig in CHANGED|ADDED:
            m.require(sig in prev.methods(emitted[OWNER][1]),"Missing updated method "+sig)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            verify_bundle(b,NEW)
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(emitted),"changed_classes":sorted(changed),"unchanged_members":len(names)-len(updates),
                "encoding_equivalent":relocations,"changes":"preserve popup and button padding; skip identical immutable modern thumbnails","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.33 surface and thumbnail continuity",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
