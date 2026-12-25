"""Check creator uploads restoration against the actual applied stock route conversion.
Inputs: OLD_APK CANDIDATE_APK_OR_DEX SMALI_TOOLS TEMP_DIR.
Uses the exact old/new restore and native Activity/Fragment strings and Java's
real matches/replaceAll semantics; no HTTP request or app credentials.
"""
from pathlib import Path
import hashlib,json,re,subprocess as sp,sys,zipfile
old,new,tools,out=map(lambda x:Path(x).resolve(),sys.argv[1:])
out.mkdir(parents=True,exist_ok=True)
def must(x,m):
 if not x:raise AssertionError(m)
def run(*args):sp.run(list(map(str,args)),check=True)
def extract(asset,dst,names):
 dst.mkdir(exist_ok=True,parents=True)
 marker=dst/'asset.sha256';digest=hashlib.sha256(asset.read_bytes()).hexdigest()
 if marker.exists() and marker.read_text()==digest and all((dst/(n+'.smali')).exists() for n in names):return {n:(dst/(n+'.smali')).read_text() for n in names}
 cp=str(tools/'*')
 if asset.suffix.lower()=='.dex':
  dexes=[asset]
 else:
  dexes=[]
  with zipfile.ZipFile(asset) as z:
   for n in z.namelist():
    if re.fullmatch(r'classes[0-9]*[.]dex',n):
     d=dst/n;d.write_bytes(z.read(n));dexes.append(d)
 for d in dexes:
  run('java','-Xmx180m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('L'+n+';' for n in names),d,'-o',dst)
 marker.write_text(digest)
 return {n:(dst/(n+'.smali')).read_text() for n in names}
pkg='com/sauzask/nicoid/'
creator='e/e/a/CreatorChildTabs268'
native=pkg+'NicoidVideoListFragment'
source=pkg+'NicoidUserVideoListFragment'
activity=pkg+'NicoidVideoListActivity'
baseline=extract(old,out/'base',[creator,native,source,activity]);candidate=extract(new,out/'candidate',[creator])
def method(s,name):
 a=re.search(r'(?m)^\.method [^\n]* '+re.escape(name),s).start();e=s.index('.end method',a)
 return s[a:e]
def literal(s,pattern):
 vals=re.findall(r'const-string(?:/jumbo)? [vp][0-9]+, ("(?:[^"\\]|\\.)*")',s)
 got=[json.loads(x) for x in vals if re.fullmatch(pattern,json.loads(x))]
 must(len(got)==1,('ambiguous actual literal',pattern,got))
 return got[0]
orig=method(baseline[creator],'restore40(Landroid/app/Activity;')
after=method(candidate[creator],'restore40(Landroid/app/Activity;')
route1=literal(orig,r'https?://www[.]nicovideo[.]jp/user/')
route2=literal(after,r'https?://www[.]nicovideo[.]jp/user/')
suffix=literal(after,r'/video')
stock=literal(baseline[source],r'https?://www[.]nicovideo[.]jp/user/')
must(route2==stock,'must reproduce the actual stock click route')
req=method(baseline[native],'b(Ljava/lang/String;)V')
a=req.index('const-string v11, "https?://www.nicovideo.jp/user/')
b=req.index('    :cond_',req.index('->replaceAll(',a))
frag=req[a:b]
accept=literal(frag,r'https\?://www[.]nicovideo[.]jp/user/\[0-9\]\+.*')
replace=literal(frag,r'http://www[.]nicovideo[.]jp/user/\(\[0-9\]\+\).*')
api=literal(frag,r'https://nvapi[.]nicovideo[.]jp/v2/users/\$1/videos.*')
must(frag.index('->matches(')<frag.index('->replaceAll(')<frag.index('iput-object p1, v2, Le/e/a/e0;->a:Ljava/lang/String;'),'actual list conversion topology')
must('->getDataString()Ljava/lang/String;' in baseline[activity] and '->A:Ljava/lang/String;' in baseline[activity] and 'const-string v8, "url"' in baseline[activity],'native Activity data handoff')
params=','.join(json.dumps(x) for x in [route1,route2,stock,suffix,accept,replace,api])
java='''public class RouteProof {
 static int count; static void ok(boolean b,String msg){count++;if(!b)throw new AssertionError(msg);}
 static String resolve(String url,String pattern,String from,String to){return url.matches(pattern)?url.replaceAll(from,to):url;}
 public static void main(String[] args)throws Exception{
  String[] p={'''+params+'''};
  for(String id:new String[]{"1","12","123456789","999999999999"}){
   String old=p[0]+id+p[3],updated=p[1]+id+p[3],normal=p[2]+id+p[3];
   String notConverted=resolve(old,p[4],p[5],p[6]);ok(notConverted.equals(old),"dev6 replacement failure reproduced");
   String expected="https://nvapi.nicovideo.jp/v2/users/"+id+"/videos?sortKey=registeredAt&sortOrder=desc&pageSize=100";
   String resolved=resolve(updated,p[4],p[5],p[6]);ok(updated.equals(normal),"stock route identity");ok(resolved.equals(expected),"exact HTTPS API");
   java.net.URI u=new java.net.URI(resolved);ok(u.getScheme().equals("https")&&u.getHost().equals("nvapi.nicovideo.jp"),"no HTTP transport");
  }
  System.out.println("PASS "+count+" exact product-DEX native route/JVM regex assertions (dev6 old unmapped and candidate equals actual click -> HTTPS endpoint)");
 }
}'''
file=out/'RouteProof.java';file.write_text(java)
run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',out,file)
run('java','-cp',out,'RouteProof')
print('baseline',hashlib.sha256(old.read_bytes()).hexdigest(),'candidate',hashlib.sha256(new.read_bytes()).hexdigest())
