"""Trace previously reviewed app helpers plus current Cast build/audit Java sources."""
import argparse,os,pathlib as P,subprocess,sys
HERE=P.Path(__file__).resolve().parent;D6=HERE.parent/'v2.6.3-dev.6'
p=argparse.ArgumentParser();p.add_argument('cache',type=P.Path);p.add_argument('output',type=P.Path);p.add_argument('--javac',required=True);p.add_argument('--java21-home',required=True,type=P.Path);a=p.parse_args()
cache=a.cache.resolve();out=a.output.resolve();out.mkdir(parents=True,exist_ok=True)
subprocess.run([sys.executable,str(D6/'trace_sources.py'),str(cache),str(out/'dev6'),'--javac',a.javac,'--java21-home',str(a.java21_home)],check=True)
cp=os.pathsep.join(str(x) for x in sorted((cache/'new').glob('*.jar')))
exp=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED']
dest=out/'cast7';dest.mkdir(exist_ok=True)
subprocess.run([a.javac,'-proc:none','-source','21','-target','21','--system',str(a.java21_home),*exp,'-cp',cp,'-d',str(dest),*map(str,[HERE/'cast'/n for n in ('ShardOverlay.java','CallerAudit.java','ClosureAudit.java','FamilyClosure.java','RExact.java')])],check=True)
print('PASS: dev.6 active inputs and dev.7 closure/resource R audit sources',flush=True)
