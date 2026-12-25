"""Compile active Java inputs with traced javac for CodeQL. Never package the signature-only stubs."""
import argparse,json,os,subprocess,tempfile
from pathlib import Path
from reproduce import HERE,D4,fetch
p=argparse.ArgumentParser(description=__doc__)
p.add_argument("cache",type=Path);p.add_argument("output",type=Path);p.add_argument("--javac",default="javac")
p.add_argument("--java21-home",required=True,type=Path,help="JDK 21 system image used by the runtime verifier")
a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve()
pins=json.loads((D4/"inputs.json").read_text())
needed=["deps/api28.jar"]+[x for x in pins if x.startswith("new/")]
for key in needed:fetch((cache/key,pins[key]))
def compile(label,release,cp,files):
    d=out/label;d.mkdir(parents=True,exist_ok=True)
    subprocess.run([a.javac,"-proc:none","--release",str(release),"-classpath",os.pathsep.join(map(str,cp)),"-d",str(d),*map(str,files)],check=True)
compile("ui",8,[cache/needed[0]],[HERE/"ui"/n for n in ("Signatures.java","SelectionSurface263.java","PlaylistLength263.java")])
compile("mini",8,[cache/needed[0]],[HERE/"mini"/n for n in ("Signatures.java","MiniPolicy263.java","MiniGeometry263.java")])
compile("cast",17,[cache/x for x in needed[1:]],[HERE/"cast"/n for n in ("ShardOverlay.java","CallerAudit.java")])
# PlatformABI reads class files; trace the same JDK ASM export as the actual build.
platform=out/"platform";platform.mkdir(parents=True,exist_ok=True)
subprocess.run([a.javac,"-proc:none","-source","21","-target","21","--system",str(a.java21_home),"--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","-d",str(platform),str(HERE/"cast/PlatformABI.java")],check=True)
print("PASS: traced app runtime and Cast build sources")
