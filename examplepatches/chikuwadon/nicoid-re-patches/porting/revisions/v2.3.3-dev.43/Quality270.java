package e.e.a;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.util.Log;
import org.json.JSONArray;

public final class Quality270 {
    private Quality270() {}
    public static int convertMobile(int m,int normal) {
        return m==4?5:m==0?0:m==1?2:m==2?3:m==3?4:normal;
    }
    public static int ceiling270(int mode) {
        return mode==4?360:mode==3?480:mode==2?720:Integer.MAX_VALUE;
    }
    public static boolean auto270(Object model) {
        try { return Playback214.number(model,"e")==5; }
        catch(Exception e) { return false; }
    }
    public static String pick270(Object model,JSONArray videos,int oldTier) {
        try { if(Boolean.TRUE.equals(Playback214.get(model,"r"))) return Playback214.pickVideo(videos,oldTier); return Playback214.choose(videos,ceiling270(Playback214.number(model,"e"))); }
        catch(Exception e) { return Playback214.pickVideo(videos,oldTier); }
    }
    public static CharSequence[] prepend270(CharSequence[] old,CharSequence value) {
        CharSequence[] result=new CharSequence[old.length+1];
        result[0]=value;
        System.arraycopy(old,0,result,1,old.length);
        return result;
    }
    public static int menuMode270(int choice) {
        return choice==0?5:choice==1?0:choice==2?2:choice==3?3:4;
    }
    public static String[] labels270(String[] old) {
        return new String[]{UiStrings.translate("自動"),UiStrings.translate("最大画質"),
            UiStrings.translate("高画質")+" (720p)",UiStrings.translate("標準画質")+" (480p)",
            UiStrings.translate("低画質")+" (360p)"};
    }
    private static int index270(Object owner,int old,String field) {
        try { int mode=Playback214.number(Playback214.get(owner,field),"e");
            return mode==5?0:mode==2?2:mode==3?3:mode==4?4:1; }
        catch(Exception e) { return old==0?1:old+2; }
    }
    public static int normalIndex270(Object owner,int old) { return index270(owner,old,"h1"); }
    public static int popupIndex270(Object owner,int old) { return index270(owner,old,"z"); }
    public static void installAuto270(PreferenceActivity activity) {
        addAuto270(activity.findPreference("quality_mode"),"5");
        addAuto270(activity.findPreference("mobile_quality_mode"),"4");
    }
    private static void addAuto270(Preference pref,String value) {
        if (!(pref instanceof ListPreference)) return;
        ListPreference p=(ListPreference)pref;
        CharSequence[] labels=p.getEntries(),values=p.getEntryValues();
        if(labels==null||values==null||labels.length!=values.length) {
            Log.w("nicoid-quality","Cannot add Auto: inconsistent preference arrays");
            return;
        }
        for(CharSequence existing:values) if(value.contentEquals(existing)) return;
        p.setEntries(prepend270(labels,UiStrings.translate("自動")));
        p.setEntryValues(prepend270(values,value));
    }
}
