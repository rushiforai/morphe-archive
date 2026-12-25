"""Actual statistics parser on malformed group separators, entry pathways.
No Android UI or real data; actual HistorySupport JSON adapter, VideoInfoCounts, VideoCountRules.
"""
from pathlib import Path
import sys,os,hashlib
sys.path.insert(0,os.environ['DEX_HARNESS']);from dex import *
a,w,*extra=sys.argv[1:];a=Path(a);w=Path(w);w.mkdir(parents=True,exist_ok=True);p=apkPool(a);c=w/'classes';j=w/'src';j.mkdir(exist_ok=True)
if extra:
 for cl in DexFile(Path(extra[0]).read_bytes()).classes:p[decode(cl.name)]=('overlay',cl)
for n in ['VideoCountRules','VideoInfoCounts','VideoInfoCounts$Values','HistorySupport','HistorySupport$$ExternalSyntheticLambda0']:translate(c,p,'e/e/a/'+n)
(j/'CountsProbe.java').write_text("""package e.e.a;
import java.util.*;import org.json.*;
public class CountsProbe{
 static int n,fail;static void ck(boolean b,String why){n++;if(!b){fail++;System.out.println("FAIL "+why);}}
 static String text(String v){return "再生数:"+v+" | コメント:0 | いいね:1 | マイリスト:4";}
 public static void main(String[]args)throws Exception{
  String[] good={"0","9","123","1234","1,234","12,345","123,456","1,234,567","9223372036854775807","9,223,372,036,854,775,807"};
  long[] expected={0,9,123,1234,1234,12345,123456,1234567,Long.MAX_VALUE,Long.MAX_VALUE};
  for(int i=0;i<good.length;i++){String v=good[i];long x=expected[i];
   ck(HistorySupport.statistics(new JSONObject().put("view",v))[0]==x,"valid history "+v);
   ck(VideoInfoCounts.read(k->"viewCount".equals(k)?v:null)[0]==x,"valid details "+v);
   long[] parsed=VideoCountRules.parse(text(v));ck(parsed!=null&&parsed[0]==x,"valid display "+v);
  }
  for(String v:new String[]{"1,2","12,34","1234,567",",123","123,","1,,234","1,234,5","1,234,56","1,2345","1,234,,567","0,,0","-1,234","+1,234"}){
   ck(HistorySupport.statistics(new JSONObject().put("view",v))[0]<0,"malformed history "+v);
   ck(VideoInfoCounts.read(k->"viewCount".equals(k)?v:null)[0]<0,"malformed details "+v);
   ck(VideoCountRules.parse(text(v))==null,"malformed display "+v);
  }
  for(String v:new String[]{"9223372036854775808","9,223,372,036,854,775,808","NaN","-1","?"}){
   ck(HistorySupport.statistics(new JSONObject().put("view",v))[0]<0,"overflow/unknown history "+v);
   ck(VideoInfoCounts.read(k->"viewCount".equals(k)?v:null)[0]<0,"overflow/unknown detail "+v);
   ck(VideoCountRules.parse(text(v))==null,"overflow/unknown display "+v);
  }
  // Non-comma behavior from legacy parsing remains unchanged, including Unicode digits and signs in raw numeric fields.
  String[] plain={"１２３","+123","-0","000123"," 123 ","","-2"};
  long[] rawPlain={123,123,0,123,-1,-1,-1};long[] displayPlain={-1,-1,-1,123,123,-1,-1};
  for(int i=0;i<plain.length;i++){String v=plain[i];long x=rawPlain[i];
   ck(HistorySupport.statistics(new JSONObject().put("view",v))[0]==x,"plain raw history "+v);
   ck(VideoInfoCounts.read(k->"viewCount".equals(k)?v:null)[0]==x,"plain raw detail "+v);
   long[] parsed=VideoCountRules.parse(text(v));ck(displayPlain[i]<0?parsed==null:parsed!=null&&parsed[0]==displayPlain[i],"plain display "+v);
  }
  ck(HistorySupport.statistics(new JSONObject().put("view",JSONObject.NULL))[0]<0,"JSON null");
  ck(VideoInfoCounts.read(k->null)[0]<0,"provider null");
  ck(VideoCountRules.parse(null)==null,"display null");
  StringBuilder longBuilder=new StringBuilder("0");for(int i=0;i<5000;i++)longBuilder.append(",000");
  String longGood=longBuilder.toString(),longBad=longGood+",00";
  long hostStart=System.nanoTime();
  ck(HistorySupport.statistics(new JSONObject().put("view",longGood))[0]==0,"long zero grouping");
  ck(VideoInfoCounts.read(k->"viewCount".equals(k)?longGood:null)[0]==0,"long zero grouped details");
  ck(VideoCountRules.parse(text(longGood))[0]==0,"long zero grouped display");
  ck(HistorySupport.statistics(new JSONObject().put("view",longBad))[0]<0,"long malformed history");
  ck(VideoInfoCounts.read(k->"viewCount".equals(k)?longBad:null)[0]<0,"long malformed detail");
  ck(VideoCountRules.parse(text(longBad))==null,"long malformed display");
  System.out.println("host-only long input cases six elapsed-ms="+((System.nanoTime()-hostStart)/1e6)+"; not Android performance");
  System.out.println("statistics parser assertions="+n+" failures="+fail);if(fail!=0)throw new AssertionError(fail);
 }
}""")
print('actual APK SHA',hashlib.sha256(a.read_bytes()).hexdigest(),'overlay',extra[0]if extra else 'none',flush=True);javaRun(c,j,p,'e.e.a.CountsProbe')
