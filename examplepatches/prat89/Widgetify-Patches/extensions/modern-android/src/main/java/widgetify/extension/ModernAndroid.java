package widgetify.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Service;
import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import java.util.WeakHashMap;

/** API 34/35 migration. No bypass of Play Protect, permissions or OS scheduling limits. */
public final class ModernAndroid {
    private static final String TAG = "WidgetifyModernAndroid";
    private static final WeakHashMap<View,Boolean> adjusted = new WeakHashMap<>();
    private static boolean installed;
    private ModernAndroid() {}

    private static void report(String event) {
        Log.i(TAG,event);
        // Diagnostics is optional. Never require it, and never record URLs, receiver extras or tokens.
        try {
            Class.forName("widgetify.extension.Diagnostics").getMethod("modernAndroidEvent",String.class).invoke(null,event);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {}
    }
    public static void install(Application app) {
        if(installed)return;
        installed=true;
        report("migration target="+app.getApplicationInfo().targetSdkVersion+" device_api="+Build.VERSION.SDK_INT);
        if(Build.VERSION.SDK_INT<35)return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a,Bundle b) {}
            @Override public void onActivityPostCreated(Activity a,Bundle b){installInsets(a);}
            @Override public void onActivityStarted(Activity a){}
            @Override public void onActivityResumed(Activity a){installInsets(a);}
            @Override public void onActivityPaused(Activity a){}
            @Override public void onActivityStopped(Activity a){}
            @Override public void onActivitySaveInstanceState(Activity a,Bundle b){}
            @Override public void onActivityDestroyed(Activity a){}
        });
    }
    private static void installInsets(Activity a) {
        if(Build.VERSION.SDK_INT<35 || !a.getClass().getName().startsWith("com.binarysmith.webclipwidget."))return;
        // Floating widget menu keeps its native window geometry. Only fullscreen activity content is adjusted.
        if(a.getClass().getSimpleName().equals("PopupActivity"))return;
        try {
            View root=a.findViewById(android.R.id.content);
            if(root==null || adjusted.containsKey(root))return;
            adjusted.put(root,true);
            final int left=root.getPaddingLeft(),top=root.getPaddingTop(),right=root.getPaddingRight(),bottom=root.getPaddingBottom();
            // Use actual overlap rather than unconditional padding: framework/AppCompat may already place
            // the content below a system bar. Do not consume IME insets or replace existing listeners.
            root.getViewTreeObserver().addOnGlobalLayoutListener(()->{
                try {
                    WindowInsets w=root.getRootWindowInsets();if(w==null || root.getWidth()==0 || root.getHeight()==0)return;
                    Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                    Rect bounds=a.getWindowManager().getCurrentWindowMetrics().getBounds();
                    int[] xy=new int[2];root.getLocationOnScreen(xy);
                    int l=Math.max(left,Math.max(0,bounds.left+i.left-xy[0]));
                    int t=Math.max(top,Math.max(0,bounds.top+i.top-xy[1]));
                    int r=Math.max(right,Math.max(0,xy[0]+root.getWidth()-(bounds.right-i.right)));
                    int b=Math.max(bottom,Math.max(0,xy[1]+root.getHeight()-(bounds.bottom-i.bottom)));
                    if(l!=root.getPaddingLeft()||t!=root.getPaddingTop()||r!=root.getPaddingRight()||b!=root.getPaddingBottom())root.setPadding(l,t,r,b);
                } catch(RuntimeException e){Log.w(TAG,"Insets adjustment skipped: "+e.getClass().getSimpleName());}
            });
            root.requestLayout();
        } catch(RuntimeException e){Log.w(TAG,"Insets setup skipped: "+e.getClass().getSimpleName());}
    }

    /** Preserve legacy behavior for protected system broadcasts and old Android versions.
     * Only retry the documented missing-export-flags exception, with PRIVATE visibility.
     * Never retry permission failures or export a formerly unqualified receiver to other apps. */
    public static Intent registerReceiver(Context c,BroadcastReceiver receiver,IntentFilter filter) {
        if(Build.VERSION.SDK_INT<34 || c.getApplicationInfo().targetSdkVersion<34 || receiver==null)
            return c.registerReceiver(receiver,filter);
        try { return c.registerReceiver(receiver,filter); }
        catch(SecurityException e) {
            String message=e.getMessage();
            if(message==null || !message.contains("RECEIVER_EXPORTED") || !message.contains("RECEIVER_NOT_EXPORTED"))throw e;
            report("receiver_missing_export_flag retry=not_exported");
            return c.registerReceiver(receiver,filter,Context.RECEIVER_NOT_EXPORTED);
        }
    }

    public static void startUpdateService(Context c,Intent intent) {
        // Only called from UpdateService.tryWakeUp's existing API >=26 branch.
        try { c.startForegroundService(intent); report("update_service_start requested"); }
        catch(RuntimeException e){report("update_service_start failed="+e.getClass().getSimpleName());throw e;}
    }
    public static void startForeground(Service s,int id,Notification notification) {
        try { s.startForeground(id,notification);report("foreground_start service="+s.getClass().getSimpleName()); }
        catch(RuntimeException e){report("foreground_start failed="+e.getClass().getSimpleName());throw e;}
    }
    public static void startWorkForeground(Service s,int id,Notification notification,int type) {
        // Older WorkManager may pass type NONE; use the declared dataSync type for its own service.
        // Do not modify other types or other services. This helper is called only on API >=29.
        if(Build.VERSION.SDK_INT>=34 && type==0 && s.getClass().getName().equals("androidx.work.impl.foreground.SystemForegroundService"))type=1;
        try { s.startForeground(id,notification,type);report("work_foreground_start type="+type); }
        catch(RuntimeException e){report("work_foreground_start failed="+e.getClass().getSimpleName());throw e;}
    }

    /** Android 15 gives dataSync services a short grace period. Stop immediately and let the
     * existing onDestroy() cleanup cancel active work and release its wake lock. Do not restart here. */
    public static void onTimeout(Service s,int startId,int foregroundServiceType) {
        report("foreground_timeout service="+s.getClass().getSimpleName()+" type="+foregroundServiceType);
        try {s.stopForeground(true);} finally {s.stopSelf();}
    }
}
