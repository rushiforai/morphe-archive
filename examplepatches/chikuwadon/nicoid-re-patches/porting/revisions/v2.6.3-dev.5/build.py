"""Assemble the dev.5 application overlay on the exact dev.4 MPP, not the generic Gradle output."""
import argparse, copy, hashlib, json, re, subprocess, sys, tempfile, zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
OLD="2.6.3-dev.4"
VERSION="2.6.3-dev.5"
BASE_SHA="057bf59fdee438afd920f3336e682b88a4d22f9f97542464c87fb7f74520f59b"
NEW=("Le/e/a/PlaylistLength263;","Le/e/a/MiniGeometry263;","Le/e/a/MiniPolicy263;")
PINNED=HERE.parent/"v2.6.3-dev.4/inputs.json"
HELPER="nicoid/helpers.mpe"
INDEX="app/nicoid/patches/LegacyOkHttpPrune262.class"
MF="META-INF/MANIFEST.MF"
def once(src,before,after):
    if src.count(before)!=1: raise ValueError("missing or ambiguous patch anchor")
    return src.replace(before,after)
def run(*args,**kw):
    subprocess.run([str(x) for x in args],check=True,**kw)
def hashed(path): return hashlib.sha256(path.read_bytes()).hexdigest()
def main():
    ap=argparse.ArgumentParser(description=__doc__)
    for name in ("dev4","tools","output"): ap.add_argument(name,type=Path)
    args=ap.parse_args()
    base,tools,out=[p.resolve() for p in vars(args).values()]
    if hashed(base)!=BASE_SHA: raise ValueError("wrong dev.4 MPP")
    pins=json.loads(PINNED.read_text())
    for k,spec in pins.items():
        if hashed(tools/k)!=spec["sha256"]: raise ValueError("tool hash mismatch: "+k)
    cp=":".join(str(tools/n) for n in pins if n.startswith("new/"))
    def dex(tool,*a): run("java","-Xmx1100m","-cp",cp,"com.android.tools.smali."+tool+".Main",*a)
    with tempfile.TemporaryDirectory() as d, zipfile.ZipFile(base) as z:
        t=Path(d); h=t/"helpers.dex"; outer=t/"manager.dex"; ui=t/"ui"; root=t/"root"
        h.write_bytes(z.read(HELPER)); dex("baksmali","d","-a","28","-j","4",h,"-o",ui)
        oldfiles={f.relative_to(ui) for f in ui.rglob("*.smali")}
        run(sys.executable,HERE/"ui/apply.py",ui,tools)
        run(sys.executable,HERE/"mini/apply.py",ui,tools)
        added={f.relative_to(ui) for f in ui.rglob("*.smali")}-oldfiles
        if sorted("L"+f.as_posix()[:-6]+";" for f in added)!=sorted(NEW): raise ValueError(("unexpected helper delta",added))
        ver=ui/"e/e/a/PatchVersion237.smali"
        ver.write_text(once(ver.read_text(),'"'+OLD+'"','"'+VERSION+'"'))
        dex("smali","a","-a","28","-j","1",ui,"-o",h)
        hb=h.read_bytes()
        if hb[:8]!=b"dex\n039\0" or int.from_bytes(hb[88:92],"little")>65536-8192: raise ValueError("helper DEX envelope")
        outer.write_bytes(z.read("classes.dex")); dex("baksmali","d","-a","26","-j","4",outer,"-o",root)
        f=root/(INDEX[:-6]+".smali"); s=f.read_text()
        holder="const/16 v1, 0x346\n\n    new-array v2, v1, [Ljava/lang/String;"
        s=once(s,holder,holder.replace("0x346",hex(0x346+len(NEW))))
        last="Lnicoid/network238/okio/Throttler$1;"
        tail='const-string v3, "'+last+'"\n\n    const/16 v25, 0x345\n\n    aput-object v3, v2, v25'
        ext="".join(f'\n\n    const-string v3, "{n}"\n\n    const/16 v25, {hex(0x346+i)}\n\n    aput-object v3, v2, v25' for i,n in enumerate(NEW))
        f.write_text(once(s,tail,tail+ext))
        # Preserve the delta envelope used by the original app methods.
        delta=t/"method-delta.dex"; deltadir=t/"delta"; delta_name="nicoid/method-delta.dex"
        orig=z.read(delta_name); delta.write_bytes(orig)
        dex("baksmali","d","-a","28","-j","4",delta,"-o",deltadir)
        origclasses={x.relative_to(deltadir) for x in deltadir.rglob("*.smali")}
        run(sys.executable,HERE/"mini/apply_delta.py",deltadir)
        if origclasses!={x.relative_to(deltadir) for x in deltadir.rglob("*.smali")}:raise ValueError("unexpected delta type")
        dex("smali","a","-a","28","-j","1",deltadir,"-o",delta)
        db=delta.read_bytes()
        if db[:8]!=orig[:8]:raise ValueError("delta DEX format changed")
        material=t/"material.mpe"; desktop=t/"MaterialPilotExtension.class"
        run(sys.executable,HERE/"web/build.py",base,tools,material)
        run(sys.executable,HERE/"web/rebind.py",base,material,root,desktop)
        dex("smali","a","-a","26","-j","1",root,"-o",outer)
        # Keep the JVM/Manager required-class inventories exactly in sync.
        src=(HERE.parent/"v2.6.2-release/Inventory262.java").read_text()
        src=once(once(src,"0x2e3","0x346"),"Le/e/a/PlayerPanel311;",last)
        (t/"Inventory262.java").write_text(src); (t/"input.class").write_bytes(z.read(INDEX)); (t/"names").write_text("\n".join(NEW)+"\n")
        opts=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
        run("java","-jar",tools/"deps/ecj.jar","-17","-nowarn",*opts,"-d",t,t/"Inventory262.java")
        run("java",*opts,"-cp",t,"Inventory262",t/"input.class",t/"output.class",t/"names")
        newcls=(t/"output.class").read_bytes(); dexroot=outer.read_bytes()
        if dexroot[:8]!=b"dex\n038\0" or not all(n.encode() in b for n in NEW for b in (dexroot,newcls,hb)): raise ValueError("loader inventory mismatch")
        m=lambda v: ("Version: "+v+"\r\n").encode()
        repl={MF:once(z.read(MF),m(OLD),m(VERSION)),HELPER:hb,delta_name:db,"classes.dex":dexroot,INDEX:newcls,
              "nicoid/material-slider.mpe":material.read_bytes(),"app/nicoid/patches/MaterialPilotExtension.class":desktop.read_bytes()}
        with zipfile.ZipFile(out,"w") as w:
            for item in z.infolist(): w.writestr(copy.copy(item),repl.get(item.filename,z.read(item)),compresslevel=9)
        with zipfile.ZipFile(out) as w:
            if z.namelist()!=w.namelist() or w.testzip() or {n for n in w.namelist() if z.read(n)!=w.read(n)}!=set(repl):raise ValueError("unexpected archive change")
    print("UI overlay",VERSION,hashed(out))
if __name__=="__main__":main()
