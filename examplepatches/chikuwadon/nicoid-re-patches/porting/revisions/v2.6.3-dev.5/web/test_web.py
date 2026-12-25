"""Execute full product navigation policy and selected unchanged callback bodies from Material MPE or applied APK.
Usage: test_web.py <material.mpe|applied.apk> <tools-dir> <enjarify-root> <output-dir>.
WebView/requests/error UI are platform doubles; no network, login, draw, TLS override.
"""
from pathlib import Path
import hashlib, sys, re, subprocess as sp, zipfile
asset,tools,enjar,w=map(lambda x:Path(x).resolve(),sys.argv[1:])
sys.path.insert(0,str(enjar));from enjarify import parsedex
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
from enjarify.mutf8 import decode
def call(*args):sp.run([str(v) for v in args],check=True)
sm=w/'original';frag=w/'slice';src=w/'src';classes=w/'classes';w.mkdir(exist_ok=True,parents=True);frag.mkdir(exist_ok=True);classes.mkdir(exist_ok=True)
g='MyPageSite299$Guard'; group=['MyPageWebPolicy299','MyPageBrowse266',g,'MyPageSite299$Install']
if zipfile.is_zipfile(asset):
 z=zipfile.ZipFile(asset); blobs=[z.read(n) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
else:blobs=[asset.read_bytes()]
cp=str(tools/'new/*')
by={}
for i,b in enumerate(blobs):
 srcDex=parsedex.DexFile(b)
 hit=[]
 for c in srcDex.classes:
  n=decode(c.name)
  if n.startswith('e/e/a/'):
   by[n]=c
   if n[6:] in group:hit.append('L'+n+';')
 if hit:
  dex=w/('sliceIn%d.dex'%i);dex.write_bytes(b)
  call('java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join(sorted(hit)),dex,'-o',sm)
def txt(name):return (sm/'e/e/a'/(name+'.smali')).read_text()
s=txt(g)
parts=[s[:s.index('# direct methods')]]
for m in re.finditer(r'(?ms)^\.method [^\n]+\n.*?^\.end method',s):
 a=m[0].partition('\n')[0]
 if any(' '+x+'(' in a for x in ('<init>','sub','allowed','denied','onPageStarted','onReceivedError')) or (' shouldOverrideUrlLoading(' in a and 'WebResourceRequest' in a):parts.append(m[0])
(frag/(g+'.smali')).write_text('\n'.join(parts))
call('java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',frag,'-o',w/'guard.dex')
def emit(n,c):
 f=classes/(n+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
for c in parsedex.DexFile((w/'guard.dex').read_bytes()).classes:emit(decode(c.name),c)
for n in ('MyPageWebPolicy299','MyPageBrowse266'):emit('e/e/a/'+n,by['e/e/a/'+n])
# Confirm initial URL tracking is directly adjacent to issuance, not just on WebView page start.
install=txt('MyPageSite299$Install'); pat=r'invoke-static \{(\w+), (\w+)\}, Le/e/a/MyPageWebPolicy299;->trackDocument263[^\n]*\s+invoke-virtual \{\1, \2\}, Landroid/webkit/WebView;->loadUrl'
assert re.search(pat,install)
def wr(n,body):
 p=src/(n+'.java');p.parent.mkdir(parents=True,exist_ok=True);p.write_text('package '+n.rpartition('/')[0].replace('/','.')+';\n'+body)
wr('android/webkit/WebView','public class WebView {public String url;public Object tag;public void setTag(int id,Object value){if(id!=0x7e026347)throw new AssertionError();tag=value;}public Object getTag(int id){return id==0x7e026347?tag:null;}public String getUrl(){return url;}}')
wr('android/webkit/WebViewClient','public class WebViewClient {}')
wr('android/webkit/WebResourceError','public class WebResourceError{int code;public WebResourceError(int i){code=i;}public int getErrorCode(){return code;}}')
wr('android/net/Uri','public class Uri {String raw;public Uri(String u){raw=u;}public String toString(){return raw;}}')
wr('android/webkit/WebResourceRequest','public interface WebResourceRequest {android.net.Uri getUrl();String getMethod();boolean isForMainFrame();java.util.Map getRequestHeaders();}')
wr('android/webkit/CookieManager','public class CookieManager {public static CookieManager getInstance(){return new CookieManager();}public void setAcceptThirdPartyCookies(WebView w,boolean b){}}')
wr('e/e/a/MyPageSite299','''import android.webkit.*;import java.net.*;class MyPageSite299 {
boolean permission=true,session=true,current=true,failed=false;int blocked,docs,probes;String msg;
static boolean access$12(MyPageSite299 o){return o.permission;}static boolean access$2(MyPageSite299 o,WebView w){return o.session;}
static boolean access$9(MyPageSite299 o,WebView w){return o.current;}static boolean access$15(MyPageSite299 o){return o.failed;}
static void access$4(MyPageSite299 o,boolean b){o.blocked++;}static void access$11(MyPageSite299 o,WebView w){o.blocked++;}
static String access$16(MyPageSite299 o,String ja,String en,String zh){return en;}static void access$17(MyPageSite299 o,String m,boolean b){o.msg=m;}
void beginDocument(WebView w){docs++;}void recordProbe(WebView w,URI uri,boolean main,String m,int key,int code){probes++;}
}''')
wr('e/e/a/MyPageWebTrace300','class MyPageWebTrace300 {int state,count;void stage(int s){state=s;}void platformError(){count++;}}')
wr('e/e/a/WebDocProbe',Path(__file__).with_name('WebDocProbe.body').read_text())
args=['java','-jar',tools/'deps/ecj.jar','-1.8','-nowarn','-cp',str(classes)+':'+str(tools/'deps/api28.jar'),'-d',classes,*src.rglob('*.java')]
call(*args);classpath=str(classes)+':'+str(tools/'deps/api28.jar')
for i in range(80):
 res=sp.run(['java','-ea','-Xverify:all','-cp',classpath,'e.e.a.WebDocProbe'],capture_output=True,text=True)
 if not res.returncode:print(res.stdout.strip(),'asset',hashlib.sha256(asset.read_bytes()).hexdigest());break
 m=re.search(r'NoClassDefFoundError: ([^\s]+)',res.stderr)
 if not m or m[1] not in by or (classes/(m[1]+'.class')).exists():sys.exit(res.stderr)
 emit(m[1],by[m[1]])
else:raise RuntimeError('dependency loop')
