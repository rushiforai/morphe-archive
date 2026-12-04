"""CI recovery and AndroidX inventory: retain the exact accepted runtime."""
import copy,json,sys
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
from audit_dispatch266 import report as dispatch_report
from audit_back265 import audit,ax,require

BASE="4b65145a1629c1e58c745d9fc4ea9370553c2f2d8a0c84fed7547d269d0f10f5"
OLD="2.3.3-dev.38";NEW="2.3.3-dev.39"
def build(base,out,report,scope):
    require(sha256(base.read_bytes()).hexdigest()==BASE,"Not exact accepted dev.38")
    with ZipFile(base) as a:
        names=a.namelist()
        require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid MPP")
        before=dispatch_report(a)
        ax.OLD,ax.NEW=OLD,NEW
        manifest=a.read("META-INF/MANIFEST.MF")
        needle=("Version: "+OLD+"\r\n").encode()
        require(manifest.count(needle)==1,"Version metadata")
        updates={"nicoid/helpers.mpe":ax.version_dex(a.read("nicoid/helpers.mpe")),
                 "META-INF/MANIFEST.MF":manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():
                z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:
                require(b.read(name)==updates.get(name,a.read(name)),"Unexpected member change "+name)
            require(dispatch_report(b)==before,"Effective Back inventory changed")
    scope.write_text(json.dumps(before,indent=2)+"\n")
    result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":sha256(out.read_bytes()).hexdigest(),
            "bytes":out.stat().st_size,"unchanged_members":85,"runtime_behavior_change":False,
            "enabled_activities":before["effective_app_back"]["enabled_activities"],"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n")
    print("AndroidX Back inventory:",json.dumps(before["androidx_summary"],sort_keys=True),flush=True)
    print("PASS dev.39 CI recovery and AndroidX inventory",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
