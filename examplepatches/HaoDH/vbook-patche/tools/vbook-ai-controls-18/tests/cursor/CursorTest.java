import java.util.*;import java.lang.reflect.*;import java.lang.ref.WeakReference;import java.util.concurrent.ExecutorService;import android.content.*;import haodh.NativeAiQueue;
public class CursorTest {
 public static class State {public Object value; State(Object v){value=v;}public Object getValue(){return value;}}
 public static class Reader {public int y1=4;public State X=new State("ordinary-engine"),T=new State("model"),U=new State("style"),Z=new State("vi"),a0=new State("vi"),H0=new State(Collections.emptyList());public String o0="fixture",h0="profile";public Object S0(){return new Object();}}
 static Field field(String n)throws Exception{Field f=NativeAiQueue.class.getDeclaredField(n);f.setAccessible(true);return f;}
 public static void main(String[] x)throws Exception{
 Map<String,Object> p=new HashMap<>();p.put("enabled",false);p.put("count",3);p.put("wifi",true);
 SharedPreferences.Editor editor=(SharedPreferences.Editor)Proxy.newProxyInstance(CursorTest.class.getClassLoader(),new Class[]{SharedPreferences.Editor.class},(o,m,a)->{if(m.getName().startsWith("put")){p.put((String)a[0],a[1]);return o;}if(m.getName().equals("apply"))return null;throw new AssertionError(m.getName());});
 Context.prefs=(SharedPreferences)Proxy.newProxyInstance(CursorTest.class.getClassLoader(),new Class[]{SharedPreferences.class},(o,m,a)->{if(m.getName().equals("edit"))return editor;if(m.getName().equals("getBoolean")||m.getName().equals("getInt")||m.getName().equals("getLong"))return p.getOrDefault(a[0],a[1]);throw new AssertionError(m.getName());});
 try {
 field("owner").set(null,new WeakReference<Object>(new Reader()));field("current").setInt(null,4);
 NativeAiQueue.configure(false,5,true);NativeAiQueue.configure(true,5,true);
 if(field("current").getInt(null)!=4)throw new AssertionError("Enabling after editing disabled options lost the current chapter");
 if(!Boolean.TRUE.equals(p.get("enabled"))||!Integer.valueOf(5).equals(p.get("count")))throw new AssertionError("Options not preserved");
 System.out.println("PASS: enabling queue after changing disabled options retains the visible chapter and selected count");
 }finally{((ExecutorService)field("WORK").get(null)).shutdownNow();}
 }
}
