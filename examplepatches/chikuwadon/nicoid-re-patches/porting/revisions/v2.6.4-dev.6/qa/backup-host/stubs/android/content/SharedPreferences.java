package android.content;
import java.util.*;
public interface SharedPreferences {
 Map<String,?> getAll();
 Editor edit();
 String getString(String k,String d);int getInt(String k,int d);long getLong(String k,long d);float getFloat(String k,float d);boolean getBoolean(String k,boolean d);Set<String> getStringSet(String k,Set<String>d);boolean contains(String k);
 interface Editor {
  Editor clear();Editor remove(String k);Editor putString(String k,String v);Editor putBoolean(String k,boolean v);Editor putInt(String k,int v);Editor putLong(String k,long v);Editor putFloat(String k,float v);Editor putStringSet(String k,Set<String> v);boolean commit();void apply();
 }
}
