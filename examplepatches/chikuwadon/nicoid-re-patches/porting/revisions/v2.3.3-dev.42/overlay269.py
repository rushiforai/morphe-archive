#!/usr/bin/env python3
"""Normalize refresh/list coordinate handling and suppress redundant tag-depth writes."""
import copy,importlib.util,json,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
TAB="Le/e/a/TabMotion241;"
UI="Le/e/a/FlatUi191;"
REFRESH="Le/e/a/Refresh192;"
START="start(Ljava/lang/Object;Ljava/lang/Object;)V"
DONORS={TAB:"Le/e/a/Scroll269;",UI:"Le/e/a/TagDepth269;"}
CHANGES={TAB:{"selectionMatches257(Landroid/widget/ListView;II)Z","snapshotCache246(Landroid/widget/ListView;Ljava/util/ArrayList;)[Ljava/lang/Object;"},UI:{"tagDepth(Landroid/view/View;)V"}}
KEEP={TAB:{"selectionMatches257(ZIIIIZIII)Z"},UI:{"noShadow(Landroid/view/View;)V"}}
from refresh269 import patch_start,test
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
BASE="56d45a4a1d2d4e4b71b2ddcb139bb2efd94e21a0ebdd5eb4c441137ac9b36a9e"
OLD="2.3.3-dev.41";NEW="2.3.3-dev.42"
def compare(want,actual,name,relocations):
    st.compare_meter(want,actual,name,relocations,prev.methods,v11.v10.normalized_debug_positions,p.compare_class)
def build(base,donor,tools,out,report):
    test()
    m.require(m.sha(base.read_bytes())==BASE,"Not exact accepted dev.41")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")

    with tempfile.TemporaryDirectory() as temp,ZipFile(base) as a:
        w=Path(temp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)==set(DONORS.values()),"Unexpected helper/donor inventory")
        changed={}
        for owner,donor in DONORS.items():
            old_owner=old[owner][1];new_owner=compiled[donor][1].replace(donor,owner)
            old_methods=prev.methods(old_owner);new_methods=prev.methods(new_owner)
            m.require(set(new_methods)==CHANGES[owner]|KEEP[owner]|{"<init>()V"} and CHANGES[owner]|KEEP[owner]<=set(old_methods),"Unexpected method inventory "+owner)
            m.require(not re.search(r"(?m)^\.field ",new_owner),"Unexpected donor field "+owner)
            expected=old_owner
            for sig in sorted(CHANGES[owner]):
                before=old_methods[sig];after=new_methods[sig]
                m.require(before.splitlines()[0]==after.splitlines()[0],"Method access changed "+sig)
                m.require(prev.norm(before)!=prev.norm(after),"Missing intended change "+sig)
                if owner==TAB:
                    m.require("->getPaddingTop()I" in before and "->getListPaddingTop()I" in after,"Selection coordinate drift "+sig)
                if owner==UI:
                    m.require("->obtainStyledAttributes" in before and "->noShadow(" in before,"Tag depth path drift")
                expected=expected.replace(before,after,1)
            changed[owner]=expected
        source=old[REFRESH][1]
        methods=prev.methods(source)
        m.require(START in methods and "->restorePosition246(" in methods["finish(Ljava/lang/Object;Le/e/a/Refresh192$Session;Z)V"],"Remote refresh path drift")
        changed[REFRESH]=source.replace(methods[START],patch_start(methods[START]),1)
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
        m.require("->getListPaddingTop()I" in prev.methods(emitted[REFRESH][1])[START],"Missing remote offset normalization")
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
                "encoding_equivalent":relocations,"changes":"normalize remote refresh/cache offsets to effective list padding; avoid redundant tag depth writes","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.42 refresh coordinate and tag depth optimization",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
