"""Test logical tab inventory/serialization independently of preview or network caches.
Run against actual APK classes projected to host JVM. No Android runtime is emulated.
Playlist/profile-specific hooks are outside the video model contract and mocked."""
import argparse,hashlib,re,sys,subprocess,tempfile,zipfile
from pathlib import Path
A=argparse.ArgumentParser()
for k in ('apk','enjarify','ecj','json'):A.add_argument(k,type=Path)
a=A.parse_args();sys.path.insert(0,str(a.enjarify.resolve()))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
names={'SavedTabs227','SavedTabs227$Tab','VideoTabHistory248','VideoTabHistory248$Entry','VideoTabPersistence248','TabOrder113','TabHistory127'}
STUB={
'PlaylistTabD5':'static boolean opener(SavedTabs227$Tab t){return false;} '+ 'static void write(SavedTabs227$Tab t,org.json.JSONObject j){} static void read(SavedTabs227$Tab t,org.json.JSONObject j){}',
'PlaylistRouteD5':'static void write(SavedTabs227$Tab t,org.json.JSONObject j){} static void read(SavedTabs227$Tab t,org.json.JSONObject j){}',
'ProfileTabs257':'static boolean saved(SavedTabs227$Tab t){return false;}',
'TabUiRules244':'static boolean related(int t,String url){return false;}',
}
with tempfile.TemporaryDirectory() as t, zipfile.ZipFile(a.apk) as z:
 p=Path(t);out=p/'e/e/a';out.mkdir(parents=True); cnt=0
 for n in z.namelist():
  if not re.fullmatch(r'classes\d*\.dex',n):continue
  for c in DexFile(z.read(n)).classes:
   s=c.name.decode(errors='replace').removeprefix('e/e/a/')
   if s in names:
    (out/(s+'.class')).write_bytes(writeclass.toClassFile(c,options.NONE));cnt+=1
 assert cnt==len(names)
 src=p/'src/e/e/a';src.mkdir(parents=True)
 for cls,b in STUB.items():(src/(cls+'.java')).write_text('package e.e.a; class '+cls+'{'+b+'}\n')
 cmd=['java','-XX:-UsePerfData','-Xmx280m'];cp=str(p)+':'+str(a.json)
 subprocess.run(cmd+['-jar',str(a.ecj),'-17','-nowarn','-proc:none','-cp',cp,'-d',t,*map(str,src.glob('*.java')),str(Path(__file__).with_name('ModelQA.java'))],check=True)
 subprocess.run(cmd+['-Xverify:all','-cp',cp,'e.e.a.ModelQA'],check=True)
