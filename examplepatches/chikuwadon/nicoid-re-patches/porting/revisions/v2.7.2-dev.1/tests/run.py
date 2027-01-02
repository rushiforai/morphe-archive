"""Actual MPP-derived host regression using local pinned tooling."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, json, os, subprocess, sys, tempfile

HERE=Path(__file__).resolve().parent
REV=HERE.parents[1]
mpp,projector,cache=map(lambda p:Path(p).resolve(),sys.argv[1:])
pins=json.loads((REV/"v2.6.3-dev.4/inputs.json").read_text())
for key in ("deps/ecj.jar","deps/api28.jar"):
    if hashlib.sha256((cache/key).read_bytes()).hexdigest()!=pins[key]["sha256"]:
        raise ValueError("tool hash mismatch: "+key)
with tempfile.TemporaryDirectory() as t:
    work=Path(t);out=work/"classes";host=work/"android-host.jar"
    subprocess.run([sys.executable,"-B",HERE/"project.py",mpp,projector,out],check=True)
    # JVM bootstrap classes must not be shadowed by Android framework classes.
    with ZipFile(cache/"deps/api28.jar") as source,ZipFile(host,"w") as target:
        for n in source.namelist():
            if n.startswith(("android/","org/json/","com/android/internal/","libcore/")) and n.endswith(".class"):
                target.writestr(n,source.read(n))
    stubs=REV/"v2.6.4-dev.6/qa/backup-host/stubs"
    cp=os.pathsep.join(map(str,(out,host)))
    subprocess.run(["java","-jar",cache/"deps/ecj.jar","-8","-nowarn","-proc:none","-cp",cp,"-d",out,
                  stubs/"android/os/Handler.java",stubs/"android/os/Looper.java",
                  stubs/"androidx/swiperefreshlayout/widget/SwipeRefreshLayout.java",
                  HERE/"BackupBooleanCases.java"],check=True)
    subprocess.run(["java","-Xverify:all","-cp",cp,"e.e.a.BackupBooleanCases"],check=True)
