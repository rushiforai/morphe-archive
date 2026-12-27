package e.e.a;
import android.content.SharedPreferences;
import java.util.*;
/** Models Android's update-to-memory before disk commit result, with optional failure and concurrent mutation. */
public final class Prefs implements SharedPreferences {
 public final Map<String,Object> data=new LinkedHashMap<>();
 public boolean failNext=false;public Runnable afterFailedMemoryWrite;public boolean throwNext=false;
 public synchronized Map<String,?> getAll(){return new LinkedHashMap<>(data);}
 public boolean contains(String k){return data.containsKey(k);}
 public String getString(String k,String d){Object o=data.get(k);return o instanceof String?(String)o:d;}
 public int getInt(String k,int d){Object o=data.get(k);return o instanceof Integer?(Integer)o:d;}
 public long getLong(String k,long d){Object o=data.get(k);return o instanceof Long?(Long)o:d;}
 public float getFloat(String k,float d){Object o=data.get(k);return o instanceof Float?(Float)o:d;}
 public boolean getBoolean(String k,boolean d){Object o=data.get(k);return o instanceof Boolean?(Boolean)o:d;}
 @SuppressWarnings("unchecked") public Set<String> getStringSet(String k,Set<String>d){Object o=data.get(k);return o instanceof Set?(Set<String>)o:d;}
 public Editor edit(){return new Editor(){
  final Map<String,Object> changes=new LinkedHashMap<>();final Set<String> removed=new HashSet<>();boolean clear;
  public Editor clear(){clear=true;return this;}
  public Editor remove(String k){removed.add(k);changes.remove(k);return this;}
  public Editor put(String k,Object v){if(v==null)return remove(k);removed.remove(k);changes.put(k,v);return this;}
  public Editor putString(String k,String v){return put(k,v);}
  public Editor putBoolean(String k,boolean v){return put(k,v);}
  public Editor putInt(String k,int v){return put(k,v);}
  public Editor putLong(String k,long v){return put(k,v);}
  public Editor putFloat(String k,float v){return put(k,v);}
  public Editor putStringSet(String k,Set<String> v){return put(k,v==null?null:new HashSet<>(v));}
  public boolean commit(){
   if(clear)data.clear();for(String k:removed)data.remove(k);data.putAll(changes);
   if(throwNext){throwNext=false;throw new IllegalStateException("synthetic disk exception");}
   if(failNext){failNext=false;if(afterFailedMemoryWrite!=null){Runnable q=afterFailedMemoryWrite;afterFailedMemoryWrite=null;q.run();}return false;}
   return true;
  }
  public void apply(){commit();}
 };}
}
