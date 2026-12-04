#!/usr/bin/env python3
import copy,json,sys
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
from back252 import *
def build(base,out,report):
    require(sha256(base.read_bytes()).hexdigest()==BASE,"Not device-reviewed dev.24")
    with ZipFile(base) as a:
        names=a.namelist()
        require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid base MPP")
        manifest=a.read("META-INF/MANIFEST.MF");needle=("Version: "+OLD+"\r\n").encode()
        require(manifest.count(needle)==1,"Version metadata mismatch")
        updates={"nicoid/resources.zip":resource_zip(a.read("nicoid/resources.zip")),
                 "nicoid/helpers.mpe":version_dex(a.read("nicoid/helpers.mpe")),
                 "META-INF/MANIFEST.MF":manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP change "+name)
    result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":sha256(out.read_bytes()).hexdigest(),"bytes":out.stat().st_size,
            "enabled_activities":[ACTIVITY],"other_resources_unchanged":True,"unchanged_members":len(names)-len(updates),
            "runtime_code_unchanged_except_version_strings":True,"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS scoped Predictive Back manifest",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
