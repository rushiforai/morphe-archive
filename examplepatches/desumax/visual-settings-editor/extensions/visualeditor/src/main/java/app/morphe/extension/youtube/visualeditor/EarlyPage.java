/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.MutableContextWrapper;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Display;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * The editor's page, loaded ahead while YouTube's own settings are open: Morphe's row is there, so the editor may be
 * next. Every script and style is fetched and compiled, and nothing is run: the scripts read the settings, the theme and
 * the screen as they start, so no part of the page can be out of date. Used once; the next one is made when YouTube's
 * settings rest again. It goes when they close, when memory runs short, and when the phone's own settings change (its
 * size was measured before). Without one the editor opens as it did. All on the main thread.
 */
final class EarlyPage {
    /** YouTube's settings count as resting once they have drawn nothing for REST_MS. */
    private static final long REST_MS = 300, LOOK_AGAIN_MS = 150;
    /** The page's entry, which runs it, and what stands in its place in a page that waits: its file is only fetched. */
    private static final String ENTRY = "<script type=\"module\" src=\"([^\"]+)\"></script>", HELD = "<link rel=\"modulepreload\" href=\"$1\" id=\"held\">";
    /** Runs a page that waits. The page's own load event has passed by then, and its scripts listen for one. */
    private static final String START = """
            (() => {
              const s = document.createElement("script");
              s.type = "module"; s.src = document.getElementById("held").href;
              s.onload = () => dispatchEvent(new Event("load"));
              document.body.append(s);
            })()""";

    private static boolean watching, looking;
    /** The page that waits now; null: none. */
    @Nullable private static EarlyPage waiting;
    /** YouTube's settings screen, while it is in front. */
    private static WeakReference<Activity> settings = new WeakReference<>(null);

    final WebView web;
    private final Bridge bridge = new Bridge();
    private boolean loaded, startOnceLoaded;
    /** The editor that took the page: what to do when the page breaks. */
    @Nullable private Runnable fail;

    /** From now on, looks out for YouTube's settings screen. */
    static void watch(Activity any) {
        if (watching) return;
        watching = true;
        any.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, @Nullable Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) {
                String name = a.getClass().getName();
                if (!name.startsWith("com.google.android.apps.youtube.app.") || !name.endsWith("SettingsActivity")) return;
                settings = new WeakReference<>(a);
                look();
            }
            @Override public void onActivityPaused(Activity a) { if (a == settings.get()) settings.clear(); }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            // (a destroyed screen can be the last visit's, told late: with the settings in front again the page stays)
            @Override public void onActivityDestroyed(Activity a) { if (waiting != null && settings.get() == null) drop(); }
        });
    }

    /** Makes a page soon if YouTube's settings are in front and none waits. */
    static void look() {
        if (looking) return;
        looking = true;
        Utils.runOnMainThreadDelayed(() -> {
            looking = false;
            Activity over = settings.get();
            if (over != null) makeOnceResting(over);
        }, LOOK_AGAIN_MS);
    }

    private static void makeOnceResting(Activity over) {
        try {
            // (EngineWarmup looks again once the engine runs: starting it here would hold up a scroll)
            // An editor under YouTube's settings (its Take me button opened them): Back returns to that one.
            if (waiting != null || WebEditorDialog.open > 0 || over.isFinishing() || !EngineWarmup.wanted() || !EngineWarmup.done()) return;
            // (a WebView keeps the pixel density of the display it was made for: with this context that is the phone's own)
            if (over.getWindowManager().getDefaultDisplay().getDisplayId() != Display.DEFAULT_DISPLAY) return;
            long drawn = over.getWindow().getDecorView().getDrawingTime(); // (0: not on screen yet)
            if (drawn == 0 || SystemClock.uptimeMillis() - drawn < REST_MS) {
                look();
                return;
            }
            if (VisualEditorEntry.webViewTooOld || !WebEditorDialog.available()) return;
            waiting = new EarlyPage(over);
            Utils.getContext().registerComponentCallbacks(CHANGES);
            waiting.web.loadUrl(WebEditorDialog.PAGE);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: its page was not loaded ahead (" + ex + ")");
            drop();
        }
    }

    private EarlyPage(Activity over) {
        // (the app's, not the activity's: this one closes with YouTube's settings or lies under the editor's own, which take puts in)
        web = WebEditorDialog.newPage(new MutableContextWrapper(over.getApplicationContext()), bridge, this::broke, this::loaded, true);
        // the size it will have in the editor, which its scripts read as they start, maybe before the window has measured it
        View decor = over.getWindow().getDecorView();
        Rect kept = WebEditorDialog.keptBars(over), bars = kept != null ? kept : WebEditorDialog.bars(decor.getRootWindowInsets());
        int w = decor.getWidth() - bars.left - bars.right, h = decor.getHeight() - bars.top - bars.bottom;
        web.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        web.layout(0, 0, w, h);
    }

    /**
     * The page that waits, for the editor opening over this activity; null: none. Not compared with the activity: Morphe's
     * has another language than YouTube's when Morphe's own language is set, and a page that has not run knows neither.
     */
    @Nullable
    static EarlyPage take(Activity activity) {
        EarlyPage page = waiting;
        if (page == null) return null;
        forget();
        ((MutableContextWrapper) page.web.getContext()).setBaseContext(activity);
        return page;
    }

    /** Runs the page for the editor that took it, as soon as it is loaded. */
    void start(WebEditorDialog.Bridge app, Runnable fail) {
        this.fail = fail;
        bridge.to = app;
        startOnceLoaded = true;
        if (loaded) web.evaluateJavascript(START, null);
    }

    private void loaded() {
        loaded = true;
        if (startOnceLoaded) web.evaluateJavascript(START, null);
    }

    private void broke() {
        if (fail != null) fail.run();
        else if (waiting == this) drop();
    }

    private static void forget() {
        if (waiting != null) Utils.getContext().unregisterComponentCallbacks(CHANGES);
        waiting = null;
    }

    private static void drop() {
        EarlyPage page = waiting;
        forget();
        if (page != null) page.web.destroy();
    }

    private static final ComponentCallbacks2 CHANGES = new ComponentCallbacks2() {
        @Override public void onTrimMemory(int level) { drop(); }
        @Override public void onLowMemory() { drop(); }
        @Override public void onConfigurationChanged(Configuration c) {
            drop();
            EarlyPage.look();
        }
    };

    /** A page file as it is sent to a page that waits. */
    static String held(String html) {
        return html.replaceFirst(ENTRY, HELD);
    }

    /**
     * The page's window.MorpheApp, which has to be there before the page loads, and so before there is an editor. Every
     * method of {@link WebEditorDialog.Bridge}, handed on to the editor that took the page (checks/58.js compares the two).
     */
    private static final class Bridge {
        /** Set before the page's scripts run. */
        private volatile WebEditorDialog.Bridge to;

        @JavascriptInterface public String state() { return to.state(); }
        @JavascriptInterface public void set(String key, String json) { to.set(key, json); }
        @JavascriptInterface public void overKeyboard(boolean on) { to.overKeyboard(on); }
        @JavascriptInterface public void setBulk(String key, String json) { to.setBulk(key, json); }
        @JavascriptInterface public void setBulkAll(String json) throws org.json.JSONException { to.setBulkAll(json); }
        @JavascriptInterface public void imported() { to.imported(); }
        @JavascriptInterface public void backdrop(String hex) { to.backdrop(hex); }
        @JavascriptInterface public String available() { return to.available(); }
        @JavascriptInterface public void menuLook(String look) { to.menuLook(look); }
        @JavascriptInterface public void entered() { to.entered(); }
        @JavascriptInterface public void ready() { to.ready(); }
        @JavascriptInterface public void close() { to.close(); }
        @JavascriptInterface public void action(String key) { to.action(key); }
        @JavascriptInterface public void ytSettings() { to.ytSettings(); }
        @JavascriptInterface public void captionSettings() { to.captionSettings(); }
        @JavascriptInterface public String debug() { return to.debug(); }
        @JavascriptInterface public String icon(String kind, String value) { return to.icon(kind, value); }
        @JavascriptInterface public void trace(String lines) { to.trace(lines); }
        @JavascriptInterface public void dialogButton(int id, int index, String inputsJson) { to.dialogButton(id, index, inputsJson); }
        @JavascriptInterface public void dialogCancel(int id) { to.dialogCancel(id); }
        @JavascriptInterface public void setConfirmed(String key, String json) { to.setConfirmed(key, json); }
        @JavascriptInterface public void fallback() { if (to != null) to.fallback(); else Utils.runOnMainThread(EarlyPage::drop); }
        @JavascriptInterface public void disableEditor() { to.disableEditor(); }
        @JavascriptInterface public void restart() { to.restart(); }
        @JavascriptInterface public String pending() { return to.pending(); }
        @JavascriptInterface public void savePending(String json) { to.savePending(json); }
        @JavascriptInterface public void resetPending() { to.resetPending(); }
        @JavascriptInterface public void haptic(String kind) { to.haptic(kind); }
        @JavascriptInterface public String power() { return to.power(); }
        @JavascriptInterface public void vibrate(int ms) { to.vibrate(ms); }
    }
}
