"""Exercise empty, blocked and active scroll-comment wait queues on effective MPP DEX.
CLI: BASELINE_MPP CANDIDATE_MPP ENJARIFY_ROOT ECJ_JAR REPOSITORY_ROOT.
Takes raw helper DEX as an alternative. JVM behavior only; no device cost estimate.
"""
from pathlib import Path
import subprocess, sys, tempfile, zipfile

def run_queue(before,after,enjarify,ecj,repo):
    sys.path.insert(0,str(Path(enjarify).resolve()))
    from enjarify.parsedex import DexFile
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    fixtures=Path(repo)/'porting/revisions/v2.1.5-dev.11/comments'
    j=['java','-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Xmx192m']
    javac=j+['-jar',str(ecj),'-8','-nowarn','-proc:none']
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp);abi=d/'abi';abi.mkdir()
        # JVM projection omits InnerClasses metadata. Use donor source for compile-time
        # signatures only; the ABI directory is NEVER on the execution classpath.
        subprocess.run(javac+['-d',str(abi),str(fixtures/'ScrollingTimeline267.java')],check=True)
        probe=d/'QueueEntry272.java'
        probe.write_text('''package e.e.a;import java.util.*;
public final class QueueEntry272 {static final class Counting extends ArrayDeque<ScrollingTimeline267.Entry>{int it;
 public Iterator<ScrollingTimeline267.Entry> iterator(){it++;return super.iterator();}}
 public static void main(String[] a){Counting q=new Counting();ScrollingTimeline267 t=new ScrollingTimeline267();
 for(int i=0;i<4096;i++)t.showWaiting(q,(i&1)==0,1920,1080,16,i,null);
 if(q.it!=Integer.parseInt(a[0])||!q.isEmpty()||!t.active.isEmpty()||t.blockedChecks!=0||t.skippedByOverlap!=0||t.shownFromWaiting!=0)throw new AssertionError("empty queue: "+q.it);
 System.out.println("PASS empty even/odd strict modes x4096; iterator requests="+q.it);}}''')
        for idx,file in enumerate((before,after)):
            if zipfile.is_zipfile(file):
                with zipfile.ZipFile(file) as z:blob=z.read('nicoid/helpers.mpe')
            else:blob=Path(file).read_bytes()
            out=d/str(idx);out.mkdir();need={'e/e/a/ScrollingTimeline267'+s for s in ('','$Entry','$FrameBudget')}
            for c in DexFile(blob).classes:
                name=c.name.decode('ascii','replace')
                if name in need:
                    p=out/(name+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));need.remove(name)
                    if not need:break
            if need:raise RuntimeError('missing scrolling queue types: '+str(need))
            tests=['CommentOverlapRegression','CommentViewportRegression']
            subprocess.run(javac+['-cp',str(abi),'-d',str(out),str(probe),*[str(fixtures/(s+'.java')) for s in tests]],check=True)
            for name in tests:subprocess.run(j+['-Xverify:all','-cp',str(out),'e.e.a.'+name],check=True)
            subprocess.run(j+['-Xverify:all','-cp',str(out),'e.e.a.QueueEntry272',str(0 if idx else 4096)],check=True)

if __name__=='__main__':run_queue(*sys.argv[1:])
