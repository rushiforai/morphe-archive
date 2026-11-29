package app.morphe.extension.chmate;

/** Applies the last native order through the native toolbar command, once per fragment. */
public final class ThreadDisplayInheritance {
    static final String KEY="inheritThreadDisplayOrder";
    private static final java.util.Map<Object,Boolean> APPLIED=new java.util.WeakHashMap<>();
    public static void resume(Object fragment){
        if(!FeatureSwitches.enabled(KEY,false)||APPLIED.containsKey(fragment))return;
        android.content.Context c=Haiagaru.applicationContextForExtension();if(c==null)return;
        try{
            String version=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;
            boolean legacy="0.8.10.191 dev".equals(version), middle="0.8.10.226 dev".equals(version);
            if(!legacy&&!middle&&!"0.8.10.242 dev".equals(version))return;
            Class<?> prefs=Class.forName(legacy||middle?"jp.syoboi.a2chMate.Prefs":"jp.syoboi.a2chMate.prefs.Prefs");
            Object option=legacy||middle?NativeFields.find(prefs,legacy?"ax":"bc").get(null):prefs.getMethod("at").invoke(null);
            java.lang.reflect.Method read=null;
            for(java.lang.reflect.Method candidate:prefs.getDeclaredMethods())
                if(java.lang.reflect.Modifier.isStatic(candidate.getModifiers())&&candidate.getReturnType()==int.class
                        &&java.util.Arrays.equals(candidate.getParameterTypes(),new Class<?>[]{option.getClass()})){
                    if(read!=null)throw new IllegalStateException("Ambiguous native preference reader");read=candidate;
                }
            if(read==null)return;read.setAccessible(true);
            int order=((Number)read.invoke(null,option)).intValue();
            if(order!=0&&order!=1)return;
            fragment.getClass().getMethod(legacy||middle?"a":"d",int.class).invoke(fragment,order==0?300:301);
            APPLIED.put(fragment,Boolean.TRUE);
        }catch(Exception error){android.util.Log.w("Haiagaru","Display order inheritance unavailable",error);}
    }
    private ThreadDisplayInheritance(){}
}
