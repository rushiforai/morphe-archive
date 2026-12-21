package haodh;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import android.os.Handler;
import android.os.Looper;

/** Current-chapter actions use the same extension, policy and per-chapter lease as normal reading. */
public final class NativeAiActions {
 private static final Map<Object,View> views=new WeakHashMap<>();
 private static final ExecutorService work=Executors.newSingleThreadExecutor();
 private static final AtomicBoolean busy=new AtomicBoolean();
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final String PROTOCOL="HaoDH-AI7:1";
 private static final class Target {
  final WeakReference<Object> reader;final int index;final String book,engine;final List<Object> profile;final Object model,style;
  Target(Object r)throws Exception {
   reader=new WeakReference<>(r);index=(Integer)NativeAiQueue.field(r,"y1");book=String.valueOf(NativeAiQueue.field(r,"o0"));
   profile=new ArrayList<>(NativeAiQueue.profile(r));engine=String.valueOf(profile.get(0));model=profile.get(1);style=profile.get(2);
   if(index<0||!BoundedAiQueue.allowed(engine))throw new IllegalStateException("Unsupported editor");
  }
  String label(){return "Mục chương "+(index+1)+" · "+model;}
 }
 private static final class View {final Target target;volatile int screen;volatile String text;View(Target t,int s,String message){target=t;screen=s;text=message;}}
 public static synchronized int screen(Object state){View v=views.get(state);return v==null?0:v.screen;}
 public static synchronized String message(Object state){View v=views.get(state);return v==null?"":v.text;}
 public static synchronized void close(Object state){views.remove(state);}
 private static synchronized View view(Object state){return views.get(state);}
 public static void open(Object state,boolean statistics){
  try {Object r=NativeAiQueue.currentReader();if(r==null)throw new IllegalStateException();Target t=new Target(r);
   View v=new View(t,statistics?20:10,t.label()+"\nBiên tập lại sẽ gọi AI với model/văn phong hiện tại và có thể tính phí. Bản cũ chỉ thay sau khi thành công.");
   synchronized(NativeAiActions.class){views.put(state,v);}if(statistics)submit(state,v,false);
  }catch(Exception e){synchronized(NativeAiActions.class){views.put(state,new View(null,20,"Chọn extension biên tập HaoDH và mở chương trước khi dùng thao tác này."));}}
 }
 public static void confirm(Object state){View v=view(state);if(v!=null&&v.target!=null&&v.screen==10)submit(state,v,true);}
 private static boolean matches(Target t,Object r,boolean current)throws Exception {
  return r!=null&&NativeAiQueue.currentReader()==r&&t.book.equals(String.valueOf(NativeAiQueue.field(r,"o0")))&&t.profile.equals(NativeAiQueue.profile(r))&&(!current||t.index==(Integer)NativeAiQueue.field(r,"y1"));
 }
 private static String command(Object engine,Target t,String text,String source)throws Exception {
  Map<String,Object> extras=new HashMap<>();extras.put("source",source);extras.put("model",t.model);extras.put("style",t.style);extras.put("convertSimplified",Boolean.TRUE);
  Object result=NativeAiQueue.await(engine,"c",text,String.valueOf(t.profile.get(3)),String.valueOf(t.profile.get(4)),extras);
  if(result==null)throw new IllegalStateException("Empty editor result");
  return String.valueOf(NativeAiQueue.call(result,"c"));
 }
 private static void update(WeakReference<Object> state,View v,String text){v.text=text;QueueUi.statusChanged();}
 private static void submit(Object state,View v,boolean reedit){
  if(!busy.compareAndSet(false,true)){v.text="Một thao tác AI khác đang chạy. Hãy chờ hoàn tất rồi thử lại.";return;}
  WeakReference<Object> weakState=new WeakReference<>(state);v.screen=20;v.text="Đang xử lý · "+v.target.label();
  work.execute(()->{
   try {Target t=v.target;Object r=t.reader.get();if(!matches(t,r,reedit))throw new IllegalStateException("Changed reading context");
    Object engine=NativeAiQueue.await(r,"C",t.engine);
    if(!PROTOCOL.equals(command(engine,t,"AI7","haodhAiInfo")))throw new UnsupportedOperationException("Update editor extension");
    if(!reedit){String text=command(engine,t,"AI7","haodhUsage");update(weakState,v,"Hàng đợi: "+NativeAiQueue.status()+"\n"+NativeAiForeground.status(r)+"\n"+text);return;}
    if(!matches(t,r,true))throw new IllegalStateException("Changed reading context");
    String text=NativeAiQueue.chapterText(r,t.index);
    if(text.trim().isEmpty())throw new IllegalStateException("Empty original chapter");
    if(!matches(t,r,true))throw new IllegalStateException("Changed reading context");
    NativeAiQueue.cancel();NativeAiForeground.invalidate(r,t.index);
    String edited=command(engine,t,text,"haodhReedit");
    if(edited.trim().isEmpty())throw new IllegalStateException("Empty edit");
    if(!matches(t,r,false)){update(weakState,v,"Đã lưu kết quả trong extension; model hoặc truyện đã đổi nên không thay trang đang đọc.");return;}
    boolean saved=(Boolean)Class.forName("haodh.NativeAiStorage").getMethod("save",Object.class,int.class,String.class,List.class,String.class).invoke(null,r,t.index,t.engine,t.profile,edited);
    if(!saved)throw new IllegalStateException("Native save failed");
    main.post(()->{
     try {if(matches(t,r,true))install(r,t.index,edited);update(weakState,v,"Đã biên tập và lưu bản dịch · "+t.label());}
     catch(Exception e){update(weakState,v,"Đã lưu bản dịch. Tải lại chương để cập nhật trang đang đọc.");}
    });
   }catch(Throwable error){update(weakState,v,errorHint(error));}
   finally {busy.set(false);QueueUi.statusChanged();}
  });
 }
 static String errorHint(Throwable error){
  while(error instanceof java.lang.reflect.InvocationTargetException&&error.getCause()!=null)error=error.getCause();
  if(error instanceof UnsupportedOperationException)return "Cập nhật extension DeepSeek/Local lên bản hỗ trợ AI7 rồi thử lại.";
  String message=String.valueOf(error.getMessage()).toLowerCase(java.util.Locale.ROOT);
  if(message.contains("changed reading context"))return "Chương hoặc model đã đổi. Mở lại thao tác để xác nhận đúng chương.";
  if(message.contains("native save failed"))return "Kết quả đã lưu trong extension nhưng chưa lưu được vào kho chương của app. Chưa đánh dấu đã tải bản dịch.";
  if(message.contains("429")||message.contains("quota")||message.contains("hạn mức")||message.contains("giới hạn"))return "Đã chạm hạn mức AI. Kiểm tra thống kê/cài đặt nguồn rồi thử lại.";
  if(message.contains("401")||message.contains("403")||message.contains("api key"))return "Kiểm tra khóa API và quyền của nguồn đang chọn.";
  return "Không hoàn tất thao tác. Giữ bản cũ; xem nhật ký dịch và kiểm tra cấu hình nguồn AI.";
 }
 static void install(Object reader,int index,String text)throws Exception {
  Object key=Integer.valueOf(index),cache=NativeAiQueue.field(reader,"k1");
  Object previous=NativeAiQueue.call(cache,"b",key);
  Class<?> hd=Class.forName("gf0"),resultType=Class.forName("cfl"),bui=Class.forName("wqk"),layout=Class.forName("d1k");
  Object content=hd.getConstructor(String.class).newInstance(text);
  if(previous!=null){Object result=resultType.getConstructor(String.class,ArrayList.class).newInstance(text,null);content=bui.getMethod("g1",hd,resultType,boolean.class).invoke(null,NativeAiQueue.call(previous,"c"),result,false);}
  Object replacement=layout.getConstructor(boolean.class,boolean.class,String.class,hd,ArrayList.class,List.class,List.class,int.class).newInstance(false,false,null,content,null,null,null,0xe4);
  Class.forName("haodh.ReaderViewport").getMethod("prepare",bui,int.class,layout).invoke(null,reader,index,replacement);
  NativeAiQueue.call(cache,"e",key,replacement);NativeAiQueue.call(NativeAiQueue.field(reader,"l1"),"d",key);NativeAiQueue.call(reader,"F1");
 }
}
