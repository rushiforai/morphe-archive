package haodh;
import java.util.*;import java.util.concurrent.*;import java.lang.ref.WeakReference;import android.os.*;
/** Saved chapters are read independently of the network/provider startup path. */
public final class SavedReader {
 private static final ExecutorService io=Executors.newSingleThreadExecutor();
 private static final Map<Object,Task> tasks=new WeakHashMap<>();
 private static final Set<String> repairedBooks=Collections.synchronizedSet(new HashSet<String>());
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static final class Task {final WeakReference<Object> reader;final int index;final String book,engine;final List<Object> profile;volatile boolean shown;
  Task(Object r,int i)throws Exception{reader=new WeakReference<>(r);index=i;book=String.valueOf(NativeAiQueue.field(r,"n0"));profile=new ArrayList<>(NativeAiQueue.profile(r));engine=String.valueOf(profile.get(0));}}
 private static boolean matches(Task t,Object r){try{return r!=null&&t.index==(Integer)NativeAiQueue.field(r,"t1")&&t.book.equals(NativeAiQueue.field(r,"n0"))&&t.profile.equals(NativeAiQueue.profile(r));}catch(Exception e){return false;}}
 public static synchronized boolean shown(Object reader,int index){Task t=tasks.get(reader);return t!=null&&t.shown&&t.index==index&&matches(t,reader);}
 public static synchronized void schedule(Object reader,int index){try{
  Task old=tasks.get(reader);if(old!=null&&old.index==index&&matches(old,reader))return;
  Task t=new Task(reader,index);if(!BoundedAiQueue.allowed(t.engine))return;tasks.put(reader,t);
  int count=((List<?>)NativeAiQueue.call(NativeAiQueue.field(reader,"G0"),"getValue")).size();
  io.execute(()->{Object r=t.reader.get();try{
   String[] saved=NativeAiStorage.readSaved(r,t.index,t.engine);
   if(saved!=null)main.post(()->{try{if(!matches(t,r))return;String text=display(saved[0],saved[1],(Boolean)NativeAiQueue.field(r,"N0"));
    NativeAiActions.install(r,t.index,text);t.shown=true;
    String rendered=String.valueOf(NativeAiQueue.call(NativeAiQueue.call(NativeAiQueue.field(r,"i1"),"b",Integer.valueOf(t.index)),"c"));
    android.util.Log.i("HaoDHSaved","Displayed chapter="+t.index+" savedSha="+digest(text)+" renderedSha="+digest(rendered)+" exact="+text.equals(rendered));
   }catch(Exception e){android.util.Log.w("HaoDHSaved","Display: "+e.getClass().getSimpleName());}});
   int repaired=0;if(!repairedBooks.contains(t.book)){repaired=NativeAiStorage.repairBook(r,count,changed->main.post(()->refreshTitles(r,t.book,changed)));repairedBooks.add(t.book);}
   android.util.Log.i("HaoDHTitle","Repair complete count="+repaired);
  }catch(Exception e){android.util.Log.w("HaoDHSaved","Read/repair: "+e.getClass().getSimpleName());}});
 }catch(Exception ignored){}}
 private static void refreshTitles(Object reader,String book,Map<String,Map<String,String>> changed){try{
  if(!book.equals(NativeAiQueue.field(reader,"n0")))return;
  Map<Object,Object> copy=new LinkedHashMap<>((Map<?,?>)NativeAiQueue.field(reader,"K0"));
  for(Map.Entry<String,Map<String,String>> entry:changed.entrySet()){
   Object row=copy.get(entry.getKey());if(row==null)continue;
   Object updated=row.getClass().getMethod("a",row.getClass(),Map.class).invoke(null,row,entry.getValue());copy.put(entry.getKey(),updated);
  }
  Class.forName("q1j").getField("K0").set(reader,copy);NativeAiQueue.call(reader,"W1");
 }catch(Exception failure){android.util.Log.w("HaoDHTitle","Saved repair; title view refresh deferred until reopen");}}
 public static String display(String saved,String title,boolean hide){
  String text=saved.trim();int newline=text.indexOf('\n');String first=(newline<0?text:text.substring(0,newline)).trim();
  if(!title.isEmpty()&&(first.equals(title)||first.matches("(?iu)^(?:chương|chapter|hồi|quyển)\\s+[0-9]+.*")))text=newline<0?"":text.substring(newline+1).trim();
  return !hide&&!title.isEmpty()?title+"\n\n"+text:text;
 }
 private static String digest(String text)throws Exception{byte[] b=java.security.MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));StringBuilder out=new StringBuilder();for(byte v:b)out.append(String.format(java.util.Locale.ROOT,"%02x",v&255));return out.toString();}
}
