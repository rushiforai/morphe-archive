"""Retain the move method's production instructions, using mock stage fabrication, geometry and routing on the host."""
from pathlib import Path
import sys,subprocess,zipfile,tempfile,re
old,new,enc,ecj,smalicp=map(Path,sys.argv[1:6]);sys.path.insert(0,str(enc))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def dex(p):
 if zipfile.is_zipfile(p):
  with zipfile.ZipFile(p) as z:return z.read('nicoid/helpers.mpe')
 return p.read_bytes()
def cmd(*a):subprocess.run(a,check=True)
with tempfile.TemporaryDirectory() as tmp:
 D=Path(tmp);gen=D/'gen';gen.mkdir();w=D/'classes';w.mkdir()
 for p,n in [(old,'Old'),(new,'New')]:
  f=D/(n+'.dex');f.write_bytes(dex(p));o=D/(n+'smali')
  cmd('java','-cp',str(smalicp)+'/*','com.android.tools.smali.baksmali.Main','d','--classes','Le/e/a/TabPager233;','-a','28','-j','1',str(f),'-o',str(o))
  src=(o/'e/e/a/TabPager233.smali').read_text();m=re.search(r'^\.method static move\(.*?^\.end method',src,re.M|re.S);assert m
  (gen/('Move'+n+'.smali')).write_text('.class Le/e/a/Move'+n+';\n.super Ljava/lang/Object;\n'+m[0]+'\n')
 d=D/'move.dex';cmd('java','-cp',str(smalicp)+'/*','com.android.tools.smali.smali.Main','a','-a','28','-j','1',str(gen),'-o',str(d))
 wanted={b'TabSwipe310',b'TabPreview309',b'TabPreview309$Entry',b'TabPreview309$1',b'TabWarmBudget309',b'MoveOld',b'MoveNew'}
 for p in [d,new,old]:
  for c in DexFile(dex(p)).classes:
   t=c.name.split(b'/')[-1]
   if t in wanted:
    wanted.remove(t);f=w/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 assert not wanted,wanted
 cmd('java','-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',str(w),'-d',str(w),*map(str,(Path(__file__).parent/'src').rglob('*.java')))
 cmd('java','-Xverify:all','-cp',str(w),'e.e.a.MoveTester')
