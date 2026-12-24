package android.content;
import android.os.Bundle;
import java.util.*;
public class Intent {
 private final Map<String,Object> extras=new HashMap<>();
 public boolean hasExtra(String n){return extras.containsKey(n);}
 public Intent putExtra(String n,byte[] v){extras.put(n,v);return this;}
 public Intent putExtra(String n,boolean v){extras.put(n,v);return this;}
 public Intent putExtra(String n,java.io.Serializable v){extras.put(n,v);return this;}
 public void removeExtra(String n){extras.remove(n);}
 public byte[] getByteArrayExtra(String n){Object v=extras.get(n);return v instanceof byte[]?(byte[])v:null;}
 public java.io.Serializable getSerializableExtra(String n){return (java.io.Serializable)extras.get(n);}
 public boolean getBooleanExtra(String n,boolean d){Object v=extras.get(n);return v instanceof Boolean?(Boolean)v:d;}
 public Bundle getExtras(){return extras.isEmpty()?null:new Bundle();}
}
