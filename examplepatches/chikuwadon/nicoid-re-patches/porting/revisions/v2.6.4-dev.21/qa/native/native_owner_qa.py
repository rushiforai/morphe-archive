"""Independently test both genuine completion handlers, source receipt map and actual receiver
from a stock-applied private APK. Requires enjarify plus a compatible JVM/ECJ from
the configured development toolchain. Input: dev.20 qa directory, APK, base|fixed
optionally followed by integrated (new-candidate only). No credentials or network.
"""
import ast, pathlib,sys,zipfile,tempfile,subprocess,re,os
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
root=pathlib.Path(sys.argv[1]);apk=pathlib.Path(sys.argv[2]);here=pathlib.Path(__file__).parent
script=(root/'qa.py').read_text()
tree=ast.parse(script);d=next(ast.literal_eval(x.value) for x in tree.body if isinstance(x,ast.Assign) and len(x.targets)==1 and isinstance(x.targets[0],ast.Name) and x.targets[0].id=='d')
# Thin doubles only for View/JDK-external ownership; project both real completion
# handlers and the native LRU/eviction type into the host JVM.
d['android/view/View']=d['android/view/View'].replace('public int getId()', 'public int visibility;public void setVisibility(int v){visibility=v;}public void setTag(Object o){tag=o;}public int getId()')
d['android/view/View']=d['android/view/View'].replace('public void addOnAttachStateChangeListener','public java.lang.Runnable queued; public long expiry; public boolean postDelayed(java.lang.Runnable r,long delay){if(r==null||delay<=0)throw new AssertionError();queued=r;expiry=delay;return true;} public boolean removeCallbacks(java.lang.Runnable r){if(queued!=r)return false;queued=null;return true;} public void addOnAttachStateChangeListener')
d['android/view/animation/Animation']=d['android/view/animation/Animation'].replace('public void setDuration(long d){duration=d;}','public void setDuration(long d){duration=d;}public long getDuration(){return duration;}')
d['android/widget/ImageView']=d['android/widget/ImageView'].replace('public android.graphics.drawable.Drawable d;', 'public android.graphics.drawable.Drawable d;public void setImageBitmap(android.graphics.Bitmap b){d=b==null?null:new android.graphics.drawable.BitmapDrawable(b);}' )
d['android/graphics/Bitmap']=d['android/graphics/Bitmap'].replace('public boolean', 'public void recycle(){recycled=true;}public boolean',1)
d['d/e/f']='public class f { public f(int n){}public Object a(Object k){return null;}public Object a(Object k,Object v){return null;} }'
d['e/e/a/y0']='public class y0{public static class a extends d.e.f{public a(int n){super(n);}}public static a f=new a(200);public static java.util.HashMap i=new java.util.HashMap();}'
d['e/e/a/FlatUi191']='public class FlatUi191{public static void stockImage240(android.widget.ImageView v, android.graphics.Bitmap b){v.setImageBitmap(b);}public static void stockPlaceholder240(android.widget.ImageView v,int n){v.setImageBitmap(null);}}'
with tempfile.TemporaryDirectory() as t:
 t=pathlib.Path(t);src=t/'src';out=t/'out';out.mkdir()
 for k,v in d.items():
  p=src/(k+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+k.rsplit('/',1)[0].replace('/','.')+';\n'+v)
 wanted={b'e/e/a/SharedThumbnail319',b'e/e/a/y0$d',b'e/e/a/y0$a',b'd/e/f',b'com/sauzask/nicoid/NicoidVideoInfoFragment$k'}
 emitted={}
 with zipfile.ZipFile(apk) as z:
  for n in z.namelist():
   if not re.fullmatch(r'classes\d*\.dex',n):continue
   for c in DexFile(z.read(n)).classes:
    if c.name in wanted:emitted[c.name]=writeclass.toClassFile(c,options.NONE)
 assert set(emitted)==wanted,set(emitted)-wanted
 # SharedThumbnail needed while compiling probe; Java stub y0 parent types
 # are replaced by actual projected equivalents after compiling.
 def put(name,data):
  p=out/(name.decode()+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(data)
 for n in wanted-{b'e/e/a/y0$a',b'd/e/f'}:put(n,emitted[n])
 subprocess.run(['java','-XX:-UsePerfData','-jar',os.environ['NICOID_ECJ_JAR'],'-1.8','-nowarn','-proc:none','-cp',str(out),'-d',str(out),*[str(p) for p in src.rglob('*.java')],str(here/'ReceiptProbe.java')],check=True)
 for n,data in emitted.items():put(n,data)
 subprocess.run(['java','-XX:-UsePerfData','-Xverify:all','-cp',str(out),'e.e.a.ReceiptProbe', *sys.argv[3:]],check=True)
