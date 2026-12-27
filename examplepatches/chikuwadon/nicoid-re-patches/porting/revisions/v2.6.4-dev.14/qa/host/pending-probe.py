from pathlib import Path
from fixture import view_files,helper_stubs
from zipfile import ZipFile,is_zipfile
import subprocess,sys,tempfile,re
a,ej,ecj=map(Path,sys.argv[1:4]);here=Path(__file__).resolve().parent;sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
if is_zipfile(a):
 with ZipFile(a) as z:blobs=[z.read(n)for n in z.namelist() if n=='nicoid/helpers.mpe'or re.fullmatch(r'classes\d*\.dex',n)]
else:blobs=[a.read_bytes()]+[Path(x).read_bytes() for x in sys.argv[4:]]
wanted={b'e/e/a/LoadingMotion314',b'e/e/a/InfoPending312'}
lst=[c for b in blobs for c in DexFile(b).classes if c.name in wanted]
assert {c.name for c in lst}==wanted
with tempfile.TemporaryDirectory() as t:
 p=Path(t)
 for c in lst:
  out=p/(c.name.decode()+'.class');out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(writeclass.toClassFile(c,options.NONE))
 j=['java','-XX:-UsePerfData','-Xmx256m']
 skip={'PendingRoute13.java','ControllerFadeQA13.java','PendingQA12.java','LoadingQueueQA14.java'}
 subprocess.run(j+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',t,'-d',t,*map(str,(x for x in view_files() if x.name not in skip)),*map(str,helper_stubs())],check=True)
 for cls in ['LocalPendingQA13','FadePendingQA13']:
  subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.'+cls],check=True)
