package haodh;
import java.util.*;import java.lang.ref.WeakReference;import java.util.concurrent.*;
/** Bridges native coroutine results to durable storage without blocking the UI dispatcher. */
public final class NativeAiForeground {
 private static final Map<Object,Context> contexts=new WeakHashMap<>();
 private static final Map<Object,Context> results=new IdentityHashMap<>();
 private static final Map<Object,Map<Integer,Long>> generations=new WeakHashMap<>();
 private static final Map<Object,String> statuses=new WeakHashMap<>();
 private static long serial;
 private static final ExecutorService io=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<Runnable>(64),new ThreadPoolExecutor.AbortPolicy());
 private static final class Context {
  final WeakReference<Object> reader;final int index;final List<Object> profile;final String engine;final long generation;volatile boolean nativeHit;
  Context(Object r,int i,long g)throws Exception {reader=new WeakReference<>(r);index=i;profile=new ArrayList<>(NativeAiQueue.profile(r));engine=String.valueOf(profile.get(0));generation=g;}
 }
 public static synchronized String status(Object reader){String s=statuses.get(reader);return s==null?"":s;}
 private static synchronized void status(Object reader,String value){statuses.put(reader,value);QueueUi.statusChanged();}
 public static synchronized void invalidate(Object reader,int index){
  Map<Integer,Long> map=generations.get(reader);if(map==null){map=new LinkedHashMap<>();generations.put(reader,map);}
  map.put(index,++serial);while(map.size()>32)map.remove(map.keySet().iterator().next());
 }
 public static synchronized void begin(Object continuation,Object reader,int index){
  try {if(!BoundedAiQueue.allowed(String.valueOf(NativeAiQueue.profile(reader).get(0))))return;
   invalidate(reader,index);contexts.put(continuation,new Context(reader,index,serial));
  }catch(Exception ignored){}
 }
 private static synchronized boolean valid(Context c,Object reader){
  try {Map<Integer,Long> map=generations.get(reader);return reader!=null&&map!=null&&Long.valueOf(c.generation).equals(map.get(c.index))&&c.profile.equals(NativeAiQueue.profile(reader));}
  catch(Exception error){return false;}
 }
 public static Object lookup(Object repository,int index,String title,String engine,Object continuation)throws Exception {
  final Context c; synchronized(NativeAiForeground.class){c=contexts.get(continuation);}
  if(c==null)return NativeAiQueue.call(repository,"p0",index,title,engine,continuation);
  Object intercepted=NativeAiQueue.call(continuation,"intercepted");
  Decision decision=new Decision(value->{try{NativeAiQueue.call(intercepted,"resumeWith",value);}catch(Exception ignored){}});
  try {io.execute(()->{
   Object reader=c.reader.get();String value=valid(c,reader)?NativeAiStorage.load(reader,index,engine,c.profile):null;
   c.nativeHit=value!=null;decision.resume(value);
  });}catch(RejectedExecutionException full){return null;}
  return decision.finish(Class.forName("m14").getField("a").get(null));
 }
 public static synchronized void loaded(Object continuation,Object value) {
  Context c=contexts.get(continuation);
  if(c!=null && value instanceof String && !((String)value).isEmpty())c.nativeHit=true;
 }
 /** Called before the native invalidation step; commit is deliberately after that step finishes. */
 public static synchronized Object stage(Object continuation,Object result){
  Context c=contexts.remove(continuation);if(c==null)return result;
  // Native saved data is already complete; startup settings must not cancel the reader opening it.
  if(c.nativeHit)return result;
  if(!valid(c,c.reader.get())){status(c.reader.get(),"Cài đặt AI đã đổi; giữ bản gốc và các bản đã lưu.");return null;}
  if(result==null)return result;
  if(results.size()>=64)results.clear();results.put(result,c);return result;
 }
 public static void commit(Object result){
  final Context c;synchronized(NativeAiForeground.class){c=results.remove(result);}if(c==null)return;
  final String text;try{text=String.valueOf(NativeAiQueue.call(result,"c"));if(text.trim().isEmpty())return;}catch(Exception e){return;}
  try {io.execute(()->{Object reader=c.reader.get();if(!valid(c,reader))return;
   boolean saved=NativeAiStorage.saveGuarded(reader,c.index,c.engine,c.profile,text,()->valid(c,reader));
   if(valid(c,reader))status(reader,saved?"Đã lưu bản dịch vào kho chương.":"Chưa lưu được bản dịch vào kho chương; đã giữ cache extension.");
  });}catch(RejectedExecutionException full){Object r=c.reader.get();if(r!=null)status(r,"Hàng đợi lưu chương đầy; đã giữ cache extension.");}
 }
 // Safe suspension decision: completion before return becomes an immediate value; later completion resumes once.
 static final class Decision {
  private int state;private Object value;private final java.util.function.Consumer<Object> resume;
  Decision(java.util.function.Consumer<Object> callback){resume=callback;}
  void resume(Object result){boolean dispatch; synchronized(this){if(state==2)throw new IllegalStateException("Already resumed");dispatch=state==1;value=result;state=2;}if(dispatch)resume.accept(result);}
  synchronized Object finish(Object suspended){if(state==0){state=1;return suspended;}return value;}
 }
}
