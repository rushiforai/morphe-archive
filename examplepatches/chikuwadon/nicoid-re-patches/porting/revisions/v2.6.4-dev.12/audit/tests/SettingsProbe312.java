package e.e.a;
import java.util.*;
import android.preference.Preference;
import java.lang.management.ManagementFactory;
public final class SettingsProbe312 {
 static volatile int sink;
 static Preference p(String k,String t){Preference p=new Preference();p.key=k;p.title=t;return p;}
 public static void main(String[] args){
  int cases=0, indexSize=0; List<Preference> realistic=new ArrayList<>();
  for(String lang:new String[]{"0","1","2","system"}){
   for(Locale system:new Locale[]{Locale.JAPAN,Locale.US,Locale.TAIWAN,Locale.FRANCE}){
    UiStrings.selectLanguage(lang);Locale.setDefault(system);
    List<Preference> all=new ArrayList<>();HashMap index=new HashMap();
    for(Object k:Base.KEY_ALIASES.keySet())all.add(p((String)k,"MISMATCH"));
    for(String k:new String[]{"mini_remember_geometry","floating_player_inertia","app_lang","tab_switch_keep_playing","nicoid_storage_diagnostic","nicoid_video_tab_link_target","nicoid_popup_corner_radius"}) all.add(p(k,null));
    for(String[] group:Base.ITEMS)for(String title:group){
     for(String value:new String[]{title, UiStrings.translate(title),UiStrings.translate(title,Locale.US),UiStrings.translate(title,Locale.TAIWAN),"  "+title+" : "})all.add(p(null,value));
    }
    all.add(p("unrecognized",null));all.add(p("",""));all.add(p("nicoid_external_back_playback","?"));all.add(p(null,"Version 6.49"));all.add(p(null,"未知"));
    for(Preference p:all){int[] first=Base.locate(p),next=Next.locate(p,index); if(!Arrays.equals(first,next))throw new AssertionError(lang+" "+p.key+" "+p.title+" "+Arrays.toString(first)+" != "+Arrays.toString(next));cases++;}
    indexSize=index.size();
   }
  }
  Locale.setDefault(Locale.JAPAN);UiStrings.selectLanguage("0");
  for(String[] group:Base.ITEMS)for(String title:group)realistic.add(p(null,title));
  // Add the key-owned, unknown and fallback rows as well. New map per opening.
  for(Object k:Base.KEY_ALIASES.keySet())realistic.add(p((String)k,"unknown"));
  realistic.add(p(null,"unknown"));realistic.add(p("nicoid_external_back_playback","?"));
  for(int i=0;i<8;i++){pass(false,realistic); pass(true,realistic);}
  long[] old=new long[21], now=new long[21],oa=new long[21],na=new long[21];
  com.sun.management.ThreadMXBean mx=(com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();long id=Thread.currentThread().getId();
  for(int i=0;i<21;i++)for(int j=0;j<2;j++){boolean next=(i+j)%2==1;long b=mx.getThreadAllocatedBytes(id),t=mx.getCurrentThreadCpuTime();pass(next,realistic);(next?now:old)[i]=mx.getCurrentThreadCpuTime()-t;(next?na:oa)[i]=mx.getThreadAllocatedBytes(id)-b;}
  Arrays.sort(old);Arrays.sort(now);Arrays.sort(oa);Arrays.sort(na);
  System.out.printf(Locale.ROOT,"PASS %d classifier pairs, 16 language/system combinations, %d normalized title keys, %d settings/pass; 21 alternating host JVM pairs CPU p50 %.3f -> %.3f ms, allocated p50 %d -> %d B per pass (not device TTID/Jank)%n",cases,indexSize,realistic.size(),old[10]/1e6,now[10]/1e6,oa[10],na[10]);
 }
 static void pass(boolean next,List<Preference> ps){HashMap i=next?new HashMap():null;int n=0;for(Preference p:ps){int[] a=next?Next.locate(p,i):Base.locate(p);if(a!=null)n+=a[0]*11+a[1];}sink=n;}
}
