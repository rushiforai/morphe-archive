from pathlib import Path
from zipfile import ZipFile,is_zipfile
import subprocess,sys,tempfile,re,os
asset,repo,cache,ej,jsonjar=map(Path,sys.argv[1:6]);here=Path(__file__).resolve().parent;sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
ecj=cache/'deps/ecj.jar';cp=os.pathsep.join(map(str,sorted((cache/'new').glob('*.jar'))))
java=['java','-XX:-UsePerfData','-Xmx256m','-XX:ActiveProcessorCount=1']
def blobs(a):
 if not is_zipfile(a):return [a.read_bytes()]
 with ZipFile(a) as z:return [z.read(n) for n in z.namelist() if n=='nicoid/helpers.mpe' or re.fullmatch(r'classes\d*\.dex',n)]
with tempfile.TemporaryDirectory() as t:
 p=Path(t);classes=p/'out';sm=p/'smali';classes.mkdir();sm.mkdir()
 needed={b'e/e/a/SessionCookies194',b'e/e/a/VideoDetails',b'e/e/a/PlaybackRequest217'};picked={}
 for b in blobs(asset)+sum((blobs(Path(x)) for x in sys.argv[6:]),[]):
  ds=DexFile(b)
  for c in ds.classes:
   if c.name not in needed or c.name in picked:continue
   picked[c.name]=True
   if c.name!=b'e/e/a/VideoDetails':
    out=classes/(c.name.decode()+'.class');out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(writeclass.toClassFile(c,options.NONE))
   else:
    f=p/'input.dex';f.write_bytes(b)
    subprocess.run(java+['-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes','Le/e/a/VideoDetails;',str(f),'-o',str(p/'all')],check=True)
    source=(p/'all/e/e/a/VideoDetails.smali').read_text()
    methods=[]
    for signature in ['cookie()Ljava/lang/String;','initializeCookies(Landroid/content/Context;)V','request(Ljava/lang/String;Ljava/lang/String;ZLe/e/a/NetworkTask;Ljava/lang/String;)Lorg/json/JSONObject;']:
     m=re.search(r'^\.method [^\n]*'+re.escape(signature)+r'\n.*?^\.end method$',source,re.M|re.S);assert m,signature;methods.append(m.group())
    (sm/'VideoDetails.smali').write_text('.class public Le/e/a/VideoDetails;\n.super Ljava/lang/Object;\n'+'\n\n'.join(methods)+'\n')
 assert set(picked)==needed
 subprocess.run(java+['-cp',cp,'com.android.tools.smali.smali.Main','assemble','-a','26','-j','1','-o',str(p/'test.dex'),str(sm)],check=True)
 for c in DexFile((p/'test.dex').read_bytes()).classes:
  f=classes/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 # Actual JSON implementation, not dummy; reuse synthetic prefs/store and broader checks.
 inputs=[x for x in (here/'session-fixture').rglob('*.java') if x.name not in ('VideoDetails.java','JSONObject.java')]
 inputs+=list((here/'transport-fixture').rglob('*.java'))
 path=str(classes)+':'+str(jsonjar)
 subprocess.run(java+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',path,'-d',str(classes),*map(str,inputs)],check=True)
 for cls in ('TransportBoundaryQA14','PlaybackBoundaryQA14'):
  subprocess.run(java+['-Xverify:all','-cp',path,'e.e.a.'+cls],check=True)
