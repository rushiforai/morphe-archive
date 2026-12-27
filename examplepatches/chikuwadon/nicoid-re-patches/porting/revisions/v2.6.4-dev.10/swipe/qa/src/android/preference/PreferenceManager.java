package android.preference;
import android.content.*;import java.util.*;
public class PreferenceManager {
 public static boolean swipe=true;
 public static final class Pref implements SharedPreferences {
  public final List<OnSharedPreferenceChangeListener> listeners=new ArrayList<>();
  public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.add(l);}
  public boolean getBoolean(String k,boolean d){return "tab_swipe_animation".equals(k)?swipe:d;}
 }
 public static final Pref prefs=new Pref();
 public static SharedPreferences getDefaultSharedPreferences(Context c){return prefs;}
 public static void change(String key){for(var l:prefs.listeners)l.onSharedPreferenceChanged(prefs,key);}
}
