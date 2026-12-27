package e.e.a;
import android.view.View;
import android.view.ViewGroup;
import android.app.Activity;
import java.util.LinkedHashMap;
public class Probe {
    static String events;
    static int mode,count;
    static boolean old,visibleFlag=true,failSurface;
    static VideoTabInlineController248 instance;
    static View chosenBody,chosenBar;
    static void prune(){events+="prune ";}
    static void install(){events+="install ";}
    static void discard(){events+="discard ";}
    static void failed(){events+="failed ";}
    static void dirty(){events+="dirty ";}
    static void remove(){events+="remove ";}
    static void release(){events+="release ";}
    static boolean visible(){return visibleFlag;}
    static VideoTabInlineController248 host(){return instance;}
    static View show(){events+="pill ";return new View();}
    static View surface(View body,View bar){
        chosenBody=body;chosenBar=bar;
        events+="surface ";return failSurface?null:new InfoPending312();
    }
    static boolean current(VideoTabInlineController248 h,VideoTabInlineController248$Request req){return req==h.pending;}
    static void dispatch(VideoTabInlineController248 h){
        events+="fetch ";
        if(mode==1)throw new IllegalStateException("rejected");
        if(mode==2)h.pending=null;
        if(mode==3)h.pending=new VideoTabInlineController248$Request();
    }
    static VideoTabInlineController248 create(){
        VideoTabInlineController248 h=new VideoTabInlineController248();
        h.host=new MultiTabs227$Host();
        h.host.body=new View();h.host.bar=new View();
        h.owner=new Activity();
        h.parked=new LinkedHashMap();
        return h;
    }
    static VideoTabInlineController248$Request req(boolean create,int page,boolean select){
        VideoTabInlineController248$Request r=new VideoTabInlineController248$Request();
        r.tab=new SavedTabs227$Tab();r.tab.id="slot";r.create=create;r.page=page;
        r.selectionOnly=select;r.id="sm123";r.title="known";
        return r;
    }
    static void check(boolean condition,String reason){if(!condition)throw new AssertionError(reason);count++;}
    static void test(boolean create,int page,boolean select,int scenario,String before,String after){
        events="";mode=scenario;failSurface=false;visibleFlag=true;
        VideoTabInlineController248 h=create();
        VideoTabInlineController248$Request r=req(create,page,select);
        h.pending=scenario==4?null:r;
        if(!create){
            VideoTabInlineController248$Parked cached=new VideoTabInlineController248$Parked();
            cached.tab=r.tab;cached.entry=new VideoTabHistory248$Entry();
            cached.entry.videoId=scenario==5?"sm456":r.id;
            cached.entry.page=scenario==6?0:page;
            h.parked.put(r.tab.id,cached);
        }
        if(scenario==7)h.infoLoading266=new View();
        new VideoTabInlineController248$3(h,r).run();
        String expected=old?before:after;
        check(events.trim().equals(expected),expected+" got "+events);
    }
    static Object call(VideoTabInlineController248 h,String name,Class<?>[] types,Object... args)throws Exception{
        java.lang.reflect.Method m=VideoTabInlineController248.class.getDeclaredMethod(name,types);
        m.setAccessible(true);return m.invoke(h,args);
    }
    static void panelLifecycle()throws Exception{
        if(old)return;
        VideoTabInlineController248 h=create();instance=h;h.pending=req(true,1,false);
        mode=0;visibleFlag=true;failSurface=false;events="";
        call(h,"showLoading311",new Class<?>[]{});
        check(events.trim().equals("surface dirty")&&chosenBody==h.host.body&&chosenBar==h.host.bar,"accepted initial panel mount");
        Object first=h.infoLoading266;
        call(h,"showLoading311",new Class<?>[]{});
        check(first==h.infoLoading266&&events.trim().equals("surface dirty"),"deduplicated initial and worker load");
        check(call(h,"pendingInfo312",new Class<?>[]{Activity.class},h.owner)==first,"only attached panel supplied to Glass");
        h.pending=null;
        check(call(h,"pendingInfo312",new Class<?>[]{Activity.class},h.owner)==null,"stale request not supplied to Glass");
        call(h,"hideInfoLoading266",new Class<?>[]{});
        check(h.infoLoading266==null&&events.trim().equals("surface dirty release dirty"),"cleared once");
        // No mount when request is stale or page is not information.
        events="";call(h,"showLoading311",new Class<?>[]{});
        check(events.isEmpty(),"no stale mount");
        h.pending=req(true,0,false);call(h,"showLoading311",new Class<?>[]{});
        check(events.isEmpty(),"playback untouched");
        h.pending=req(true,1,false);h.area=new VideoTabContentArea248();h.area.slot=new ViewGroup();
        call(h,"showLoading311",new Class<?>[]{});
        check(chosenBody==h.area.slot,"current inline source viewport, not hidden list");
        visibleFlag=false;events="";
        call(h,"showLoading311",new Class<?>[]{});
        check(events.trim().equals("release dirty surface dirty"),"stale panel replaced");
        call(h,"hideInfoLoading266",new Class<?>[]{});
        failSurface=true;events="";
        call(h,"showLoading311",new Class<?>[]{});
        check(events.trim().equals("surface pill")&&h.infoLoading266!=null,"invalid viewport explicit pill fallback");
        check(call(h,"pendingInfo312",new Class<?>[]{Activity.class},h.owner)==null,"fallback not Glass source");
    }
    public static void main(String[] args)throws Exception{
        old=args.length>0;
        test(true,1,false,0,"fetch prune pill","surface dirty fetch prune");
        test(true,1,false,1,"fetch prune failed","surface dirty fetch prune failed");
        test(true,1,false,2,"fetch prune discard","surface dirty fetch prune discard");
        test(true,1,false,3,"fetch prune discard","surface dirty fetch prune discard");
        test(true,1,false,4,"discard","discard");
        test(true,1,false,7,"fetch prune","fetch prune");
        test(false,1,true,5,"prune fetch pill","prune surface dirty fetch");
        test(false,1,true,6,"prune fetch pill","prune surface dirty fetch");
        test(false,1,false,0,"prune fetch pill","prune surface dirty fetch");
        test(false,1,false,1,"prune fetch failed","prune surface dirty fetch failed");
        for(int page=0;page<3;page++){
            test(false,page,true,0,"prune install","prune install");
            if(page!=1)test(true,page,false,0,"prune install","prune install");
        }
        panelLifecycle();
        System.out.println("Information request "+(old?"dev11":"candidate")+": "+count+" actual DEX host conditions passed; event order, no device timing claim");
    }
}
