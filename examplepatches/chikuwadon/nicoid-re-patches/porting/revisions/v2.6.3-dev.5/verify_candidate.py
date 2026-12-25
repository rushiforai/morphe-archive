"""Verify the candidate container against the proved dev.4 control; includes all executable subarchives."""
import argparse, hashlib, io, re, struct, sys, zipfile, zlib
from pathlib import Path
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[2]/".github/scripts"))
from verify_android_mpp import validate_mpp
def require(condition,message):
    if not condition:raise ValueError(message)
def valid_dex(name,data):
    require(data[:4]==b"dex\n" and data[7]==0 and len(data)>=112,name+": not DEX")
    require(int.from_bytes(data[32:36],"little")==len(data),name+": size field")
    require(hashlib.sha1(data[32:]).digest()==data[12:32] and (zlib.adler32(data[12:])&0xffffffff)==int.from_bytes(data[8:12],"little"),name+": invalid DEX envelope")
    require(int.from_bytes(data[88:92],"little")<=65535,name+": method capacity")
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument("base",type=Path);p.add_argument("candidate",type=Path);args=p.parse_args()
    baseline=args.base; candidate=args.candidate
    require(hashlib.sha256(baseline.read_bytes()).hexdigest()=="057bf59fdee438afd920f3336e682b88a4d22f9f97542464c87fb7f74520f59b","wrong baseline")
    validate_mpp(candidate,"2.6.3-dev.5")
    with zipfile.ZipFile(baseline) as z, zipfile.ZipFile(candidate) as w:
        old,new=set(z.namelist()),set(w.namelist())
        require(len(new)==len(w.namelist()) and not w.testzip(),"duplicate or corrupt member")
        allow={"META-INF/MANIFEST.MF","nicoid/helpers.mpe","classes.dex","app/nicoid/patches/LegacyOkHttpPrune262.class","nicoid/cast-sdk.zip","nicoid/material-slider.mpe","app/nicoid/patches/MaterialPilotExtension.class","nicoid/method-delta.dex"}
        changed=(old^new)|{n for n in old&new if w.read(n)!=z.read(n)}
        require(all(n in allow or n.startswith("META-INF/nicoid-cast/") for n in changed),"unexpected changed member: "+str(sorted(changed-allow)[:6]))
        def walk(arc, prefix):
            count=0
            for n in arc.namelist():
                if n.endswith((".dex",".mpe")):
                    b=arc.read(n);valid_dex(prefix+n,b);count+=1
                elif n.endswith(".zip"):
                    with zipfile.ZipFile(io.BytesIO(arc.read(n))) as nested: count+=walk(nested,prefix+n+"!")
            return count
        count=walk(w,"")
        require(w.read("classes.dex")[:8]==b"dex\n038\0","Android 8 loader DEX")
        dev4=next(s for s in z.read("META-INF/MANIFEST.MF").splitlines() if s.startswith(b"Version: "))
        mf=w.read("META-INF/MANIFEST.MF")
        require(mf==z.read("META-INF/MANIFEST.MF").replace(dev4,b"Version: 2.6.3-dev.5"),"manifest field changed")
        for name in ("DurationProbe","DurationBridge","NetworkGate"):
            require(not any(("L"+q+name+";").encode() in w.read("nicoid/helpers.mpe") for q in ("e/e/a/","test/")),"test fixture in runtime")
        print("Candidate-only gate:",count,"validated DEX;",len(changed),"changed members; manifest/outer DEX/test exclusion passed")
if __name__=="__main__":main()
