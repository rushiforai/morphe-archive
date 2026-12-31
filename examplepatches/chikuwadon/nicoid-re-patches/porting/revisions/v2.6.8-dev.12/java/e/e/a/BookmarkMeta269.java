package e.e.a;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.json.JSONObject;

/** UI-thread subscription map; bounded queue and existing queue metadata cache. */
final class BookmarkMeta269 {
    private static final ThreadPoolExecutor IO=new ThreadPoolExecutor(0,1,10,TimeUnit.SECONDS,new LinkedBlockingQueue<Runnable>(24));
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final Map<String,Consumer<QueueMetadata265.Meta>> pending=new HashMap<>();
    static QueueMetadata265.Meta cached(String id){
        QueueMetadata265.Cached m=QueueMetadata265.cached(id);return m==null?QueueMetadata265.EMPTY:m.meta;
    }
    static void load(Context c,String id,Consumer<QueueMetadata265.Meta> done){
        if(!VideoTabHistory248.isVideoId(id))return;
        QueueMetadata265.Cached existing=QueueMetadata265.cached(id);
        if(existing!=null){if(existing.meta.present())done.accept(existing.meta);return;}
        long epoch=SessionCookies194.generation314(c);String key=epoch+":"+id;
        if(pending.put(key,done)!=null)return;
        NetworkTask task=new NetworkTask();
        try{task.start(IO,()->{
            QueueMetadata265.Meta result=QueueMetadata265.EMPTY;
            try{
                if(SessionCookies194.same314(epoch)){
                    String raw=VideoDetails.queueMetadataCache265(id,epoch);
                    if(raw!=null)result=QueueMetadata265.fromWatch(id,new JSONObject(raw));
                }
            }catch(Exception ignored){}
            if(SessionCookies194.same314(epoch)&&(!result.complete()||result.owner.isEmpty())){
                try{
                    QueueMetadata265.Meta remote=QueueMetadata265.fromWatch(id,VideoMetadata192.watch(id,task));
                    if(SessionCookies194.same314(epoch))QueueMetadata265.remember(id,remote,remote.present()?600000:60000);
                    result=QueueMetadata265.merge(result,remote);
                }catch(Exception ignored){}
            }
            final QueueMetadata265.Meta meta=result;
            MAIN.post(()->{Consumer<QueueMetadata265.Meta> listener=pending.remove(key);
                if(listener!=null&&SessionCookies194.same314(epoch))listener.accept(meta);});
        });}catch(RejectedExecutionException ignored){pending.remove(key);}
    }
}
