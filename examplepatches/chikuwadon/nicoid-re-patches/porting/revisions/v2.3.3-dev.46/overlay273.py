"""Build from the exact device-accepted dev.45 MPP."""
import copy,json,sys
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
import metadata273 as m
REV=Path(__file__).resolve().parent
sys.path.insert(0,str(REV.parents[2]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
from verify_android_mpp import validate_manager_dex
sys.path.insert(0,str(REV.parent/"v2.3.3-dev.25"))
import back252
OLD="2.3.3-dev.45";NEW="2.3.3-dev.46"
BASE="0152aa00030758acad92c3a4a1188b56d560cba33e81c3ef6778e934eed03839"
JVM="app/nicoid/patches/LegacyOkHttpPrune262.class"
def build(base,out,report):
    m.require(m.digest(base.read_bytes())==BASE,"Expected exact accepted dev.45")
    with ZipFile(base) as a:
        verify_bundle(a,OLD);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline archive")
        jvm,dex=m.test(a.read(JVM),a.read("classes.dex"))
        back252.OLD,back252.NEW=OLD,NEW
        manifest=a.read("META-INF/MANIFEST.MF");needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"MPP manifest version")
        updates={JVM:jvm,"classes.dex":dex,"nicoid/helpers.mpe":back252.version_dex(a.read("nicoid/helpers.mpe")),
          "META-INF/MANIFEST.MF":manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            verify_bundle(b,NEW);validate_manager_dex(b.read("classes.dex"))
            m.require(b.testzip() is None and b.namelist()==names,"MPP layout changed")
            for n in names:m.require(b.read(n)==updates.get(n,a.read(n)),"Unexpected member "+n)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.digest(out.read_bytes()),
          "bytes":out.stat().st_size,"root_sha256":m.digest(dex),"jvm_sha256":m.digest(jvm),
          "unchanged_members":len(names)-len(updates),"compatibility":"optional version metadata; unchanged structural ABI and live state guards",
          "device_verified":False,"back_scope_unchanged":True}
    report.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.46 dual runtime metadata correction",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
