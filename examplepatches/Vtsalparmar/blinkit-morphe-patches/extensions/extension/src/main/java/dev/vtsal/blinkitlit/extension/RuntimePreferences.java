package dev.vtsal.blinkitlit.extension;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;

public final class RuntimePreferences {
    private static volatile SharedPreferences prefs;
    private static volatile Bundle installed;
    private static final String PREFIX="dev.vtsal.blinkitlit.patch.";
    private RuntimePreferences() {}
    public static synchronized void install(Application a) {
        if (prefs != null) return;
        try {
            Bundle metadata=a.getPackageManager().getApplicationInfo(a.getPackageName(),PackageManager.GET_META_DATA).metaData;
            installed=metadata==null?new Bundle():new Bundle(metadata);
        } catch(PackageManager.NameNotFoundException | RuntimeException e) {installed=new Bundle();}
        prefs=a.getSharedPreferences("blinkit_community_runtime", Context.MODE_PRIVATE);
    }
    public static boolean enabled(String key) {
        SharedPreferences p=prefs;
        Bundle applied=installed;
        // New installs default ON only for an actually applied patch.
        // A saved false remains false after update.
        return p!=null&&applied!=null&&applied.getBoolean(PREFIX+key,false)&&p.getBoolean(key,true);
    }
    public static boolean amoledEnabled(){
        SharedPreferences p=prefs;
        Bundle applied=installed;
        return p!=null&&applied!=null&&applied.getBoolean(PREFIX+"amoled",false)&&p.getBoolean("amoled",false);
    }
    public static void set(Context c,String key,boolean value) {
        if(prefs==null&&c.getApplicationContext() instanceof Application)install((Application)c.getApplicationContext());
        SharedPreferences p=prefs;
        Bundle applied=installed;
        if(p==null||applied==null||!applied.getBoolean(PREFIX+key,false))return;
        p.edit().putBoolean(key,value).apply();
        if("post_delivery_review".equals(key))ReviewBanner.settingChanged();
        if("cart_value".equals(key))LiveCartValue.changed();
        if("spending_dashboard".equals(key)){
            if(!value)SpendingHistoryCapture.reset();
            NativeHistorySync.preferenceChanged(value);
        }
    }
    public static boolean haptics(){return enabled("haptics");}
    public static boolean allowPostDeliveryReview(boolean eligible){return eligible&&!enabled("post_delivery_review");}
    public static boolean skipPostDeliveryReview(boolean finishing){return finishing||enabled("post_delivery_review");}
    public static boolean hideDistrict(){return enabled("hide_district")||showDashboard();}
    public static boolean showDashboard(){return enabled("spending_dashboard");}
}
