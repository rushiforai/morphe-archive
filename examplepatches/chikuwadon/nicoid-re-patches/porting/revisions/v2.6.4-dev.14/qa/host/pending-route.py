"""Project actual inline controller pending presentation methods + actual helper.
No Android rendering, request worker or playback. Run the exact old and candidate branch
selection against synthetic layout objects including stale, null, detached, zero-sized host body.
"""
import sys,tempfile,subprocess,zipfile,re,os
from pathlib import Path
from fixture import view_files,helper_stubs
A,cache,ej=map(Path,sys.argv[1:4]);here=Path(__file__).resolve().parent
sys.path.insert(0,str(ej));from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
from enjarify.mutf8 import decode
P='Le/e/a/VideoTabInlineController248;';R=P[:-1]+'$Request;';U='Le/e/a/MultiTabs227$Host;';V='Landroid/view/View;';Act='Landroid/app/Activity;';Slot='Le/e/a/VideoTabContentArea248;'
cp=os.pathsep.join(str(p) for p in sorted((cache/'new').glob('*.jar')));java=['java','-Xmx320m','-XX:-UsePerfData','-XX:ActiveProcessorCount=1']
def run(*cmd):subprocess.run(cmd,check=True)
def dexfiles(p):
 if zipfile.is_zipfile(p):
  with zipfile.ZipFile(p) as z:return [z.read(n) for n in z.namelist() if n=='nicoid/helpers.mpe' or re.fullmatch(r'classes\d*\.dex',n)]
 return [p.read_bytes()]
def method(t,n):
 m=re.search(r'^\.method (?:[^\n]* )?'+re.escape(n)+r'\([^\n]*\n.*?^\.end method$',t,re.M|re.S)
 assert m,n;return m.group()
def source(name,fielddefs,methods):return '.class public '+name+'\n.super Ljava/lang/Object;\n'+''.join('.field public '+f+'\n' for f in fielddefs)+'''.method public constructor <init>()V
.registers 1
invoke-direct {p0}, Ljava/lang/Object;-><init>()V
return-void
.end method
'''+methods
with tempfile.TemporaryDirectory() as temp:
 w=Path(temp);out=w/'out';sm=w/'sm';src=w/'src';out.mkdir();sm.mkdir();src.mkdir();asked={P[1:-1],'e/e/a/InfoPending312','e/e/a/LoadingMotion314'};seen={}
 for i,b in enumerate(dexfiles(A)):
  found={decode(c.name) for c in DexFile(b).classes}&asked
  if not found:continue
  f=w/('file%d.dex'%i);f.write_bytes(b)
  run(*java,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('L'+t+';' for t in sorted(found)),str(f),'-o',str(w/'full'))
  seen.update({t:(w/'full'/f'{t}.smali').read_text() for t in found})
  for c in DexFile(b).classes:
   if c.name in (b'e/e/a/InfoPending312',b'e/e/a/LoadingMotion314'):
    f=out/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 assert set(seen)==asked
 t=seen[P[1:-1]]
 keys=['showLoading311','hideInfoLoading266']; new='pendingAnchor313(' in t
 if new:keys.append('pendingAnchor313')
 fade='finishInfo313(' in t and 'hasInfoFade313(' in t
 if fade:keys+=['finishInfo313','clearInfoFade313','hasInfoFade313','infoFadeOwner313','isInfoFadeCurrent313','refreshInfoFade313']
 m='\n'.join(method(t,k).replace('.method private ','.method public ',1) if k not in {'pendingAnchor313','infoFadeOwner313'} else method(t,k) for k in keys)+'\n'
 # Keep the exact branch code. Doubles identify every legacy-pill use and actual new ownership.
 m=re.sub(r'invoke-direct (\{p0\}, ?Le/e/a/VideoTabInlineController248;->(?:hideInfoLoading266|clearInfoFade313)\(\)V)',r'invoke-virtual \1',m)
 m+=f'''.method private static of({Act}Z){P}
.registers 3
invoke-static {{p0}}, Le/e/a/PendingRoute13;->ownerFor({Act}){P}
move-result-object v0
return-object v0
.end method
.method private current({R})Z
.registers 3
iget-boolean v0,p0,{P}->valid:Z
return v0
.end method
.method private static showInfoLoading266({Act}){V}
.registers 2
invoke-static {{p0}}, Le/e/a/PendingRoute13;->pill({Act}){V}
move-result-object v0
return-object v0
.end method
.method private static removeInfoLoading266({V})V
.registers 1
invoke-static {{p0}}, Le/e/a/PendingRoute13;->removePill({V})V
return-void
.end method
'''
 (sm/'Controller.smali').write_text(source(P,['pending:'+R,'valid:Z','infoLoading266:'+V,'host:'+U,'area:'+Slot,'owner:'+Act,'active:Le/e/a/SavedTabs227$Tab;','infoFade313:Ljava/lang/ref/WeakReference;','content:Landroid/widget/FrameLayout;'],m))
 (sm/'Request.smali').write_text(source(R,['page:I','title:Ljava/lang/String;','id:Ljava/lang/String;'],''))
 (sm/'Host.smali').write_text(source(U,['body:'+V,'bar:'+V,'a:'+Act,'parent:Landroid/widget/LinearLayout;','current:Ljava/lang/Object;','frame:I','currentId:Ljava/lang/String;'],''))
 (sm/'Active.smali').write_text(source('Le/e/a/SavedTabs227$Tab;',['id:Ljava/lang/String;','videoHistory248:Le/e/a/VideoTabHistory248;'],''))
 (sm/'Data.smali').write_text(source('Le/e/a/SavedTabs227;',['selected:Ljava/lang/String;','tab:Le/e/a/SavedTabs227$Tab;'],''' .method public find(Ljava/lang/String;)Le/e/a/SavedTabs227$Tab;
 .registers 4
 iget-object v0,p0,Le/e/a/SavedTabs227;->tab:Le/e/a/SavedTabs227$Tab;
 if-eqz v0,:none
 iget-object v1,v0,Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;
 invoke-virtual {v1,p1},Ljava/lang/String;->equals(Ljava/lang/Object;)Z
 move-result v1
 if-eqz v1,:none
 return-object v0
 :none
 const/4 v0,0
 return-object v0
 .end method
 '''))
 (sm/'History.smali').write_text(source('Le/e/a/VideoTabHistory248;',['entry:Le/e/a/VideoTabHistory248$Entry;'],''' .method public current()Le/e/a/VideoTabHistory248$Entry;
 .registers 2
 iget-object v0,p0,Le/e/a/VideoTabHistory248;->entry:Le/e/a/VideoTabHistory248$Entry;
 return-object v0
 .end method
 '''))
 (sm/'Entry.smali').write_text(source('Le/e/a/VideoTabHistory248$Entry;',['page:I'],''))
 (sm/'Pager.smali').write_text(source('Le/e/a/TabPager233;', ['states:Ljava/util/WeakHashMap;'],'''
 .method static constructor <clinit>()V
 .registers 1
 new-instance v0,Ljava/util/WeakHashMap;
 invoke-direct {v0},Ljava/util/WeakHashMap;-><init>()V
 sput-object v0,Le/e/a/TabPager233;->states:Ljava/util/WeakHashMap;
 return-void
 .end method
 ''' ).replace('.field public states:', '.field public static states:'))
 (sm/'Multi.smali').write_text(source('Le/e/a/MultiTabs227;',[],''' .method public static data()Le/e/a/SavedTabs227;
 .registers 1
 sget-object v0,Le/e/a/PendingRoute13;->store:Le/e/a/SavedTabs227;
 return-object v0
 .end method
 .method public static invoke(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Object;
 .registers 5
 invoke-static {p0,p1,p2,p3}, Le/e/a/PendingRoute13;->fragmentInvoke(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Object;
 move-result-object v0
 return-object v0
 .end method
 '''))
 (sm/'Slot.smali').write_text(source(Slot,['value:Landroid/view/ViewGroup;'],f'''.method public slot()Landroid/view/ViewGroup;
.registers 2
iget-object v0,p0,{Slot}->value:Landroid/view/ViewGroup;
return-object v0
.end method
'''))
 (sm/'Selection.smali').write_text(source('Le/e/a/SelectionSurface263;',[],f'''.method public static refresh({V})V
.registers 1
invoke-static {{p0}}, Le/e/a/PendingRoute13;->glass({V})V
return-void
.end method
'''))
 dd=w/'test.dex'
 run(*java,'-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',str(sm),'-o',str(dd))
 for c in DexFile(dd.read_bytes()).classes:
  f=out/f'{decode(c.name)}.class';f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 run(*java,'-jar',str(cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),*map(str,(x for x in view_files() if x.name!='FadePendingQA13.java' and (fade or x.name!='ControllerFadeQA13.java'))))
 run(*java,'-Xverify:all','-cp',str(out),'e.e.a.PendingRoute13', *(sys.argv[4:] or ['fixed']))

 if fade:run(*java,'-Xverify:all','-cp',str(out),'e.e.a.ControllerFadeQA13')
