package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Persistent, local-only diagnostics with a user-initiated export. */
final class Diagnostic78 {
    private static volatile Journal78 journal;
    private static volatile java.io.File crashFile;
    private static final AtomicBoolean EXPORTING=new AtomicBoolean();
    private static final AtomicBoolean FLUSH_SCHEDULED=new AtomicBoolean();
    private static final ScheduledExecutorService IO=Executors.newSingleThreadScheduledExecutor(r->{
        Thread t=new Thread(r,"morphe-diagnostics78");t.setDaemon(true);return t;
    });
    private static volatile boolean diskError;
    private static final Pattern NATIVE=Pattern.compile("^\\d\\d-\\d\\d\\s+[\\d:.]+\\s+\\d+\\s+\\d+\\s+([WEF])\\s+([\\w.$ -]{1,36})\\s*:\\s*(.*)$");
    private static final Pattern EXCEPTION=Pattern.compile("(?:^|\\s)((?:[\\w.$]+\\.)?[\\w$]+(?:Exception|Error|Throwable))(?=[:\\s]|$)");
    private static final Pattern FRAME=Pattern.compile("^at ([\\w.$<>]+\\([\\w.$: -]+\\))$");
    private static long nativeWindow;
    private static int nativeCount,nativeSkipped;
    private Diagnostic78(){}
    static synchronized void install(Application app){
        if(journal!=null)return;
        try{
            crashFile=new java.io.File(app.getFilesDir(),"morphe-diagnostics78.crash");
            journal=new Journal78(app.getFilesDir());
            note("SESSION","Stage 78 start API="+Build.VERSION.SDK_INT+" "+config(app));
            try{
                android.content.pm.PackageInfo info=app.getPackageManager().getPackageInfo(app.getPackageName(),0);
                note("SESSION","native version="+info.versionName);
            }catch(Throwable ignored){}
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
                public void onActivityCreated(Activity a,Bundle b){lifecycle(a,"created");}
                public void onActivityStarted(Activity a){lifecycle(a,"started");}
                public void onActivityResumed(Activity a){lifecycle(a,"resumed");}
                public void onActivityPaused(Activity a){lifecycle(a,"paused");}
                public void onActivityStopped(Activity a){lifecycle(a,"stopped");try{IO.execute(Diagnostic78::flush);}catch(Throwable ignored){}ProcessLog.persistSoon(app);}
                public void onActivitySaveInstanceState(Activity a,Bundle b){}
                public void onActivityDestroyed(Activity a){lifecycle(a,"destroyed");}
            });
        }catch(Throwable ignored){}
    }
    private static String config(Context c){
        Configuration x=c.getResources().getConfiguration();
        return "orientation="+x.orientation+" widthDp="+x.screenWidthDp+" heightDp="+x.screenHeightDp+" smallestDp="+x.smallestScreenWidthDp+" fontScale="+x.fontScale;
    }
    private static void lifecycle(Activity a,String state){
        try{note("ACTIVITY",a.getClass().getSimpleName()+" "+state+" "+config(a));}catch(Throwable ignored){}
    }
    static void note(String category,String line){
        try{
            Journal78 j=journal;if(j==null)return;
            // Artwork matching messages can contain viewed titles; retain operation only.
            if(line!=null && line.startsWith("TMDb34: resolve "))line="TMDb34: resolve completed";
            if(line!=null && line.startsWith("TMDb34: logo absent:"))line="TMDb34: logo absent";
            j.add(System.currentTimeMillis()+" pid="+android.os.Process.myPid()+" "+category+" "+Journal78.clean(line));
            scheduleFlush();
        }catch(Throwable ignored){}
    }
    // Preserve native error classes, tags and stack frames, not arbitrary SDK
    // messages / request bodies / account identifiers. Rate-limit noisy SDKs.
    static synchronized void nativeLine(String line){
        try{
            Matcher m=NATIVE.matcher(line);if(!m.matches())return;
            String body=m.group(3).trim(), detail="";
            Matcher x=EXCEPTION.matcher(body),f=FRAME.matcher(body);
            if(f.matches())detail=" at "+f.group(1);
            else if(x.find())detail=" "+x.group(1);
            else if(body.startsWith("FATAL EXCEPTION"))detail=" FATAL EXCEPTION";
            else if(!m.group(1).equals("W"))detail=" (message omitted)";
            else return;
            long now=android.os.SystemClock.elapsedRealtime();
            if(now-nativeWindow>=60000){if(nativeSkipped>0)note("NATIVE","rate limited "+nativeSkipped+" events");nativeWindow=now;nativeCount=0;nativeSkipped=0;}
            if(nativeCount++>=100){nativeSkipped++;return;}
            note("NATIVE",m.group(1)+" "+m.group(2).trim()+detail);
        }catch(Throwable ignored){}
    }
    // Only the already-fatal crash path performs this small synchronous write.
    static void crash(Throwable failure){
        try{
            java.io.File file=crashFile;if(file==null)return;
            StringBuilder b=new StringBuilder("Last fatal exception: ").append(System.currentTimeMillis()).append(" ").append(failure.getClass().getName()).append('\n');
            StackTraceElement[] frames=failure.getStackTrace();
            for(int i=0;i<Math.min(24,frames.length);i++)b.append("  at ").append(Journal78.clean(frames[i].toString())).append('\n');
            try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){out.write(b.toString().getBytes(StandardCharsets.UTF_8));out.flush();}
        }catch(Throwable ignored){}
    }
    private static String lastCrash(){
        try{java.io.File f=crashFile;if(f==null||!f.isFile())return "";
            try(java.io.FileInputStream in=new java.io.FileInputStream(f)){byte[] b=new byte[8192];int n=in.read(b);return n>0?new String(b,0,n,StandardCharsets.UTF_8)+"\n":"";}
        }catch(Throwable ignored){return "";}
    }
    // One pending batch at a time, at most the previous one-second delay.
    // Recheck after releasing the flag to avoid losing events arriving during IO.
    private static void scheduleFlush(){
        if(!FLUSH_SCHEDULED.compareAndSet(false,true))return;
        try{
            IO.schedule(()->{
                try{flush();}
                finally{
                    FLUSH_SCHEDULED.set(false);
                    Journal78 j=journal;
                    if(j!=null&&j.hasPending())scheduleFlush();
                }
            },1,TimeUnit.SECONDS);
        }catch(Throwable ignored){FLUSH_SCHEDULED.set(false);}
    }
    private static void flush(){
        try{Journal78 j=journal;if(j!=null){j.flush();diskError=false;}}catch(Throwable ignored){diskError=true;}
    }
    static void export(Context context,boolean ar){
        Context c=context.getApplicationContext();
        if(journal==null&&c instanceof Application)install((Application)c);
        if(!EXPORTING.compareAndSet(false,true))return;
        try{
            IO.execute(()->{
                boolean ok=false;String name="Cinemana-Morphe-report-"+System.currentTimeMillis()+".txt";
                try{
                    note("SESSION","manual export");
                    flush();
                    Journal78 j=journal;
                    if(j!=null&&!diskError){
                        String report="Cinemana Morphe diagnostic report — Stage 78\nExported: "+new java.util.Date()+"\n"+config(c)+"\n"+
                            "Native logcat: "+ProcessLog.status78()+"\n"+
                            "Times below are Unix milliseconds; history is capped at 512 KiB.\n"+
                            "Native details are privacy-filtered; no network upload.\n\n"+lastCrash()+j.history();
                        ok=CrashLog.save(c,name,report.getBytes(StandardCharsets.UTF_8));
                    }
                }catch(Throwable ignored){}
                finally{
                    EXPORTING.set(false);
                    final boolean saved=ok;
                    new Handler(Looper.getMainLooper()).post(()->Toast.makeText(c,saved?
                        (ar?"تم حفظ اللوج: ":"Saved: ")+name:(ar?"تعذر تصدير اللوج":"Could not export the report"),Toast.LENGTH_LONG).show());
                }
            });
        }catch(Throwable ignored){EXPORTING.set(false);}
    }
}
