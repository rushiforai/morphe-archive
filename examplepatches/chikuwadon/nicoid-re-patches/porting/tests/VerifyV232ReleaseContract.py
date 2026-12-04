#!/usr/bin/env python3
"""Check the same v2.3.2 release contract in all stable verification routes."""
import json
import re
import subprocess
from pathlib import Path

root=Path(__file__).resolve().parents[2]
def read(name):return (root/name).read_text(encoding="utf-8")
def require(ok,msg):
    if not ok:raise AssertionError(msg)
guard="2[.]3[.]2[[:space:]]*$"
prepare=".github/scripts/prepare-v2.3.2-mpp.sh"
verify=".github/scripts/verify-v2.3.2-prepared-release.py"
for name in ("verify-main.yml","release.yml","verify-release-mpp.yml","codeql-advanced.yml"):
    s=read(".github/workflows/"+name)
    require(guard in s and prepare in s,"Missing v2.3.2 routing in "+name)
    if name!="verify-release-mpp.yml":
        require(verify in s,"Missing v2.3.2 prepared verification in "+name)
    require("VerifyV232ReleaseContract.py" in s,"Missing shared contract: "+name)
require("VerifyCanonicalHelpers.py" in read(".github/workflows/private-build.yml"),"Development helper ownership missing")
require('version=="2.3.2":raise ValueError' in read("porting/revisions/v2.3.0-release/tools/stage.py"),"Obsolete payload guard missing")
require("verify-release-mpp.py\" check 2.3.2" in read("porting/revisions/v2.3.0-release/gradle/stage.sh"),"Gradle resource stage must require locked MPP")
cfg=json.loads(read(".releaserc"))
cmd=next(x[1]["prepareCmd"] for x in cfg["plugins"] if isinstance(x,list) and x[0]=="@semantic-release/exec")
require(cmd.startswith('if [ "${nextRelease.version}" = "2.3.2" ]; then python3 '+verify+' 2.3.2;'),"semantic-release would rebuild reviewed MPP")
for name in (prepare,"porting/revisions/v2.3.2-release/rebuild_dev8.sh","porting/revisions/v2.3.0-release/gradle/stage.sh"):
    subprocess.run(["bash","-n",str(root/name)],check=True)
for name in (verify,"porting/revisions/v2.3.2-release/promote.py",".github/scripts/verify-release-mpp.py"):
    compile(read(name),name,"exec")
require((root/".github/release-notes/v2.3.2.md").is_file(),"Missing release notes")
print("PASS shared v2.3.2 release routes, syntax, approval lock and development ownership contract")
