"""Project chosen actual DEX classes to JVM; no Android/Surface/network/FPS claim."""
from pathlib import Path
import sys,subprocess,tempfile,zipfile
asset,baseline,enjarify,ecj=map(Path,sys.argv[1:5]);sys.path.insert(0,str(enjarify))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def blob(p):
 if zipfile.is_zipfile(p):
  with zipfile.ZipFile(p) as z:return z.read('nicoid/helpers.mpe')
 return p.read_bytes()
wanted={b'TabPreview309',b'TabPreview309$Entry',b'TabPreview309$1',b'TabWarmBudget309',b'TabSwipe310'}
with tempfile.TemporaryDirectory() as tmp:
 out=Path(tmp)
 for p in [asset,baseline]:
  for c in DexFile(blob(p)).classes:
   if c.name.split(b'/')[-1] in wanted:
    wanted.remove(c.name.split(b'/')[-1]);f=out/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 assert not wanted,wanted
 subprocess.run(['java','-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),*map(str,(Path(__file__).parent/'src').rglob('*.java'))],check=True)
 subprocess.run(['java','-Xverify:all','-cp',str(out),'e.e.a.SwipeTester'],check=True)
