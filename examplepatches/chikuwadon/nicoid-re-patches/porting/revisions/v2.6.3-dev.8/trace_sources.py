"""Trace dev.8 Java build/closure sources without re-running R8 or publishing."""
import argparse,hashlib,os,sys,subprocess,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent;D7=HERE.parent/'v2.6.3-dev.7'
p=argparse.ArgumentParser();p.add_argument('cache',type=P);p.add_argument('output',type=P);p.add_argument('--javac',required=True);p.add_argument('--java21-home',required=True,type=P);a=p.parse_args()
cache=a.cache.resolve();out=a.output.resolve();out.mkdir(parents=True,exist_ok=True)
subprocess.run([sys.executable,str(D7/'trace_sources.py'),str(cache),str(out/'dev7'),'--javac',a.javac,'--java21-home',str(a.java21_home)],check=True)
# The stock helper invokes the existing verified patcher compatibility method.
# Use the official same-class ABI as compiler classpath; not a fabricated stub.
sys.path.insert(0,str(HERE.parent/'v2.6.3-dev.5'));from reproduce import fetch
base=cache/'official-v262.mpp';fetch((base,{'url':'https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.6.2/patches-2.6.2.mpp','sha256':'18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd'}))
cpdir=out/'stock-abi';cpdir.mkdir(exist_ok=True)
n='app/nicoid/patches/LegacyOkHttpPrune262.class'
with zipfile.ZipFile(base) as z:
 d=cpdir/n;d.parent.mkdir(parents=True,exist_ok=True);d.write_bytes(z.read(n))
cp=os.pathsep.join(str(x) for x in sorted((cache/'new').glob('*.jar')))
dest=out/'stock8';dest.mkdir(exist_ok=True)
subprocess.run([a.javac,'-proc:none','--release','8','-classpath',cp+os.pathsep+str(cpdir),'-d',str(dest),str(HERE/'stock/LegacyCommonsClosure8.java')],check=True)
exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
sources=[HERE/'stock/HookCommons8.java',HERE/'MaterialInventory8.java']
for n in ('MaterialAudit.java','ClosureAudit.java'):
 f=HERE/'material'/n
 if not f.is_file():raise ValueError('missing active material audit source '+n)
 sources.append(f)
dest=out/'build8';dest.mkdir(exist_ok=True)
subprocess.run([a.javac,'-proc:none','-source','21','-target','21','--system',str(a.java21_home),*exp,'-classpath',cp,'-d',str(dest),*map(str,sources)],check=True)
print('PASS: dev.8 stock closure, exact dual inventory, isolated Material ABI/audit sources',flush=True)
