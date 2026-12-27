"""Execute selected methods extracted from the actual helper/applied DEX. Android host, transport and storage fixture; not device playback."""
import argparse,re,subprocess,sys,tempfile,zipfile
from pathlib import Path
p=argparse.ArgumentParser()
p.add_argument('--json',type=Path,required=True);p.add_argument('apk',type=Path);p.add_argument('--overlay',type=Path);p.add_argument('--old',action='store_true');p.add_argument('--smali',required=True,type=Path);p.add_argument('--enjarify',required=True,type=Path);p.add_argument('--ecj',required=True,type=Path);a=p.parse_args()
sys.path.insert(0,str(a.enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
S='Le/e/a/SavedTabs227;';T='Le/e/a/SavedTabs227$Tab;';H='Le/e/a/VideoTabHistory248;';E='Le/e/a/VideoTabHistory248$Entry;';C='Le/e/a/VideoTabInlineController248;';M='Le/e/a/MultiTabs227;';U='Le/e/a/MultiTabs227$Host;';J='Ljava/lang/String;';R='Le/e/a/VideoTabInlineController248$Request;'; A='Landroid/app/Activity;'
def methods(s):return dict((m.group(1),m.group()) for m in re.finditer(r'^\.method [^\n]*?([^ ]+\([^\n]*)\n.*?^\.end method\n',s,re.M|re.S) if '\n' not in m.group(1))
def stub(sig,code,reg=2):return '.method '+sig+'\n    .locals '+str(reg)+'\n'+code+'\n.end method\n'
def init():return stub('public constructor <init>()V','invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void',0)
fld=lambda n,t:'.field public '+n+':'+t+'\n'
def run(*args):subprocess.run(args,check=True)
cp=':'.join(str(j) for j in sorted(a.smali.glob('*.jar')))
with tempfile.TemporaryDirectory() as t:
 w=Path(t); src=w/'src';src.mkdir();sm=w/'slice';sm.mkdir();out=w/'class';out.mkdir();full=w/'raw';full.mkdir()
 wanted=['VideoTabInlineController248','SavedTabs227','SavedTabs227$Tab','VideoTabHistory248','VideoTabHistory248$Entry','VideoTabPersistence248','MultiTabs227','TabOrder113']
 names=','.join('Le/e/a/'+n+';' for n in wanted)
 blobs=[]
 if zipfile.is_zipfile(a.apk):
  with zipfile.ZipFile(a.apk) as z:
   for k in z.namelist():
    if re.fullmatch(r'classes\d*\.dex',k) or k=='nicoid/helpers.mpe':blobs.append(z.read(k))
 else:blobs=[a.apk.read_bytes()]
 if a.overlay:blobs.append(a.overlay.read_bytes())
 for i,b in enumerate(blobs):
  unique=[c for c in DexFile(b).classes if decode(c.name) in ['e/e/a/'+n for n in wanted]]
  if not unique:continue
  f=w/('src'+str(i)+'.dex');f.write_bytes(b)
  run('java','-Xmx210m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('L'+decode(c.name)+';' for c in unique),str(f),'-o',str(full))
 def extract(n,need,fields='',extra=''):
  s=(full/'e/e/a'/(n+'.smali')).read_text()
  ms=methods(s);key=lambda k:k[:k.index('(')]
  ms=[v for k,v in ms.items() if key(k) in need or k in need]
  assert set(key(re.search(r'^\.method [^\n]*?([^ ]+\([^\n]*)',v).group(1)) for v in ms)==set(key(k) if "(" in k else k for k in need),n
  content='.class public Le/e/a/'+n+';\n.super Ljava/lang/Object;\n'+fields+extra+''.join(ms)
  (sm/(n+'.smali')).write_text(content)
 for n in ['VideoTabHistory248','VideoTabHistory248$Entry','TabOrder113']:
  (sm/(n+'.smali')).write_bytes((full/'e/e/a'/(n+'.smali')).read_bytes())
 extract('VideoTabPersistence248',['descriptor','valid','read','write','sync','record','create'])
 extract('SavedTabs227',['find','remove','closeSelection257'],fld('tabs','Ljava/util/ArrayList;')+fld('selected',J),stub('public constructor <init>()V','invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nnew-instance v0, Ljava/util/ArrayList;\ninvoke-direct {v0}, Ljava/util/ArrayList;-><init>()V\niput-object v0,p0,'+S+'->tabs:Ljava/util/ArrayList;\nreturn-void'))
 extract('MultiTabs227',['match'],fld('static store',S),stub('static data()'+S,'sget-object v0,'+M+'->store:'+S+'\nreturn-object v0'))
 flag=R+'->create:Z'
 fields=fld('active',T)+fld('host',U)+fld('lastVideoId',J)+fld('owner',A)+fld('mounted','Z')+fld('target',T)+fld('pending',R)+fld('operation','I')
 extras=init()+stub('private live()Z','const/4 v0,1\nreturn v0')+stub('private mountedVideo()Z','iget-boolean v0,p0,'+C+'->mounted:Z\nreturn v0')
 extras+=stub('private requestMode('+T+J+J+'IILe/e/a/VideoTabMenu248;Z)Z','iput-object p1,p0,'+C+'->target:'+T+'\nconst/4 v0,1\niput v0,p0,'+C+'->operation:I\nreturn v0')
 extras+=stub('private requestSelection248('+T+E+')Z','iput-object p1,p0,'+C+'->target:'+T+'\nconst/4 v0,2\niput v0,p0,'+C+'->operation:I\nconst/4 v0,1\nreturn v0')
 extras+=stub('private notice('+J+J+J+')V','const/4 v0,3\niput v0,p0,'+C+'->operation:I\nreturn-void')
 extract('VideoTabInlineController248',['openSlot','recordVideoOpener257','current']+(['reusable'] if a.old else ['matchingSlot310','matchesSlot310']),fields,extras)
 # Smali test doubles for inputs: names match production descriptors. No HTTP, Android player, or View is run.
 def fake(n,fields='',extra=''):
  (sm/(n+'.smali')).write_text('.class public Le/e/a/'+n+';\n.super Ljava/lang/Object;\n'+fields+init()+extra)
 fake('MultiTabs227$Host',fld('currentId',J)+fld('generation','I'))
 extract('SavedTabs227$Tab',['<init>','json'],''.join(fld(n,'I') for n in ['type','kind','folder','position','top','mode','child40'])+''.join(fld(n,J) for n in ['screen','label','url','id','item','opener257','subtitle','childProof7'])+fld('videoHistory248',H))
 fake('VideoTabInlineController248$Request',fld('create','Z')+fld('tab',T)+fld('data',S)+fld('generation','I')+fld('jump','Le/e/a/VideoTabMenu248;'))
 fake('TabRoutes228',fld('static foreground','Ljava/lang/ref/WeakReference;'))
 fake('VideoTabMenu248','',stub('stillValid()Z','const/4 v0,1\nreturn v0'))
 fragment={
 'Dev132':'static sameRanking(Ljava/lang/Object;Ljava/lang/Object;)Z',
 'TabFolderNav214':'static sameLocalTab(Ljava/lang/Object;Ljava/lang/Object;)Z',
 'PlaylistTabD5':'static opener('+T+')Z'}
 json_noop=stub('static read('+T+'Lorg/json/JSONObject;)V','return-void',0)+stub('static write('+T+'Lorg/json/JSONObject;)V','return-void',0)
 fake('PlaylistRouteD5','',json_noop);fake('TabHistory127','',stub('static url(I'+J+')'+J,'return-object p1',0))
 for n,sig in fragment.items():fake(n,'',(json_noop if n=='PlaylistTabD5' else '')+stub(sig,'const/4 v0,'+('1' if n=='TabFolderNav214' else '0')+'\nreturn v0'))
 (sm/'Activity.smali').write_text('.class public Landroid/app/Activity;\n.super Ljava/lang/Object;\n'+init())
 f=w/'probe.dex';run('java','-Xmx180m','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',str(sm),'-o',str(f))
 for c in DexFile(f.read_bytes()).classes:
  c.parseData();fn=out/(decode(c.name)+'.class');fn.parent.mkdir(parents=True,exist_ok=True);fn.write_bytes(writeclass.toClassFile(c,options.NONE))
 run('java','-jar',str(a.ecj),'-8','-nowarn','-proc:none','-cp',str(out)+':'+str(a.json),'-d',str(out),str(Path(__file__).with_name('RouteProbe.java')))
 run('java','-Xverify:all','-cp',str(out)+':'+str(a.json),'e.e.a.RouteProbe','old' if a.old else 'fixed')
