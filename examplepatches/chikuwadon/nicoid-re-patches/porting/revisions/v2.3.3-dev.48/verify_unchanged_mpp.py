"""Local actual cross-version APK application; no upload, no MPP rebuild.

Usage: python verify_unchanged_mpp.py stock.apk candidate.mpp desktop-2.6.1.jar desktop-2.6.3.jar output-directory
Requires Java compatible with both Desktop releases. Outputs remain local.
"""
import hashlib,struct,subprocess,sys
from pathlib import Path
from zipfile import ZipFile
STOCK="17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce"
RUNTIMES={
 "2.8.1":"acf9a0e8bf446500456a8225de638eedff7771177032181e0e1e4174f7633a12",
 "2.8.2":"21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628",
}
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def require(ok,msg):
    if not ok:raise ValueError(msg)
def classes(b):
    require(b[:4]==b"dex\n" and struct.unpack_from("<I",b,32)[0]==len(b),"Invalid DEX")
    u=lambda i:struct.unpack_from("<I",b,i)[0]
    ns,so,nt,to,nc,co=u(56),u(60),u(64),u(68),u(96),u(100)
    require(0<nc and co+32*nc<=len(b) and so+4*ns<=len(b) and to+4*nt<=len(b),"Invalid DEX tables")
    result=set()
    for i in range(nc):
        t=u(co+32*i);require(t<nt,"Invalid type")
        s=u(to+4*t);require(s<ns,"Invalid string")
        p=u(so+4*s)
        for _ in range(5):
            x=b[p];p+=1
            if x<128:break
        else:raise ValueError("Invalid string length")
        name=b[p:b.index(b"\0",p)].decode("ascii")
        require(name.startswith("L") and name.endswith(";") and name not in result,"Invalid or duplicate class")
        result.add(name)
    return result
def inventory(apk):
    import re
    with ZipFile(apk) as z:
        names=z.namelist()
        require(len(names)==len(set(names)) and z.testzip() is None,"Invalid output APK")
        require("AndroidManifest.xml" in names and "resources.arsc" in names,"Missing APK resources")
        dex=[n for n in names if re.fullmatch(r"classes(?:[2-9]|[1-9][0-9]+)?\.dex",n)]
        result=set()
        for n in dex:
            part=classes(z.read(n));require(not result&part,"Duplicate output class");result|=part
        require(len(result)==18204,"Unexpected class count "+str(len(result)))
        return result
def main(stock,mpp,old,new,output):
    require(digest(stock)==STOCK,"Wrong stock APK")
    initial=digest(mpp)
    output.mkdir(parents=True,exist_ok=False)
    baseline=None
    for (version,expected),jar in zip(RUNTIMES.items(),(old,new)):
        require(digest(jar)==expected,"Unreviewed Desktop JAR "+version)
        work=output/version;work.mkdir()
        # Each execution uses the exact same MPP bytes and stock APK,
        # with an independent Desktop working directory.
        apk=work/"input.apk";apk.write_bytes(stock.read_bytes())
        candidate=work/"patches.mpp";candidate.write_bytes(mpp.read_bytes())
        require(digest(candidate)==initial,"MPP copy changed")
        with (work/"patch.log").open("wb") as log:
            subprocess.run(["java","-jar",str(jar.resolve()),"patch","-p",str(candidate.resolve()),str(apk.resolve())],cwd=work,stdout=log,stderr=subprocess.STDOUT,check=True,timeout=600)
        out=[p for p in work.glob("*.apk") if p!=apk]
        require(len(out)==1,"Expected one output APK; inspect local log")
        result=inventory(out[0])
        require(digest(candidate)==initial and digest(mpp)==initial,"MPP changed")
        if baseline is None:baseline=result
        else:require(result==baseline,"Class inventory differs across actual runtimes")
        print("PASS actual Patcher "+version+" same MPP "+initial+" classes="+str(len(result)))
if __name__=="__main__":
    if len(sys.argv)!=6:raise SystemExit(__doc__)
    main(*map(lambda s:Path(s).resolve(),sys.argv[1:]))
