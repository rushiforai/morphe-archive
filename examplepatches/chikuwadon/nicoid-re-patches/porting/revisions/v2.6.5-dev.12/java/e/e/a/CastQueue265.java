package e.e.a;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Sender-side only. Existing Cast session authentication, namespace and sender remain unchanged. */
public final class CastQueue265 {
    private static final WeakHashMap<Object,WeakReference<Object>> listeners=new WeakHashMap<Object,WeakReference<Object>>();
    private static final WeakHashMap<Object,Boolean> retired=new WeakHashMap<Object,Boolean>();
    private static WeakReference<Object> live=new WeakReference<Object>(null);
    private static WeakReference<QueueSession265.State> session=new WeakReference<QueueSession265.State>(null);
    private static SessionOrder265.Item sent;
    private static boolean armed,described;
    private static String awaiting;
    public static void listener(Object service,Object listener){listeners.put(service,new WeakReference<Object>(listener));}
    public static boolean accepts(Object service,Object listener){
        WeakReference<Object> ref=listeners.get(service);return ref!=null&&ref.get()==listener&&!retired.containsKey(service);
    }
    static boolean active(QueueSession265.State s){
        Object service=live.get();return s!=null&&session.get()==s&&service!=null&&Boolean.TRUE.equals(QueueSession265.field(service,"D"));
    }
    static Object service(){return live.get();}
    /** Load payload exists, but current does not become "playing" until a receiver status arrives. */
    public static void loading(Object service){
        if(retired.containsKey(service))return;Object raw=QueueSession265.field(service,"I");String id=raw instanceof String?(String)raw:null;
        if(!VideoTabHistory248.isVideoId(id))return;
        QueueSession265.State s=session.get();
        if(live.get()!=service||s==null||!s.order.currentVideo().equals(id)&&(sent==null||!sent.video.equals(id)))s=null;
        if(s==null){QueueSession265.State front=QueueSession265.displayed();
            Object source=QueueSession265.field(service,"F");int at=QueueSession265.number(QueueSession265.field(service,"H"));
            if(front!=null&&id.equals(front.order.currentVideo())&&front.owner.get()!=null&&CastControls218.current(front.owner.get()))s=front;
            else{
                s=new QueueSession265.State();ArrayList a=source instanceof ArrayList?(ArrayList)source:null;
                boolean more=Boolean.TRUE.equals(QueueSession265.field(service,"G"));
                if(!more||a==null||at<0||at>=a.size()||!id.equals(QueueSession265.id(a.get(at)))){a=new ArrayList();a.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+id,id));at=0;}
                s.order.start(a,QueueSession265.ids(a),at,false);s.wrap=more;s.enabled=more;s.owner=new WeakReference<Object>(service);
            }
            sent=null;
        }
        awaiting=id;described=false;
        Object prior=live.get();if(prior!=null&&prior!=service)retired.put(prior,Boolean.TRUE);
        live=new WeakReference<Object>(service);session=new WeakReference<QueueSession265.State>(s);
        armed=false;s.ownerEpoch=s.order.playEpoch();if(s.order.pending()==null){s.playing=false;QueueSession265.castVisible(s);}QueueDialog265.changed();
    }
    public static void described(Object service,Object listener,String id){
        if(live.get()!=service||!accepts(service,listener)||awaiting==null)return;
        if(id!=null&&!id.isEmpty()&&!awaiting.equals(HistoryRules.id(id)))return;
        described=awaiting.equals(QueueSession265.field(service,"I"));
    }
    public static void stopped(Object service){
        retired.put(service,Boolean.TRUE);if(live.get()!=service)return;
        QueueSession265.State s=session.get();if(s!=null){s.order.reject(s.order.generation(),sent);s.playing=false;QueueSession265.publish(s,true);}
        sent=null;awaiting=null;described=armed=false;live.clear();session.clear();QueueDialog265.changed();
    }
    public static void status(Object service,Object listener,boolean playing){
        QueueSession265.State s=session.get();if(!active(s)||live.get()!=service||!accepts(service,listener))return;
        Object id=QueueSession265.field(service,"I");
        if(sent!=null){if(!described||!sent.video.equals(awaiting)||!sent.video.equals(id)||!s.order.accept(s.order.generation(),sent))return;
            sent=null;s.ownerEpoch=s.order.playEpoch();s.playing=playing;QueueSession265.castVisible(s);QueueDialog265.changed();}
        if(!s.order.currentVideo().equals(id))return;
        if(playing)armed=true;if(s.playing!=playing){s.playing=playing;QueueSession265.publish(s,false);QueueDialog265.changed();}
    }
    public static boolean ended(Object service,Object listener){
        QueueSession265.State s=session.get();
        if(!accepts(service,listener))return false;
        if(!active(s))return true;if(live.get()!=service)return false;
        if(!armed||s.order.pending()!=null)return false;
        armed=false;return true;
    }
    public static int prepareMove(Object service,boolean next){
        QueueSession265.State s=session.get();if(!active(s))return QueueSession265.UNMANAGED;
        if(live.get()!=service)return 0;SessionOrder265.Item i=QueueSession265.reserve(s,next);if(i==null)return s.order.pending()==null?0:1;
        // Keep the original verified receiver/service launch path. It increments H in direction of travel.
        sent=i;armed=false;int at=s.order.find(i.occurrence);ArrayList a=QueueSession265.projection(s);
        QueueSession265.field(service,"F",a);QueueSession265.field(service,"H",Integer.valueOf(next?(at+a.size()-1)%a.size():(at+1)%a.size()));
        QueueSession265.field(service,"G",Boolean.TRUE);return QueueSession265.UNMANAGED;
    }
}
