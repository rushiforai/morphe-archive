"""The actual Java category helper, run with an in-memory SharedPreferences fixture.
This is a preference/API contract test, not instrumentation or a real Android disk lifecycle."""
import argparse,subprocess,tempfile
from pathlib import Path
S={
'android/content/Context':'''public class Context {public SharedPreferences prefs;public Context(SharedPreferences p){prefs=p;}}''',
'android/content/SharedPreferences':'''public interface SharedPreferences {int getInt(String key,int fallback);Editor edit(); interface Editor{Editor putInt(String key,int v);void apply();}}''',
'android/preference/PreferenceManager':'''public class PreferenceManager {public static android.content.SharedPreferences getDefaultSharedPreferences(android.content.Context c){return c.prefs;}}''',
'e/e/a/FeedPrefSpec':'''import android.content.*;import java.util.*;
public class FeedPrefSpec {
 static String KEY="nicoid_nicorepo_tab_v1";static int cases;
 static void check(boolean v,String s){cases++;if(!v)throw new AssertionError(s);}
 static final class P implements SharedPreferences{
   final Map<String,Object> data=new HashMap<>();int count;
   P(){}P(P disk){data.putAll(disk.data);}
   public int getInt(String key,int fallback){Object v=data.get(key);if(v==null)return fallback;if(!(v instanceof Integer))throw new ClassCastException();return (Integer)v;}
   public Editor edit(){return new E();}private class E implements Editor {String key;int v;public Editor putInt(String k,int value){key=k;v=value;return this;}public void apply(){data.put(key,v);count++;}}
 }
 public static void main(String[] args) {
   P p=new P();Context ctx=new Context(p);
   p.data.put("nicoid_nicorepo_compact_v1",Boolean.TRUE);
   p.data.put("UnrelatedAccount", "example");
   check(NicoRepoPrefs265.restore(ctx)==0 && p.count==0 && !p.data.containsKey(KEY),"legacy/default");
   for(Object corrupt:new Object[]{-1,4,Integer.MIN_VALUE,Integer.MAX_VALUE,"2",true,2L,2f}) {
     p.data.put(KEY,corrupt);int count=p.count;
     check(NicoRepoPrefs265.restore(ctx)==0 && p.count==count && corrupt.equals(p.data.get(KEY)),"invalid read-only fallback: "+corrupt);
   }
   for(int before=0;before<=3;before++)for(int after=0;after<=3;after++){
     P disk=new P(p);disk.data.put(KEY,before);Context same=new Context(disk);
     int beforeRead=NicoRepoPrefs265.restore(same);
     check(beforeRead==before && disk.count==0,"restore no write "+before);
     NicoRepoPrefs265.save(same,after);
     check(NicoRepoPrefs265.restore(same)==after,"accepted current "+after);
     check(disk.count==(before==after?0:1),"dedup write");
     Context restarted=new Context(new P(disk));check(NicoRepoPrefs265.restore(restarted)==after,"new-process state "+after);
     NicoRepoPrefs265.save(restarted,after);check(((P)restarted.prefs).count==0,"same accepted no disk write");
     for(int malformed:new int[]{-1,4,255,Integer.MAX_VALUE})NicoRepoPrefs265.save(restarted,malformed);
     check(NicoRepoPrefs265.restore(restarted)==after && ((P)restarted.prefs).count==0,"reject malformed selection");
     check(((P)restarted.prefs).data.get("nicoid_nicorepo_compact_v1")==Boolean.TRUE && ((P)restarted.prefs).data.get("UnrelatedAccount").equals("example") && ((P)restarted.prefs).data.size()==3,"other mode/account untouched");
   }
   p.data.put(KEY,"2");int n=p.count;NicoRepoPrefs265.save(ctx,3);
   check(NicoRepoPrefs265.restore(ctx)==3&&p.count==n+1,"repair on accepted selection");
   for(int i=0;i<1000;i++){int value=i%4;NicoRepoPrefs265.save(ctx,value);check(NicoRepoPrefs265.restore(ctx)==value,"rapid "+i);}
   check(NicoRepoPrefs265.restore(new Context(new P(p)))==3,"last write after recreated context");
   System.out.println("PASS actual NicoRepoPrefs265 "+cases+" assertions");
 }
}'''
}
def main():
    ap=argparse.ArgumentParser();ap.add_argument('--cache',type=Path);ap.add_argument('--source',type=Path);a=ap.parse_args()
    source=(a.source or Path(__file__).resolve().parents[1]/'java/e/e/a/NicoRepoPrefs265.java').resolve()
    with tempfile.TemporaryDirectory() as td:
        t=Path(td);paths=[]
        for n,s in S.items():
            f=t/(n+".java");f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+n.rsplit('/',1)[0].replace('/','.')+';\n'+s);paths.append(f)
        out=t/'classes';out.mkdir()
        compiler=['java','-jar',str(a.cache.resolve()/'ecj.jar'),'-8','-nowarn'] if a.cache else ['javac','--release','8']
        subprocess.run([*compiler,'-proc:none','-encoding','UTF-8','-d',str(out),str(source),*map(str,paths)],check=True)
        subprocess.run(['java','-cp',str(out),'e.e.a.FeedPrefSpec'],check=True)
if __name__=='__main__':main()
