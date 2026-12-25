"""Independently exercise actual detail JSON -> watch target, history dedup and stats.
Optional overlay is only for a targeted corrected DEX; tests on final applied APK omit it.
"""
from pathlib import Path
import sys,os,zipfile,hashlib
sys.path.insert(0,os.environ['DEX_HARNESS']);from dex import *
a,w,*extra=sys.argv[1:];a=Path(a);w=Path(w);w.mkdir(parents=True,exist_ok=True);p=apkPool(a);c=w/'classes';j=w/'src';j.mkdir(exist_ok=True)
if extra:
 for cl in DexFile(Path(extra[0]).read_bytes()).classes:p[decode(cl.name)]=('overlay',cl)
for n in ['HistoryRules','DetailData','VideoCountRules','VideoInfoCounts','VideoInfoCounts$Values','HistoryLimit120','HistorySupport','HistorySupport$$ExternalSyntheticLambda0','CachePlaybackPolicy']:
 translate(c,p,'e/e/a/'+n)
(j/'AdverseProbe.java').write_text("""package e.e.a;
import java.util.*;import org.json.*;
public class AdverseProbe{
 static int n,fail; static void ck(boolean b,String msg){n++;if(!b){fail++;System.out.println("FAIL "+msg);}}
 static JSONObject r(String url,int cnt,long time)throws Exception{return new JSONObject().put("videourl",url).put("viewCount",cnt).put("posttime",time);}
 static boolean eq(Object a,Object b){return Objects.equals(a,b);}
 public static void main(String[]args)throws Exception{
  for(String id:new String[]{"sm9","nm123","so456","ss789","12345"})for(String host:new String[]{"www.nicovideo.jp","nicovideo.jp"})for(String tail:new String[]{"","/","?ref=top","#comment","/?ref=top","/#part"}){
   String u="https://"+host+"/watch/"+id+tail;ck(HistoryRules.watchUrl(u,false),"valid:"+u);
   ck(HistoryRules.watchUrl(u.replace("https://","http://"),true),"legacy import:"+u);
   ck(!HistoryRules.watchUrl(u.replace("https://","http://"),false),"no insecure direct:"+u);
  }
  for(String s:new String[]{"sm9garbage","sm9%2f","sm9@host","sm9/path","sm9//","sm9;extra","sm9\\\\extra","sm9:80","sm","nm","so","ss","sm-9","sm９"}){
   String bad="https://www.nicovideo.jp/watch/"+s;
   ck(!HistoryRules.watchUrl(bad,false),"malformed watch:"+bad);
   JSONObject x=new JSONObject().put("watchURL",bad).put("id","sm777").put("contentKind","video");
   ck(eq(DetailData.target(x),"https://www.nicovideo.jp/watch/sm777"),"valid-id fallback:"+s+" got "+DetailData.target(x));
  }
  for(String b:new String[]{"https://nicovideo.jp.evil.invalid/watch/sm9","https://evil.invalid/watch/sm9","https://nicovideo.jp@evil.invalid/watch/sm9","file:///watch/sm9","content://nicovideo.jp/watch/sm9","http://nicovideo.jp/watch/sm9"})ck(!HistoryRules.watchUrl(b,false),"foreign/scheme:"+b);
  for(String id:new String[]{"sm9","nm10","so11","ss12","12345"}){
   for(String host:new String[]{"nicovideo.jp","www.nicovideo.jp","sp.nicovideo.jp"})for(String scheme:new String[]{"http://","https://"})for(String tail:new String[]{"","?x=1","/","/#tab"}){
    ck(eq(HistoryLimit120.localId252(scheme+host+"/watch/"+id+tail),id),"history identity");
    ck(HistoryLimit120.localSame252(id,scheme+host+"/watch/"+id+tail),"history dedup");
   }
  }
  ck(HistoryLimit120.localId252("https://example.invalid/watch/sm9")==null,"foreign history shouldn't collapse");
  JSONArray a=new JSONArray().put(r("https://www.nicovideo.jp/watch/sm9?x=1",4,100).put("title","old title")).put(r("https://www.nicovideo.jp/watch/sm9?x=1",4,101)).put(r("https://nicovideo.jp/shorts/sm9",2,200)).put(r("https://example.invalid/watch/sm9",3,300)).put("unrecognized legacy record");
  JSONArray compact=HistoryLimit120.compact252(a);ck(compact.length()==3,"history aliases + foreign + unknown retained");
  JSONObject main=compact.getJSONObject(0);ck(eq(main.getString("videourl"),"sm9")&&main.getInt("viewCount")==6&&eq(main.getString("title"),"old title"),"dedup count/title");
  JSONArray next=HistoryLimit120.merge(compact,r("https://www.nicovideo.jp/watch/sm9",0,400),0);
  JSONObject latest=next.getJSONObject(next.length()-1);ck(latest.getInt("viewCount")==7&&eq(latest.getString("title"),"old title"),"merge increment");
  JSONArray big=new JSONArray().put(r("sm9",Integer.MAX_VALUE,100)).put(r("https://www.nicovideo.jp/watch/sm9",200,200));
  ck(HistoryLimit120.compact252(big).getJSONObject(0).getInt("viewCount")==Integer.MAX_VALUE,"history saturation");
  JSONObject good=new JSONObject().put("view","1,234").put("comment",0).put("like",Integer.MAX_VALUE).put("mylist","9223372036854775807");
  ck(Arrays.equals(HistorySupport.statistics(good),new long[]{1234,0,Integer.MAX_VALUE,Long.MAX_VALUE}),"stats order and 64-bit");
  JSONObject unknown=new JSONObject().put("view",-4).put("comment","9223372036854775808").put("like",JSONObject.NULL).put("mylist","?");
  ck(Arrays.equals(HistorySupport.statistics(unknown),new long[]{-1,-1,-1,-1}),"invalid stats remain unknown");
  ck(Arrays.equals(HistorySupport.statistics(new JSONObject()),new long[]{-1,-1,-1,-1}),"absent stats remain unknown");
  for(String s:new String[]{null,"","0","2","true","false"," 1","1 ","garbage","-1","1"})ck(CachePlaybackPolicy.acquire(s)=="1".equals(s),"cache acquire only explicit cache mode");
  System.out.println("adverse route/history/stats/cache assertions="+n+" failures="+fail);if(fail>0)throw new AssertionError(fail);
 }
}""")
print('actual APK SHA',hashlib.sha256(a.read_bytes()).hexdigest(),'overlay',extra[0] if extra else 'none',flush=True)
javaRun(c,j,p,'e.e.a.AdverseProbe')
