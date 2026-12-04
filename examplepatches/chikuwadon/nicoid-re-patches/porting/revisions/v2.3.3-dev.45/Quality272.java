package e.e.a;

import android.preference.DialogPreference;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.text.TextUtils;
import org.json.JSONArray;
import org.json.JSONObject;

/** Preserve the resource-backed high-quality value 5. Auto exclusively uses 6. */
public final class Quality272 {
    private Quality272() {}
    public static boolean auto270(Object model) {
        try { return Playback214.number(model,"e")==6; }
        catch(Exception e) { return false; }
    }
    public static int ceiling270(int mode) {
        return mode==4?360:mode==3?480:mode==2||mode==5?720:Integer.MAX_VALUE;
    }
    public static int convertMobile(int mobile,int normal) {
        return mobile==4?6:mobile==0?0:mobile==1?2:mobile==2?3:mobile==3?4:normal;
    }
    public static int menuMode270(int choice) {
        return choice==0?6:choice==1?0:choice==2?5:choice==3?3:4;
    }
    public static int menuIndex272(int mode) {
        return mode==6?0:mode==5||mode==2?2:mode==3?3:mode==4?4:1;
    }
    private static int index270(Object owner,int old,String field) {
        try { return menuIndex272(Playback214.number(Playback214.get(owner,field),"e")); }
        catch(Exception e) { return old==0?1:old+2; }
    }
    public static String[] normalValues272() {return new String[]{"6","0","5","3","4"};}
    public static String[] mobileValues272() {return new String[]{"-1","4","0","1","2","3"};}
    public static int targetHeight(Object model,int mode) {
        try {
            if(mode==6)return 0;
            JSONObject watch=(JSONObject)Playback214.get(model,"modernWatch");
            return height272(watch,mode);
        } catch(Exception e) {return 0;}
    }
    private static int height272(JSONObject watch,int mode) {
        try {
            JSONArray videos=watch.getJSONObject("media").getJSONObject("domand").getJSONArray("videos");
            String id=Playback214.choose(videos,ceiling270(mode));
            for(int i=0;i<videos.length();i++) {
                JSONObject v=videos.getJSONObject(i);
                if(id!=null&&id.equals(v.optString("id")))return Playback214.videoHeight(v);
            }
        } catch(Exception ignored) {}
        return 0;
    }
    private static String label272(String key,int mode,JSONObject watch) {
        String label=UiStrings.translate(key);
        int height=height272(watch,mode);
        return height>0?label+"（"+height+"p）":label;
    }
    public static String[] labels270(String[] unused) {
        JSONObject watch=ModernPlayback.latestWatch;
        return new String[]{UiStrings.translate("自動"),label272("最大画質",0,watch),
            label272("高画質",5,watch),label272("標準画質",3,watch),label272("低画質",4,watch)};
    }
    public static void normalEntries271(ListPreference pref,CharSequence[] unused) {
        pref.setEntries(labels270(null));
        pref.setEntryValues(normalValues272());
        pref.setSummary("%s");
    }
    private static void title272(Preference p) {
        if(p instanceof DialogPreference) {
            DialogPreference d=(DialogPreference)p;
            CharSequence title=d.getTitle();
            if(!TextUtils.isEmpty(title) && TextUtils.isEmpty(d.getDialogTitle()))d.setDialogTitle(title);
        }
        if(p instanceof PreferenceGroup) {
            PreferenceGroup group=(PreferenceGroup)p;
            for(int i=0;i<group.getPreferenceCount();i++)title272(group.getPreference(i));
        }
    }
    public static void installAuto271(PreferenceActivity activity) {
        Preference p=activity.findPreference("quality_mode");
        if(p instanceof ListPreference) {
            ListPreference q=(ListPreference)p;
            normalEntries271(q,null);
            q.setDialogTitle(q.getTitle());
        }
        p=activity.findPreference("mobile_quality_mode");
        if(p instanceof ListPreference) {
            ListPreference q=(ListPreference)p;
            CharSequence[] old=q.getEntries(),values=q.getEntryValues();
            CharSequence inherit=UiStrings.translate("通常の画質設定に従う");
            if(old!=null&&values!=null&&old.length==values.length)
                for(int i=0;i<values.length;i++)if("-1".contentEquals(values[i]))inherit=old[i];
            q.setEntries(new CharSequence[]{inherit,UiStrings.translate("自動"),
                UiStrings.translate("最大画質"),UiStrings.translate("高画質"),
                UiStrings.translate("標準画質"),UiStrings.translate("低画質")});
            q.setEntryValues(mobileValues272());
            q.setDialogTitle(q.getTitle());
            q.setSummary("%s");
        }
        title272(activity.getPreferenceScreen());
    }
}
