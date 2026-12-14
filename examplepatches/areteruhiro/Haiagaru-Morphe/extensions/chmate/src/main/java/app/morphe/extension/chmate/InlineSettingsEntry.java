package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.lang.reflect.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Inserts an ordinary native row before Safe mode; never changes screen margins. */
public final class InlineSettingsEntry {
    static final String KEY="haiagaru.settings.entry";
    private static final Map<Object,WeakReference<Object>> LEGACY=new WeakHashMap<>();
    private static int title(Context context){
        int id=context.getResources().getIdentifier("haiagaru_settings_entry","string",context.getPackageName());
        if(id==0)throw new IllegalStateException("Settings entry title missing");return id;
    }
    public static void setLegacyTitle(Activity activity, int stockTitle) {
        int xml = NativeSettingsPage.indexResource(activity);
        int selected = activity.getIntent().getIntExtra("preferenceXml", 0);
        activity.setTitle(xml != 0 && selected == xml ? title(activity) : stockTitle);
    }
    public static void legacy(Context context,Object screen,int version){
        if(context==null||screen==null)return;
        try{
            ClassLoader loader=context.getClassLoader();
            Class<?> preference=Class.forName("androidx.preference.Preference",false,loader);
            Class<?> group=Class.forName("androidx.preference.PreferenceGroup",false,loader);
            WeakReference<Object> old=LEGACY.get(screen);Object previous=old==null?null:old.get();
            if(previous!=null)for(Method method:preference.getMethods())
                if(method.getReturnType()==group&&method.getParameterTypes().length==0&&method.invoke(previous)==screen)return;
            int xml = NativeSettingsPage.indexResource(context);
            if (xml == 0) return;
            boolean oldVersion = version == 191;
            Class<?> header = loader.loadClass("jp.syoboi.a2chMate.ui.setting.preference.header.HeaderPreference");
            Object row = header.getConstructor(Context.class, android.util.AttributeSet.class)
                    .newInstance(context, null);
            preference.getMethod("f", int.class).invoke(row, title(context));
            preference.getMethod(oldVersion ? "h" : "j", String.class).invoke(row,
                    oldVersion ? "o.pja" : "jp.syoboi.a2chMate.ui.setting.SettingPageFragment");
            android.os.Bundle args = (android.os.Bundle) preference.getMethod(oldVersion ? "HH_" : "f").invoke(row);
            args.putInt("layoutId", xml);
            if (!oldVersion) {
                Class<?> listenerType = loader.loadClass("androidx.preference.Preference$ComponentActivity");
                Object listener = Proxy.newProxyInstance(loader, new Class<?>[]{listenerType}, (proxy, method, args1) -> {
                    switch (method.getName()) {
                        case "hashCode": return System.identityHashCode(proxy);
                        case "equals": return proxy == args1[0];
                        case "toString": return KEY;
                        default: return openHaiagaru(context);
                    }
                });
                preference.getMethod("c", listenerType).invoke(row, listener);
            }
            group.getMethod("e",preference).invoke(screen,row);
            LEGACY.put(screen,new WeakReference<>(row));
        }catch(ReflectiveOperationException|RuntimeException error){Log.w("Haiagaru","Native settings entry unavailable",error);}
    }

    public static boolean selectHaiagaruHeader191(Object fragment, Object row) {
        Activity host = Haiagaru.toolbarActivity(fragment);
        if (host == null || row == null || !SettingsAppearance.usesHaiagaru(host)) return false;
        for (WeakReference<Object> entry : LEGACY.values()) {
            if (entry.get() == row) return openHaiagaru(host);
        }
        return false;
    }

    public static boolean selectHaiagaruRow242(Object row) {
        if (row == null) return false;
        try {
            if (!KEY.equals(NativeFields.find(row.getClass(), "e").get(row))) return false;
            return openHaiagaru(Haiagaru.toolbarActivity(null));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("Haiagaru", "Could not open Haiagaru settings directly", error);
            return false;
        }
    }

    private static boolean openHaiagaru(Context context) {
        while (context instanceof android.content.ContextWrapper && !(context instanceof Activity)) {
            Context base = ((android.content.ContextWrapper) context).getBaseContext();
            if (base == context) return false;
            context = base;
        }
        if (!(context instanceof Activity)) return false;
        Activity activity = (Activity) context;
        if (activity.isFinishing() || activity.isDestroyed() || !SettingsAppearance.usesHaiagaru(activity)) return false;
        SettingsAppearance.openHaiagaru(activity);
        return true;
    }
    public static List<?> catalog242(List<?> original){
        Context context=Haiagaru.applicationContextForExtension();
        if(context==null||original==null||original.isEmpty())return original;
        try{
            Object safe=original.get(0);Class<?> type=safe.getClass();
            if(!"safe".equals(NativeFields.find(type,"e").get(safe)))return original;
            Constructor<?> ctor=type.getDeclaredConstructor(String.class,
                Class.forName("o.zzakg$read",false,context.getClassLoader()),int.class,String.class,
                Class.forName("o.zzakg$write",false,context.getClassLoader()),Integer.class,List.class);
            ctor.setAccessible(true);
            int xml = NativeSettingsPage.indexResource(context);
            if (xml == 0) return original;
            Object row=ctor.newInstance(KEY,NativeFields.find(type,"b").get(safe),title(context),
                "jp.syoboi.a2chMate.ui.setting.SettingPageFragment", NativeFields.find(type,"d").get(safe),
                xml, Collections.emptyList());
            List<Object> result=new ArrayList<>(original);result.add(0,row);return Collections.unmodifiableList(result);
        }catch(ReflectiveOperationException|RuntimeException error){Log.w("Haiagaru","Native settings catalog unavailable",error);return original;}
    }
}
