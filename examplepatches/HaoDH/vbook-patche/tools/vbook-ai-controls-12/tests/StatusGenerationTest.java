import haodh.NativeAiQueue;import java.lang.reflect.*;import java.lang.ref.WeakReference;import java.util.concurrent.ExecutorService;
public class StatusGenerationTest {
 public static class State {public Object getValue(){return "same";}}
 public static class Reader {public State S=new State(),T=new State();}
 static Field field(String n)throws Exception{Field f=NativeAiQueue.class.getDeclaredField(n);f.setAccessible(true);return f;}
 static int n;static void check(boolean v){n++;if(!v)throw new AssertionError("check "+n);}
 public static void main(String[] args)throws Exception{
  try {Object reader=new Reader();field("owner").set(null,new WeakReference<Object>(reader));field("epoch").setLong(null,7L);
   Method status=NativeAiQueue.class.getDeclaredMethod("workerStatus",Object.class,long.class,Object.class,Object.class,String.class);status.setAccessible(true);
   status.invoke(null,reader,7L,"same","same","current");check(NativeAiQueue.status().equals("current"));
   status.invoke(null,reader,6L,"same","same","stale");check(NativeAiQueue.status().equals("current"));
   status.invoke(null,new Reader(),7L,"same","same","wrong reader");check(NativeAiQueue.status().equals("current"));
   status.invoke(null,reader,7L,"old","same","wrong model");check(NativeAiQueue.status().equals("current"));
   status.invoke(null,reader,7L,"same","old","wrong style");check(NativeAiQueue.status().equals("current"));
   NativeAiQueue.cancel();status.invoke(null,reader,7L,"same","same","late error");check(NativeAiQueue.status().equals("Đã hủy hàng đợi"));
   System.out.println(n+" queue generation checks passed");
  }finally{((ExecutorService)field("WORK").get(null)).shutdownNow();}
 }
}
