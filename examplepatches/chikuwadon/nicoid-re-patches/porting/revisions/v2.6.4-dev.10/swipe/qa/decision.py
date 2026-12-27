from pathlib import Path
import sys,tempfile,subprocess,zipfile
a,b,enc,ecj=map(Path,sys.argv[1:5]);sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
with tempfile.TemporaryDirectory() as tmp:
 O=Path(tmp); names={b'e/e/a/TabPager233$1',b'e/e/a/TabPager233$1$1'}
 for p in [a,b]:
  if zipfile.is_zipfile(p):
   with zipfile.ZipFile(p) as z:d=z.read('nicoid/helpers.mpe')
  else:d=p.read_bytes()
  for c in DexFile(d).classes:
   if c.name in names:
    f=O/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE));names.remove(c.name)
 assert not names
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',str(O),'-d',str(O),*map(str,(Path(__file__).parent/'decision').rglob('*.java'))],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(O),'e.e.a.DecisionProbe'],check=True)
