"""Local test candidate from hash-pinned v2.7.1; not a release action."""
from pathlib import Path
from zipfile import ZipFile
import copy, hashlib, json, os, subprocess, sys, tempfile

HERE = Path(__file__).resolve().parent
REV = HERE.parent
BASE = "df5e2433dc3e728d468d175ea678f2e1c9dfb9b92b659f62b4be15f6f70b6b10"
CANDIDATE = "541b1c5658991a5e1e5b435a1bc147fddb957d6e38839056c408ef8ee5279224"
OWNERS = ("SettingsBackup", "PatchVersion237")
MEMBER = "nicoid/helpers.mpe"
MANIFEST = "META-INF/MANIFEST.MF"

def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()

def require(ok, msg):
    if not ok:
        raise ValueError(msg)

def run(*args):
    subprocess.run(list(map(str,args)),check=True)

def build(parent,cache,out,*,version="2.7.2-dev.1",expected=CANDIDATE,dex_sha="07af29c6a7411e1b4778d2045b8bbebf4858e1c74f06db6e30591f43d59052c9",version_patch=None):
    require(version in ("2.7.2-dev.1","2.7.2"),"invalid promotion version")
    require(sha(parent)==BASE,"incorrect public parent")
    require(not out.exists(),"candidate exists")
    pins=json.loads((REV/"v2.6.3-dev.4/inputs.json").read_text())
    jars=sorted(k for k in pins if k.startswith("new/"))
    for k in jars+["deps/ecj.jar"]:
        require(sha(cache/k)==pins[k]["sha256"],"unverified tool "+k)
    cp=os.pathsep.join(str(cache/k) for k in jars)
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        work=Path(t)
        old=work/"old.dex";donor=work/"donor.dex";new=work/"new.dex"
        before=work/"before";after=work/"after";tool=work/"tool";tool.mkdir()
        types=",".join("Le/e/a/"+n+";" for n in OWNERS)
        with ZipFile(parent) as source:
            require(source.testzip() is None,"invalid parent ZIP")
            old.write_bytes(source.read(MEMBER))
            run("java","-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",types,old,"-o",before)
            for name in OWNERS:
                rel=Path("e/e/a")/(name+".smali");dst=after/rel;dst.parent.mkdir(parents=True,exist_ok=True)
                run("patch","--batch","--forward","--fuzz=0","--silent","-o",dst,before/rel,(version_patch if name=="PatchVersion237" and version_patch is not None else HERE/"patches"/(name+".patch")))
            run("java","-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",after,"-o",donor)
            run("java","-jar",cache/"deps/ecj.jar","-17","-proc:none","-cp",cp,"-d",tool,REV/"v2.6.3-dev.9/OverlayDex9.java")
            plan=work/"plan.tsv";plan.write_text("".join("Le/e/a/"+n+";\treplace\n" for n in OWNERS))
            run("java","-Xmx512m","-cp",str(tool)+os.pathsep+cp,"OverlayDex9","28",old,donor,plan,new)
            require(sha(new)==dex_sha,"unexpected DEX")
            candidate=work/"candidate.mpp"
            with ZipFile(candidate,"w") as target:
                for entry in source.infolist():
                    data=source.read(entry)
                    if entry.filename==MEMBER:
                        data=new.read_bytes()
                    elif entry.filename==MANIFEST:
                        old_version=b"\r\nVersion: 2.7.1\r\n"
                        require(data.count(old_version)==1,"manifest version anchor")
                        data=data.replace(old_version,("\r\nVersion: "+version+"\r\n").encode())
                    target.writestr(copy.copy(entry),data)
            with ZipFile(candidate) as z:
                require(z.testzip() is None and z.namelist()==source.namelist(),"candidate inventory")
                require({n for n in z.namelist() if z.read(n)!=source.read(n)}=={MEMBER,MANIFEST},"unexpected payload edits")
            require(sha(candidate)==expected,"candidate hash mismatch")
            os.replace(candidate,out)
    print("PASS local reproducible candidate",sha(out))

if __name__=="__main__":
    build(*(Path(p).resolve() for p in sys.argv[1:]))
