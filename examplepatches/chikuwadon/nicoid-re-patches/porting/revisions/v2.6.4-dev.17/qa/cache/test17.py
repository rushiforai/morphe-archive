"""Run the changed DEX bytecode on a verified JVM, with HTTP and disk edges stubbed."""
import sys,subprocess,zipfile,tempfile,re
from pathlib import Path
base=Path(__file__).resolve().parent
enc,ecj,asset=map(Path,sys.argv[1:4]);mode=sys.argv[4];override=Path(sys.argv[5]) if len(sys.argv)>5 else None
sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
wanted={b'e/e/a/'+s for s in (b'PageCache',b'PageCache$Flight',b'PageCache$Entry')}
with tempfile.TemporaryDirectory() as t:
 out=Path(t)
 if asset.suffix=='.dex': data=[asset.read_bytes()]
 else:
  with zipfile.ZipFile(asset) as z:
   names=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
   data=[z.read(n) for n in names]
 if override:data.insert(0,override.read_bytes())
 for d in data:
  for c in DexFile(d).classes:
   if c.name not in wanted:continue
   p=out/(c.name.decode()+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE));wanted.remove(c.name)
 assert not wanted,wanted
 cmd=['java','-XX:-UsePerfData','-Xmx256m']
 subprocess.run(cmd+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),*map(str,(base/'test').glob('*.java'))],check=True)
 for cl,args in [('CacheProbe9',['12']),('CachePressure17',[mode])]:
  subprocess.run(cmd+['-Xverify:all','-cp',str(out),'e.e.a.'+cl,*args],check=True)
