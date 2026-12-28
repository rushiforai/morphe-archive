package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** OEM folding-feature driven native layout selection. Never interrupts editing or media playback. */
final class FoldLayout {
    static final String KEY = "automaticFoldMode";
    private static final String MODE = "enableTabletHome2";
    private static final String HOME = "jp.syoboi.a2chMate.activity.HomeActivity";
    private static final String TABLET = "jp.syoboi.a2chMate.activity.TabletHomeActivity";
    private static final String THREAD = "jp.syoboi.a2chMate.activity.ResListActivity";
    private static final String BOARD = "jp.syoboi.a2chMate.activity.ThreadListActivity";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> ACTIVITIES = new WeakHashMap<>();
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean installed, switching;
    private static Uri pendingThread;
    private static Uri pendingBoard;
    private static int switchingTask;
    private static int transition;
    private static final Runnable CHECK = () -> evaluate(resumed.get());

    private FoldLayout() { }
    private static SharedPreferences nativePrefs(Context context) {
        return android.preference.PreferenceManager.getDefaultSharedPreferences(context);
    }
    private static boolean enabled() { return Haiagaru.automaticFoldMode(); }
    private static boolean browser(Activity a) {
        String name = a.getClass().getName();
        return HOME.equals(name) || TABLET.equals(name) || THREAD.equals(name) || BOARD.equals(name)
                || "jp.syoboi.a2chMate.activity.BoardActivity".equals(name);
    }
    private static void schedule() { MAIN.removeCallbacks(CHECK); MAIN.postDelayed(CHECK, 350); }

    static synchronized void install(Application app) {
        if (installed) return;
        installed = true;
        app.registerComponentCallbacks(new ComponentCallbacks() {
            @Override public void onConfigurationChanged(Configuration config) { schedule(); }
            @Override public void onLowMemory() { }
        });
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle state) {
                if (!browser(a)) return;
                View root = a.getWindow().getDecorView();
                ViewTreeObserver.OnGlobalLayoutListener listener = FoldLayout::schedule;
                ACTIVITIES.put(a, listener); root.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            }
            @Override public void onActivityResumed(Activity a) {
                resumed = new WeakReference<>(a);
                if (enabled() && browser(a)) FoldWindowTracker.start(a, FoldLayout::schedule);
                if (switching && a.getTaskId() == switchingTask
                        && (HOME.equals(a.getClass().getName()) || TABLET.equals(a.getClass().getName()))) {
                    switching = false;
                    Uri thread = pendingThread; pendingThread = null;
                    Uri board = pendingBoard; pendingBoard = null;
                    if (thread != null || board != null) MAIN.post(() -> {
                        if (!a.isFinishing() && !a.isDestroyed()) a.startActivity(new Intent(Intent.ACTION_VIEW, thread)
                                .setData(thread != null ? thread : board)
                                .setClassName(a.getPackageName(), thread != null ? THREAD : BOARD));
                    });
                }
                schedule();
            }
            @Override public void onActivityPaused(Activity a) {
                if (resumed.get() == a) resumed.clear();
                ReadingPosition.saveActivity(a);
            }
            @Override public void onActivityDestroyed(Activity a) {
                FoldWindowTracker.stop(a);
                ViewTreeObserver.OnGlobalLayoutListener listener = ACTIVITIES.remove(a);
                if (listener != null && a.getWindow().getDecorView().getViewTreeObserver().isAlive())
                    a.getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(listener);
                if (resumed.get() == a) resumed.clear();
            }
            @Override public void onActivityStarted(Activity a) {
                if (enabled() && browser(a)) FoldWindowTracker.start(a, FoldLayout::schedule);
            }
            @Override public void onActivityStopped(Activity a) { FoldWindowTracker.stop(a); }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) { }
        });
    }

    static void settingsChanged() {
        if (!enabled()) FoldWindowTracker.stopAll();
        else { Activity a = resumed.get(); if (a != null && browser(a)) FoldWindowTracker.start(a, FoldLayout::schedule); }
        schedule();
    }

    static boolean manualToggle(View view) {
        Activity a=NativeToolTabs.activity(view.getContext());
        if(a==null||!browser(a)||switching||a.isFinishing()||a.isDestroyed())return false;
        if(!a.hasWindowFocus()||a.getCurrentFocus() instanceof android.widget.EditText){android.widget.Toast.makeText(a,"入力を閉じてから表示モードを切り替えてください",android.widget.Toast.LENGTH_SHORT).show();return true;}
        FeatureSwitches.prefs(a).edit().putBoolean(KEY,false).apply();
        FoldWindowTracker.stopAll();
        change(a,!nativePrefs(a).getBoolean(MODE,false),view);return true;
    }
    private static void evaluate(Activity a) {
        if (!enabled() || switching || a == null || !browser(a) || a.isFinishing() || a.isDestroyed()) return;
        Boolean posture = FoldWindowTracker.tablet(a);
        if (posture == null) return;
        change(a,posture,null);
    }
    private static Uri visibleTabletTarget(Activity a, View gestureView){
        try {
            String version = a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionName;
            Object threadPage = NativeToolTabs.selectedPage(a, false);
            Object boardPage = NativeToolTabs.selectedPage(a, true);
            Uri thread = selectedAddress(threadPage, version);
            Uri board = selectedAddress(boardPage, version);
            if (gestureView != null && pageOwnsGesture(boardPage, version, gestureView)) return board;
            if (thread != null || board != null) return thread != null ? thread : board;
        } catch (Exception unavailable) {
            android.util.Log.w("HaiagaruFold", "Selected tab arguments unavailable", unavailable);
        }
        return visibleFragmentTarget(a);
    }

    private static Object pageField(Object page, String version, String old, String middle, String modern)
            throws ReflectiveOperationException {
        return page == null ? null : NativeFields.find(page.getClass(),
                version.contains("191") ? old : version.contains("226") ? middle : modern).get(page);
    }

    private static boolean pageOwnsGesture(Object page, String version, View gestureView) throws Exception {
        Object fragment = pageField(page, version, "c", "b", "d");
        if (fragment == null) return false;
        View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
        if (gestureView == root) return true;
        for (android.view.ViewParent parent = gestureView.getParent(); parent != null; parent = parent.getParent())
            if (parent == root) return true;
        return false;
    }

    private static Uri selectedAddress(Object page, String version) throws ReflectiveOperationException {
        Object type = pageField(page, version, "i", "o", "f");
        if (!(type instanceof Number)) return null;
        int kind = ((Number) type).intValue();
        if (kind != 1 && kind != 2) return null;
        Bundle args = (Bundle) pageField(page, version, "d", "f", "i");
        if (args == null) return null;
        String value = args.getString("_data");
        if (value == null && kind == 1 && args.get("bid") != null)
            value = "https://" + Uri.decode(args.get("bid").toString()) + "/";
        if (value == null) return null;
        Uri uri = Uri.parse(value);
        if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme())) || uri.getHost() == null)
            return null;
        if (kind == 1) {
            try { return Uri.parse(BoardAddress.parse(value).url); }
            catch (IllegalArgumentException invalid) { return null; }
        }
        return BoardUrlPicker.threadUrl(value) ? uri : null;
    }

    private static Uri visibleFragmentTarget(Activity a){
        try{
            Object manager=a.getClass().getMethod("getSupportFragmentManager").invoke(a);
            java.util.List<?> fragments=(java.util.List<?>)manager.getClass().getMethod("getFragments").invoke(manager);
            String version=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
            Uri board=null;
            for(Object f:fragments){
                if(f==null)continue;
                View root=(View)f.getClass().getMethod("getView").invoke(f);
                if(root==null||!root.isShown()||!Boolean.TRUE.equals(f.getClass().getMethod("isResumed").invoke(f)))continue;
                String name=f.getClass().getName();
                if(name.equals("o.pa")||name.equals("jp.syoboi.a2chMate.ui.reslist.ResListFragment")){
                    String url=NativeThreadContext.url(NativeThreadContext.board(f,version),version,1);
                    if(url!=null)return Uri.parse(url);
                }
                // Native board models are Parcelable BBSUrlInfo values. Read their
                // explicit URL, not an arbitrary last-opened board from the Activity.
                for(java.lang.reflect.Field field:NativeFields.all(f.getClass())){
                    if(!field.getType().getName().equals("jp.syoboi.a2chMate.client.BBSUrlInfo"))continue;
                    field.setAccessible(true);Object info=field.get(f);if(info==null)continue;
                    String text=info.toString();
                    if(text.matches("https?://[^/]+/[A-Za-z0-9_-]+/?"))board=Uri.parse(text);
                }
                android.os.Bundle args=(android.os.Bundle)f.getClass().getMethod("getArguments").invoke(f);
                if(args!=null&&(name.contains("ThreadList")||name.contains("Board")))for(String key:args.keySet()){
                    Object value=args.get(key);String text=value instanceof Uri||value instanceof String||value!=null&&value.getClass().getName().equals("jp.syoboi.a2chMate.client.BBSUrlInfo")?value.toString():null;
                    if(text!=null&&text.matches("https?://[^/]+/[A-Za-z0-9_-]+/?"))board=Uri.parse(text);
                }
            }
            return board;
        }catch(Exception error){android.util.Log.w("HaiagaruFold","Cannot resolve selected tablet page",error);return null;}
    }
    private static void change(Activity a,boolean desired,View gestureView) {
        boolean previous = nativePrefs(a).getBoolean(MODE, false);
        boolean tabletScreen = TABLET.equals(a.getClass().getName());
        boolean homeScreen = HOME.equals(a.getClass().getName());
        if (previous == desired && (!tabletScreen || desired) && (!homeScreen || !desired)) return;
        // Native reply and sign-in dialogs can share the browsing Activity.
        // Only defer/poll when a mode transition is actually needed.
        if (!a.hasWindowFocus() || a.getCurrentFocus() instanceof android.widget.EditText) {
            schedule(); return;
        }
        Uri thread = ReadingPosition.captureForLayout(a);
        if (thread == null && THREAD.equals(a.getClass().getName())) thread = a.getIntent().getData();
        Intent destination = new Intent().setClassName(a.getPackageName(), HOME);
        // Retain the active board when it is a standalone board list.
        Uri board = BOARD.equals(a.getClass().getName()) ? a.getIntent().getData() : null;
        if(tabletScreen){
            Uri visible=visibleTabletTarget(a,gestureView);
            if(visible!=null){if(BoardUrlPicker.threadUrl(visible.toString())){thread=visible;board=null;}else{board=visible;thread=null;}}
        }
        nativePrefs(a).edit().putBoolean(MODE, desired).apply();
        switching = true; switchingTask = a.getTaskId(); pendingThread = thread; pendingBoard = board;
        final int token = ++transition;
        ArrayList<Activity> obsolete = new ArrayList<>();
        for (Activity old : ACTIVITIES.keySet()) if (old != null && old.getTaskId() == a.getTaskId()) obsolete.add(old);
        // Keep the current task visible until its replacement Activity has been
        // launched. Finishing every Activity first lets Android briefly expose
        // the task's app-icon splash while switching tablet and phone layouts.
        try {
            for (Activity old : obsolete) ReadingPosition.saveActivity(old);
            boolean skipTransition = FastUiAnimations.enabled();
            android.os.Bundle options = skipTransition
                    ? ActivityOptions.makeCustomAnimation(a, 0, 0).toBundle() : null;
            if (!desired && (thread != null || board != null)) {
                // Put HOME below the restored page in the same launch. Waiting
                // for HOME's resume can lose the target when Android recreates the task.
                Uri target = thread != null ? thread : board;
                Intent reopen = new Intent(Intent.ACTION_VIEW, target)
                        .setClassName(a.getPackageName(), thread != null ? THREAD : BOARD);
                pendingThread = null;
                pendingBoard = null;
                if (options != null) a.startActivities(new Intent[]{destination, reopen}, options);
                else a.startActivities(new Intent[]{destination, reopen});
            } else {
                if (options != null) a.startActivity(destination, options);
                else a.startActivity(destination);
            }
            if (skipTransition) a.overridePendingTransition(0, 0);
            for (Activity old : obsolete) {
                old.finish();
                if (skipTransition) old.overridePendingTransition(0, 0);
            }
            MAIN.postDelayed(() -> {
                if (token != transition) return;
                switching = false; pendingThread = null; pendingBoard = null; schedule();
            }, 5000);
        } catch (RuntimeException error) {
            switching = false; pendingThread = null; pendingBoard = null;
            nativePrefs(a).edit().putBoolean(MODE, previous).apply();
            android.util.Log.w("HaiagaruFold", "Cannot change native layout", error);
        }
    }
}
