"""Focused host/JVM cold/warm branch timings. Does not measure Android rendering."""
from pathlib import Path
import subprocess,os,sys,statistics,tempfile,shutil,re
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent;repo=Path(sys.argv[3]);old=repo/'porting/revisions/v2.6.4-dev.20/qa'
h=(old/'qa.py').read_text().split('with tempfile.TemporaryDirectory()')[0]
s=(here/'qa21.py').read_text()
exec(s[s.index('def sub('):s.index('exec(compile')],ns:={'s':h})
exec(ns['s'],env:={'__file__':str(old/'qa.py')})
with tempfile.TemporaryDirectory() as td:
 t=Path(td);src=t/'src';out=t/'stubs';out.mkdir()
 for k,v in env['d'].items():
  p=src/(k+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
 probe=(here/'Probe.java').read_text()
 i=probe.index(' public static void main')
 probe=probe[:i]+''' public static void main(String[] args){
  for(int mode=0;mode<3;mode++){
   String k=N+"1/1.000325"; Fixture f=mode==0?new Fixture():variant(k,mode==1?k+".M":k+".L");
   int n=4000;double[] times=new double[7],alloc=new double[7];
   com.sun.management.ThreadMXBean bean=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
   if(!bean.isThreadAllocatedMemoryEnabled())bean.setThreadAllocatedMemoryEnabled(true);long tid=Thread.currentThread().getId();
   for(int j=-4;j<7;j++){
    long t=System.nanoTime(),b=bean.getThreadAllocatedBytes(tid);
    for(int i=0;i<n;i++){
      f.h.currentId="list"; f.capture();f.receive();
      if(f.dest.anim!=null){
        f.dest.anim.getTransformation(1000,new Transformation());
        f.dest.anim=null;
      }
    }
    long used=bean.getThreadAllocatedBytes(tid)-b,dt=System.nanoTime()-t;
    if(j>=0){times[j]=(double)dt/n;alloc[j]=(double)used/n;}
   }
   java.util.Arrays.sort(times);java.util.Arrays.sort(alloc);System.out.println("bench "+mode+" "+times[3]+" "+alloc[3]);
  }
 } }'''
 p=t/'Probe.java';p.write_text(probe)
 ecj=os.environ['NICOID_ECJ_JAR']
 for label,dex in [('old',sys.argv[1]),('new',sys.argv[2])]:
  dest=t/label/'e/e/a';dest.mkdir(parents=True)
  for c in DexFile(Path(dex).read_bytes()).classes:
   if c.name==b'e/e/a/SharedThumbnail319':
    (dest/'SharedThumbnail319.class').write_bytes(writeclass.toClassFile(c,options.NONE));break
 subprocess.run(['java','-jar',ecj,'-1.8','-nowarn','-proc:none','-cp',str(t/'new'),'-d',str(out),*[str(p) for p in src.rglob('*.java')],str(p)],check=True)
 samples={l:[[],[],[]] for l in ['old','new']};cpu=min(os.sched_getaffinity(0))
 for i in range(5):
  for label in (['old','new'] if i%2==0 else ['new','old']):
   raw=subprocess.check_output(['taskset','-c',str(cpu),'java','-XX:ActiveProcessorCount=1','-Xms96m','-Xmx96m','-cp',os.pathsep.join([str(t/label),str(out)]),'e.e.a.Probe'],text=True)
   for line in raw.splitlines():
    _,m,timing,mem=line.split(); samples[label][int(m)].append((float(timing),float(mem)))
 for m,k in enumerate(['warm exact accepted','native .M receiver arrival (old no-op)','unrelated rendition rejected']):
  def summary(l):return tuple(round(statistics.median(a),2) for a in zip(*samples[l][m]))
  print(f'{k}: (CPU-pinned wall ns/op, allocated bytes/op) {summary("old")} -> {summary("new")}; ns across pairs:', [round(v[0]) for v in samples['old'][m]], [round(v[0]) for v in samples['new'][m]])
