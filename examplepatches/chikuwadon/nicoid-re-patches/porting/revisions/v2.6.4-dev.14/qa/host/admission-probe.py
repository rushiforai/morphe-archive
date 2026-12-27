"""Compare exact saved-session admission branch vs actual common helper.
Only the old proven saved-cookie path is projected; other legacy branches deliberately throw.
All counters are mock store restoration admissions, not network timings."""
from pathlib import Path
from zipfile import ZipFile
import re,sys,tempfile,subprocess,os
before,after,cache,ej=map(Path,sys.argv[1:5]);here=Path(__file__).resolve().parent;sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
java=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx280m'];cp=os.pathsep.join(str(p) for p in sorted((cache/'new').glob('*.jar')))
with tempfile.TemporaryDirectory() as t:
 p=Path(t);out=p/'out';out.mkdir()
 with ZipFile(before) as z:
  old=None
  for n in z.namelist():
   if re.fullmatch(r'classes\d*\.dex',n):
    b=z.read(n)
    if any(c.name==b'e/e/a/v0' for c in DexFile(b).classes):old=b;break
 assert old
 inp=p/'before.dex';inp.write_bytes(old)
 subprocess.run(java+['-cp',cp,'com.android.tools.smali.baksmali.Main','d','-j','1','--classes','Le/e/a/v0;',str(inp),'-o',str(p/'smali')],check=True)
 text=(p/'smali/e/e/a/v0.smali').read_text()
 method=re.search(r'^\.method public static h\(Landroid/content/Context;\)Lorg/apache/http/client/CookieStore;\n.*?^\.end method$',text,re.M|re.S).group()
 # Preserve the exact branch code through saved-cookie return. Fail closed if fixture ever enters a legacy-network branch.
 prefix=method[:method.index('    :cond_35')]
 prefix=prefix.replace('.method public static h(','.method public static old(',1)+'''    :cond_35
    new-instance v1, Ljava/lang/IllegalStateException;
    const-string v2, "fixture excludes legacy network path"
    invoke-direct {v1,v2},Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
    throw v1
.end method
'''
 tree=p/'tree';tree.mkdir();(tree/'Old.smali').write_text('.class public Le/e/a/OldNativeAdmission;\n.super Ljava/lang/Object;\n'+prefix)
 subprocess.run(java+['-cp',cp,'com.android.tools.smali.smali.Main','a','-a','26','-j','1','-o',str(p/'old.dex'),str(tree)],check=True)
 for c in DexFile((p/'old.dex').read_bytes()).classes:
  f=out/(c.name.decode()+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
 with ZipFile(after) as z:
  found=[]
  for n in z.namelist():
   if n=='nicoid/helpers.mpe' or (after.suffix=='.apk' and re.fullmatch(r'classes\d*\.dex',n)):
    found.extend(c for c in DexFile(z.read(n)).classes if c.name==b'e/e/a/SessionCookies194')
 assert len(found)==1
 f=out/'e/e/a/SessionCookies194.class';f.write_bytes(writeclass.toClassFile(found[0],options.NONE))
 src=p/'Admission.java';src.write_text('''package e.e.a;
 public class Admission {
  public static void main(String[] x){
   SessionRuntimeQA14.setup(SessionRuntimeQA14.A,false,null);
   var ctx=SessionRuntimeQA14.ctx;
   for(int i=0;i<100;i++)OldNativeAdmission.old(ctx);
   if(v0.restores!=100)throw new AssertionError("old saved branch count "+v0.restores);
   SessionRuntimeQA14.setup(SessionRuntimeQA14.A,false,null);ctx=SessionRuntimeQA14.ctx;
   var first=SessionCookies194.acquire314(ctx);
   for(int i=1;i<100;i++)if(SessionCookies194.acquire314(ctx)!=first)throw new AssertionError("warm session identity");
   if(v0.restores!=1||v0.legacyCalls!=0)throw new AssertionError("new common restore count");
   System.out.println("Saved-session native admission: 100 requests, store restorations 100 -> 1; legacy network calls 0 (host counters, old saved branch only)");
  }
 }
 ''')
 subprocess.run(java+['-jar',str(cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',str(out),'-d',str(out),str(src),*map(str,(here/'session-fixture').rglob('*.java'))],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(out),'e.e.a.Admission'],check=True)
