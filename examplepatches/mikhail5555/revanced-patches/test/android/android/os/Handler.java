package android.os; import java.util.concurrent.*;
/** Test main thread: jobs run when the test pumps the queue. */
public class Handler { public interface Callback { boolean handleMessage(Message m); } public static final ConcurrentLinkedQueue<Runnable> Q=new ConcurrentLinkedQueue<>(); public static int delayed;
 public Handler(){} public Handler(Looper l){} public Handler(Looper l,Callback c){} public Handler(Callback c){}
 public static Handler createAsync(Looper l){return new Handler(l);} public final boolean post(Runnable r){Q.add(r);return true;} public final boolean postDelayed(Runnable r,long d){delayed++;Q.add(r);return true;} public final void removeCallbacks(Runnable r){Q.remove(r);} public Looper getLooper(){return Looper.getMainLooper();} public void handleMessage(Message m){}
 public static void pump(){Runnable r;while((r=Q.poll())!=null)r.run();} }
