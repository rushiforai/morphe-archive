from pathlib import Path
from zipfile import ZipFile,is_zipfile
import subprocess,sys,tempfile,re
a,ej,ecj=map(Path,sys.argv[1:4]);suite=sys.argv[4];assert suite in ("layout","fade");here=Path(__file__).resolve().parent;sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
if is_zipfile(a):
 with ZipFile(a) as z:blobs=[z.read(n)for n in z.namelist() if n=='nicoid/helpers.mpe'or re.fullmatch(r'classes\d*\.dex',n)]
else:blobs=[a.read_bytes()]
lst=[c for b in blobs for c in DexFile(b).classes if c.name==b'e/e/a/InfoPending312']
assert len(lst)==1
with tempfile.TemporaryDirectory() as t:
 p=Path(t);out=p/'e/e/a';out.mkdir(parents=True)
 (out/'InfoPending312.class').write_bytes(writeclass.toClassFile(lst[0],options.NONE))
 j=['java','-XX:-UsePerfData','-Xmx256m'];subprocess.run(j+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',t,'-d',t,*map(str,(x for x in (here/'pending-fixture').rglob('*.java') if x.name!='ControllerFadeQA13.java' and x.name not in {'PendingRoute13.java', 'UnusedHarness.java'})) ,*map(str,(here/'helper-stub').rglob('*.java'))],check=True)
 subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.FadePendingQA13' if suite=='fade' else 'e.e.a.LocalPendingQA13'],check=True)
