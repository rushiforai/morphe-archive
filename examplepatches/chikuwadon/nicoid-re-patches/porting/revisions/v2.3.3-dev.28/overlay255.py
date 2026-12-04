import copy, importlib.util, json, subprocess, sys
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
REV=Path(__file__).resolve().parent
ROOT=REV.parents[2]
sys.path.insert(0,str(ROOT/".github/scripts"))
from verify_runtime_inventory import verify_bundle,dex_inventory,INVENTORIES,EXECUTABLES_27 as EXECUTABLES
from verify_android_mpp import validate_manager_dex
sys.path.insert(0,str(REV.parent/"v2.3.3-dev.25"))
import back252
sys.path.insert(0,str(REV.parent/"v2.3.3-dev.11"))
spec=importlib.util.spec_from_file_location("dev11_overlay",REV.parent/"v2.3.3-dev.11/overlay.py")
old=importlib.util.module_from_spec(spec);spec.loader.exec_module(old)
BASE="03fa53e79442cb44ed634015035e29144b16fbfef24a1d6a2551f396414ffcda"
OLD="2.3.3-dev.27"; NEW="2.3.3-dev.28"
LEGACY="Lapp/nicoid/patches/LegacyOkHttpPrune262;"
JVM="app/nicoid/patches/LegacyOkHttpPrune262.class"
SIG="supportedModernPatcher(Ljava/lang/String;)Z"
require=back252.require
def digest(b):return sha256(b).hexdigest()
EXTRA="compilerFingerprint255(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;"
def patch_root(data,w,cp,donor):
    require(digest(data)==EXECUTABLES["classes.dex"],"Root DEX baseline mismatch")
    before=old.m.disassemble(data,w/"root-before",cp)
    raw=before[LEGACY][1];body=old.prev.methods(raw)[SIG]
    compiled=old.m.disassemble(donor.read_bytes(),w/"donor",cp)
    require(set(compiled)=={LEGACY},"Unexpected donor class inventory")
    methods=old.prev.methods(compiled[LEGACY][1])
    require(set(methods)=={SIG,EXTRA,"<init>()V"} and EXTRA not in old.prev.methods(raw),"Unexpected donor method inventory")
    want=raw.replace(body,methods[SIG],1).rstrip()+"\n\n"+methods[EXTRA]
    require(want!=raw,"No root change")
    before[LEGACY][0].write_text(want,encoding="utf-8")
    dest=w/"root-fixed.dex"
    subprocess.run(["java","-Xmx900m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"root-before")],check=True,timeout=90)
    result=dest.read_bytes();after=old.m.disassemble(result,w/"root-after",cp)
    require(before.keys()==after.keys() and len(after)==29,"Root class inventory changed")
    for name,(_,actual) in after.items():
        expected=want if name==LEGACY else before[name][1]
        if old.prev.norm(expected)!=old.prev.norm(actual):
            # Sequential baksmali labels are already stable; use the strict
            # encoding comparator on all methods, including packed-switch payloads.
            # Do not normalize a payload target as though it were a declaration.
            old.p.compare_class(expected,actual,name,[])
    require(dex_inventory(result)==INVENTORIES["classes.dex"],"Root DEX inventory changed")
    return result
def build(base,out,report,w,tools,donor_class,donor_dex):
    require(digest(base.read_bytes())==BASE,"Not exact dev.27 MPP")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")));require(cp,"Missing pinned smali")
    with ZipFile(base) as a:
        verify_bundle(a,OLD);names=a.namelist()
        require(a.testzip() is None and len(names)==len(set(names))==87,"Baseline inventory")
        jvm_in=w/"legacy-in.class";jvm_out=w/"legacy-out.class";jvm_in.write_bytes(a.read(JVM))
        subprocess.run(["java","--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED",str(REV/"MergePolicy255.java"),str(jvm_in),str(donor_class),str(jvm_out)],check=True,timeout=90)
        back252.OLD,back252.NEW=OLD,NEW
        manifest=a.read("META-INF/MANIFEST.MF");needle=("Version: "+OLD+"\r\n").encode()
        require(manifest.count(needle)==1,"Wrong baseline version")
        updates={"classes.dex":patch_root(a.read("classes.dex"),w,cp,donor_dex),JVM:jvm_out.read_bytes(),
                 "nicoid/helpers.mpe":back252.version_dex(a.read("nicoid/helpers.mpe")),
                 "META-INF/MANIFEST.MF":manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            require(b.testzip() is None and b.namelist()==names,"MPP inventory changed")
            for name in names:require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP change "+name)
            validate_manager_dex(b.read("classes.dex"))
            for name,expected in INVENTORIES.items():require(dex_inventory(b.read(name))==expected,"Inventory mismatch "+name)
            for name,expected in EXECUTABLES.items():
                if name not in ("classes.dex",JVM):require(digest(b.read(name))==expected,"Unrelated executable changed")
    result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":digest(out.read_bytes()),"bytes":out.stat().st_size,
            "root_sha256":digest(updates["classes.dex"]),"jvm_sha256":digest(updates[JVM]),"unchanged_members":83,
            "compatibility":"known versions or identical compiler namespace fingerprints","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dual-format compiler fingerprint policy",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
