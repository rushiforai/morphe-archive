package app.morphe.extension.chmate;

/** Keep a native lazy-list state scoped to its archive ViewModel, never globally by path. */
public final class ArchiveScrollState {
    private static final java.util.Map<Object,Object> STATES=new java.util.WeakHashMap<>();
    public static synchronized Object get(Object owner){
        if(owner==null)return null;
        Object state=STATES.get(owner);if(state!=null)return state;
        try{
            android.content.Context c=Haiagaru.applicationContextForExtension();
            String v=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;
            Class<?> type=Class.forName("0.8.10.226 dev".equals(v)?"o.isAccessibilityEnabled":"o.saveOldPositions");
            state=type.getConstructor(int.class,int.class).newInstance(0,0);STATES.put(owner,state);return state;
        }catch(Exception unavailable){android.util.Log.w("Haiagaru","Archive scroll state unavailable",unavailable);return null;}
    }
    private ArchiveScrollState(){}
}
