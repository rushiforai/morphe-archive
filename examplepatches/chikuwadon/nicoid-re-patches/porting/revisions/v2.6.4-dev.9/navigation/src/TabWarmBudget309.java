package e.e.a;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import java.util.*;
/** Separate scarce player capacity from lazy, bounded non-player pages. */
final class TabWarmBudget309 {
    static final long MIB=1048576L;
    static int limit(boolean lowRam,boolean pressure,long heapFree){
        // Voluntary low-memory fallback. At most six total mounted inline pages,
        // no speculative instantiation, and never more than two actual players.
        return lowRam||pressure||heapFree<24*MIB?2:heapFree<48*MIB?3:heapFree<80*MIB?4:6;
    }
    static int limit(Activity a){
        try{
            ActivityManager m=(ActivityManager)a.getSystemService(Context.ACTIVITY_SERVICE);
            if(m==null)return 2;
            ActivityManager.MemoryInfo i=new ActivityManager.MemoryInfo();m.getMemoryInfo(i);
            Runtime r=Runtime.getRuntime();
            return limit(m.isLowRamDevice(),i.lowMemory,r.maxMemory()-r.totalMemory()+r.freeMemory());
        }catch(RuntimeException ex){return 2;}
    }
    static boolean player(SavedTabs227.Tab tab){
        if(tab==null||tab.videoHistory248==null)return false;
        VideoTabHistory248.Entry e=tab.videoHistory248.current();return e!=null&&e.page==0;
    }
    /** Called only for a genuine cold mount. Return oldest eligible victim, never the held play session. */
    static String victim(LinkedHashMap<String,VideoTabInlineController248.Parked> parked,SavedTabs227.Tab active,
                         int page,Activity owner){
        String held=null;TabKeepD7.Held h=TabKeepD7.h;
        if(TabKeepD7.live(h)&&h.tab!=null){SavedTabs227.Tab t=h.tab.get();if(t!=null)held=t.id;}
        return victimAt(parked,active,page,limit(owner),held);
    }
    static String victimAt(LinkedHashMap<String,VideoTabInlineController248.Parked> parked,SavedTabs227.Tab active,
                           int page,int capacity,String protectedId){
        int players=player(active)?1:0;
        for(VideoTabInlineController248.Parked v:parked.values())if(v.entry!=null&&v.entry.page==0)players++;
        boolean playerLimit=page==0&&players>=2;
        boolean totalLimit=parked.size()+(active==null?0:1)>=capacity;
        if(!playerLimit&&!totalLimit)return null;
        for(Map.Entry<String,VideoTabInlineController248.Parked> e:parked.entrySet()){
            if(e.getKey().equals(protectedId))continue;
            if(!playerLimit||(e.getValue().entry!=null&&e.getValue().entry.page==0))return e.getKey();
        }
        return null; // normal existing held-session fallback handles the one uncachable active page
    }
}
