"""Run the same-JVM kernel microbenchmark against two actual MPPs; no Android frame-rate claim."""
from pathlib import Path
import os, subprocess, sys, tempfile
from zipfile import ZipFile

before, after, enjarify, ecj = map(Path, sys.argv[1:])
sys.path.insert(0,str(enjarify))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent
with tempfile.TemporaryDirectory() as d:
    cp=Path(d); pkg=cp/"e/e/a"; pkg.mkdir(parents=True)
    for name,src in (("BaseGlass257",before),("PageGlass257",after)):
        with ZipFile(src) as z: data=DexFile(z.read("nicoid/helpers.mpe"))
        c,=[c for c in data.classes if c.name==b"e/e/a/PageGlass257"]; c.parseData()
        c.data.methods=[m for m in c.data.methods if m.id.name==b"blur" and m.id.desc==b"([I[IIII)V"]
        assert len(c.data.methods)==1
        c.data.fields=[]
        cls=writeclass.toClassFile(c,options.NONE)
        (pkg/(name+".class")).write_bytes(cls.replace(b"e/e/a/PageGlass257",("e/e/a/"+name).encode()))
    java=["java","-XX:-UsePerfData","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-Xmx192m"]
    subprocess.run(java+["-jar",str(ecj),"-17","-nowarn","-proc:none","-cp",str(cp),"-d",str(cp),str(here/"BlurBench7.java")],check=True)
    subprocess.run(java+["-Xverify:all","-cp",str(cp),"e.e.a.BlurBench7"],check=True)
