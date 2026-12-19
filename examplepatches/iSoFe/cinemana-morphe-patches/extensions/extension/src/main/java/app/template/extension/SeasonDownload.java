package app.template.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Tablet TV-only season dialog. All actual transfers go through the original app's downloader. */
public final class SeasonDownload {
    private static final String P = "com.shabakaty.downloader.";
    private static final String MODEL = "com.shabakaty.cinemana.domain.models.local.VideoModel";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    static final String CIRCLE_TAG = "morphe_season_download_circle";
    private static final Map<View,WeakReference<SeasonIcon>> OVERLAYS = new WeakHashMap<>();
    private static final int MAX_PARALLEL=3;
    private static final long START_GAP_MS=5000, TICK_MS=500, POLL_MS=1500;
    // Main-thread-only controller. No Activity, Fragment, or View belongs to a queued batch.
    private static final LinkedHashMap<String,Batch> BATCHES=new LinkedHashMap<>();
    private static final Map<Object,Context> HEADLESS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ArrayDeque<String> EVENTS=new ArrayDeque<>();
    private static Launch pending;
    private static boolean ticking;
    private static int serial;
    private static long nextStart,gapBase;
    private static Job gapJob;
    private static String schedulerState="";
    static String diagnostics(){
        synchronized(EVENTS){StringBuilder out=new StringBuilder();for(String line:EVENTS)out.append(line).append('\n');return out.toString();}
    }
    private static void event(String line){
        String safe=CrashLog.redact(line);
        try { Diagnostic78.note("DOWNLOAD_QUEUE",safe); } catch(Throwable ignored) {}
        synchronized(EVENTS){
            EVENTS.addLast("["+now()+"ms] Season64 "+safe);
            while(EVENTS.size()>300)EVENTS.removeFirst();
        }
    }
    private static String key(Object current,int season,List<Object> episodes){
        String root=str(current,"rootSeries");
        if(root.isEmpty()||"0".equals(root))root=str(episodes.get(0),"rootSeries");
        if(root.isEmpty()||"0".equals(root))root="episode:"+str(episodes.get(0),"nb");
        return root+":"+season;
    }
    private static boolean enrolled(Batch b){return BATCHES.get(b.key)==b&&!b.finished;}
    private static boolean queued(String id){
        for(Batch b:BATCHES.values())for(Job j:b.jobs)if(j.id.equals(id)&&!j.terminal())return true;
        return false;
    }
    private static int occupied(){
        int n=0;for(Batch b:BATCHES.values())for(Job j:b.jobs)if(j.occupied())n++;return n;
    }
    private static boolean preparing(){
        for(Batch b:BATCHES.values())for(Job j:b.jobs)
            if(j.state==State.CHECKING||j.state==State.PREPARING||j.state==State.REGISTERING)return true;
        return false;
    }
    private static void startScheduler(){
        if(!ticking){ticking=true;MAIN.post(SeasonDownload::tick);}
    }
    private static void tick(){
        if(!ticking)return;
        try {
            for(Batch b:new ArrayList<>(BATCHES.values())){
                b.pollDue();
                if(b.allTerminal())b.finish();
            }
            int slots=occupied();
            boolean prep=preparing();
            String state="batches="+BATCHES.size()+" slots="+slots+" preparing="+prep+" gap="+(gapJob!=null?"bytes":now()<nextStart?"delay":"ready");
            if(!state.equals(schedulerState)){schedulerState=state;event(state);}
            if(!prep&&pending==null&&slots<MAX_PARALLEL&&gapJob==null&&now()>=nextStart){
                outer: for(Batch b:BATCHES.values()){
                    if(!b.canStart())continue;
                    for(Job j:b.jobs){
                        if(j.hold)continue;
                        if(j.resumeRequested&&(j.state==State.PAUSED||j.state==State.RETRYABLE)){
                            b.resumeNative(j);break outer;
                        }
                        if(j.state==State.WAITING){
                            j.state=State.CHECKING;event(b.tag(j)+" checking native record");b.poll(j);break outer;
                        }
                    }
                }
            }
            for(Batch b:BATCHES.values())b.refresh();
        } catch(Throwable e){trace("scheduler",e);}
        finally{
            if(BATCHES.isEmpty()){ticking=false;gapJob=null;pending=null;schedulerState="";event("queue empty");}
            else MAIN.postDelayed(SeasonDownload::tick,TICK_MS);
        }
    }
    public static Context headlessContext(Object scope){
        try{return HEADLESS.get(scope);}catch(Throwable ignored){return null;}
    }
    public static void nativeRequest(String id){
        try{MAIN.post(()->{
            for(Batch b:BATCHES.values())for(Job j:b.jobs)
                if(!j.terminal()&&j.id.equals(id))event(b.tag(j)+" native ey0.c entered");
        });}catch(Throwable ignored){}
    }
    public static void nativeCoroutine(Object worker){
        try{
            Object scope=field(worker,"w");
            if(headlessContext(scope)==null)return;
            String id=str(field(scope,"r"),"nb");
            Object step=field(worker,"v");
            MAIN.post(()->{
                for(Batch b:BATCHES.values())for(Job j:b.jobs)
                    if(j.id.equals(id)&&!j.terminal())event(b.tag(j)+" native dv0 coroutine step="+step);
            });
        }catch(Throwable ignored){}
    }
    public static void nativeFailure(Object task,Throwable failure){
        try{
            Object raw=invoke(task,"getId");
            if(!(raw instanceof Number)||failure==null)return;
            int id=((Number)raw).intValue();
            MAIN.post(()->{
                for(Batch b:BATCHES.values())for(Job j:b.jobs)
                    if(j.taskId!=null&&j.taskId==id&&!j.terminal()){trace(b.tag(j)+" native transfer failure",failure);return;}
                if(!BATCHES.isEmpty())trace("unmatched native transfer failure during queue",failure);
            });
        }catch(Throwable ignored){}
    }
    private static boolean allowed(Context c)throws Exception{
        return android.os.Build.VERSION.SDK_INT<23||Boolean.TRUE.equals(invokeStatic(P+"wt2","b",c));
    }
    private static String user(Object repo)throws Exception{
        Object manager=field(repo,"f");
        if(manager==null)throw new IllegalStateException("missing user manager");
        if(!Boolean.TRUE.equals(invoke(manager,"isLoggedIn")))return "guest";
        Object value=invoke(manager,"getUserId");
        if(value==null||String.valueOf(value).trim().isEmpty()||"0".equals(String.valueOf(value)))throw new IllegalStateException("missing user identity");
        return "user:"+value;
    }
    private SeasonDownload() {}

    static void bind(View root, Object binding, Object model) {
        try {
            Object button = field(field(binding,"e0"),"S");
            if (!(button instanceof FrameLayout)) return;
            FrameLayout top = (FrameLayout) button;
            WeakReference<SeasonIcon> ref = OVERLAYS.get(top);
            SeasonIcon current = ref == null ? null : ref.get();
            if (tablet(root)) {
                try {
                    Object fragment=invokeStatic(P+"jl3","b",root);
                    if(cls(P+"d15").isInstance(fragment))model=invoke(fragment,"j2");
                } catch(Throwable ignored) {}
            }
            if (!tablet(root) || !"2".equals(str(model,"kind"))) {
                restore(top,current);
                return;
            }
            // DetailsContent already owns the 48dp circular background. Put a transparent
            // icon/touch target over that whole circle, not a second circle inside the 26dp
            // native icon. The next bind can safely restore the actual native download button.
            Object parent = top.getParent();
            if (!(parent instanceof FrameLayout) || !CIRCLE_TAG.equals(((View)parent).getTag())) {
                restore(top,current);
                return;
            }
            FrameLayout circle = (FrameLayout)parent;
            if (current != null && current.getParent() == circle) {
                if(top.getAlpha()!=0f) top.setAlpha(0f);
                return;
            }
            restore(top,current);
            SeasonIcon cover = new SeasonIcon(top.getContext(),top.getAlpha());
            cover.setContentDescription("تنزيل الموسم");
            cover.setOnClickListener(v -> open(root,top));
            circle.addView(cover,new FrameLayout.LayoutParams(-1,-1));
            top.setAlpha(0f);
            OVERLAYS.put(top,new WeakReference<>(cover));
        } catch (Throwable e) { log(root.getContext(),"install",e); }
    }

    private static void restore(View top, SeasonIcon overlay) {
        if (overlay != null) {
            if (overlay.getParent() instanceof ViewGroup) ((ViewGroup)overlay.getParent()).removeView(overlay);
            top.setAlpha(overlay.originalAlpha);
        }
        OVERLAYS.remove(top);
    }

    /** A small crisp arrow, centered in the existing native action capsule. */
    private static final class SeasonIcon extends View {
        final float originalAlpha;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        SeasonIcon(Context c,float alpha) {
            super(c); originalAlpha=alpha;
            paint.setColor(Color.WHITE); paint.setStrokeWidth(dp(c,2));
            paint.setStrokeCap(Paint.Cap.ROUND); paint.setStyle(Paint.Style.STROKE);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float x=getWidth()/2f,y=getHeight()/2f,h=dp(getContext(),8),w=dp(getContext(),5);
            c.drawLine(x,y-h,x,y+h,paint);
            c.drawLine(x-w,y+h-w,x,y+h,paint);
            c.drawLine(x+w,y+h-w,x,y+h,paint);
        }
    }

    private static boolean tablet(View v) {
        Configuration c=v.getResources().getConfiguration();
        return c.smallestScreenWidthDp>=600 && c.orientation==Configuration.ORIENTATION_LANDSCAPE;
    }

    private static void open(View root,View nativeButton) {
        Context ctx=root.getContext();
        if (!tablet(root)) return;
        try {
            Object frag=invokeStatic(P+"jl3","b",root);
            if (!cls(P+"d15").isInstance(frag)) return;
            Object current=invoke(frag,"j2");
            if (!"2".equals(str(current,"kind"))) return;
            int season=num(str(current,"season"));
            String series=str(current,"rootSeries");
            if(!series.isEmpty()&&!"0".equals(series)){
                Batch existing=BATCHES.get(series+":"+season);
                if(existing!=null){event("reopen batch="+existing.serial);existing.show(ctx);return;}
            }
            Object vm=invoke(frag,"c2");
            Object data=field(invoke(field(vm,"v"),"getValue"),"b");
            if (!(data instanceof Collection) || season<1) { toast(ctx,"الحلقات غير جاهزة بعد"); return; }
            TreeMap<Integer,Object> ordered=new TreeMap<>();
            Set<String> ids=new HashSet<>();
            for (Object item:(Collection<?>)data) {
                int n=num(str(item,"episodeNummer"));
                String id=str(item,"nb");
                if (num(str(item,"season"))==season && n>0 && !id.isEmpty() && ids.add(id))
                    ordered.putIfAbsent(n,item);
            }
            if (ordered.isEmpty()) { toast(ctx,"لا توجد حلقات متاحة"); return; }
            List<Object> episodes=new ArrayList<>(ordered.values());
            String key=key(current,season,episodes);
            Batch existing=BATCHES.get(key);
            if(existing!=null){event("reopen batch="+existing.serial);existing.show(ctx);return;}
            new Picker(root,nativeButton,frag,vm,season,current,episodes).show();
        } catch (Throwable e) { log(ctx,"open",e); toast(ctx,"تعذر فتح قائمة التنزيل"); }
    }

    private static final class Picker {
        final View root,nativeButton; final Object fragment, vm; final List<Object> episodes;
        final int season; final Object current; final Context ctx;
        final List<CheckBox> checks=new ArrayList<>();
        int quality;
        boolean changingAll,closed;
        Dialog dialog;
        PopupWindow qualityPopup;
        TextView toggle, download, choose, selectionCount;
        String sampleId="";
        final TreeSet<Integer> available=new TreeSet<>();
        Hydration qualityRequest;
        Picker(View r,View b,Object f,Object v,int s,Object c,List<Object> items) {
            root=r; nativeButton=b; fragment=f; vm=v; season=s; current=c; episodes=items; ctx=r.getContext();
            quality=Preferences84.get(ctx,Preferences84.Option.SEASON_QUALITY);
            if(Preferences84.enabled(ctx,Preferences84.Option.REMEMBER_DOWNLOAD)){int remembered=Preferences84.get(ctx,Preferences84.Option.LAST_DOWNLOAD);if(remembered>0)quality=remembered;}
        }
        void show() {
            dialog=new Dialog(ctx);
            LinearLayout panel=panel(ctx);
            LinearLayout header=row(ctx);
            TextView title=label(ctx,"تنزيل الموسم "+season,20,Color.WHITE);
            title.setTypeface(null,1);
            header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            TextView close=action(ctx,"×",false);
            close.setOnClickListener(v->dialog.dismiss()); header.addView(close);
            panel.addView(header);
            String series=str(current,"arTitle"); if(series.isEmpty())series=str(current,"enTitle");
            panel.addView(label(ctx,series+"  •  "+episodes.size()+" حلقة",14,0xFFABBBC5));
            choose=action(ctx,"جارٍ جلب الجودات…",false);
            choose.setOnClickListener(v->{
                if(available.isEmpty()){sampleId="";refreshQualities();return;}
                showQualityMenu();
            });
            toggle=action(ctx,"إلغاء تحديد الكل",false);
            toggle.setOnClickListener(v->{
                boolean pick=count()!=checks.size();
                changingAll=true;
                try {
                    for(CheckBox b:checks) {
                        if(b.isChecked()!=pick)b.setChecked(pick);
                        b.jumpDrawablesToCurrentState();
                    }
                } finally {changingAll=false;}
                update();
            });
            LinearLayout tools=row(ctx);
            TextView selection=label(ctx,"",12,0xFFABBBC5);
            selection.setTag("selection");
            tools.addView(selection,new LinearLayout.LayoutParams(0,-2,1));
            tools.addView(toggle,new LinearLayout.LayoutParams(-2,dp(ctx,40)));
            selectionCount=selection;panel.addView(tools);
            ScrollView list=new ScrollView(ctx);
            LinearLayout body=new LinearLayout(ctx);body.setOrientation(LinearLayout.VERTICAL);
            list.addView(body);
            for(int i=0;i<episodes.size();i+=2) {
                LinearLayout line=row(ctx);
                for(int j=i;j<Math.min(i+2,episodes.size());j++) {
                    Object ep=episodes.get(j);
                    CheckBox cb=new CheckBox(ctx);
                    cb.setText("الحلقة "+str(ep,"episodeNummer"));cb.setTextColor(Color.WHITE);
                    cb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFFDAE7F1));
                    cb.setTextSize(15);cb.setChecked(true);cb.setGravity(Gravity.CENTER_VERTICAL);
                    cb.setPadding(dp(ctx,10),0,dp(ctx,10),0);
                    cb.setBackground(shape(0xFF253640,dp(ctx,12)));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(ctx,46),1);
                    lp.setMargins(dp(ctx,4),dp(ctx,3),dp(ctx,4),dp(ctx,3));
                    line.addView(cb,lp); checks.add(cb);
                    cb.setOnCheckedChangeListener((b,on)->{b.jumpDrawablesToCurrentState();if(!changingAll)update();});
                    cb.jumpDrawablesToCurrentState();
                }
                if(i+1==episodes.size())line.addView(new View(ctx),new LinearLayout.LayoutParams(0,dp(ctx,46),1));
                body.addView(line);
            }
            panel.addView(list,new LinearLayout.LayoutParams(-1,listHeight(ctx,(episodes.size()+1)/2,52,190)));
            download=action(ctx,"",true);
            download.setOnClickListener(v->{
                if(count()==0 || !available.contains(quality)) return;
                List<Object> chosen=new ArrayList<>();
                for(int i=0;i<checks.size();i++)if(checks.get(i).isChecked())chosen.add(episodes.get(i));
                try{
                    if(!allowed(ctx)){
                        event("native battery permission required");
                        invokeStatic(P+"wt2","l",ctx);
                        toast(ctx,"اسمح بالتنزيل في الخلفية ثم اضغط تنزيل مرة أخرى");
                        return;
                    }
                    String k=key(current,season,episodes);
                    Batch existing=BATCHES.get(k);
                    if(existing!=null){dialog.dismiss();existing.show(ctx);return;}
                    chosen.removeIf(ep->queued(str(ep,"nb")));
                    if(chosen.isEmpty()){toast(ctx,"الحلقات مضافة مسبقاً");return;}
                    Object repo=field(vm,"h");
                    if(repo==null)throw new IllegalStateException("missing native repository");
                    String seriesTitle=str(current,"arTitle");if(seriesTitle.isEmpty())seriesTitle=str(current,"enTitle");
                    Batch batch=new Batch(ctx.getApplicationContext(),repo,k,season,seriesTitle,chosen,quality,user(repo));
                    BATCHES.put(k,batch);
                    Settings86.rememberDownload(ctx,quality);
                    event("enqueue batch="+batch.serial+" season="+season+" episodes="+chosen.size()+" quality="+quality);
                    dialog.dismiss();startScheduler();batch.show(ctx);
                }catch(Throwable e){log(ctx,"enqueue",e);toast(ctx,"تعذر إضافة الموسم");}
            });
            LinearLayout footer=row(ctx);
            LinearLayout.LayoutParams primary=new LinearLayout.LayoutParams(0,dp(ctx,48),1);
            primary.setMargins(dp(ctx,8),dp(ctx,8),0,0);
            footer.addView(download,primary);
            LinearLayout.LayoutParams secondary=new LinearLayout.LayoutParams(-2,dp(ctx,48));
            secondary.setMargins(0,dp(ctx,8),0,0);
            footer.addView(choose,secondary);
            panel.addView(footer);
            dialog.setOnDismissListener(d->{closed=true;if(qualityPopup!=null)qualityPopup.dismiss();if(qualityRequest!=null)qualityRequest.cancel();});
            display(dialog,panel,ctx); update();
        }
        void showQualityMenu(){
            if(qualityPopup!=null && qualityPopup.isShowing()){qualityPopup.dismiss();return;}
            LinearLayout items=new LinearLayout(ctx);items.setOrientation(LinearLayout.VERTICAL);
            items.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            items.setPadding(dp(ctx,5),dp(ctx,5),dp(ctx,5),dp(ctx,5));
            items.setBackground(shape(0xFF263B48,dp(ctx,14)));
            ScrollView scroll=new ScrollView(ctx);scroll.addView(items);
            int height=Math.min(dp(ctx,available.size()*40+10),dp(ctx,250));
            int width=Math.max(choose.getWidth(),dp(ctx,142));
            qualityPopup=new PopupWindow(scroll,width,height,true);
            qualityPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            qualityPopup.setOutsideTouchable(true);qualityPopup.setElevation(dp(ctx,10));
            for(int q:available.descendingSet()){
                TextView option=label(ctx,q+"p"+(q==quality?"   ✓":""),14,Color.WHITE);
                option.setGravity(Gravity.CENTER);
                if(q==quality)option.setBackground(shape(0xFF415968,dp(ctx,8)));
                option.setOnClickListener(v->{quality=q;choose.setText(quality+"p  ▾");qualityPopup.dismiss();});
                items.addView(option,new LinearLayout.LayoutParams(-1,dp(ctx,40)));
            }
            qualityPopup.showAsDropDown(choose,0,-choose.getHeight()-height,Gravity.END);
        }
        int count(){int n=0;for(CheckBox b:checks)if(b.isChecked())n++;return n;}
        void update(){
            if(download==null)return;
            int n=count();
            selectionCount.setText("تم تحديد "+n+" من "+checks.size());
            toggle.setText(n==checks.size()?"إلغاء تحديد الكل":"تحديد الكل");
            download.setText(n==checks.size()?"تنزيل الكل ("+n+")":"تنزيل المحدد ("+n+")");
            refreshQualities(); updateEnabled();
        }
        void updateEnabled(){
            boolean enabled=count()>0 && available.contains(quality);
            download.setEnabled(enabled);download.setAlpha(enabled?1f:.5f);
        }
        void refreshQualities(){
            if(closed || choose==null)return;
            Object first=null;
            for(int i=0;i<checks.size();i++)if(checks.get(i).isChecked()){first=episodes.get(i);break;}
            String id=str(first,"nb");
            if(id.equals(sampleId))return;
            sampleId=id;available.clear();
            if(qualityRequest!=null){qualityRequest.cancel();qualityRequest=null;}
            if(id.isEmpty()){choose.setText("الجودة");updateEnabled();return;}
            // The native selected-details model has already loaded the transcode list.
            // Lightweight episode cards are not authoritative; query the actual quality
            // endpoint when the first selected episode differs from the current details.
            TreeSet<Integer> known=id.equals(str(current,"nb"))?heights(field(current,"qualities")):new TreeSet<>();
            if(!known.isEmpty()){applyQualities(known);return;}
            choose.setText("جارٍ جلب الجودات…");updateEnabled();
            final Object repo=field(vm,"h");
            final Hydration request=new Hydration();qualityRequest=request;
            request.worker=new Thread(()->{
                try{
                    if(request.cancelled.get())return;
                    Object source=invoke(repo,"a",id);
                    Object success=consumer(o->{
                        if(request.claim())MAIN.post(()->{
                            if(!closed && qualityRequest==request && !request.cancelled.get())
                                applyQualities(heights(field(o,"b")));
                        });
                    });
                    Object error=consumer(o->{
                        if(request.claim())MAIN.post(()->{
                            if(!closed && qualityRequest==request && !request.cancelled.get())applyQualities(new TreeSet<>());
                        });
                    });
                    if(!request.cancelled.get())request.attach(invoke(source,"k",success,error));
                }catch(Throwable e){
                    if(request.claim())MAIN.post(()->{
                        if(!closed && qualityRequest==request && !request.cancelled.get()){
                            log(ctx,"quality list",e);applyQualities(new TreeSet<>());
                        }
                    });
                }
            },"Cinemana-season-qualities");
            request.worker.setDaemon(true);request.worker.start();
            MAIN.postDelayed(()->{
                if(!closed && qualityRequest==request && !request.done.get()){
                    request.cancel();applyQualities(new TreeSet<>());
                }
            },20000);
        }
        void applyQualities(TreeSet<Integer> values){
            available.clear();available.addAll(values);
            if(available.isEmpty())choose.setText("إعادة جلب الجودات");
            else{
                if(!available.contains(quality)){
                    Integer lower=available.floor(quality);
                    quality=lower==null?available.first():lower;
                }
                choose.setText(quality+"p  ▾");
                event("picker real qualities "+available);
            }
            updateEnabled();
        }
    }

    private static TreeSet<Integer> heights(Object list){
        TreeSet<Integer> result=new TreeSet<>();
        if(list instanceof Collection)for(Object q:(Collection<?>)list){
            int h=SeasonDownloadPolicy.height(str(q,"resolution"),str(q,"name"));
            if(h>0 && (!str(q,"url").isEmpty() || !str(q,"videoUrl").isEmpty()))result.add(h);
        }
        return result;
    }

    private static final class Launch {
        final Batch batch; final Job job; final String id;
        Hydration hydration; Object model,scope; boolean constructing;
        Launch(Batch b,Job j){batch=b;job=j;id=j.id;}
    }
    // Read/control existing Stage 64 jobs on the main thread only; no second scheduler.
    static boolean resume67(String id){
        for(Batch b:BATCHES.values())for(Job j:b.jobs)if(j.id.equals(id)&&!j.terminal()){
            if(j.cancelRequested)return true;if(j.hold){b.resume(j);return true;}return false;
        }
        return false;
    }
    static List<Queue65> queue65(){
        List<Queue65> out=new ArrayList<>();
        for(Batch b:BATCHES.values())for(Job j:b.jobs)if(!j.terminal())out.add(new Queue65(b,j));
        return out;
    }
    static final class Queue65 {
        final Batch batch; final Job job; final String id,title,episode; final int season,percent; final int task; final String nativeState; final long bytes,total;
        final boolean paused,cancelable,cancelling;
        Queue65(Batch b,Job j){batch=b;job=j;id=j.id;task=0;nativeState="";bytes=j.bytes;total=j.total;title=b.title;episode=j.number;season=b.season;percent=j.percent();paused=j.hold;cancelling=j.cancelRequested;cancelable=!j.terminal()&&!cancelling;}
        Queue65(String id,String title,String season,String episode,String state,int task,long bytes,long total){
            batch=null;job=null;this.id=id;this.title=title;this.episode=episode;this.season=integer(season);this.task=task;nativeState=state;this.bytes=bytes;this.total=total;
            percent=total>0?(int)Math.min(99,Math.max(0,100.0*bytes/total)):0;paused="PAUSED".equals(state)||"ERROR".equals(state)||"WARN".equals(state);cancelable=task!=0;cancelling=false;
        }
        private static int integer(String s){try{return Integer.parseInt(s);}catch(Exception e){return 0;}}
        String description(boolean ar){
            if(cancelling||Downloads65.cancelling67(id))return ar?"جارٍ الإلغاء":"Cancelling";
            if(paused)return ar?"متوقفة مؤقتاً":"Paused";
            if(job==null)return "PROGRESS".equals(nativeState)?percent+"%  •  "+Batch.mb(bytes)+" / "+Batch.mb(total):nativeState;
            switch(job.state){
                case ACTIVE:return percent+"%  •  "+Batch.mb(job.bytes)+" / "+Batch.mb(job.total);
                case CHECKING:case PREPARING:return ar?"جارٍ التجهيز":"Preparing";
                case REGISTERING:return ar?"جارٍ التسجيل":"Registering";
                case RETRYABLE:return ar?"تحتاج إعادة محاولة":"Retry needed";
                default:return ar?"في الانتظار":"Waiting";
            }
        }
        void toggle(){if(cancelling||Downloads65.cancelling67(id))return;if(job!=null){if(enrolled(batch)&&!job.terminal())batch.toggle(job);}else if(!queued(id))try{intCall(nativeManager(),paused?"i":"d",task);event("manual native queue control");}catch(Throwable e){trace("manual queue control",e);}}
        void cancel(Context c,Runnable refresh){
            if(job!=null){if(enrolled(batch)&&!job.terminal())batch.cancel67(job);}
            else if(!queued(id)&&task!=0)Downloads65.deleteNative67(c,id,task,ok->{if(ok)refresh.run();});
        }
    }

    private enum State { WAITING, CHECKING, PREPARING, REGISTERING, ACTIVE, PAUSED, RETRYABLE, DONE, ERROR, CANCELLED }
    private static final class Job {
        final Object episode; final String id,number;
        State state=State.WAITING;
        boolean querying,seen,hold,pausePending,resumeRequested,resumePending,cancelRequested,cancelSent;
        long lastPoll,missingSince,prepareSince,commandAt,badSince;
        Integer taskId;
        String controlError="";
        long bytes,total; int actual;
        String error="",nativeState="",lastDbState="";
        Object scope; String lastTrace=""; boolean registrationWarned;
        TextView detail,control; Meter meter;
        Job(Object ep){episode=ep;id=str(ep,"nb");number=str(ep,"episodeNummer");}
        boolean terminal(){return state==State.DONE||state==State.ERROR||state==State.CANCELLED;}
        boolean occupied(){return state!=State.WAITING&&state!=State.PAUSED&&state!=State.RETRYABLE&&!terminal();}
        int percent(){return state==State.DONE?100:total>0?(int)Math.min(99,Math.max(0,100.0*bytes/total)):0;}
    }

    /** Suppress the constructor's quality dialog ONLY for the synchronous queue-owned scope. */
    public static boolean autoQuality(Object lambda) {
        Launch l=pending;
        if(l==null||!l.constructing||!enrolled(l.batch))return false;
        try{
            Object scope=field(lambda,"r");
            if(scope==null||field(scope,"w")!=l.model||field(scope,"x")!=null)return false;
            HEADLESS.put(scope,l.batch.ctx);
            l.scope=scope;
            event(l.batch.tag(l.job)+" headless native scope acquired");
            return true;
        }catch(Throwable e){trace("scope hook",e);return false;}
    }

    /** Fetch the two native, authenticated repository responses, never using the page VM.
     * Metadata and actual qualities are fetched at execution time and joined by exact ID. */
    private static void hydrate(Launch l){
        Hydration request=new Hydration();l.hydration=request;
        request.worker=new Thread(()->{
            try{
                Object meta=invoke(l.batch.repo,"b",l.id);
                Object qualities=invoke(l.batch.repo,"a",l.id);
                Object sources=Array.newInstance(cls(P+"h84"),2);
                Array.set(sources,0,meta);Array.set(sources,1,qualities);
                Class<?> combiner=cls(P+"in1");
                Object combine=Proxy.newProxyInstance(combiner.getClassLoader(),new Class[]{combiner},(proxy,m,args)->{
                    if(m.getName().equals("apply")){
                        Object[] values=(Object[])args[0];
                        Object model=field(values[0],"b"),transcodes=field(values[1],"b");
                        if(!cls(MODEL).isInstance(model)||!l.id.equals(str(model,"nb"))||!"2".equals(str(model,"kind")))
                            throw new IllegalStateException("metadata identity mismatch");
                        List<Object> out=new ArrayList<>();
                        if(transcodes instanceof Collection)for(Object q:(Collection<?>)transcodes){
                            String resolution=str(q,"resolution"),name=str(q,"name"),url=str(q,"videoUrl");
                            if(!url.isEmpty())out.add(construct("com.shabakaty.cinemana.domain.models.local.Quality",resolution,name,url));
                        }
                        invoke(model,"m",out);
                        // Native u15.t selects the first Arabic subtitle for srt/vtt.
                        for(String ext:new String[]{"srt","vtt"}){
                            String url="";
                            Object subtitles=field(model,"subtitles");
                            if(subtitles instanceof Collection)for(Object sub:(Collection<?>)subtitles)
                                if("ar".equals(str(sub,"type"))&&ext.equals(str(sub,"extention"))){url=str(sub,"file");break;}
                            invoke(model,"srt".equals(ext)?"g":"i",url);
                        }
                        return model;
                    }
                    return objectMethod(proxy,m,args);
                });
                Object combined=invokeStatic(P+"f74","o",combine,sources);
                Object success=consumer(model->{if(request.claim())MAIN.post(()->ready(l,model));});
                Object error=consumer(e->{if(request.claim())MAIN.post(()->{
                    if(pending==l)l.batch.error(l.job,"تعذر جلب بيانات الحلقة",e instanceof Throwable?(Throwable)e:null);
                });});
                if(!request.cancelled.get())request.attach(invoke(combined,"k",success,error));
            }catch(Throwable e){if(request.claim())MAIN.post(()->{
                if(pending==l)l.batch.error(l.job,"تعذر تجهيز بيانات الحلقة",e);
            });}
        },"Cinemana-season64-prepare");
        request.worker.setDaemon(true);request.worker.start();
    }
    private static void ready(Launch l,Object model){
        if(pending!=l||!enrolled(l.batch)||l.job.state!=State.PREPARING){if(l.hydration!=null)l.hydration.cancel();return;}
        Batch b=l.batch;Job j=l.job;
        try{
            if(j.hold||!b.canStart()){pending=null;j.state=State.WAITING;return;}
            if(!l.id.equals(str(model,"nb")))throw new IllegalStateException("metadata identity mismatch");
            Object best=null;int height=-1;
            Object list=field(model,"qualities");
            if(list instanceof Collection)for(Object q:(Collection<?>)list){
                int h=SeasonDownloadPolicy.height(str(q,"resolution"),str(q,"name"));
                if(!str(q,"url").isEmpty()&&SeasonDownloadPolicy.better(h,height,b.wanted)){height=h;best=q;}
            }
            if(best==null){b.error(j,"لا توجد جودة مناسبة",null);return;}
            event(b.tag(j)+" hydrated qualities="+((Collection<?>)list).size()+" chosen="+height+"p collection="+(nonnegative(field(model,"downloadCollectionID"))>0)+" subtitles="+(field(model,"subtitles") instanceof Collection?((Collection<?>)field(model,"subtitles")).size():0));
            l.model=model;l.constructing=true;
            Object scope;
            try{scope=construct("com.shabakaty.cinemana.utils.download.IdleDownloadScope",model,null);}
            finally{l.constructing=false;}
            if(l.scope!=scope||headlessContext(scope)==null)throw new IllegalStateException("headless scope hook missing");
            j.scope=scope;
            if(Boolean.TRUE.equals(invoke(scope,"i"))){
                pending=null;j.state=State.WAITING;j.scope=null;event(b.tag(j)+" native permission gate");return;
            }
            // The original callback retains native collection, subtitle and record registration.
            // It has no UI listener here; the queue observes the actual native record instead.
            j.actual=height;j.state=State.REGISTERING;j.missingSince=now();j.lastPoll=0;
            b.armGap(j,0);pending=null;
            event(b.tag(j)+" calling wx1.a");
            try{invoke(construct(P+"wx1",scope),"a",best);}
            catch(Throwable e){
                // It may have already submitted the transfer; never retry blindly.
                trace(b.tag(j)+" callback uncertain",e);j.controlError="التحقق من تسجيل التنزيل";
            }
            event(b.tag(j)+" callback returned; awaiting DB registration");b.refresh();
        }catch(Throwable e){b.error(j,"تعذر بدء التنزيل",e);}
        finally{if(l.hydration!=null)l.hydration.cancel();}
    }

    /** Owns one native metadata subscription, even if it returns after cancellation.
     * Callbacks may be synchronous, on the worker, or on a native Rx scheduler.
     * Only the main handler may change the batch state or touch Android views.
     */
    private static final class Hydration {
        final AtomicBoolean cancelled=new AtomicBoolean();
        final AtomicBoolean done=new AtomicBoolean();
        final AtomicReference<Object> disposable=new AtomicReference<>();
        Thread worker;
        boolean claim(){return !cancelled.get() && done.compareAndSet(false,true);}
        void attach(Object d){
            if(d==null)return;
            disposable.set(d);
            if(cancelled.get())dispose(disposable.getAndSet(null));
        }
        void cancel(){
            if(!cancelled.compareAndSet(false,true))return;
            if(worker!=null && !done.get())worker.interrupt();
            dispose(disposable.getAndSet(null));
        }
        private static void dispose(Object d){
            if(d!=null)try{invoke(d,"h");}catch(Throwable ignored){}
        }
    }

    private static long now(){return android.os.SystemClock.elapsedRealtime();}
    private static long nonnegative(Object o){return o instanceof Number?Math.max(0,((Number)o).longValue()):0;}

    /** Consult the same FileDownloader task used by the native notifications.
     * A stale DB ERROR does not override a running task. Never mark completion
     * from inferred bytes: the original DB COMPLETED remains authoritative. */
    private static final class Live {
        boolean running,known;
        long bytes,total;
    }
    private static Object intCall(Object target,String name,int id)throws Exception{
        if(target==null)throw new IllegalStateException("native download manager unavailable");
        try{Method m=target.getClass().getMethod(name,int.class);m.setAccessible(true);return m.invoke(target,id);}
        catch(NoSuchMethodException ignored){
            for(Class<?> c=target.getClass();c!=null;c=c.getSuperclass())try{
                Method m=c.getDeclaredMethod(name,int.class);m.setAccessible(true);return m.invoke(target,id);
            }catch(NoSuchMethodException e){}
            throw new NoSuchMethodException(name);
        }
    }
    private static Live liveTask(int id,boolean checkService){
        Live out=new Live();
        try{
            Object list=invokeStatic("com.liulishuo.filedownloader.FileDownloadList","getImpl");
            Object running=intCall(list,"get",id);
            if(running!=null){
                Object task=invoke(running,"getOrigin");
                out.running=Boolean.TRUE.equals(invoke(task,"isRunning"));
                out.known=out.running;
                if(out.running){
                    out.bytes=nonnegative(invoke(task,"getLargeFileSoFarBytes"));
                    out.total=nonnegative(invoke(task,"getLargeFileTotalBytes"));
                }
            }
        }catch(Throwable ignored){}
        if(!out.running&&checkService)try{
            Object proxy=invokeStatic("com.liulishuo.filedownloader.FileDownloadServiceProxy","getImpl");
            Object raw=intCall(proxy,"getStatus",id);
            if(raw instanceof Number){
                int status=((Number)raw).intValue();
                out.known=status!=0||Boolean.TRUE.equals(invoke(proxy,"isConnected"));
                out.running=status>0;
                if(out.running){
                    out.bytes=nonnegative(intCall(proxy,"getSofar",id));
                    out.total=nonnegative(intCall(proxy,"getTotal",id));
                }
            }
        }catch(Throwable ignored){}
        return out;
    }
    private static Object nativeManager()throws Exception{
        // The original PauseDownloadBR obtains this injected manager from
        // xk0.a -> wk0.k -> Provider.get(), including when all tasks are paused.
        try{
            Object graph=staticField(P+"xk0","a");
            Object manager=invoke(field(graph,"k"),"get");
            if(cls(P+"ey0").isInstance(manager))return manager;
        }catch(Throwable ignored){}
        Object manager=invokeStatic(P+"vy0","a");
        if(!cls(P+"ey0").isInstance(manager))throw new IllegalStateException("native manager unavailable");
        return manager;
    }

    /** Real progress, drawn without animation or a second download manager. */
    private static final class Meter extends View {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        int progress;
        Meter(Context c){super(c);}
        void update(int p){if(progress!=p){progress=p;invalidate();}}
        @Override protected void onDraw(Canvas canvas){
            float h=getHeight(),r=h/2f,w=getWidth();
            paint.setColor(0xFF354853);paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(0,0,w,h,r,r,paint);
            if(progress>0){paint.setColor(0xFFC4DCE9);canvas.drawRoundRect(w*(100-progress)/100f,0,w,h,r,r,paint);}
        }
    }

    private static final class Batch {
        final Context ctx; final Object repo; final String key,title,owner;
        final int serial,season,wanted; final List<Job> jobs=new ArrayList<>();
        boolean stopped,finished;
        String blocked="";
        Dialog dialog; TextView summary,percentage,stopAction; Meter overall;
        Batch(Context c,Object repository,String k,int s,String name,List<Object> items,int q,String account){
            ctx=c;repo=repository;key=k;season=s;title=name;wanted=q;owner=account;serial=++SeasonDownload.serial;
            for(Object ep:items)jobs.add(new Job(ep));
        }
        String tag(Job j){return "batch="+serial+" episode="+j.number;}
        boolean canStart(){
            String reason="";
            try{
                if(!owner.equals(user(repo)))reason="بانتظار الحساب الأصلي";
                else if(!allowed(ctx))reason="بانتظار السماح بالتنزيل في الخلفية";
            }catch(Throwable e){reason="تعذر التحقق من صلاحية التنزيل";}
            if(!reason.equals(blocked)){blocked=reason;event("batch="+serial+" gate="+(reason.isEmpty()?"ready":"blocked"));}
            return !stopped&&reason.isEmpty();
        }
        void show(Context context){
            if(dialog!=null&&dialog.isShowing())return;
            dialog=new Dialog(context);LinearLayout p=panel(context);
            LinearLayout header=row(context);
            TextView title=label(context,"تنزيلات الموسم",20,Color.WHITE);title.setTypeface(null,1);
            header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            TextView hide=action(context,"×",false);hide.setOnClickListener(v->dialog.dismiss());header.addView(hide,new LinearLayout.LayoutParams(dp(context,40),dp(context,40)));
            p.addView(header);p.addView(label(context,this.title+"  •  الموسم "+season+"  •  "+wanted+"p",12,0xFFABBBC5));
            LinearLayout sum=row(context);summary=label(context,"",13,Color.WHITE);percentage=label(context,"",13,Color.WHITE);
            sum.addView(summary,new LinearLayout.LayoutParams(0,-2,1));sum.addView(percentage);
            p.addView(sum);overall=new Meter(context);p.addView(overall,new LinearLayout.LayoutParams(-1,dp(context,5)));
            ScrollView scroll=new ScrollView(context);LinearLayout list=new LinearLayout(context);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);
            for(Job j:jobs){
                LinearLayout group=new LinearLayout(context);group.setOrientation(LinearLayout.VERTICAL);
                LinearLayout line=row(context);
                TextView titleEp=label(context,"الحلقة "+j.number,14,Color.WHITE);
                line.addView(titleEp,new LinearLayout.LayoutParams(0,-2,1));j.detail=label(context,"",12,0xFFABBBC5);line.addView(j.detail);
                j.control=action(context,"Ⅱ",false);
                j.control.setContentDescription("إيقاف أو استئناف الحلقة "+j.number);
                j.control.setOnClickListener(v->toggle(j));
                LinearLayout.LayoutParams controlLp=new LinearLayout.LayoutParams(dp(context,38),dp(context,32));
                controlLp.setMargins(dp(context,6),0,dp(context,6),0);line.addView(j.control,controlLp);
                group.addView(line);j.meter=new Meter(context);group.addView(j.meter,new LinearLayout.LayoutParams(-1,dp(context,4)));
                View gap=new View(context);group.addView(gap,new LinearLayout.LayoutParams(-1,dp(context,7)));
                list.addView(group,new LinearLayout.LayoutParams(-1,dp(context,54)));
            }
            LinearLayout.LayoutParams listLp=new LinearLayout.LayoutParams(-1,listHeight(context,jobs.size(),54,215));listLp.setMargins(0,dp(context,10),0,dp(context,8));p.addView(scroll,listLp);
            LinearLayout actions=row(context);
            TextView close=action(context,"إخفاء",false);close.setOnClickListener(v->dialog.dismiss());
            actions.addView(close,new LinearLayout.LayoutParams(0,dp(context,44),1));
            stopAction=action(context,"إيقاف الكل",false);
            stopAction.setOnClickListener(v->toggleAll());
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(context,44),1);lp.setMargins(dp(context,8),0,0,0);actions.addView(stopAction,lp);p.addView(actions);
            Dialog shown=dialog;
            shown.setOnDismissListener(d->{if(dialog==shown){dialog=null;summary=null;percentage=null;overall=null;stopAction=null;for(Job j:jobs){j.detail=null;j.meter=null;j.control=null;}}});
            refresh();display(shown,p,context);
        }
        void pollDue(){
            long t=now();
            for(Job j:jobs){
                if(j.state==State.PREPARING&&t-j.prepareSince>=45000)
                    error(j,"انتهت مهلة تجهيز الحلقة",null);
                if((j.state==State.ACTIVE||j.state==State.REGISTERING||j.state==State.PAUSED||j.state==State.RETRYABLE)&&!j.querying&&(j.lastPoll==0||t-j.lastPoll>=POLL_MS))poll(j);
                String state=j.state+" hold="+j.hold;
                if(!state.equals(j.lastTrace)){j.lastTrace=state;event(tag(j)+" "+state);}
            }
        }
        boolean allTerminal(){for(Job j:jobs)if(!j.terminal())return false;return true;}
        void poll(Job j){
            if(!enrolled(this)||j.querying||j.terminal())return;
            j.querying=true;j.lastPoll=now();
            try{
                Object dao=invokeStatic(P+"vy0","b");AtomicBoolean delivered=new AtomicBoolean();
                java.util.function.Consumer<Object> result=o->{
                    if(delivered.compareAndSet(false,true))MAIN.post(()->{
                        if(!enrolled(this)||j.terminal())return;
                        j.querying=false;
                        try{if(o!=null)invokeStatic(P+"j96","i",o);handle(j,o);}
                        catch(Throwable e){pollFailure(j,e);}
                    });
                };
                Object continuation=Proxy.newProxyInstance(cls(P+"ud0").getClassLoader(),new Class[]{cls(P+"ud0")},(proxy,m,args)->{
                    if(m.getName().equals("a"))return staticField(P+"s21","r");
                    if(m.getName().equals("i")){result.accept(args[0]);return null;}
                    return objectMethod(proxy,m,args);
                });
                Object returned=invoke(dao,"e",j.id,continuation);
                if(returned!=staticField(P+"te0","r"))result.accept(returned);
                MAIN.postDelayed(()->{if(enrolled(this)&&!j.terminal()&&delivered.compareAndSet(false,true)){j.querying=false;pollFailure(j,null);}},20000);
            }catch(Throwable e){j.querying=false;pollFailure(j,e);}
        }
        void armGap(Job j,long baseline){gapJob=j;gapBase=baseline;nextStart=Long.MAX_VALUE;}
        void releaseGap(Job j,boolean delay){
            if(gapJob==j){
                gapJob=null;nextStart=now()+(delay?START_GAP_MS:0);
                event(tag(j)+" gap released delay="+delay);
            }
        }
        void updateGap(Job j){
            // Count the interval after the first observed actual file bytes,
            // not when the native metadata/quality callback fires.
            if(gapJob==j&&j.bytes>gapBase&&!j.hold)releaseGap(j,true);
        }
        void pollFailure(Job j,Throwable e){
            if(e!=null)log(ctx,"poll "+j.number,e);
            j.controlError="تعذر التحقق مؤقتاً";
            if(j.state==State.CHECKING){if(j.cancelRequested){cancelled67(j);return;}j.state=State.WAITING;}
            refresh();
        }
        void cancelled67(Job j){
            if(j.terminal())return;
            if(pending!=null&&pending.job==j){if(pending.hydration!=null)pending.hydration.cancel();pending=null;}
            if(j.seen)Downloads65.noteNativeGone67(j.id);
            j.state=State.CANCELLED;j.cancelRequested=false;j.cancelSent=false;j.resumeRequested=false;j.resumePending=false;
            releaseGap(j,false);release(j);refresh();event(tag(j)+" Stage67b cancelled");
        }
        void cancel67(Job j){
            if(j.terminal()||j.cancelRequested)return;
            if(j.state==State.WAITING||j.state==State.PREPARING){cancelled67(j);return;}
            j.cancelRequested=true;j.hold=true;j.resumeRequested=false;j.resumePending=false;j.controlError="";
            event(tag(j)+" Stage67b cancel requested");if(!j.querying)poll(j);refresh();
        }
        void handle(Job j,Object record){
            if(record==null){
                if(j.cancelSent)return; // explicit native cleanup is still in flight
                if(j.cancelRequested&&j.state==State.CHECKING){cancelled67(j);return;}
                if(j.seen){
                    if(j.missingSince==0)j.missingSince=now();
                    if(now()-j.missingSince>=3000&&(j.taskId==null||!liveTask(j.taskId,true).running)){
                        event(tag(j)+" Stage67b native record removed");cancelled67(j);return;
                    }
                }
                if(j.cancelRequested&&!j.seen&&j.missingSince!=0&&now()-j.missingSince>=45000){
                    // No registered native task to delete; never re-submit this request.
                    event(tag(j)+" Stage67b cancellation expired before registration");cancelled67(j);return;
                }
                if(j.state==State.CHECKING){if(stopped||j.hold){j.state=State.WAITING;return;}requestNative(j);return;}
                if(j.missingSince==0)j.missingSince=now();
                if(now()-j.missingSince>=30000){
                    j.controlError="بانتظار تأكيد سجل التنزيل";
                    if(!j.registrationWarned){j.registrationWarned=true;event(tag(j)+" NO native record after 30s; retaining slot to avoid duplicate");}
                }
                return;
            }
            if(!clsUnchecked(P+"pw0",record)){pollFailure(j,null);return;}
            Object s=field(record,"z");String nativeState=s instanceof Enum?((Enum<?>)s).name():"UNKNOWN";
            if(!j.seen||!nativeState.equals(j.lastDbState))event(tag(j)+" native DB "+nativeState);
            j.seen=true;j.missingSince=0;j.nativeState=nativeState;j.lastDbState=nativeState;j.controlError="";
            Object taskId=field(record,"r");if(taskId instanceof Number && ((Number)taskId).intValue()!=0)j.taskId=((Number)taskId).intValue();
            if(j.cancelRequested){
                if(j.state==State.CHECKING)j.state=State.REGISTERING;
                if(!j.cancelSent&&j.taskId!=null){
                    j.cancelSent=true;
                    Downloads65.deleteNative67(ctx,j.id,j.taskId,ok->{
                        if(!enrolled(this)||j.terminal())return;
                        if(ok)cancelled67(j);else{j.cancelSent=false;j.cancelRequested=false;j.hold=true;j.controlError="تعذر الإلغاء";refresh();}
                    });
                }
                return;
            }
            long before=j.bytes;
            long dbBytes=nonnegative(field(record,"t")),dbTotal=nonnegative(field(record,"y"));
            boolean activeDb=SeasonDownloadPolicy.status(nativeState,true)==SeasonDownloadPolicy.Action.WAIT;
            Live engine=j.taskId==null?new Live():liveTask(j.taskId,!activeDb||dbBytes==0);
            j.bytes=Math.max(j.bytes,Math.max(dbBytes,engine.bytes));
            j.total=dbTotal>0?dbTotal:engine.total>0?engine.total:j.total;
            if("COMPLETED".equals(nativeState)){
                j.state=State.DONE;j.pausePending=false;j.resumeRequested=false;j.resumePending=false;releaseGap(j,j.bytes>gapBase);release(j);refresh();return;
            }
            boolean advancing=j.bytes>before;
            if(before==0&&j.bytes>0)event(tag(j)+" first bytes="+j.bytes+" total="+j.total);
            State previous=j.state;
            if(engine.running||activeDb||advancing){
                j.state=State.ACTIVE;j.badSince=0;
                if(engine.running||advancing)j.nativeState="PROGRESS";
                if(previous==State.PAUSED||previous==State.RETRYABLE){
                    // An external native resume is authoritative unless our
                    // pause command is still awaiting confirmation.
                    if(!j.pausePending){j.hold=false;j.resumeRequested=false;}
                }
                if(j.hold&&j.pausePending)issuePause(j);
                else if(!j.hold){if(previous==State.REGISTERING){j.resumePending=false;j.resumeRequested=false;}updateGap(j);}
            }else if("PAUSED".equals(nativeState)){
                if(j.state==State.REGISTERING&&j.resumePending&&now()-j.commandAt<12000&&!j.hold){
                    if(j.hold&&j.pausePending)issuePause(j);
                }else{
                    boolean wantsResume=j.resumeRequested&&!j.hold;
                    j.state=State.PAUSED;j.hold=!wantsResume;j.pausePending=false;j.resumePending=false;j.resumeRequested=wantsResume;j.badSince=0;
                    releaseGap(j,false);
                }
            }else{
                // ERROR/WARN/UNKNOWN can be intermediate snapshots while the
                // native network task recovers. Do not stop polling or free a
                // slot on a single DB status. Leave the item retryable only
                // after an observed non-running grace period.
                if(j.badSince==0)j.badSince=now();
                if(j.state==State.PAUSED||j.state==State.RETRYABLE){
                    j.state=State.RETRYABLE;
                }else if(now()-j.badSince>=12000&&engine.known&&!engine.running&&!advancing){
                    j.state=State.RETRYABLE;j.hold=true;j.pausePending=false;j.resumeRequested=false;j.resumePending=false;releaseGap(j,false);
                }else{
                    j.state=State.ACTIVE;j.nativeState="VERIFYING";
                    if(j.hold&&j.pausePending)issuePause(j);
                }
            }
            refresh();
        }
        void issuePause(Job j){
            if(j.taskId==null||!j.pausePending)return;
            if(j.commandAt!=0&&now()-j.commandAt<10000)return;
            try{
                intCall(nativeManager(),"d",j.taskId);
                j.commandAt=now();j.controlError="";
                event(tag(j)+" native pause");
            }catch(Throwable e){j.commandAt=now();j.controlError="تعذر الإيقاف مؤقتاً";log(ctx,"pause",e);}
        }
        void resumeNative(Job j){
            if(j.taskId==null){j.controlError="معرّف التنزيل غير متاح";j.hold=true;j.resumeRequested=false;return;}
            try{
                intCall(nativeManager(),"i",j.taskId);
                j.commandAt=now();j.state=State.REGISTERING;j.controlError="";j.pausePending=false;j.resumeRequested=false;j.resumePending=true;
                armGap(j,j.bytes);
                event(tag(j)+" native resume");
            }catch(Throwable e){j.controlError="تعذر الاستئناف";j.resumeRequested=false;j.hold=true;log(ctx,"resume",e);}
        }
        boolean canPause(Job j){return !j.terminal()&&!j.hold&&!j.cancelRequested;}
        void pause(Job j){
            if(j.terminal()||j.hold||j.cancelRequested)return;
            j.hold=true;j.resumeRequested=false;j.resumePending=false;j.controlError="";
            event(tag(j)+" pause requested");
            if(j.state==State.PREPARING&&pending!=null&&pending.job==j){
                if(pending.hydration!=null)pending.hydration.cancel();
                pending=null;j.state=State.WAITING;return;
            }
            if(j.state!=State.WAITING&&j.state!=State.CHECKING&&j.state!=State.PAUSED&&j.state!=State.RETRYABLE){
                j.pausePending=true;j.commandAt=0;issuePause(j);
            }
            if(j.state==State.WAITING||j.state==State.CHECKING)releaseGap(j,false);
        }
        void resume(Job j){
            if(j.terminal()||!j.hold||j.cancelRequested)return;
            j.hold=false;j.controlError="";j.pausePending=false;j.commandAt=0;event(tag(j)+" resume requested");
            if(j.state==State.PAUSED||j.state==State.RETRYABLE)j.resumeRequested=true;
            // If pause has not yet been confirmed, remember user intent and
            // let the next real PAUSED snapshot trigger a native resume.
            else if(j.state==State.ACTIVE||j.state==State.REGISTERING)j.resumeRequested=true;
        }
        void toggle(Job j){if(j.hold)resume(j);else pause(j);refresh();}
        void toggleAll(){
            boolean pause=false;for(Job j:jobs)if(canPause(j)){pause=true;break;}
            for(Job j:jobs)if(pause)pause(j);else resume(j);
            refresh();
        }
        void requestNative(Job j){
            if(!enrolled(this)||stopped){j.state=State.CANCELLED;return;}
            if(j.hold||pending!=null||!canStart()){j.state=State.WAITING;return;}
            Launch l=new Launch(this,j);pending=l;j.state=State.PREPARING;j.prepareSince=now();
            event(tag(j)+" fetching native metadata and qualities");
            hydrate(l);
        }
        void release(Job j){j.scope=null;}
        void error(Job j,String reason,Throwable e){
            if(j.terminal())return;
            if(e!=null)log(ctx,"episode "+j.number,e);
            if(pending!=null&&pending.job==j){if(pending.hydration!=null)pending.hydration.cancel();pending=null;}
            j.state=State.ERROR;j.error=reason;releaseGap(j,false);release(j);refresh();
            event(tag(j)+" error "+reason);
        }
        void refresh(){
            if(summary==null)return;
            int done=0,sum=0,waiting=0,failed=0,running=0;
            Job firstWaiting=null;
            for(Job j:jobs){if(j.state==State.WAITING&&!j.hold){waiting++;if(firstWaiting==null)firstWaiting=j;}if(j.occupied())running++;}
            for(Job j:jobs){
                if(j.state==State.DONE)done++;if(j.state==State.ERROR)failed++;sum+=j.percent();
                String message;
                switch(j.state){
                    case DONE:message="✓ مكتملة";break;
                    case ERROR:message=j.error;break;
                    case CANCELLED:message="أُلغيت";break;
                    case CHECKING:case PREPARING:message="جارٍ التجهيز";break;
                    case REGISTERING:message=j.hold?"جارٍ الإيقاف…":j.resumePending?"جارٍ الاستئناف…":"بانتظار تسجيل التنزيل";break;
                    case PAUSED:message=j.resumeRequested?"بانتظار الاستئناف":"متوقفة مؤقتاً"+(j.total>0?"  •  "+j.percent()+"%":"");break;
                    case RETRYABLE:message=j.resumeRequested?"بانتظار الاستئناف":"تحتاج إعادة محاولة";break;
                    case ACTIVE:
                        if(j.pausePending){message="جارٍ الإيقاف…";break;}
                        if("VERIFYING".equals(j.nativeState)){message="التحقق من الاتصال…";break;}
                        if("PENDING".equals(j.nativeState))message="في طابور التطبيق";
                        else if("RETRY".equals(j.nativeState))message="إعادة المحاولة";
                        else message=j.total>0?j.percent()+"%  •  "+mb(j.bytes)+" / "+mb(j.total):"جارٍ التنزيل  •  "+mb(j.bytes);
                        break;
                    default:
                        if(j.hold){message="متوقفة مؤقتاً";break;}
                        if(gapJob!=null&&j==firstWaiting&&!j.hold){message="بانتظار بدء بيانات الحلقة السابقة";break;}
                        message=!blocked.isEmpty()?blocked:j==firstWaiting&&occupied()<MAX_PARALLEL&&nextStart>now()?"تبدأ خلال "+((nextStart-now()+999)/1000)+" ث":"في الانتظار";
                }
                if(j.cancelRequested)message="جارٍ الإلغاء";
                if(!j.controlError.isEmpty())message=j.controlError;
                if(j.control!=null){setText(j.control,j.hold?"▶":"Ⅱ");j.control.setEnabled(!j.terminal());j.control.setAlpha(j.terminal()?.35f:1f);}
                if(j.detail!=null){setText(j.detail,message);j.detail.setTextColor(j.state==State.DONE?0xFF9AD7B6:j.state==State.ERROR?0xFFE1AAA7:0xFFABBBC5);}
                if(j.meter!=null)j.meter.update(j.percent());
            }
            int pct=sum/jobs.size();setText(summary,done+" من "+jobs.size()+" مكتملة"+(failed>0?"  •  تعذر "+failed:""));
            setText(percentage,pct+"%");overall.update(pct);
            boolean any=false,canPause=false;for(Job j:jobs)if(!j.terminal()){any=true;if(!j.hold)canPause=true;}
            setText(stopAction,canPause?"إيقاف الكل":"استئناف الكل");stopAction.setEnabled(any);stopAction.setAlpha(any?1f:.45f);
        }
        void finish(){
            if(!enrolled(this))return;
            finished=true;BATCHES.remove(key);event("finished batch="+serial);int completed=0;for(Job j:jobs){release(j);if(j.state==State.DONE)completed++;}
            refresh();toast(ctx,"اكتمل "+completed+" من "+jobs.size()+" حلقة");
        }
        static String mb(long size){return String.format(Locale.US,"%.1f MB",size/1048576.0);}
    }

    private static Object consumer(java.util.function.Consumer<Object> fn)throws Exception{
        Class<?> c=cls(P+"xc0");
        return Proxy.newProxyInstance(c.getClassLoader(),new Class[]{c},(p,m,a)->{
            if(m.getName().equals("accept")){fn.accept(a[0]);return null;}return objectMethod(p,m,a);
        });
    }
    private static Object objectMethod(Object p,Method m,Object[] a){
        if(m.getName().equals("hashCode"))return System.identityHashCode(p);
        if(m.getName().equals("equals"))return p==a[0];
        if(m.getName().equals("toString"))return "Season50 callback";
        return null;
    }
    private static Class<?> cls(String n)throws Exception{return Class.forName(n,false,SeasonDownload.class.getClassLoader());}
    private static boolean clsUnchecked(String n,Object o){try{return cls(n).isInstance(o);}catch(Throwable e){return false;}}
    private static Object staticField(String c,String n)throws Exception{Field f=cls(c).getDeclaredField(n);f.setAccessible(true);return f.get(null);}
    private static Object field(Object o,String n){if(o==null)return null;for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException e){}catch(Throwable e){return null;}return null;}
    private static String str(Object o,String n){Object v=field(o,n);return v==null?"":String.valueOf(v);}
    private static int num(String s){try{return Integer.parseInt(s);}catch(Exception e){return -1;}}
    private static boolean matches(Class<?>[] p,Object[] a){if(p.length!=a.length)return false;for(int i=0;i<p.length;i++)if(a[i]==null?p[i].isPrimitive():!p[i].isInstance(a[i]))return false;return true;}
    private static Object construct(String n,Object...a)throws Exception{for(Constructor<?> c:cls(n).getDeclaredConstructors())if(matches(c.getParameterTypes(),a)){c.setAccessible(true);return c.newInstance(a);}throw new NoSuchMethodException(n);}
    private static Object invokeStatic(String c,String n,Object...a)throws Exception{return invokeOn(cls(c),null,n,a);}
    private static Object invoke(Object o,String n,Object...a)throws Exception{if(o==null)throw new IllegalStateException(n);return invokeOn(o.getClass(),o,n,a);}
    private static Object invokeOn(Class<?> c,Object o,String n,Object[] a)throws Exception{
        for(Method m:c.getMethods())if(m.getName().equals(n)&&(o!=null||Modifier.isStatic(m.getModifiers()))&&matches(m.getParameterTypes(),a)){m.setAccessible(true);return m.invoke(o,a);}
        for(Class<?> k=c;k!=null;k=k.getSuperclass())for(Method m:k.getDeclaredMethods())if(m.getName().equals(n)&&(o!=null||Modifier.isStatic(m.getModifiers()))&&matches(m.getParameterTypes(),a)){m.setAccessible(true);return m.invoke(o,a);}
        throw new NoSuchMethodException(c.getName()+"."+n);
    }
    private static void setText(TextView v,String text){if(!text.contentEquals(v.getText()))v.setText(text);}
    private static int dp(Context c,int n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
    private static GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    private static TextView label(Context c,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);t.setPadding(dp(c,4),dp(c,6),dp(c,4),dp(c,6));return t;}
    private static TextView action(Context c,String s,boolean prime){TextView t=label(c,s,14,prime?0xFF10202A:Color.WHITE);t.setGravity(Gravity.CENTER);t.setBackground(shape(prime?0xFFF5F8FA:0xFF263741,dp(c,12)));t.setPadding(dp(c,12),0,dp(c,12),0);t.setSingleLine(true);return t;}
    private static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
    private static LinearLayout panel(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);l.setPadding(dp(c,20),dp(c,14),dp(c,20),dp(c,16));l.setBackground(shape(0xFF14252F,dp(c,20)));return l;}
    private static int listHeight(Context c,int rows,int rowDp,int reservedDp){
        int screen=c.getResources().getDisplayMetrics().heightPixels;
        return Math.min(dp(c,Math.min(rows*rowDp,260)),Math.max(dp(c,48),(int)(screen*.86)-dp(c,reservedDp)));
    }
    private static void display(Dialog d,LinearLayout p,Context c){d.requestWindowFeature(Window.FEATURE_NO_TITLE);d.setContentView(p);d.show();Window w=d.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.setLayout(Math.min(dp(c,570),(int)(c.getResources().getDisplayMetrics().widthPixels*.86)),-2);}}
    private static void toast(Context c,String s){Toast.makeText(c,s,Toast.LENGTH_LONG).show();}
    private static void trace(String where,Throwable e){
        Throwable cause=e;
        while(cause instanceof InvocationTargetException&&cause.getCause()!=null)cause=cause.getCause();
        StringBuilder line=new StringBuilder(where).append(" ").append(cause.getClass().getSimpleName());
        if(cause instanceof NoSuchMethodException&&cause.getMessage()!=null&&cause.getMessage().matches("[A-Za-z0-9_.$]+"))line.append(" ").append(cause.getMessage());
        StackTraceElement[] stack=cause.getStackTrace();
        for(int i=0;i<Math.min(5,stack.length);i++)line.append(" | ").append(stack[i].getClassName()).append(".").append(stack[i].getMethodName()).append(":").append(stack[i].getLineNumber());
        event(line.toString());
    }
    private static void log(Context c,String where,Throwable e){
        trace(where,e);
        Throwable cause=e;
        while(cause instanceof InvocationTargetException && cause.getCause()!=null)cause=cause.getCause();
        String detail=cause.getClass().getSimpleName();
        if(cause instanceof NoSuchMethodException && cause.getMessage()!=null
                && cause.getMessage().matches("[A-Za-z0-9_.$]+")) detail+=" "+cause.getMessage();
        android.util.Log.w("Season64",where+" "+detail);
    }
}
