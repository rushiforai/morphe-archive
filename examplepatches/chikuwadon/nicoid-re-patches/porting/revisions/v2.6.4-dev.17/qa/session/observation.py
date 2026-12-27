from pathlib import Path
from zipfile import ZipFile,is_zipfile
import subprocess,sys,tempfile,re
a,ej,ecj=map(Path,sys.argv[1:4]);here=Path(__file__).resolve().parent;sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
if is_zipfile(a):
 with ZipFile(a) as z:blobs=[z.read(n)for n in z.namelist() if n=='nicoid/helpers.mpe'or re.fullmatch(r'classes\d*\.dex',n)]
else:blobs=[a.read_bytes()]
lst=[c for b in blobs for c in DexFile(b).classes if c.name==b'e/e/a/SessionCookies194']
assert len(lst)==1
with tempfile.TemporaryDirectory() as t:
 p=Path(t);out=p/'e/e/a';out.mkdir(parents=True)
 (out/'SessionCookies194.class').write_bytes(writeclass.toClassFile(lst[0],options.NONE))
 j=['java','-XX:-UsePerfData','-Xmx256m'];subprocess.run(j+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',t,'-d',t,*map(str,(here.parents[2]/'v2.6.4-dev.14/qa/host/session-fixture').rglob('*.java')),*map(str,(here/'session-fixture').rglob('*.java'))],check=True)
 subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.SessionObservationQA',*sys.argv[4:]],check=True)
