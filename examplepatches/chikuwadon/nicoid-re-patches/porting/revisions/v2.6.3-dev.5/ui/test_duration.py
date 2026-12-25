"""Execute selected registered app methods from the applied DEX on a JVM; UI/SAF are not emulated.
Args dev4.apk candidate.apk(or overlay.dex) enjarify-root Android-host-jars output-dir.
"""
from pathlib import Path
from zipfile import ZipFile
import re,sys,subprocess as sp
old,new,enjar,jars,w=map(lambda x:Path(x).resolve(),sys.argv[1:])
here=Path(__file__).resolve().parent
sys.path.insert(0,str(enjar))
from enjarify import parsedex
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def scan(f):
 if f.suffix=='.dex':return [f.read_bytes()]
 with ZipFile(f) as a:return [a.read(n) for n in a.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
def classes(f,by):
 for b in scan(f):
  for c in parsedex.DexFile(b).classes:
   if c.name.startswith(b'e/e/a/'):by[decode(c.name)]=c
def cmd(*s):sp.run([str(x) for x in s],check=True)
w.mkdir(parents=True,exist_ok=True)
cmd('java','-cp',str(jars/'*'),'org.jf.smali.Main','a','-a','28',here/'DurationBridge.smali','-o',w/'bridge.dex')
base={};classes(old,base);classes(w/'bridge.dex',base)
for name in ['old','new']:
 by=dict(base)
 if name=='new':classes(new,by)
 cdir=w/name;cdir.mkdir(exist_ok=True,parents=True)
 def emit(n):
  cl=by['e/e/a/'+n]
  if n=='SettingsBackup':
   # This reflection boundary is the real SettingsBackup.apply bytecode,
   # extracted without the unrelated static settings UI registration graph.
   # The serialized writer, restore gate, validation and storage are intact.
   cl.parseData(); cl.data.methods=[m for m in cl.data.methods if m.id.name==b'apply'];cl.data.fields=[]
   assert len(cl.data.methods)==1
  p=cdir/('e/e/a/'+n+'.class');p.parent.mkdir(exist_ok=True,parents=True)
  p.write_bytes(writeclass.toClassFile(cl,options.NONE))
 for n in ('DurationBridge','PlaylistTransfer100','PlaylistSummary262','LocalPlaylistData','LocalPlaylists','PlaylistDates262','PlaylistSort219','ListActions','VideoRows191','PlaylistStorage','PlaylistStorage$Edit','LocalPlaylists$Edit','BulkVideoActions215','BulkVideoActions215$Video','HistoryRules','PlaylistBackup213','PlaylistBackup213$0','SettingsBackup'):
  emit(n)
 if name=='new':emit('PlaylistLength263')
 # Android OS message-loop stub. No tested playlist logic is reimplemented.
 for n,code in [('Looper','public static Looper getMainLooper(){return null;}'),('Handler','public Handler(Looper l){}'),('TextUtils','public static boolean isEmpty(CharSequence s){return s==null||s.length()==0;}')]:
  p=cdir/(n+'.java');p.write_text('package android.'+('text' if n=='TextUtils' else 'os')+';public class '+n+'{'+code+'}')
 # Only an opaque declared field type of LocalPlaylists; no fragment is constructed in this test.
 (cdir/'NicoidVideoPlayerMenuFragment.java').write_text('package com.sauzask.nicoid;public class NicoidVideoPlayerMenuFragment{}')
 (cdir/'Log.java').write_text('package android.util;public class Log{public static int w(String t,String m,Throwable e){e.printStackTrace();return 0;} public static int e(String t,String m){return 0;}}')
 cp=':'.join(map(str,[cdir,jars/'android-json.jar',jars/'android.jar']))
 pre=['java','-jar',jars/'ecj.jar','-1.8','-nowarn','-cp',cp,'-d',cdir]
 # JVM verification loads signature classes as well. Retain actual classes, not
 # empty placeholders, whenever the Android verifier touches more of the graph.
 cmd(*pre,*cdir.glob('*.java'),here/'DurationProbe.java')
 for i in range(800):
  got=sp.run(['java','-ea','-Xverify:all','-cp',cp,'e.e.a.DurationProbe',name],capture_output=True,text=True)
  if got.returncode==0:print(got.stdout.strip());break
  m=re.search(r'NoClassDefFoundError: ((?:[A-Za-z0-9_$]+/)*[A-Za-z0-9_$]+)',got.stderr)
  if not m or m[1] not in by or (cdir/(m[1]+'.class')).exists():raise SystemExit(got.stderr)
  emit(m[1][6:])
 else:raise Exception('verification dependency cap')
