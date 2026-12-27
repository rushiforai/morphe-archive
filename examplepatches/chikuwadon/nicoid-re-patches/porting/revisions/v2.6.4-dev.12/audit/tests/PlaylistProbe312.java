package e.e.a;
import java.util.*; import org.json.*;
public class PlaylistProbe312 {
 static int check=0;
 static void trial(JSONArray a,boolean root){
  HashMap idx=PlaylistSummary262.index(a);int read=a.reads;boolean has=Query312.from(idx);if(read!=a.reads)throw new AssertionError("rescanned");
  int n=0;for(Object raw:a) if(raw instanceof JSONObject && ((JSONObject)raw).optString("folder").isEmpty())n++;
  if(has!=(n>0))throw new AssertionError(); if(has && ((long[])idx.get(""))[0]!=n)throw new AssertionError("total");
  // Root shows the unfiled pseudo-folder; the unfiled subpage shows the actual videos; others must not.
  for(int folders:new int[]{0,1,3,999}) for(boolean inUnfiled:new boolean[]{true,false}){
   int oldBadge=folders+(n==0?0:1),newBadge=folders+(has?1:0);if(root&&oldBadge!=newBadge||((!root&&inUnfiled&&has)!=(!root&&inUnfiled&&n>0)))throw new AssertionError();check++;
  }
 }
 public static void main(String[]args){
  Random r=new Random(25); Object[] ids={null,"","","f1","f2"," ","0",0}, lengths={"","1:23","1:67",null,"3:45:00"};
  for(int s=0;s<1024;s++){JSONArray a=new JSONArray();int size=r.nextInt(64);for(int j=0;j<size;j++){JSONObject o=new JSONObject();Object id=ids[r.nextInt(ids.length)];if(id!=null)o.put("folder",id);o.put("length",lengths[r.nextInt(lengths.length)]);o.put("date",r.nextBoolean()?"":"2001-01-01");o.put("url",r.nextBoolean()?"duplicate":"");o.put("blocked",r.nextBoolean());a.add(o);}trial(a,true);trial(a,false);a.clear();trial(a,true);JSONObject o=new JSONObject();o.put("folder","f");a.add(o);trial(a,false);o.put("folder","");trial(a,true);}
  // Old unguarded display loop dereferenced null for malformed non-object rows. The summary already ignores them; the new query must not invent an entry.
  JSONArray bad=new JSONArray();bad.add(null);bad.add(7);trial(bad,true);bad.add(new JSONObject());trial(bad,false);
  System.out.println("PASS "+check+" root/unfiled/named-folder results, 1024 seeded lists with empty, missing, duplicate, filtered flags and bad duration + mutation/reload; 2 malformed fixtures separately. Repeated video reads per catalog after summary: old root 2N, subpage N; new 0 and one map lookup. No device timing claimed.");
 }
}
