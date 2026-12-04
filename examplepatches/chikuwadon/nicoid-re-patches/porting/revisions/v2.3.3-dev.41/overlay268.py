#!/usr/bin/env python3
"""Reduce repeated high-frequency list and playback UI work."""
import copy,importlib.util,json,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
TAB="Le/e/a/TabMotion241;"
ICON="Le/e/a/PlayerIcons;"
PATH="Le/e/a/PlayerIcons$Icon;"
DIV="Le/e/a/ListDividers191;"
DONORS={TAB:"Le/e/a/Page268;",ICON:"Le/e/a/Icon268;",PATH:"Le/e/a/Path268;",DIV:"Le/e/a/Divider268;"}
CHANGES={TAB:{"page249(Landroid/widget/ListView;II)I"},ICON:{"supported(Ljava/lang/String;)Z"},PATH:{"line(Landroid/graphics/Canvas;[F)V"},DIV:{"tree(Landroid/view/View;)V"}}
KEEP={TAB:{"nextPage249(IIII)I"},ICON:set(),PATH:set(),DIV:{"color(Landroid/content/Context;)I"}}
NEW_FIELD=".field private linePath268:Landroid/graphics/Path;"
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
BASE="4c3f0f3566d01b6a2581f8a508241e1a59dbe6bacf5934b157421e20acae5a4b"
OLD="2.3.3-dev.40";NEW="2.3.3-dev.41"
def compare(want,actual,name,relocations):
    st.compare_meter(want,actual,name,relocations,prev.methods,v11.v10.normalized_debug_positions,p.compare_class)
def insert_path_field(raw):
    fields=list(re.finditer(r"(?m)^\.field ([^\n]*?)\b([A-Za-z0-9_]+):([^\s=]+)[^\n]*$",raw))
    instance=[f for f in fields if "static" not in f[1].split()]
    names=[f[2] for f in instance]
    m.require(names==sorted(names) and len(names)==len(set(names)),"Unexpected instance field order")
    m.require("paint" in names and "name" in names and "linePath268" not in names,"Icon field inventory")
    target=next(f for f in instance if f[2]>"linePath268")
    pos=target.start()
    result=raw[:pos]+NEW_FIELD+"\n\n"+raw[pos:]
    m.require(result.replace(NEW_FIELD+"\n\n","",1)==raw,"Unrelated header changed")
    return result

def self_test():
    fixture=".class final Le/e/a/PlayerIcons$Icon;\n.super Landroid/graphics/drawable/Drawable;\n\n.field alpha:I\n\n.field ink:I\n\n.field final name:Ljava/lang/String;\n\n.field owner:Ljava/lang/ref/WeakReference;\n    .annotation system Ldalvik/annotation/Signature;\n        value = { \"test\" }\n    .end annotation\n.end field\n\n.field final paint:Landroid/graphics/Paint;\n\n.field final surface:Z\n"
    result=insert_path_field(fixture)
    names=re.findall(r"(?m)^\.field [^\n]*?\b([A-Za-z0-9_]+):",result)
    m.require(names==["alpha","ink","linePath268","name","owner","paint","surface"],"Field insertion regression")
    try:
        insert_path_field(result)
    except ValueError:
        pass
    else:
        raise ValueError("Duplicate field accepted")
    print("PASS ordered icon field insertion and duplicate rejection",flush=True)

def build(base,donor,tools,out,report):
    self_test()
    m.require(m.sha(base.read_bytes())==BASE,"Not exact accepted dev.40")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")

    with tempfile.TemporaryDirectory() as temp,ZipFile(base) as a:
        w=Path(temp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)==set(DONORS.values()),"Unexpected helper/donor inventory")
        changed={}
        symbols={"play","pause","prev","next","popup","repeaton","repeatoff","commenton","commentoff","commentpost","info","fullscreen","fullscreenoff","fullscreenon","exitfullscreen","close"}
        for owner,donor in DONORS.items():
            old_owner=old[owner][1];new_owner=compiled[donor][1].replace(donor,owner)
            old_methods=prev.methods(old_owner);new_methods=prev.methods(new_owner)
            m.require(set(new_methods)==CHANGES[owner]|KEEP[owner]|{"<init>()V"} and CHANGES[owner]|KEEP[owner]<=set(old_methods),"Unexpected method inventory "+owner)
            field=lambda body:set(re.findall(r"(?m)^\.field [^\n]*?\b([A-Za-z0-9_]+):([^\s=]+)",body))
            added={("linePath268","Landroid/graphics/Path;")} if owner==PATH else set()
            m.require(field(new_owner)<=field(old_owner)|added and not added&field(old_owner),"Unexpected donor field "+owner)
            expected=old_owner
            for sig in sorted(CHANGES[owner]):
                before=old_methods[sig];after=new_methods[sig]
                m.require(before.splitlines()[0]==after.splitlines()[0],"Method access changed "+sig)
                m.require(prev.norm(before)!=prev.norm(after),"Missing intended change "+sig)
                if owner==ICON:
                    m.require(set(re.findall(r'const-string(?:/jumbo)? [^,]+, "([^"]+)"',before))==symbols and "Ljava/util/Arrays;->asList" in before,"Icon membership drift")
                if owner==PATH:
                    m.require("Landroid/graphics/Path;-><init>()V" in before and "Landroid/graphics/Canvas;->drawPath" in before,"Icon draw path drift")
                if owner==TAB:
                    m.require("->nextPage249(IIII)I" in before and "->setSelectionFromTop(II)V" in before,"Paging path drift")
                if owner==DIV:
                    m.require("->setDivider" in before and "->color(Landroid/content/Context;)I" in before,"Divider path drift")
                expected=expected.replace(before,after,1)
            if owner==PATH:
                # DEX orders instance fields by field name, not insertion order.
                # linePath268 sorts before name (and owner/paint). Retain every
                # existing declaration, initializer and annotation unchanged.
                expected=insert_path_field(expected)
            changed[owner]=expected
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
        for owner,sigs in CHANGES.items():
            m.require(sigs<=set(prev.methods(emitted[owner][1])),"Missing updated methods "+owner)
        m.require(NEW_FIELD in emitted[PATH][1],"Missing reusable Path")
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
                "encoding_equivalent":relocations,"changes":"allocation-free icon membership; reusable icon Path; divider update coalescing; skip stalled pagination view checks","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.41 high-frequency UI and list optimization",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
