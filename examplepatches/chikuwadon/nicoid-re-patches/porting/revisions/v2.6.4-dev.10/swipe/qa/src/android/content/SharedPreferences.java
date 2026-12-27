package android.content;
public interface SharedPreferences {interface OnSharedPreferenceChangeListener{void onSharedPreferenceChanged(SharedPreferences p,String k);}void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l);boolean getBoolean(String k,boolean d);default String getString(String k,String d){return d;}}
