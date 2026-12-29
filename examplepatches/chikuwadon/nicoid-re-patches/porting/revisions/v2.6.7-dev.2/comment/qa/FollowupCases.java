package e.e.a;

import android.view.*;
import android.content.*;
import android.preference.PreferenceManager;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import sun.misc.Unsafe;

/** Executes methods projected from the effective helper/native DEX. Android
 * surface and View scheduling are deterministic boundaries, not a device. */
public final class FollowupCases {
    static final Unsafe U;
    static {try{Field f=Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(Unsafe)f.get(null);}
        catch(Exception e){throw new AssertionError(e);}}
    static int checks;
    static void check(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
    static void near(double actual,double expected,double tolerance,String label){
        check(Math.abs(actual-expected)<=tolerance,label+" "+actual+" != "+expected);
    }
    static Class<?> type(String n)throws Exception{return Class.forName("e.e.a."+n);}
    static Object allocate(String n)throws Exception{return U.allocateInstance(type(n));}
    static Field field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
    static void put(Object o,String n,Object v)throws Exception{field(o,n).set(o,v);}
    static Object get(Object o,String n)throws Exception{return field(o,n).get(o);}
    static Object call(Object o,String n,Class<?>[] types,Object... values)throws Exception{
        Method m=o.getClass().getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(o,values);}
    static final Class<?>[] NONE=new Class<?>[0], FL={float.class}, DJ={double.class,long.class};
    static void invoke(Object o,String name)throws Exception{call(o,name,NONE);}
    static Object entry(Object channel,float start)throws Exception{
        Constructor<?> c=type("ScrollingTimeline267$Entry").getDeclaredConstructor(
         Object.class,String[].class,int.class,float.class,float.class,float.class,float.class,float.class,float.class,float.class,float.class,float.class);
        c.setAccessible(true);return c.newInstance(channel,new String[]{"x"},1,2000f,start,3f,100f,30f,10f,1f,30f,2f);}
    static float left(Object e,float now)throws Exception{return (Float)call(e,"left",FL,now);}
    static void baseline()throws Exception{
        double max=0;
        for(int epoch=1;epoch<=439;epoch++){
            double base=epoch*8192.0;
            Object e=entry(new Object(),(float)base);
            for(double step:new double[]{.083333333,.125,.375}){
                double dx=left(e,(float)(base+.25))-left(e,(float)(base+.25+step));
                max=Math.max(max,Math.abs(dx-step*3));
            }
        }
        check(max>.1,"baseline unbounded float step error");
        System.out.printf(Locale.ROOT,"ACTUAL DEV1 maximum step error %.6fpx on matching synthetic 3px/cs comment path%n",max);
    }
    static void rebase()throws Exception{
        Object s=allocate("ScrollingComments267$State"), timeline=allocate("ScrollingTimeline267");
        Class<?> channelType=type("ScrollingComments267$Channel");
        Object activeChannel=allocate("ScrollingComments267$Channel"),waitingChannel=allocate("ScrollingComments267$Channel");
        Object channels=Array.newInstance(channelType,2);Array.set(channels,0,activeChannel);Array.set(channels,1,waitingChannel);
        ArrayList<Object> active=new ArrayList<>();ArrayDeque<Object> waiting=new ArrayDeque<>();
        Set<Object> started=new HashSet<>();
        put(s,"generation",7L);put(s,"timeline",timeline);put(s,"waiting",waiting);put(s,"channels",channels);
        put(timeline,"active",active);put(timeline,"started",started);put(timeline,"origin",123456f);
        put(activeChannel,"batchVideo",1234000f);put(waitingChannel,"batchVideo",1234001f);
        double maxNewStepError=0;
        // Advance through every 8192cs epoch over ten hours without seeking.
        for(int epoch=1;epoch<=439;epoch++){
            double absolute=epoch*8192.0-0.375;
            float previous=(Float)call(s,"rebase",DJ,absolute,7L);
            Object shown=entry(activeChannel,previous-1f),queued=entry(waitingChannel,previous-2f);
            active.add(shown);waiting.add(queued);started.add(shown);
            put(activeChannel,"batchVisual",previous-.25f);put(waitingChannel,"batchVisual",previous-.5f);
            float x=left(shown,previous),q=left(queued,previous);
            float after=(Float)call(s,"rebase",DJ,absolute+.625,7L);
            near(after,.25,0,"local clock threshold "+epoch);
            near(left(shown,after),x-1.875,0,"active continuous");
            near(left(queued,after),q-1.875,0,"waiting continuous");
            near((Float)get(queued,"waitOrigin"),-2.375,0,"wait lifetime");
            near((Float)get(activeChannel,"batchVisual"),-.625,0,"active pending batch visual");
            near((Float)get(waitingChannel,"batchVisual"),-.875,0,"waiting batch visual");
            near((Float)get(activeChannel,"batchVideo"),1234000,0,"source batch not shifted");
            near((Float)get(timeline,"origin"),123456,0,"timeline source origin unchanged");
            check(started.contains(shown)&&active.get(0)==shown&&waiting.peekFirst()==queued,"identity/dedup retained");
            active.clear();waiting.clear();started.clear();
            // Fractional position motion in same coordinate path, compare
            // epoch-relative to existing unbounded float at equal inputs.
            double base=epoch*8192.0;
            for(double step:new double[]{.083333333,.125,.375}){
                Object sample=entry(activeChannel,0f);
                float new0=(Float)call(s,"rebase",DJ,base+.25,7L);
                float new1=(Float)call(s,"rebase",DJ,base+.25+step,7L);
                double dx=left(sample,new0)-left(sample,new1);
                maxNewStepError=Math.max(maxNewStepError,Math.abs(dx-step*3));
            }
        }
        check(maxNewStepError<.001,"relative precision improved");
        Object stale=entry(activeChannel,12f);active.add(stale);
        near((Float)call(s,"rebase",DJ,0.125,8L),.125,0,"generation reset");
        near((Float)get(stale,"start"),12,0,"stale generation no shift before caller clear");
        System.out.printf(Locale.ROOT,"PASS actual rebase 439 epochs, max step error new=%.6fpx on matching comment path (arithmetic only)%n",maxNewStepError);
    }
    static void surface()throws Exception{
        View v=new View(new Context());PreferenceManager.cast=true;PreferenceManager.value="0";
        for(float hz:new float[]{59.94f,60f,90f,119.88f,120f,144f,165f,240f}){
            v.display.rate=hz;check(CommentMotion.adaptiveSurface(v),"surface unlimited");
            near(CommentMotion.surfacePeriod(v),Math.round(65536000d/hz),0,"Q16 fractional");
        }
        v.display.rate=Float.NaN;near(CommentMotion.surfacePeriod(v),1092266,0,"invalid Hz");
        v.display=null;near(CommentMotion.surfacePeriod(v),1092266,0,"no display");
        for(String f:new String[]{"25","30","60","90","120","junk","-1"}){
            PreferenceManager.value=f;check(!CommentMotion.adaptiveSurface(v),"fixed remains fixed");
            check(CommentMotion.surfacePeriod(v)==CommentMotion.period(v),"fixed period retained");
        }
        View cast=new View(new FrameCases.ChormecastSenderService());PreferenceManager.value="0";
        check(!CommentMotion.adaptiveSurface(cast),"Cast cap");
        check(CommentMotion.surfacePeriod(cast)==CommentMotion.period(cast),"Cast period");
        PreferenceManager.cast=false;check(CommentMotion.adaptiveSurface(cast),"uncapped Cast preference");
        Object t=allocate("t");
        put(t,"u",Thread.currentThread());put(t,"v",false);
        check((Boolean)call(t,"ownsCommentSurface",NONE),"current owner");
        AtomicBoolean staleStopped=new AtomicBoolean();AtomicReference<Throwable> staleFailure=new AtomicReference<>();
        Thread stale=new Thread(()->{try{
            check(!(Boolean)call(t,"ownsCommentSurface",NONE),"nonowner refused");
            invoke(t,"markCommentWorkerFailed");staleStopped.set((Boolean)get(t,"v"));
        }catch(Throwable e){staleFailure.set(e);}});
        stale.start();stale.join();check(staleFailure.get()==null&&!staleStopped.get(),"old worker cannot mark current failed");
        Thread sleeper=new Thread(()->{try{Thread.sleep(30000);}catch(InterruptedException expected){}});
        put(t,"u",sleeper);sleeper.start();invoke(t,"stopCommentWorker");sleeper.join(2000);
        check(!sleeper.isAlive()&&(Boolean)get(t,"v")&&get(t,"u")==null,"cancel owned sleeping worker");
        System.out.println("PASS actual Surface period, fractional refresh/invalid/Cast/owner/cancel host methods");
    }
    static final class Buffer implements SurfaceHolder{
        final AtomicInteger locks=new AtomicInteger(),posts=new AtomicInteger();
        final android.graphics.Canvas canvas=new android.graphics.Canvas();
        public android.graphics.Canvas lockCanvas(){locks.incrementAndGet();return canvas;}
        public void unlockCanvasAndPost(android.graphics.Canvas c){if(c!=canvas)throw new AssertionError("wrong canvas");posts.incrementAndGet();}
    }
    static void waitHint(int value)throws Exception{
        long end=System.nanoTime()+3_000_000_000L;
        while(CommentDisplay.hint!=value&&System.nanoTime()<end)Thread.sleep(10);
        check(CommentDisplay.hint==value,"changed setting observed on actual worker "+value);
    }
    static void waitPost(Buffer buf,int previous)throws Exception{
        long end=System.nanoTime()+3_000_000_000L;
        while(buf.posts.get()<=previous&&System.nanoTime()<end)Thread.sleep(10);
        check(buf.posts.get()>previous,"worker produced a frame in selected mode");
    }
    static void workerTransitions()throws Exception{
        Object t=allocate("t");View v=(View)t;
        Field context=View.class.getDeclaredField("context");context.setAccessible(true);context.set(v,new Context());
        v.display=new Display();v.display.rate=120f;
        Buffer buf=new Buffer();put(t,"t",buf);
        PreferenceManager.cast=false;PreferenceManager.value="25";CommentDisplay.hint=-1;
        AtomicReference<Throwable> workerFailure=new AtomicReference<>();
        Thread worker=new Thread((Runnable)t,"comment-host-surface");
        worker.setUncaughtExceptionHandler((thread,error)->workerFailure.set(error));
        put(t,"u",worker);put(t,"v",false);worker.start();
        int fixed=0,unlimited=0;
        try{
            waitHint(25);waitPost(buf,0);Thread.sleep(80);int begin=buf.posts.get();Thread.sleep(400);fixed=buf.posts.get()-begin;
            waitPost(buf,begin);
            PreferenceManager.value="0";waitHint(0);
            check(worker.isAlive()&&get(t,"u")==worker,"same worker fixed to unlimited");
            Thread.sleep(80);begin=buf.posts.get();Thread.sleep(400);unlimited=buf.posts.get()-begin;
            waitPost(buf,begin);
            // Host scheduling is variable under CI; the mode/hint, period
            // arithmetic and continued frames are strict; window totals are
            // observations rather than wall-clock performance assertions.
            v.display.rate=90f;Thread.sleep(650);
            check(worker.isAlive()&&get(t,"u")==worker,"display change retains owner");
            PreferenceManager.value="30";waitHint(30);waitPost(buf,buf.posts.get());
            check(worker.isAlive()&&get(t,"u")==worker,"same worker back to fixed");
        }finally{
            invoke(t,"stopCommentWorker");worker.join(2500);
        }
        check(workerFailure.get()==null&&!worker.isAlive()&&buf.locks.get()==buf.posts.get(),"actual worker cancel/unlock");
        System.out.printf(Locale.ROOT,"PASS actual Surface worker fixed→unlimited→90Hz→fixed (%d/%d draws in host windows; not device FPS)%n",fixed,unlimited);
    }

    static void live()throws Exception{
        Object l=allocate("NicoliveCommentsView");View v=(View)l;v.attached=true;v.visible=true;
        put(l,"enabled",true);put(l,"service",new NicoliveService());
        ArrayList<Object> items=new ArrayList<>();items.add(new Object());put(l,"items",items);
        put(l,"nextLane",new long[2][3]);put(l,"prefs",PreferenceManager.getDefaultSharedPreferences(new Context()));
        for(int fps:new int[]{25,30,60,90,120}){
            PreferenceManager.value=Integer.toString(fps);put(l,"settingsAt",0L);invoke(l,"refreshSettings");
            put(l,"nextCommentNs",0L);long before=System.nanoTime();invoke(l,"commentDrawn");long after=System.nanoTime();
            long due=(Long)get(l,"nextCommentNs"),period=1000000000L/fps;
            check((Integer)get(l,"pacedFps")==fps&&due>=before+period&&due<=after+period,"live fixed deadline "+fps);
        }
        PreferenceManager.value="25";put(l,"settingsAt",0L);invoke(l,"refreshSettings");
        check((Integer)get(l,"pacedFps")==25,"live fixed");
        for(int i=0;i<30;i++)invoke(l,"scheduleComments");
        check(View.pending()==1,"coalesced active");
        put(l,"nextCommentNs",Long.MAX_VALUE/2);View.tick();
        check(v.draws==0&&View.pending()==1,"skip frame before fixed deadline");
        put(l,"nextCommentNs",0L);View.tick();check(v.draws==1&&View.pending()==0,"due only");
        invoke(l,"commentDrawn");check((Long)get(l,"nextCommentNs")>System.nanoTime(),"next fixed deadline");
        PreferenceManager.value="0";put(l,"settingsAt",0L);invoke(l,"refreshSettings");invoke(l,"commentDrawn");
        check((Integer)get(l,"pacedFps")==0&&(Long)get(l,"nextCommentNs")==0,"live unlimited/refresh");
        for(int i=0;i<500;i++){invoke(l,"scheduleComments");View.tick();}
        check(v.draws==501&&View.pending()==0,"unlimited only one callback per draw");
        invoke(l,"scheduleComments");v.visible=false;View.tick();
        check(View.pending()==0,"hidden stops");
        v.visible=true;call(l,"onWindowVisibilityChanged",new Class<?>[]{int.class},0);
        check(View.pending()==1,"visible resume with existing chat");
        call(l,"onWindowVisibilityChanged",new Class<?>[]{int.class},8);
        check(View.pending()==0,"immediate hidden cancel");
        invoke(l,"scheduleComments");invoke(l,"onDetachedFromWindow");
        check(View.pending()==0,"detach cancel");
        invoke(l,"scheduleComments");invoke(l,"clear");
        check(View.pending()==0&&items.isEmpty(),"clear cancel");
        System.out.println("PASS actual live scheduler coalescence/visibility/fixed/unlimited/cancel (deterministic frame boundary)");
    }
    public static void main(String[] args)throws Exception{
        if(args.length>0){baseline();return;}
        rebase();surface();workerTransitions();live();System.out.println("PASS follow-up checks="+checks);
    }
}
