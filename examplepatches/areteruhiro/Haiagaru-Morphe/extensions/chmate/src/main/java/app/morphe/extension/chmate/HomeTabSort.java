package app.morphe.extension.chmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.WeakHashMap;

/** Remember the native HOME sort index separately for each tab. */
public final class HomeTabSort {
    static final String ENABLED="homeTabSortMemoryEnabled";
    static final String SETTING="HOMEの各タブで並び順を記憶する";
    static boolean enabled(){return FeatureSwitches.enabled(ENABLED,true);}
    private static final class Selection {
        int mode, input, effective, clickedMode;
    }
    private static final WeakHashMap<Object, Selection> LEGACY=new WeakHashMap<>();
    private static final WeakHashMap<Object, Selection> MODERN=new WeakHashMap<>();
    private static SharedPreferences prefs(){
        Context c=Haiagaru.applicationContextForExtension();
        return c==null?null:c.getSharedPreferences("haiagaru.home.tab-sort",Context.MODE_PRIVATE);
    }
    private static int read(String version,int mode,int fallback){
        SharedPreferences p=prefs();
        if(p==null)return fallback;
        int value=p.getInt(version+":"+mode,fallback);
        return value>=0&&value<16?value:fallback;
    }
    private static void save(String version,int mode,int index){
        SharedPreferences p=prefs();
        if(p!=null&&mode>=100&&mode<=107&&index>=0&&index<16
                &&p.getInt(version+":"+mode,-1)!=index)
            p.edit().putInt(version+":"+mode,index).apply();
    }
    private static boolean tab(int mode){return mode>=100&&mode<=107;}

    /** Called at the legacy tab entry, before ChMate optionally cycles the sort. */
    public static synchronized boolean legacyEnter(Object fragment,int rawMode,boolean toggle){
        if(!enabled())return toggle;
        int mode=Math.abs(rawMode);
        if(fragment==null||!tab(mode))return toggle;
        Selection state=LEGACY.get(fragment);
        if(state==null){state=new Selection();LEGACY.put(fragment,state);}
        if(state.mode==mode)return toggle;
        try {
            Object nativeState=legacyState(fragment);
            String field=legacyField(fragment), version=legacyVersion(fragment);
            int current=NativeFields.find(nativeState.getClass(),field).getInt(nativeState);
            // The tab click can already have reset the native index. The
            // previous index was saved by legacyExit before that reset.
            int next=read(version,mode,state.mode==0?current:0);
            NativeFields.find(nativeState.getClass(),field).setInt(nativeState,next);
            state.mode=mode;
            // A tab change must not be interpreted as tapping the active tab again.
            return false;
        }catch(Exception e){Log.w("Haiagaru","Unable to restore HOME sort",e);return toggle;}
    }
    /** Capture the requested tab before its native click handler reuses p1. */
    public static synchronized void legacyTabClick(Object fragment, int rawMode) {
        if (!enabled() || fragment == null) return;
        Selection state = LEGACY.get(fragment);
        if (state == null) { state = new Selection(); LEGACY.put(fragment, state); }
        state.clickedMode = Math.abs(rawMode);
    }

    public static synchronized int legacyTabIncrement(Object fragment, int current, int step) {
        Selection state = LEGACY.get(fragment);
        return enabled() && state != null && state.clickedMode == 101 ? current : current + step;
    }

    public static boolean legacyTabToggle(int rawMode, boolean nativeToggle) {
        return enabled() && Math.abs(rawMode) == 101 ? false : nativeToggle;
    }
    public static synchronized void legacyExit(Object fragment,int rawMode){
        if(!enabled())return;
        int mode=Math.abs(rawMode);
        if(fragment==null||!tab(mode))return;
        try{
            Object nativeState=legacyState(fragment);
            int index=NativeFields.find(nativeState.getClass(),legacyField(fragment)).getInt(nativeState);
            save(legacyVersion(fragment),mode,index);
        }catch(Exception e){Log.w("Haiagaru","Unable to remember HOME sort",e);}
    }
    private static boolean first(Object fragment){
        return fragment.getClass().getName().equals("o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk");
    }
    private static String legacyVersion(Object fragment){return first(fragment)?"191":"226";}
    private static String legacyField(Object fragment){return first(fragment)?"y":"s";}
    private static Object legacyState(Object fragment)throws Exception{
        if(first(fragment))return NativeFields.find(fragment.getClass(),"c").get(fragment);
        Object flow=NativeFields.find(fragment.getClass(),"r").get(fragment);
        java.lang.reflect.Method read=flow.getClass().getMethod("e");
        read.setAccessible(true);
        return read.invoke(flow);
    }

    /** The modern sorter takes the tab ID and the native sort index separately. */
    public static synchronized int modern(Object sorter,int rawMode,int index){
        if(!enabled())return index;
        int mode=Math.abs(rawMode);
        if(sorter==null||!tab(mode)||index<0||index>=16)return index;
        Selection state=MODERN.get(sorter);
        if(state==null){state=new Selection();MODERN.put(sorter,state);}
        if(state.mode!=mode){
            state.effective=read("242",mode,state.mode==0?index:0);
            state.mode=mode;
        }
        // Native tab reselection and refresh can supply a different shared
        // index. Only the explicit sort picker is allowed to change our choice.
        state.effective=read("242",mode,state.effective);
        save("242",mode,state.effective);
        return state.effective;
    }

    public static synchronized void modernChoice(int rawMode,int index){
        if(!enabled())return;
        int mode=Math.abs(rawMode);
        if(tab(mode)&&index>=0&&index<16)save("242",mode,index);
    }
    private HomeTabSort(){}
}
