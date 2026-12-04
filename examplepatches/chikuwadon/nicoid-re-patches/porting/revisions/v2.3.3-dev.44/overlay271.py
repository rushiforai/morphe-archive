#!/usr/bin/env python3
import copy,importlib.util,json,sys,subprocess,tempfile
from pathlib import Path
from zipfile import ZipFile
import hooks271 as h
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
OLD="2.3.3-dev.43";NEW="2.3.3-dev.44"
BASE="42ccfefb6fc3ce6bb4a72bbadd6ac61883830958b909306f205f618bdfb17708"
P=h.P;Q=h.Q
DONOR="Le/e/a/Quality271;"
PATCHES={
 Q:{"outputs(Ljava/lang/Object;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;":h.outputs,
    "select(Ljava/lang/Object;Ljava/lang/Object;)Z":h.selection},
 "Le/e/a/ModernEnhancements;":{"settings(Landroid/preference/PreferenceActivity;)V":h.normal},
 "Le/e/a/SettingsPlacement233;":{"finish(Landroid/preference/PreferenceActivity;)V":h.settings},
 P:{"initial(Ljava/lang/Object;Ljava/lang/Object;)V":h.initial},
 h.D:{h.SIG:h.video},
}
def normalize_accessor_comment(raw):
    # baksmali emits this annotation only when the referenced accessor's
    # owner is present in the same DEX. The donor is disassembled alone.
    note="    # getter for: Le/e/a/Media3VideoPlayer;->player:Landroidx/media3/exoplayer/ExoPlayer;"
    invoke="    invoke-static {p0}, Le/e/a/Media3VideoPlayer;->access$2(Le/e/a/Media3VideoPlayer;)Landroidx/media3/exoplayer/ExoPlayer;"
    sig="player271(Ljava/lang/Object;)Landroidx/media3/exoplayer/ExoPlayer;"
    body=prev.methods(raw).get(sig)
    if body is None:return raw
    if note not in body:return raw
    m.require(body.count(note)==1 and body.count(invoke)==1 and note+"\n"+invoke in body,"Unexpected accessor annotation")
    return raw.replace(body,body.replace(note+"\n","",1),1)

def build(base,donor,tools,out,report):
    h.test()
    m.require(m.sha(base.read_bytes())==BASE,"Expected exact dev.43")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Bad baseline archive")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)=={DONOR},"Unexpected class inventory")
        changed={}
        for owner,methods in PATCHES.items():
            raw=old[owner][1];orig=prev.methods(raw)
            for sig,fn in methods.items():
                m.require(sig in orig,"Missing exact method "+owner+sig)
                new=fn(orig[sig]);m.require(new!=orig[sig],"Missing intended hook "+sig)
                raw=raw.replace(orig[sig],new,1)
            changed[owner]=raw
        raw=changed[P];orig=prev.methods(raw)
        donor_raw=compiled[DONOR][1].replace(DONOR,P);methods=prev.methods(donor_raw)
        m.require(not any(line.startswith(".field ") for line in donor_raw.splitlines()),"Unexpected donor fields")
        expected={"player271(Ljava/lang/Object;)Landroidx/media3/exoplayer/ExoPlayer;",
          "better271(IIIII)Z","parameters271(Landroidx/media3/exoplayer/ExoPlayer;II)Landroidx/media3/common/TrackSelectionParameters$Builder;",
          "apply271(Landroidx/media3/exoplayer/ExoPlayer;Landroidx/media3/common/TrackSelectionParameters$Builder;)V",
          "initial271(Ljava/lang/Object;Ljava/lang/Object;)V","fixedDefinition271(Landroid/util/Pair;Landroidx/media3/common/TrackSelectionParameters;)Landroid/util/Pair;",
          "select271(Ljava/lang/Object;Ljava/lang/Object;)Z","index271([Ljava/lang/CharSequence;Ljava/lang/String;)I",
          "insert271([Ljava/lang/CharSequence;ILjava/lang/CharSequence;)[Ljava/lang/CharSequence;",
          "remove271([Ljava/lang/CharSequence;I)[Ljava/lang/CharSequence;",
          "normalEntries271(Landroid/preference/ListPreference;[Ljava/lang/CharSequence;)V",
          "installAuto271(Landroid/preference/PreferenceActivity;)V"}
        m.require(set(methods)==expected|{"<init>()V"},"Unexpected donor methods")
        for sig in sorted(expected):
            m.require(sig not in orig,"Duplicate donor method "+sig);raw+="\n"+methods[sig]+"\n"
        changed[P]=raw
        m.require(not set(changed)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper overlaps protected delta")
        for name in prev.VERSIONS:
            raw=old[name][1];m.require(OLD in raw,"Missing current version");changed[name]=raw.replace(OLD,NEW)
        for name,raw in changed.items():old[name][0].write_text(raw,encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(set(emitted)==set(old),"Helper inventory changed")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=changed.get(name,old[name][1])
            if prev.norm(want)!=prev.norm(actual):
                if name in changed:
                    if name==P:
                        want=normalize_accessor_comment(want)
                        actual=normalize_accessor_comment(actual)
                    base269.compare(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"MPP manifest version")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            verify_bundle(b,NEW)
            m.require(b.testzip() is None and b.namelist()==names,"MPP layout")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
          "classes":len(emitted),"changed_classes":sorted(changed),"unchanged_members":len(names)-len(updates),
          "encoding_equivalent":relocations,"device_verified":False,"back_scope_unchanged":True}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.44 exact overlay",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
