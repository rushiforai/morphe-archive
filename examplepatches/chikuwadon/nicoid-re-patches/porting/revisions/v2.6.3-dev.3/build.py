"""Rebuild dev.3 source semantics from dev.2. The pinned assembler normalizes DEX item order."""
import argparse, copy, hashlib, json, subprocess, tempfile, zipfile
from pathlib import Path

def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    for arg in ("base", "legacy_tools", "output"):
        ap.add_argument(arg, type=Path)
    args = ap.parse_args()
    base, tools, output = (v.resolve() for v in vars(args).values())
    here = Path(__file__).resolve().parent
    expected = "97c8e15fbf10af567216c2a5aecd019c350c469319553fe9c7994a7b2a422015"
    if digest(base) != expected:
        raise ValueError("expected the reproducible dev.2 input")
    pins = json.loads((here.parent/"v2.6.3-dev.2/inputs.json").read_text())
    if sorted(digest(f) for f in tools.glob("*.jar")) != sorted(x["sha256"] for x in pins):
        raise ValueError("legacy assembler classpath mismatch")
    def dex(command, *args):
        subprocess.run(["java","-Xmx1200m","-cp",str(tools/"*"),"org.jf."+command+".Main",
                        *map(str,args)],check=True)
    with zipfile.ZipFile(base) as z, tempfile.TemporaryDirectory() as d:
        tmp=Path(d)
        helper="nicoid/helpers.mpe"
        mf="META-INF/MANIFEST.MF"
        slab=tmp/"helpers.dex"
        tree=tmp/"tree"
        slab.write_bytes(z.read(helper))
        dex("baksmali","d","-a","28","-j","4",slab,"-o",tree)
        subprocess.run(["patch","--batch","--fuzz=0","-p0","-i",str(here/"menu.patch")],cwd=tree,check=True)
        dex("smali","a","-a","28","-j","1",tree,"-o",slab)
        old=b"Version: 2.6.3-dev.2\r\n"
        if z.read(mf).count(old)!=1:
            raise ValueError("unexpected manifest")
        entries={helper:slab.read_bytes(),mf:z.read(mf).replace(old,old.replace(b"dev.2",b"dev.3"))}
        # Reproduce the original dev.3 ZIP encoder, including its level.
        with zipfile.ZipFile(output,"w") as out:
            for item in z.infolist():
                out.writestr(copy.copy(item),entries.get(item.filename,z.read(item)),compresslevel=6)
    if digest(output)!="cd9c8e8758cbab713288fc44290adfc80133c9ff072dbeacc27c5c5a783c8949":
        raise ValueError("rebuilt dev.3 candidate differs")
    print("dev.3 reproduction",digest(output))
if __name__=="__main__":
    main()
