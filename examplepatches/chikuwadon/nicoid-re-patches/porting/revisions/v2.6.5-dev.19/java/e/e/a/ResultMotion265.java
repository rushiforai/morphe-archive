package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Presentation-only tickets carried through actual operation owners, not inferred from dialogs. */
public final class ResultMotion265 {
    private static final WeakHashMap<Object,MenuOutcome265.Ticket> pending=new WeakHashMap<>();
    private static final ThreadLocal<MenuOutcome265.Ticket> scope=new ThreadLocal<>();
    private static final ThreadLocal<WeakReference<Object>> commentOwner=new ThreadLocal<>();
    private ResultMotion265(){}
    private static MenuOutcome265.Ticket take(Context ctx,int role,String video){
        MenuOutcome265.Ticket t=scope.get();
        if(t!=null&&t.binding.role==role&&t.id.equals(HistoryRules.id(video))){
            Object raw=t.source.get(); View v=raw instanceof View?(View)raw:null;
            if(v!=null && FeedbackHud219.activity(ctx)!=null && FeedbackHud219.activity(ctx)==FeedbackHud219.activity(v.getContext())){
                scope.remove();return t;
            }
        }
        return MenuOutcome265.capture(ctx,role,video);
    }
    // Only the accepted native cache confirm dialog may hand off this ticket.
    static MenuOutcome265.Ticket takeCache(Context ctx,String video){
        MenuOutcome265.Ticket t=scope.get();
        if(t==null||t.binding.role!=IconMotion265.CACHE||!t.id.equals(video))return null;
        Object raw=t.source.get(); View v=raw instanceof View?(View)raw:null;
        Activity host=FeedbackHud219.activity(ctx);
        if(v==null||host==null||host!=FeedbackHud219.activity(v.getContext())
                ||t.bindingEpoch!=t.binding.epoch||t.generation!=SessionCookies194.generation314(ctx))return null;
        scope.remove();
        return t;
    }
    private static synchronized void put(Object key,MenuOutcome265.Ticket t){
        if(key!=null){if(t==null)pending.remove(key);else pending.put(key,t);}
    }
    private static synchronized MenuOutcome265.Ticket pull(Object key){return pending.remove(key);}
    public static DialogInterface.OnClickListener wrap(DialogInterface.OnClickListener original,Object owner,int role){
        if(!isFragment(owner))return original;
        try{Object host=Review181.field(owner,"A1"),id=Review181.field(owner,"b0");
            return host instanceof Context&&id instanceof String?wrapContext(original,(Context)host,role,(String)id):original;
        }catch(RuntimeException e){return original;}
    }
    public static DialogInterface.OnClickListener wrapContext(DialogInterface.OnClickListener original,Context ctx,int role,String video){
        if(original==null)return null;
        MenuOutcome265.Ticket t;
        try{t=take(ctx,role,video);}catch(RuntimeException e){return original;}
        if(t==null)return original;
        return (dialog,which)->{
            MenuOutcome265.Ticket prior=scope.get();scope.set(t);
            try{original.onClick(dialog,which);}finally{restore(prior);}
        };
    }
    private static void restore(MenuOutcome265.Ticket prior){if(prior==null)scope.remove();else scope.set(prior);}
    public static void capture(Object key,Context ctx,int role,String video){try{put(key,take(ctx,role,video));}catch(RuntimeException ignored){}}
    public static void attachScope(Object key){
        try{MenuOutcome265.Ticket t=scope.get();scope.remove();put(key,t);}catch(RuntimeException ignored){}
    }
    public static void discard(Object key){try{pull(key);}catch(RuntimeException ignored){}}
    public static void finish(Object key,boolean ok){
        try{MenuOutcome265.Ticket t=pull(key);if(ok)MenuOutcome265.success(t);}catch(RuntimeException ignored){}
    }
    public static void complete(Object key){finish(key,true);}
    public static void scopeSuccess(int role){
        try{MenuOutcome265.Ticket t=scope.get();if(t!=null&&t.binding.role==role){scope.remove();MenuOutcome265.success(t);}}catch(RuntimeException ignored){}
    }
    private static boolean isFragment(Object owner){return owner!=null&&"com.sauzask.nicoid.NicoidVideoFragment".equals(owner.getClass().getName());}
    public static void commentBegin(Object owner,WeakReference<?> send){
        commentEnd();
        if(!isFragment(owner))return;
        try{Object v=send==null?null:send.get();if(!(v instanceof View))return;
            View source=(View)v;
            Object id=Review181.field(owner,"b0");
            if(!(id instanceof String))return;
            MenuOutcome265.Ticket t=MenuOutcome265.capture(source,12,(String)id);
            if(t!=null){scope.set(t);commentOwner.set(new WeakReference<>(owner));IconMotion265.acceptedSend(source);}
        }catch(RuntimeException ignored){}
    }
    public static void commentAttach(Object owner,Object worker){
        if(commentOwner.get()!=null&&commentOwner.get().get()==owner){attachScope(worker);commentEnd();}
    }
    public static void commentEnd(){if(commentOwner.get()!=null){scope.remove();commentOwner.remove();}}
    public static void submitComment(Object owner,String text,String command){
        try{ModernPosting.comment(owner,text,command);}finally{commentEnd();}
    }
    public static void enqueueFolder(Object key,Activity host,String id,String title,int height){
        MenuOutcome265.Ticket prior=scope.get(),t=pull(key);
        restore(t);
        try{DownloadUi115.enqueue(host,id,title,height);}finally{restore(prior);}
    }
}
