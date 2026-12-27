"""Run actual feed-request, completion and footer DEX bodies on test doubles; never contacts the service."""
import argparse, os, re, subprocess, sys, tempfile, zipfile
from pathlib import Path
P=argparse.ArgumentParser(description=__doc__)
P.add_argument('asset',type=Path); P.add_argument('--cache',required=True,type=Path); P.add_argument('--enjarify',required=True); P.add_argument('--before',action='store_true')
a=P.parse_args();sys.path.insert(0,a.enjarify)
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
base=Path(__file__).parent
java=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx420m']
cp=os.pathsep.join(map(str,sorted((a.cache/'new').glob('*.jar'))))
C='Le/e/a/FollowFeed;';A='Landroid/app/Activity;';S=C[:-1]+'$State;';T='Ljava/lang/String;';V='Landroid/view/View;'
B='Le/e/a/Bridge;'
def proxy(name,args,result,body,regs):
 return f'.method static {name}({args}){result}\n    .locals 1\n    invoke-static {{{regs}}}, {B}->{name}({args}){result}\n    '+body+'\n.end method\n'
def run(*x):subprocess.run(x,check=True)
def method(s,n):
 m=re.findall(r'^\.method [^\n]* '+re.escape(n)+r'\([^\n]*\n.*?^\.end method\n',s,re.M|re.S)
 assert len(m)==1,n
 return m[0].replace('private static','public static',1).replace('static synthetic','public static',1)
with tempfile.TemporaryDirectory() as tmp:
 w=Path(tmp); src=w/'src'; out=w/'out';src.mkdir();out.mkdir();name='e/e/a/FollowFeed'
 if zipfile.is_zipfile(a.asset):
  with zipfile.ZipFile(a.asset) as z:
   names=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
   found=[buf for n in names if (buf:=z.read(n)) and C.encode() in buf and any(decode(c.name)==name for c in DexFile(buf).classes)]
   assert len(found)==1
   (w/'input.dex').write_bytes(found[0])
 else:(w/'input.dex').write_bytes(a.asset.read_bytes())
 run(*java,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',C,w/'input.dex','-o',w/'dex')
 full=(w/'dex'/f'{name}.smali').read_text()
 # Leave actual request/owner guards, merges, ordering, footer state and changed branches
 # intact. Only the database/network, Android and list render callbacks are doubles.
 methods=''.join(method(full,n) for n in ['request','lambda$8','lambda$10','updateFooter'])
 methods+=proxy('rebuild',A+S,'V','return-void','p0,p1')+proxy('renderAuthors',A+S,'V','return-void','p0,p1')
 methods+=proxy('text','Landroid/content/Context;'+T*3,T,'move-result-object v0\n    return-object v0','p0,p1,p2,p3')
 methods+=proxy('cookie',A,T,'move-result-object v0\n    return-object v0','p0')+proxy('status',S+'Ljava/lang/CharSequence;','V','return-void','p0,p1')
 (w/'probe').mkdir()
 (w/'probe'/'FollowFeed.smali').write_text(f'.class public {C}\n.super Ljava/lang/Object;\n.field static WORKER:Ljava/util/concurrent/ExecutorService;\n'+methods)
 run(*java,'-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',w/'probe','-o',w/'probe.dex')
 c=list(DexFile((w/'probe.dex').read_bytes()).classes)[0];f=out/f'{name}.class';f.parent.mkdir(parents=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 stubs={
 'android/app/Activity':'public class Activity extends android.content.Context {public boolean dead,finish; public boolean isDestroyed(){return dead;}public boolean isFinishing(){return finish;}}',
 'android/content/Context':'public class Context {}',
 'e/e/a/UiStrings':'public class UiStrings {public static String translate(String value){return value;}}',
 'android/view/View':'public class View {public boolean enabled=true;public int visibility;public void setEnabled(boolean x){enabled=x;}public void setVisibility(int x){visibility=x;}}',
 'android/widget/ListView':'public class ListView extends android.view.View {}',
 'android/widget/TextView':'public class TextView extends android.view.View {public int writes;public CharSequence label="";public void setText(CharSequence x){writes++;label=x;}}',
 'android/widget/Button':'public class Button extends TextView {}',
 'android/widget/ProgressBar':'public class ProgressBar extends android.view.View {}',
 }
 for n,b in stubs.items():
  f=src/(n+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';'+b)
 f=src/'e/e/a/Cases.java';f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes((base/'Cases.java').read_bytes())
 run(*java,'-jar',str(a.cache/'deps/ecj.jar'),'-17','-nowarn','-proc:none','-cp',str(out),'-d',str(out),*[str(p) for p in src.rglob('*.java')])
 run(*java,'-Xverify:all','-cp',str(out),'e.e.a.Cases','before' if a.before else 'after')
