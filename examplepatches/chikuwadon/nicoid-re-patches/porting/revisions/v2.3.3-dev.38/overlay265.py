"""Audit-only candidate: preserve dev.37 behavior, change version strings only."""
import copy,json,sys
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
from audit_back265 import audit,ax,require

BASE="ac1f4cf10e3c18b53aa45c1ae63aad906321376163eda1c456101a31bae20b37"
OLD="2.3.3-dev.37";NEW="2.3.3-dev.38"
def build(base,out,report,scope):
    require(sha256(base.read_bytes()).hexdigest()==BASE,"Not exact accepted dev.37")
    with ZipFile(base) as a:
        names=a.namelist()
        require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid MPP")
        before=audit(a)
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
            require(audit(b)==before,"Effective Back inventory changed")
    scope.write_text(json.dumps(before,indent=2)+"\n")
    result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":sha256(out.read_bytes()).hexdigest(),
            "bytes":out.stat().st_size,"unchanged_members":85,"runtime_behavior_change":False,
            "enabled_activities":before["enabled_activities"],"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS dev.38 effective Back audit",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
