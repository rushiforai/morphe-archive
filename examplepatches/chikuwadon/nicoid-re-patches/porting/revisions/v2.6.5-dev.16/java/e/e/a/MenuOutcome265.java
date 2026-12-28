package e.e.a;
import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.os.Handler;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Exact native menu source identity for real result callbacks, never a last-visible-UI guess. */
public final class MenuOutcome265 {
    private static final WeakHashMap<View,Binding> bindings=new WeakHashMap<>();
    private static final ThreadLocal<Ticket> opening=new ThreadLocal<>();
    private static final WeakHashMap<View,WeakReference<View>> commands=new WeakHashMap<>();
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final View.OnAttachStateChangeListener ATTACH=new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){}
        public void onViewDetachedFromWindow(View v){Binding b=bindings.get(v);if(b!=null)b.epoch++;}
    };
    private MenuOutcome265(){}
    static final class Binding {
        final WeakReference<Object> fragment;
        final WeakReference<View> root;
        final int role;long epoch;
        Binding(View root,Object fragment,int role){this.root=new WeakReference<>(root);this.fragment=new WeakReference<>(fragment);this.role=role;}
    }
    public static final class Ticket {
        final WeakReference<View> source;final Binding binding;final String id;final long generation,bindingEpoch;
        boolean used;
        Ticket(View src,Binding binding,String id){source=new WeakReference<>(src);this.binding=binding;this.id=id;bindingEpoch=binding.epoch;generation=SessionCookies194.generation314(src.getContext());}
    }
    private static boolean main(){return Looper.myLooper()==Looper.getMainLooper();}
    private static String id(Object fragment){
        if(fragment==null||!"com.sauzask.nicoid.NicoidVideoFragment".equals(fragment.getClass().getName()))return null;
        try {Object value=Review181.field(fragment,"b0");if(!(value instanceof String))return null;
            String out=HistoryRules.id((String)value);
            return VideoTabHistory248.isVideoId(out)?out:null;
        }catch(RuntimeException e){return null;}
    }
    public static void bind(View root,Object fragment){
        if(!main()||root==null||fragment==null||!"com.sauzask.nicoid.NicoidVideoFragment".equals(fragment.getClass().getName()))return;
        bindTree(root,root,fragment,0);
    }
    private static void bindTree(View v,View root,Object fragment,int depth){
        if(depth>32)return;
        int role=IconMotion265.boundRole(v);
        if(role>0){Binding old=bindings.get(v);
            if(old==null){v.addOnAttachStateChangeListener(ATTACH);bindings.put(v,new Binding(root,fragment,role));}
            else if(old.root.get()!=root||old.fragment.get()!=fragment||old.role!=role)bindings.put(v,new Binding(root,fragment,role));}
        if(v instanceof ViewGroup){ViewGroup group=(ViewGroup)v;for(int i=0;i<group.getChildCount();i++)bindTree(group.getChildAt(i),root,fragment,depth+1);}
    }
    private static boolean current(View view,Binding binding,String id){
        if(view==null||binding==null||bindings.get(view)!=binding||id==null||!id.equals(id(binding.fragment.get()))||binding.root.get()==null||!view.isAttachedToWindow())return false;
        // A detached/reparented row cannot be mistaken for a different menu, even for same video.
        android.view.ViewParent parent=view.getParent();View root=binding.root.get();
        for(int i=0;i<32&&parent!=null;i++){if(parent==root||view==root)return true;parent=parent.getParent();}
        return false;
    }
    public static Ticket capture(View source,int role,String video){
        if(!main()||source==null||!source.isEnabled())return null;
        String canonical=HistoryRules.id(video);Binding b=bindings.get(source);
        if(b==null||b.role!=role||!current(source,b,canonical))return null;
        try{return new Ticket(source,b,canonical);}catch(RuntimeException e){return null;}
    }
    static void commandReattach(View source){WeakReference<View> active=commands.get(source);View decor=active==null?null:active.get();
        if(decor!=null&&decor.isAttachedToWindow())IconMotion265.baseline(source,IconMotion265.COMMAND,1);
    }
    public static void commandOpen(View source,android.app.AlertDialog dialog){
        if(!main()||source==null||dialog==null||!dialog.isShowing()||dialog.getWindow()==null)return;
        View decor=dialog.getWindow().getDecorView();if(decor==null)return;
        WeakReference<View> current=commands.get(source);if(current!=null&&current.get()==decor)return;
        if(current==null||current.get()==null)IconMotion265.baseline(source,IconMotion265.COMMAND,0);
        commands.put(source,new WeakReference<>(decor));
        IconMotion265.state(source,IconMotion265.COMMAND,1);
        final WeakReference<View> weak=new WeakReference<>(source);
        decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(View v){}
            public void onViewDetachedFromWindow(View v){v.removeOnAttachStateChangeListener(this);View owner=weak.get();
                if(owner!=null){WeakReference<View> expected=commands.get(owner);if(expected!=null&&expected.get()==v){commands.remove(owner);IconMotion265.state(owner,IconMotion265.COMMAND,0);}}}
        });
    }
    public static void begin(View source,int role,Object fragment){
        if(!main())return;opening.remove();
        if(source==null)return;
        Binding b=bindings.get(source);if(b==null||b.role!=role)return;
        if(fragment!=null&&fragment!=b.fragment.get())return;
        Ticket t=capture(source,role,id(b.fragment.get()));if(t==null)return;
        opening.set(t);
        // Origin applies only to the current click dispatch; no timeout or subsequent click reuse.
        MAIN.post(()->{if(opening.get()==t)opening.remove();});
    }
    public static void end(){if(main())opening.remove();}
    public static Ticket capture(Context host,int role,String video){
        if(!main())return null;Ticket t=opening.get();if(t==null||t.binding.role!=role)return null;
        View v=t.source.get();String canonical=HistoryRules.id(video);
        Activity a=FeedbackHud219.activity(host),owner=v==null?null:FeedbackHud219.activity(v.getContext());
        if(a==null||a!=owner||!t.id.equals(canonical)||t.bindingEpoch!=t.binding.epoch||!current(v,t.binding,canonical))return null;
        opening.remove();return t;
    }
    public static void success(Context host,int role,String video){success(capture(host,role,video));}
    public static void success(Ticket t){
        if(t==null)return;View v=t.source.get();if(v==null||!v.isAttachedToWindow())return;
        if(main())finish(t);else v.post(()->finish(t));
    }
    private static void finish(Ticket t){
        if(t.used)return;t.used=true;View v=t.source.get();
        try{if(t.bindingEpoch==t.binding.epoch&&current(v,t.binding,t.id)&&(v.isEnabled()||t.binding.role==IconMotion265.SEND)&&t.generation==SessionCookies194.generation314(v.getContext()))IconMotion265.pulse(v,t.binding.role,IconMotion265.SUCCESS);}catch(RuntimeException ignored){}
    }
}
