"""Trace every active dev.6 Java build source plus the existing dev.5 runtime inputs."""
import argparse,json,os,subprocess,sys
from pathlib import Path
from reproduce import HERE,PREVIOUS,fetch
p=argparse.ArgumentParser();p.add_argument('cache',type=Path);p.add_argument('output',type=Path);p.add_argument('--javac',required=True);p.add_argument('--java21-home',type=Path,required=True);a=p.parse_args()
cache=a.cache.resolve();out=a.output.resolve();out.mkdir(parents=True,exist_ok=True)
subprocess.run([sys.executable,str(PREVIOUS/'trace_sources.py'),str(cache),str(out/'dev5'),'--javac',a.javac,'--java21-home',str(a.java21_home)],check=True)
cp=os.pathsep.join(str(x) for x in sorted((cache/'new').glob('*.jar')))
exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
def compile(label,classpath,files):
 dest=out/label;dest.mkdir(exist_ok=True)
 subprocess.run([a.javac,'-proc:none','-source','21','-target','21','--system',str(a.java21_home),*exp,'-cp',classpath,'-d',str(dest),*map(str,files)],check=True)
compile('cast6',cp,[HERE/'cast'/n for n in ('ShardOverlay.java','ClosureAudit.java','CallerAudit.java','PlatformABI.java')])
# The network patch rewrites only exact reviewed registry anchors in this source.
inventory=HERE.parent/'v2.6.2-release/Inventory262.java'
src=inventory.read_text().replace('0x2e3','0x349').replace('Le/e/a/PlayerPanel311;','Le/e/a/MiniPolicy263;').replace('s.startsWith("Le/e/a/")','s.startsWith("Lnicoid/network238/kotlin/")')
compiler=out/'inventory-src';compiler.mkdir(exist_ok=True);(compiler/'Inventory262.java').write_text(src)
compile('inventory',cp,[compiler/'Inventory262.java'])
row=next(r for r in json.loads((HERE/'resource/tools-lock.json').read_text()) if r['name']=='morphe-desktop')
tools=cache/'resources';tools.mkdir(exist_ok=True)
fetch({'artifact':row['url'],'sha256':row['sha256'],'bytes':row['bytes']},tools)
desk=tools/(row['sha256']+'.jar')
merge=HERE.parents[2]/'porting/revisions/v2.3.0-release/cast-app-integration/MergeCastResourceTable.java'
compile('resource-linker',str(desk),[merge])
print('PASS: dev.5 runtime, dev.6 Cast/closure/inventory/resource-link sources',flush=True)
