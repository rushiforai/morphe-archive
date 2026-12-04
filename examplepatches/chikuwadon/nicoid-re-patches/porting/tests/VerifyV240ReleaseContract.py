#!/usr/bin/env python3
import json, subprocess
from pathlib import Path
root=Path(__file__).resolve().parents[2]
def read(p): return (root/p).read_text(encoding="utf-8")
prepare=".github/scripts/prepare-v2.4.0-mpp.sh"
verify=".github/scripts/verify-v2.4.0-prepared-release.py"
for f in ("verify-main.yml","release.yml","verify-release-mpp.yml"):
    s=read(".github/workflows/"+f)
    assert "2[.]4[.]0[[:space:]]*$" in s and "VerifyV240ReleaseContract.py" in s
    if f!="verify-release-mpp.yml": assert prepare in s and verify in s
assert "|2[.]4[.]0)" in read(".github/workflows/codeql-advanced.yml")
cfg=json.loads(read(".releaserc"))
cmd=next(x[1]["prepareCmd"] for x in cfg["plugins"] if isinstance(x,list) and x[0]=="@semantic-release/exec")
assert 'elif [ "${nextRelease.version}" = "2.4.0" ]; then python3 '+verify+' 2.4.0;' in cmd
assert 'verify-release-mpp.py" check 2.4.0' in read("porting/revisions/v2.3.0-release/gradle/stage.sh")
assert "24a3f961fdbf70bfaee6774d8b31f16891ddf5afc70f8d181210387dffd009ae" in read(prepare) and "24a3f961fdbf70bfaee6774d8b31f16891ddf5afc70f8d181210387dffd009ae" in read("porting/revisions/v2.4.0-release/promote.py")
for p in (prepare,"porting/revisions/v2.3.0-release/gradle/stage.sh"):
    subprocess.run(["bash","-n",str(root/p)],check=True)
for p in (verify,"porting/revisions/v2.4.0-release/promote.py",".github/scripts/verify-release-mpp.py"):
    compile(read(p),p,"exec")
assert (root/".github/release-notes/v2.4.0.md").is_file()
print("PASS stable release contract and immutable candidate gates")
