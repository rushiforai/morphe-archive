"""Run actual old/new DEX through Enjarify + JVM, with the existing platform doubles; not ART."""
import argparse
import hashlib
from pathlib import Path
import re
import subprocess
import sys
import zipfile
HERE = Path(__file__).resolve().parent
BASE = '1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69'
NAME = 'e/e/a/SelectionSurface263'

def run(*args):
    subprocess.run([str(x) for x in args], check=True)

def main():
    p = argparse.ArgumentParser(description=__doc__)
    for key in ('baseline','subject','enjarify','host_jars','out'):
        p.add_argument(key,type=Path)
    p.add_argument('--expect-baseline',action='store_true')
    p.add_argument('--fixtures',type=Path,default=HERE.parents[1]/'v2.6.3-dev.5/ui/test_band.py')
    a = p.parse_args()
    if hashlib.sha256(a.baseline.read_bytes()).hexdigest()!=BASE:
        raise ValueError('wrong fixture baseline')
    a.out.mkdir(exist_ok=False,parents=True)
    with zipfile.ZipFile(a.baseline) as z:
        with zipfile.ZipFile(a.out/'fixture.zip','w') as f:
            f.writestr('classes.dex',z.read('nicoid/helpers.mpe'))
    # The historical test generates host doubles and exercises the pinned base first.
    w=a.out/'fixture'
    run(sys.executable, a.fixtures, a.out/'fixture.zip', a.enjarify, a.host_jars, w)
    sys.path.insert(0,str(a.enjarify.resolve()))
    from enjarify.parsedex import DexFile
    from enjarify.mutf8 import decode
    from enjarify.jvm import writeclass
    from enjarify.jvm.optimization import options
    if zipfile.is_zipfile(a.subject):
        with zipfile.ZipFile(a.subject) as z:
            keys=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
            blobs=[z.read(k) for k in keys]
    else:
        blobs=[a.subject.read_bytes()]
    selected=[c for b in blobs for c in DexFile(b).classes if decode(c.name)==NAME]
    if len(selected)!=1: raise ValueError('subject type missing or duplicated')
    cls=w/'cls'; (cls/(NAME+'.class')).write_bytes(writeclass.toClassFile(selected[0],options.NONE))
    v=w/'src/android/view/View.java'
    body=v.read_text(); key='public class View implements ViewParent{'
    if body.count(key)!=1: raise ValueError('unsupported fixture shape')
    # Default fixture methods do not simulate a Looper. The burst-specific Row
    # double supplies an explicit queue with delivery, cancellation and rejection.
    v.write_text(body.replace(key, key+'public boolean postDelayed(Runnable r,long ms){return true;} public boolean removeCallbacks(Runnable r){return true;} public void invalidate(){}'))
    cp=str(cls)+':'+str(a.host_jars/'android.jar')
    run('java','-jar',a.host_jars/'ecj.jar','-1.8','-nowarn','-proc:none','-cp',cp,'-d',cls,v,HERE/'GlassBurstProbe.java')
    run('java','-Xverify:all','-cp',cp,'e.e.a.BandProbe')
    run('java','-Xverify:all','-cp',cp,'e.e.a.GlassBurstProbe','baseline' if a.expect_baseline else 'candidate')
if __name__=='__main__': main()
