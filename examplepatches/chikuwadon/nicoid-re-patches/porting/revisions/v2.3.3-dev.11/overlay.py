#!/usr/bin/env python3
"""Exact dev.10 device-approved baseline: bounded main tab motion."""
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from hooks241 import *
import audit241
root=Path(__file__).resolve().parents[1]
_saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.10"))
    spec=importlib.util.spec_from_file_location("nicoid_dev10_overlay",root/"v2.3.3-dev.10/overlay.py")
    v10=importlib.util.module_from_spec(spec);spec.loader.exec_module(v10)
finally:
    sys.path[:]=_saved
m=v10.m;prev=v10.prev;p=v10.p
BASE="7bb8a40d5d029a8a3dd0e8aec5019949b021f61d8ece357902678fe819c33272"
OLD="2.3.3-dev.10"
def edit(raw,sig,fn):
    body=prev.methods(raw)[sig]
    return raw.replace(body,fn(body),1)
def changes(old):
    return {HOST:edit(old[HOST][1],"bar()V",bar),
            "Le/e/a/Refresh192;":edit(old["Le/e/a/Refresh192;"][1],"finish(Ljava/lang/Object;Le/e/a/Refresh192$Session;Z)V",refresh)}
def patch_root(data,w,cp):
    # The hotfix builds from a pinned MPP, not the Gradle-compiled root.
    # Update the two executable patcher classes as well as source mirrors.
    m.require(m.sha(data)==audit241.ROOT_SHA,"Unexpected root patch DEX")
    old=m.disassemble(data,w/"root-before",cp)
    legacy=audit241.LEGACY;cast=audit241.CAST
    changed={
        legacy:edit(edit(old[legacy][1],"<clinit>()V",audit241.register_motion),
                    "requireAuditedCastInventory(Ljava/lang/Object;)V",audit241.legacy_guard),
        cast:edit(old[cast][1],"installCastSdk(Lapp/morphe/patcher/patch/BytecodePatchContext;Ljava/io/InputStream;)V",audit241.cast_guard),
    }
    for name,raw in changed.items():old[name][0].write_text(raw,encoding="utf-8")
    dest=w/"root-fixed.dex"
    subprocess.run(["java","-Xmx900m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"root-before")],check=True,timeout=90)
    result=dest.read_bytes()
    actual=m.disassemble(result,w/"root-after",cp)
    m.require(old.keys()==actual.keys() and len(actual)==29,"Unexpected root class inventory")
    for name,(_,raw) in actual.items():
        want=changed.get(name,old[name][1])
        if prev.norm(want)!=prev.norm(raw):
            if name in changed:v10.compare_edited(want,raw,name,[])
            else:p.compare_class(want,raw,name,[])
    m.require(actual[legacy][1].count('"'+OWNER+'"')==1,"Missing explicit motion inventory")
    return result

JVM_CLASSES=("app/nicoid/patches/LegacyOkHttpPrune262.class","app/nicoid/patches/LateCastIntegrationKt.class")
def patch_jvm(a,w):
    # Manager's embedded JVM loads these .class entries, not classes.dex.
    inputs=[w/"legacy-in.class",w/"cast-in.class"]
    outputs=[w/"legacy-out.class",w/"cast-out.class"]
    for name,path in zip(JVM_CLASSES,inputs):path.write_bytes(a.read(name))
    source=root/"v2.3.3-dev.13/PatchJvm241.java"
    subprocess.run(["java","--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED",str(source),*map(str,inputs),*map(str,outputs)],check=True,timeout=90)
    result={name:path.read_bytes() for name,path in zip(JVM_CLASSES,outputs)}
    m.require(b", expected=11425, sdk=" in result[JVM_CLASSES[0]] and b", expected=11424, sdk=" not in result[JVM_CLASSES[0]],"JVM diagnostic mismatch")
    return result

def patch_settings_delta(data,w,cp,browse=False,protect=False,common=False):
    m.require(m.sha(data)=="d27645249ac1842105fc093c402d05f5093c3979f561112437a791fd2874f49d","Unexpected settings delta baseline")
    spec=importlib.util.spec_from_file_location("settings_motion242",root/"v2.3.3-dev.15/settings_motion242.py")
    hooks=importlib.util.module_from_spec(spec);spec.loader.exec_module(hooks)
    old=m.disassemble(data,w/"settings-before",cp)
    name=hooks.ACTIVITY
    changed={name:edit(old[name][1],"onCreate(Landroid/os/Bundle;)V",hooks.on_create)}
    if browse:
        spec=importlib.util.spec_from_file_location("browse_motion243",root/"v2.3.3-dev.16/browse_motion243.py")
        bh=importlib.util.module_from_spec(spec);spec.loader.exec_module(bh)
        activities=list(bh.ACTIVITIES)
        if protect:
            spec=importlib.util.spec_from_file_location("prune_scope244",root/"v2.3.3-dev.17/prune_scope244.py")
            scope=importlib.util.module_from_spec(spec);spec.loader.exec_module(scope)
            activities=scope.checked_activities(bh.ACTIVITIES)
            scope.require_unprotected([name+"->onCreate(Landroid/os/Bundle;)V"]+[activity+"->onCreate(Landroid/os/Bundle;)V" for activity in activities])
        for activity in activities:
            changed[activity]=edit(old[activity][1],"onCreate(Landroid/os/Bundle;)V",lambda body:bh.on_create(activity,body))
    if common:
        spec=importlib.util.spec_from_file_location("common_motion245",root/"v2.3.3-dev.18/common_motion245.py")
        ch=importlib.util.module_from_spec(spec);spec.loader.exec_module(ch)
        scope.require_unprotected([ch.BASE+"->"+sig for sig in ch.HOOKS])
        raw=old[ch.BASE][1]
        for sig,hook in ch.HOOKS.items():raw=edit(raw,sig,hook)
        changed[ch.BASE]=raw
    for n,raw in changed.items():old[n][0].write_text(raw,encoding="utf-8")
    dest=w/"settings-delta.dex"
    subprocess.run(["java","-Xmx900m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"settings-before")],check=True,timeout=90)
    result=dest.read_bytes()
    actual=m.disassemble(result,w/"settings-after",cp)
    m.require(old.keys()==actual.keys(),"Settings delta inventory changed")
    for n,(_,raw) in actual.items():
        want=changed.get(n,old[n][1])
        if prev.norm(want)!=prev.norm(raw):
            if n in changed:v10.compare_edited(want,raw,n,[])
            else:p.compare_class(want,raw,n,[])
    emitted=prev.methods(actual[name][1])["onCreate(Landroid/os/Bundle;)V"]
    m.require(emitted.count("->prepareSettings242(")==1 and emitted.count("->enterSettings242(")==1,"Missing settings motion hooks")
    if browse:
        for activity in activities:
            body=prev.methods(actual[activity][1])["onCreate(Landroid/os/Bundle;)V"]
            m.require(body.count("->prepareSettings242(")==1 and body.count("->enterBrowse243(")==1,"Missing browse hooks "+activity)
    if protect:
        ranking=scope.RANKING
        m.require(prev.norm(actual[ranking][1])==prev.norm(old[ranking][1]),"Protected ranking class changed")
    if common:
        for sig,marker in ch.MARKERS.items():
            m.require(prev.methods(actual[ch.BASE][1])[sig].count(marker)==1,"Missing common hook "+sig)
        # The pinned delta contains only modified/new definitions, not all
        # methods referenced by the prune source. Enumerate actual definitions
        # independently of the smali parser, and require complete coverage.
        spec=importlib.util.spec_from_file_location("protected_delta245",root/"v2.3.3-dev.18/protected_delta245.py")
        pd=importlib.util.module_from_spec(spec);spec.loader.exec_module(pd)
        protected=scope.protected_methods()
        expected=pd.defined_protected(data,protected)
        observed=pd.defined_protected(result,protected)
        anchors={scope.RANKING+scope.ON_CREATE,"Lcom/sauzask/nicoid/NicoidUserVideoListActivity;"+scope.ON_CREATE}
        m.require(anchors<=expected,"Missing mandatory protected delta definitions")
        m.require(observed==expected,"Protected delta definition inventory changed")
        checked=set()
        for full in sorted(expected):
            owner,sig=full.split("->",1)
            m.require(owner in old and owner in actual,"Protected class missing "+full)
            before=prev.methods(old[owner][1])
            after=prev.methods(actual[owner][1])
            m.require(sig in before and sig in after,"Protected method missing "+full)
            if prev.norm(before[sig])!=prev.norm(after[sig]):
                want=old[owner][1].replace(before[sig],after[sig],1)
                p.compare_class(old[owner][1],want,owner,[])
            checked.add(full)
        m.require(checked==expected,"Incomplete emitted protected-method audit")
        print("PASS unchanged protected delta methods:",len(checked),"of",len(protected),"source signatures; exact DEX-defined coverage",flush=True)
    return result

def build(base,donor,tools,out,report,NEW="2.3.3-dev.11"):
    m.require(NEW in {"2.3.3-dev.11","2.3.3-dev.12","2.3.3-dev.13","2.3.3-dev.14","2.3.3-dev.15","2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"},"Unsupported candidate version")
    m.require(m.sha(base.read_bytes())==BASE,"Not exact verified dev.10")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(set(compiled)=={OWNER} and OWNER not in old,"Unexpected donor classes")
        new=changes(old)
        if NEW in {"2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            spec=importlib.util.spec_from_file_location("refresh246",root/"v2.3.3-dev.19/refresh246.py")
            rh=importlib.util.module_from_spec(spec);spec.loader.exec_module(rh)
            spec=importlib.util.spec_from_file_location("prune_scope244",root/"v2.3.3-dev.17/prune_scope244.py")
            scope=importlib.util.module_from_spec(spec);spec.loader.exec_module(scope)
            scope.require_unprotected([rh.REFRESH+"->"+rh.FINISH,rh.JOB+"->complete()V"])
            new[rh.REFRESH]=edit(new[rh.REFRESH],rh.FINISH,rh.refresh)
            new[rh.JOB]=edit(old[rh.JOB][1],"complete()V",rh.cache)
        if NEW in {"2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            spec=importlib.util.spec_from_file_location("scroll247",root/"v2.3.3-dev.20/scroll247.py")
            sh=importlib.util.module_from_spec(spec);spec.loader.exec_module(sh)
            scope.require_unprotected([HOST+"->capture()V",sh.PENDING+"->"+sh.INIT])
            new[HOST]=edit(new[HOST],"capture()V",sh.capture)
            new[sh.PENDING]=edit(old[sh.PENDING][1],sh.INIT,sh.deadline)
            new[sh.POLICY]=sh.policy(old[sh.POLICY][1])
        if NEW in {"2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            spec=importlib.util.spec_from_file_location("scroll248",root/"v2.3.3-dev.21/scroll248.py")
            sr=importlib.util.module_from_spec(spec);spec.loader.exec_module(sr)
            scope.require_unprotected([owner+"->"+sig for owner,methods in sr.HOOKS.items() for sig in methods]+[sr.MULTI+"->saveExit248()V"])
            for owner,methods in sr.HOOKS.items():
                raw=new.get(owner,old[owner][1])
                for sig,hook in methods.items():raw=edit(raw,sig,hook)
                new[owner]=raw
            new[sr.MULTI]=sr.durable_save(old[sr.MULTI][1])
        if NEW in {"2.3.3-dev.22","2.3.3-dev.23"}:
            spec=importlib.util.spec_from_file_location("scroll249",root/"v2.3.3-dev.22/scroll249.py")
            pg=importlib.util.module_from_spec(spec);spec.loader.exec_module(pg)
            scope.require_unprotected([sh.PENDING+"->"+sh.INIT,sh.PENDING+"->run()V"])
            new[sh.PENDING]=edit(edit(new[sh.PENDING],sh.INIT,pg.deadline),"run()V",pg.paging)
        if NEW=="2.3.3-dev.23":
            spec=importlib.util.spec_from_file_location("startup250",root/"v2.3.3-dev.23/startup250.py")
            st=importlib.util.module_from_spec(spec);spec.loader.exec_module(st)
            scope.require_unprotected([st.METER+"->"+sig for sig in (st.INIT,st.NETWORK,st.TRANSFER)]+[st.ADAPT+"->"+st.THRESHOLD,sh.PENDING+"->run()V"])
            raw=old[st.METER][1]
            for sig,fn in ((st.INIT,st.initial),(st.NETWORK,st.initial),(st.TRANSFER,st.transfer)):
                raw=edit(raw,sig,fn)
            new[st.METER]=raw.rstrip()+"\n\n"+st.meter_methods()
            new[st.ADAPT]=edit(old[st.ADAPT][1],st.THRESHOLD,st.threshold)
            new[sh.PENDING]=edit(new[sh.PENDING],"run()V",st.retry)
        root_dex=patch_root(a.read("classes.dex"),w,cp)
        m.require(len(old)==8908 and not set(new)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper override/inventory")
        m.require(OWNER not in m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Donor overlaps delta")
        donorpath=w/"before/e/e/a/TabMotion241.smali"
        m.require(not donorpath.exists(),"Existing motion helper")
        donorpath.write_text(compiled[OWNER][1],encoding="utf-8")
        for name,raw in new.items():old[name][0].write_text(raw,encoding="utf-8")
        for name in prev.VERSIONS:
            path,raw=old[name];m.require(OLD in raw,"Missing version marker");path.write_text(raw.replace(OLD,NEW),encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(set(emitted)==set(old)|{OWNER},"Helper inventory")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=compiled[OWNER][1] if name==OWNER else new[name] if name in new else old[name][1].replace(OLD,NEW) if name in prev.VERSIONS else old[name][1]
            if prev.norm(want)!=prev.norm(actual):
                if NEW=="2.3.3-dev.23" and name==st.METER:
                    st.compare_meter(want,actual,name,relocations,prev.methods,v10.normalized_debug_positions,p.compare_class)
                elif name in new or name==OWNER:v10.compare_edited(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        if NEW=="2.3.3-dev.23":
            for name,sig,marker in ((st.METER,st.INIT,"->cachedInitial250("),(st.METER,st.NETWORK,"->cachedInitial250("),(st.METER,st.TRANSFER,"->recordSample250("),(st.ADAPT,st.THRESHOLD,"->headroom250("),(sh.PENDING,"run()V","->retry250(")):
                m.require(prev.methods(emitted[name][1])[sig].count(marker)==1,"Missing startup marker "+marker)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode();m.require(manifest.count(needle)==1,"Manifest version")
        updates={"classes.dex":root_dex,prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        jvm_updates=patch_jvm(a,w) if NEW in {"2.3.3-dev.13","2.3.3-dev.14","2.3.3-dev.15","2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else {}
        updates.update(jvm_updates)
        if NEW in {"2.3.3-dev.15","2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            updates["nicoid/method-delta.dex"]=patch_settings_delta(a.read("nicoid/method-delta.dex"),w,cp,NEW in {"2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"},NEW in {"2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"},NEW in {"2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"})
            m.require("prepareSettings242(Landroid/app/Activity;Landroid/os/Bundle;)V" in prev.methods(emitted[OWNER][1]) and "enterSettings242(Landroid/app/Activity;)V" in prev.methods(emitted[OWNER][1]),"Missing settings motion helper methods")
        if NEW in {"2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            m.require("enterBrowse243(Landroid/app/Activity;Landroid/view/View;)V" in prev.methods(emitted[OWNER][1]),"Missing browse motion helper")
        if NEW in {"2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            m.require("prepareCommon245(Landroid/app/Activity;Landroid/os/Bundle;)V" in prev.methods(emitted[OWNER][1]) and "enterCommon245(Landroid/app/Activity;Landroid/view/View;)V" in prev.methods(emitted[OWNER][1]),"Missing common motion helpers")
        if NEW in {"2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            for name,sig,markers in ((rh.REFRESH,rh.FINISH,("->findRow246(","->restorePosition246(")),(rh.JOB,"complete()V",("->snapshotCache246(","->restoreCache246("))):
                body=prev.methods(emitted[name][1])[sig]
                for marker in markers:m.require(body.count(marker)==1,"Missing refresh hook "+marker)
            for sig in ("findRow246(Ljava/util/ArrayList;Ljava/lang/String;I)I","restorePosition246(Landroid/widget/ListView;II)V","snapshotCache246(Landroid/widget/ListView;Ljava/util/ArrayList;)[Ljava/lang/Object;","restoreCache246(Landroid/widget/ListView;Ljava/util/ArrayList;[Ljava/lang/Object;)Z"):
                m.require(sig in prev.methods(emitted[OWNER][1]),"Missing refresh helper "+sig)
        if NEW in {"2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            capture_body=prev.methods(emitted[HOST][1])["capture()V"]
            pending_body=prev.methods(emitted[sh.PENDING][1])[sh.INIT]
            m.require(capture_body.count("->captureReady247(Landroid/widget/ListView;)Z")==1,"Missing capture readiness guard")
            if NEW in {"2.3.3-dev.22","2.3.3-dev.23"}:
                m.require(pending_body.count("->waitMillis249(Landroid/widget/ListView;)J")==1 and "0x44c" not in pending_body,"Missing native paging deadline")
            else:m.require(pending_body.count("0xfa0")==1 and "0x44c" not in pending_body,"Missing 4s pending deadline")
            m.require("MAX_WAIT_MS:J = 0xfa0L" in emitted[sh.POLICY][1],"Scroll policy constant differs from runtime deadline")
            m.require("captureReady247(Landroid/widget/ListView;)Z" in prev.methods(emitted[OWNER][1]),"Missing capture helper")
        if NEW in {"2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
            for owner,sig,marker in sr.MARKERS:
                m.require(prev.methods(emitted[owner][1])[sig].count(marker)==1,"Missing restart hook "+marker)
            m.require("saveExit248()V" in prev.methods(emitted[sr.MULTI][1]),"Missing durable exit save")
            for marker in ("markNative248(Landroid/widget/ListView;II)V","captureReady247(Landroid/widget/ListView;)Z","touch248(Landroid/app/Activity;Landroid/view/MotionEvent;)Landroid/widget/ListView;","persistExit248(Landroid/content/SharedPreferences;Ljava/lang/String;)Z"):
                m.require(marker in prev.methods(emitted[OWNER][1]),"Missing restart helper "+marker)
        if NEW in {"2.3.3-dev.22","2.3.3-dev.23"}:
            m.require(prev.methods(emitted[sh.PENDING][1])["run()V"].count("->page249(Landroid/widget/ListView;II)I")==1,"Missing native paging hook")
            for marker in ("page249(Landroid/widget/ListView;II)I","waitMillis249(Landroid/widget/ListView;)J","nextPage249(IIII)I","verticalIntent249(FFF)Z"):
                m.require(marker in prev.methods(emitted[OWNER][1]),"Missing paging helper "+marker)
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            m.require(b", expected=11425, sdk=" in b.read("classes.dex") and b", expected=11424, sdk=" not in b.read("classes.dex"),"Packaged pruning diagnostic is stale")
            m.require(("Version: "+NEW+"\r\n").encode() in b.read(prev.MANIFEST),"Packaged manifest version mismatch")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected member "+name)
            if NEW in {"2.3.3-dev.13","2.3.3-dev.14","2.3.3-dev.15","2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"}:
                m.require(set(jvm_updates)==set(JVM_CLASSES),"Missing JVM classes")
                m.require(b", expected=11425, sdk=" in b.read(JVM_CLASSES[0]),"Missing corrected JVM diagnostic")
                for name in names:
                    if name.endswith(".class") or name=="classes.dex":
                        m.require(b", expected=11424, sdk=" not in b.read(name),"Stale executable diagnostic: "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(emitted),"changed_classes":sorted(new),"added_classes":[OWNER],"unchanged_members":len(names)-len(updates),"jvm_sha256":{name:m.sha(data) for name,data in jvm_updates.items()},"audited_inventory":{"merged":16925,"post_prune":11425,"legacy_sdk":527,"removed":5500,"base_hash_unchanged":True},"root_sha256":m.sha(root_dex),
                "encoding_equivalent":relocations,"visual_feedback":"main tab underline movement and missing refresh anchor fallback" + ("; initial settings entry fade" if NEW in {"2.3.3-dev.15","2.3.3-dev.16","2.3.3-dev.17","2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else "") + ("; five browse list entry fades" if NEW=="2.3.3-dev.16" else "; four browse list entry fades; ranking audit preserved" if NEW=="2.3.3-dev.17" else "; six browse list entry fades; protected delta audit" if NEW in {"2.3.3-dev.18","2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else "") + ("; nearest URL anchor and cache scroll restoration" if NEW in {"2.3.3-dev.19","2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else "") + ("; valid rendered scroll snapshots and 4s bounded restore" if NEW in {"2.3.3-dev.20","2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else "") + ("; durable pause save and native tab touch-aware restore" if NEW in {"2.3.3-dev.21","2.3.3-dev.22","2.3.3-dev.23"} else "") + ("; bounded native lazy paging and deliberate scroll cancellation" if NEW in {"2.3.3-dev.22","2.3.3-dev.23"} else ""),"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS "+NEW+" tab motion and refresh identity",json.dumps(result),flush=True)
if __name__=="__main__":
    if len(sys.argv) not in (6,7):raise SystemExit("Usage: overlay.py BASE DONOR TOOLS OUT REPORT [VERSION]")
    build(*map(Path,sys.argv[1:6]),*sys.argv[6:])
