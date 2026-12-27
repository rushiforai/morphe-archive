"""Measure incremental capture cost with actual DEX implementation and fixed host UI doubles."""
import pathlib,sys,tempfile,subprocess,shutil
p=pathlib.Path(__file__).resolve().parent
with tempfile.TemporaryDirectory() as t:
 q=pathlib.Path(t);shutil.copyfile(p/'qa.py',q/'qa.py')
 s=(p/'Probe.java').read_text()
 a=' public static void main(String[] args){'
 b=''' public static void main(String[] args){
  {
  Fixture f=new Fixture();ViewGroup root=new ViewGroup();
  for(int i=0;i<78;i++)root.add(new View());
  root.add(f.list);f.h.body=root;
  // 80 visible hierarchy entries and 40 rows examined, unique candidate last.
  for(int i=0;i<39;i++){ViewGroup row=new ViewGroup();row.tag="nonmatching";f.list.vs.add(0,row);f.adapter.b.add(0,new x1());}
  f.capture();f.receive();ck(f.dest.anim!=null);
  f.dest.anim=null;f.dest.listeners.clear();f.h.currentId="list";
  com.sun.management.ThreadMXBean bean=(com.sun.management.ThreadMXBean)java.lang.management.ManagementFactory.getThreadMXBean();
  if(!bean.isThreadAllocatedMemoryEnabled())bean.setThreadAllocatedMemoryEnabled(true);
  long tid=Thread.currentThread().getId();int n=10000;
  for(int k=0;k<n;k++){f.capture();SharedThumbnail319.cancel(f.h);}
  for(int j=0;j<7;j++){
    long x=bean.getThreadAllocatedBytes(tid),t=System.nanoTime();
    for(int k=0;k<n;k++)SharedThumbnail319.cancel(f.h);
    long b0=bean.getThreadAllocatedBytes(tid)-x,t0=System.nanoTime()-t;
    x=bean.getThreadAllocatedBytes(tid);t=System.nanoTime();
    for(int k=0;k<n;k++){f.capture();SharedThumbnail319.cancel(f.h);}
    long b1=bean.getThreadAllocatedBytes(tid)-x,t1=System.nanoTime()-t;
    System.out.println("maxscan host capture cost: "+((double)t0/n)+" -> "+((double)t1/n)+" ns, allocation "+((double)b0/n)+" -> "+((double)b1/n)+" B");
  }
  f.capture();f.receive();ck(f.dest.anim!=null);
  }
  // Actual proof still exercised by original regression suite below.
'''
 assert s.count(a)==1
 (q/'Probe.java').write_text(s.replace(a,b))
 subprocess.run([sys.executable,'-B',str(q/'qa.py'),str(pathlib.Path(sys.argv[1]).resolve())],check=True)
