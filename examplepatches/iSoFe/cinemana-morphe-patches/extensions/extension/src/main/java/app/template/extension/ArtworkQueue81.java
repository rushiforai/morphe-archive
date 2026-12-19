package app.template.extension;

import java.util.concurrent.*;

/** Small, bounded work queues; cancel UI consumers, never interrupt shared IO. */
final class ArtworkQueue81 {
    private static final ThreadLocal<Task> CURRENT=new ThreadLocal<>();
    private final ThreadPoolExecutor pool;
    ArtworkQueue81(int threads,int capacity){
        pool=new ThreadPoolExecutor(threads,threads,0L,TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(capacity));
    }
    private final class Task extends FutureTask<Void>{
        Task(Runnable r){super(r,null);}
        @Override public void run(){CURRENT.set(this);try{super.run();}finally{CURRENT.remove();}}
        @Override public boolean cancel(boolean ignored){
            boolean result=super.cancel(false);pool.remove(this);return result;
        }
    }
    Future<?> submit(Runnable action){
        Task t=new Task(action);
        try{pool.execute(t);return t;}catch(RejectedExecutionException e){return null;}
    }
    static boolean cancelled(){Task t=CURRENT.get();return t!=null&&t.isCancelled();}
    static void cancel(Future<?> task){if(task!=null)task.cancel(false);}
}
