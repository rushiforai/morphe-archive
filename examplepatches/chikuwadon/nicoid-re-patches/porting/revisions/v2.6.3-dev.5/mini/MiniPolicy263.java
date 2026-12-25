package e.e.a;
import android.app.Service;
import android.content.Intent;
import android.view.View;
import java.util.WeakHashMap;
/** Only automatic service starts consult this snapshot. Explicit play, queue transport,
 * focus callbacks and the actual player are never globally intercepted. */
public final class MiniPolicy263 {
    private MiniPolicy263(){}
    static final String EXTRA="nicoid_mini_continue_263";
    // String values do not retain Service/View. A new media command replaces the old decision.
    private static final WeakHashMap<Service,String> held=new WeakHashMap<Service,String>();
    private static final WeakHashMap<Service,String> handed=new WeakHashMap<Service,String>();
    private static final WeakHashMap<Object,Boolean> snapshots=new WeakHashMap<Object,Boolean>();
    static boolean capture(Object transfer,Object view){boolean b=continuing(view);snapshots.put(transfer,b);return b;}
    static boolean commit(Object transfer,Object view)throws ReflectiveOperationException{
        Boolean before=snapshots.get(transfer);
        return before==null?PlaybackState.isPlaying(view):(before.booleanValue()&&continuing(view));
    }
    static boolean continuing(Object view) {
        if(!(view instanceof View))return false;
        try {Media3VideoPlayer p=Dev139.player((View)view);if(p!=null)return p.mayContinue263();}catch(Exception ignored){}
        try{return PlaybackState.isPlaying(view);}catch(Exception e){return false;}
    }
    public static void record(Intent i,Object view){i.putExtra(EXTRA,continuing(view));}
    static void enter(Service service,Intent i){
        if(service==null||i==null||i.hasExtra("MediaButtonCode"))return;
        String id=i.getStringExtra("url");
        if(id==null)return;
        id=id.replaceAll("^.*?/(?:watch|shorts)/(nm|sm|so|ss|)([0-9]+).*?$","$1$2");
        held.remove(service);handed.remove(service);
        if(i.hasExtra(EXTRA)&&i.getBooleanExtra("isBackgroundPlay",false)){
            handed.put(service,id);
            if(!i.getBooleanExtra(EXTRA,false))held.put(service,id);
        }
    }
    static boolean same(String id,String current){return id!=null&&id.equals(current);}
    public static void auto(Service s,String id,View v){
        if(v!=null&&!same(held.get(s),id))Media3PlaybackHandoff.startPopup(v);
    }
    /** Transferred players own their transport; a two-second retry must not undo a pause
     * delivered before OR after the transfer. New direct-play commands retain their retry. */
    public static boolean retry(Service s,String id){return !same(handed.get(s),id);}
    static boolean hasSnapshot(Intent i){return i.hasExtra("nicoid_playback_transfer")||i.hasExtra(EXTRA);}
}
