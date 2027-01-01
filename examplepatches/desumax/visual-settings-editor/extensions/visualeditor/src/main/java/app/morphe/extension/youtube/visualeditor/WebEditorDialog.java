/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Base64;
import android.view.HapticFeedbackConstants;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.FloatSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.LongSetting;
import app.morphe.extension.shared.settings.Setting;

/**
 * The editor as designed: the web preview itself (cards, pickers, sliders, tabs, search, live
 * animations), hosted in a WebView and connected to the real Morphe settings through a small
 * bridge, window.MorpheApp:
 *   state()        the live values of every Morphe setting, the YouTube version, and per setting
 *                  its live type, default, availability, title, summaries and list entries (meta)
 *                  and whether YouTube is dark (ytDark) and the phone's accent colour (accent)
 *   backdrop(hex)  the page's background colour, for the window behind it
 *   available()    the current availability of every setting (also pushed after each set)
 *   set(key, json) save one value through the Setting API (with Morphe's own confirmations)
 *   close()        leave the editor (and Morphe settings while the new design is on)
 *   disableEditor() turn the new design off and show the regular Morphe list
 *   restart()      restart YouTube to apply settings that need it
 *   vibrate(ms)    haptics for the demos
 *   haptic(kind)   the phone's own light system haptics under the finger: toggle, tick, snap, lock, lift
 * The pages are served from the editor's own extension (WebAssets) under a private https origin;
 * every other request is refused, so the editor never touches the network.
 */
@SuppressWarnings("deprecation")
final class WebEditorDialog extends Dialog {

    private static final String ORIGIN = "https://visual-editor.morphe.local/";
    static final String PAGE = ORIGIN + "index.html";

    private final Activity activity;
    /** Icons the page asked for (Bridge.icon), drawn once per app run. */
    private static final java.util.Map<String, String> ICON_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private final SettingsBridge bridge = new SettingsBridge();
    private final WebView web;
    /** Live titles, entries, defaults and availability, read on the main thread while the page loads (metaRead: they are there). */
    private JSONObject meta = new JSONObject();
    private final java.util.concurrent.CountDownLatch metaRead = new java.util.concurrent.CountDownLatch(1);
    /** The settings screen to open at, by Morphe's key; null: the main menu. */
    @Nullable private final String screen;
    /**
     * The settings this visit's rows edit (from meta, action rows left out). Only these values go
     * to the page and only these may be saved: Morphe keeps many settings loaded that have no row
     * (deprecated ones it migrates, tokens, internal state), and those stay out of the editor.
     */
    private final java.util.Set<String> editable = new java.util.HashSet<>();
    /** The settings Morphe's caption editor writes (CaptionAppearanceEditor; catalogue captionEditor). */
    static final java.util.regex.Pattern CAPTION_EDITOR_KEY = java.util.regex.Pattern.compile(
            "morphe_(caption_(scale|width_native_percent|width_mode|position|style_profile)"
                    + "|bilingual_(caption_(scale|width|width_mode|position|style_profile|independent|gap)"
                    + "|secondary_caption_(style|scale)|primary_below)"
                    + "|use_android_caption_style|override_publisher_caption_styles)");
    /** Settings Morphe shows only in the dialog one of its rows opens (web/js/core.js rowless): the row, then its settings. */
    private static final String[][] IN_ROWS_DIALOG = {
            {"morphe_series_tracker_completion", "morphe_series_tracker_completion_percent", "morphe_series_tracker_completion_seconds"},
            {"morphe_caption_translation_menu", "morphe_caption_favorites", "morphe_caption_show_recent_languages",
                    "morphe_auto_translate_additional_languages"},
    };
    private final long openedAt = SystemClock.uptimeMillis();
    /** The settings list behind the editor, hidden until the editor closes so it never flashes. */
    @Nullable private View hiddenList;
    private boolean revealed;
    private boolean presentationPending;
    /** A Morphe row ran (Import / Export, say): its dialog may change values behind the editor. */
    private boolean actionRan;
    /**
     * Every Morphe setting's value just before a Morphe row ran, so what its dialog changed (an
     * import replaces everything) can be told apart from edits made in the editor.
     */
    @Nullable private java.util.Map<String, String> beforeAction;
    /** The last row that ran was Morphe's Import / Export. */
    private boolean importRan;
    /** The editor's whole screen (dark background and page): invisible until the page is ready. */
    private final FrameLayout root;
    /** The keyboard is sliding in or out; and it is on its way up with the page still at its full height. */
    private boolean keyboardMoving, keyboardRising;
    private boolean overKeyboard; // what is typed in keeps itself above the keyboard (Bridge.overKeyboard)
    /** Morphe's own simple dialogs (a row's "reset?", a text to enter), shown by the page in its design. */
    private final NativeDialogMirror mirror;
    /**
     * YouTube is dark right now (its own Appearance setting, or the phone's when YouTube follows it).
     * Every design of the page follows it, so the page is told (state().ytDark).
     */
    private final boolean ytDark;
    /** The page's background colour, which the window behind it takes (the page sends it, MorpheApp.backdrop). */
    private volatile int backdrop;

    WebEditorDialog(Activity activity, @Nullable String screen) {
        super(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        EngineWarmup.opened = true;
        this.activity = activity;
        this.screen = screen;
        ytDark = isYouTubeDark(activity);
        backdrop = themeBackground(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        barsHeld = keptBars(activity);
        if (barsHeld == null && Build.VERSION.SDK_INT >= 30) { // the first visit: what the screen itself has now
            WindowInsets now = activity.getWindowManager().getCurrentWindowMetrics().getWindowInsets();
            if (statusBarHidden()) now = new WindowInsets.Builder(now).setInsets(WindowInsets.Type.statusBars(), android.graphics.Insets.NONE).build();
            if (!now.isVisible(WindowInsets.Type.ime())) barsHeld = bars(now);
        }
        root = new FrameLayout(activity);
        root.setBackgroundColor(backdrop);
        // Until the page has drawn, the editor shows nothing at all: YouTube's settings stay on
        // screen (no black gap), then the editor comes in as one motion (reveal). The window is
        // what is hidden (its alpha, below), not this view: a view at alpha 0 is never drawn, so the
        // WebView drew nothing until the reveal and showed a dark empty frame for up to 110 ms first
        // (a black flash on entering, filmed in every light run). Hidden this way the
        // WebView keeps drawing out of sight and the reveal shows its finished frame.
        // Keep the editor inside the status bar and navigation bar (edge-to-edge is enforced on
        // new Android versions, which drew test 1 under the status bar).
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Rect bars = barsHeld != null ? barsHeld : bars(insets);
            int bottom = bars.bottom;
            // Android reports the keyboard's full height as it starts to rise. The page keeps its height until the
            // keyboard stands: ended at once, it left an empty block of background where the keyboard was still to come.
            // The page is told, so what is being typed in moves up at once. A keyboard going away gives its room back at once.
            int now = v.getPaddingBottom(), rising = keyboardMoving || overKeyboard ? Math.max(0, bottom - now) : 0;
            if (rising > 0 || (keyboardRising && bottom == now)) {
                js("window.morpheKeyboard && morpheKeyboard(" + Math.round(rising / v.getResources().getDisplayMetrics().density) + ")");
            }
            keyboardRising = rising > 0;
            v.setPadding(bars.left, bars.top, bars.right, keyboardRising ? now : bottom);
            // (the WebView would pan the page away from a keyboard that lies over it)
            return overKeyboard && keyboardRising && Build.VERSION.SDK_INT >= 30
                    ? new WindowInsets.Builder(insets).setInsets(WindowInsets.Type.ime(), android.graphics.Insets.NONE).build() : insets;
        });
        if (Build.VERSION.SDK_INT >= 30) {
            root.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(WindowInsetsAnimation.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
                @Override
                public void onPrepare(WindowInsetsAnimation animation) {
                    if ((animation.getTypeMask() & WindowInsets.Type.ime()) == 0) return;
                    keyboardMoving = true;
                    barsHeld = null; // (search tapped at once: the keyboard's room counts)
                }

                @Override
                public WindowInsets onProgress(WindowInsets insets, java.util.List<WindowInsetsAnimation> running) {
                    return insets;
                }

                @Override
                public void onEnd(WindowInsetsAnimation animation) {
                    if ((animation.getTypeMask() & WindowInsets.Type.ime()) == 0) return;
                    keyboardMoving = false;
                    root.requestApplyInsets();
                }
            });
        }

        // The page comes in once it has drawn its first screen (MorpheApp.ready), so the WebView's
        // loading frames never show (the whole root is invisible until then).
        EarlyPage early = EarlyPage.take(activity);
        web = early != null ? early.web : newPage(activity, new Bridge(), this::fail, null, false);
        web.setBackgroundColor(backdrop);
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        mirror = new NativeDialogMirror(activity, new NativeDialogMirror.Page() {
            @Override
            public void show(int id, String json) {
                if (destroyed) {
                    WebEditorDialog.this.mirror.shown(id, false);
                    return;
                }
                // The page answers true once it draws the dialog; anything else (an older page, an error)
                // and the dialog stays as Morphe shows it.
                web.evaluateJavascript("(function(){try{return !!(window.morpheNativeDialog&&morpheNativeDialog(" + json + "))}catch(e){return false}})()",
                        v -> WebEditorDialog.this.mirror.shown(id, "true".equals(v)));
            }

            @Override
            public void closed(int id) {
                js("window.morpheNativeDialogClosed && morpheNativeDialogClosed(" + id + ")");
                // The editor's window kept the focus while the dialog was mirrored, so nothing else tells
                // the page that the row's dialog is done: note what it changed and reload the values.
                if (actionRan) {
                    afterAction();
                    js("window.morpheReloadValues && morpheReloadValues()");
                }
            }
        });

        Window w = getWindow();
        if (w != null) {
            mirror.setOwnRoot(w.getDecorView());
            // Transparent and undimmed while loading, so the settings list shows through; dark
            // once the editor is in (reveal), so nothing behind it can show through later.
            w.setBackgroundDrawable(new ColorDrawable(0));
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setStatusBarColor(0); // YouTube's bars show through too until the reveal
            w.setNavigationBarColor(0);
            w.setWindowAnimations(0); // appears at once over the settings list, no pop-in
            // Always a see-through surface: the window turns opaque once the editor is in (reveal), and a format
            // change from see-through to opaque makes the window manager build a new surface, a long frame
            // right at the end of the editor's growth (phone rounds entry2 and entry3: 78 to 100 ms each time)
            w.setFormat(android.graphics.PixelFormat.TRANSLUCENT);
            // drawn but out of sight until the page has drawn its first screen (reveal)
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.alpha = 0f;
            w.setAttributes(lp);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
            if (Build.VERSION.SDK_INT >= 30) {
                w.setDecorFitsSystemWindows(false);
                if (w.getInsetsController() != null) {
                    // dark icons on a light YouTube, light icons on a dark one
                    int lightBars = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    w.getInsetsController().setSystemBarsAppearance(ytDark ? 0 : lightBars, lightBars);
                }
            }
        }
        hideStatusBar();
        if (early != null) early.start(new Bridge(), this::fail);
        else web.loadUrl(PAGE); // (loads beside the reading below: the page asks for the settings once its scripts are there)
        try {
            JSONObject m = LiveSettings.meta();
            for (java.util.Iterator<String> it = m.keys(); it.hasNext(); ) {
                String k = it.next();
                JSONObject row = m.optJSONObject(k);
                if (row != null && !"action".equals(row.optString("type"))) editable.add(k);
            }
            // SponsorBlock draws its category rows in code (no row of their own): while its screen
            // is in this build, its settings are editable too, its private user id excepted.
            if (editable.contains("morphe_sb_enabled")) {
                for (Setting<?> setting : Setting.allLoadedSettings()) {
                    if (setting.key.startsWith("morphe_sb_") && !setting.key.contains("private_user_id")) editable.add(setting.key);
                }
            }
            // Settings menu filter: the editor draws its picker itself (list.js menuFilterDialog), from the items
            // Morphe found on YouTube's settings screen, and saves the hidden ones the way Morphe's picker does.
            if (m.has("morphe_settings_menu_filter")) {
                editable.add("morphe_settings_menu_filter_strings");
                editable.add("morphe_settings_menu_filter_discovered");
            }
            // Customize captions: the editor draws Morphe's caption editor itself (list-captions.js) and saves the settings
            // Morphe's CaptionAppearanceEditor saves (size, width, position, styles, bilingual layout), which have no rows.
            if (m.has("morphe_caption_appearance_editor")) {
                for (Setting<?> setting : Setting.allLoadedSettings()) {
                    if (CAPTION_EDITOR_KEY.matcher(setting.key).matches()) editable.add(setting.key);
                }
            }
            // Theme colors: Morphe's own dialog picks them, they have no rows. The preview and the editor's own colours follow them.
            if (m.has("morphe_theme_colors")) {
                for (Setting<?> setting : Setting.allLoadedSettings()) {
                    if (setting.key.startsWith("morphe_theme_color_")) editable.add(setting.key);
                }
            }
            // Navigation and Toolbar buttons order: the editor draws its own dialog (list.js orderDialog) from the
            // buttons Morphe saw in the bar, with the ids and labels the phone has.
            for (String order : new String[]{"morphe_navigation_buttons_order", "morphe_toolbar_buttons_order"}) {
                if (m.has(order)) editable.add(order.replace("_order", "_discovered"));
            }
            for (String[] row : IN_ROWS_DIALOG) {
                if (m.has(row[0])) editable.addAll(java.util.Arrays.asList(row).subList(1, row.length));
            }
            meta = m; // not changed after this; state() hands it to the page as it is
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: live settings unavailable", ex);
        } finally {
            metaRead.countDown();
        }
        web.postDelayed(this::reveal, 2500); // in case the page never reports ready
        open++;
    }

    /**
     * The WebView of the editor's page, not loading yet. fail: the page can't be shown; loaded: it has all its files;
     * waits: nothing of it runs until it is told to ({@link EarlyPage}).
     */
    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface", "JavascriptInterface"})
    static WebView newPage(Context context, Object app, Runnable fail, @Nullable Runnable loaded, boolean waits) {
        // Remote debugging only on the Android emulator (ro.kernel.qemu), never on a phone: the
        // development loop drives and screenshots the editor through Chrome DevTools.
        // On a phone only in a debug run, switched on from a computer for this boot:
        //   adb shell setprop debug.morphe.ve 1
        // The page then also records every frame (window.__trace, app-pre.js) and logs it (trace below).
        if (isEmulator() || debugRun()) WebView.setWebContentsDebuggingEnabled(true);
        WebView web = new WebView(context);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setTextZoom(100);
        // Android's WebView draws no text smaller than 8 px by default; the editor's small story phones use 6 to 7.5 px
        // text, which then came out wider on the phone than in the preview and wrapped ("Search settings" in Show
        // settings search history). With no minimum the phone draws exactly what the preview draws.
        s.setMinimumFontSize(1);
        s.setMinimumLogicalFontSize(1);
        web.addJavascriptInterface(app, "MorpheApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return serve(request.getUrl().toString(), waits);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !request.getUrl().toString().startsWith(ORIGIN); // no navigation away
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (loaded != null) loaded.run();
            }

            // The page itself could not load: back to the regular list, saying why.
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, android.webkit.WebResourceError error) {
                if (request != null && request.isForMainFrame()) fail.run();
            }

            // The WebView's renderer crashed or was killed: same, and YouTube keeps running.
            @Override
            public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                fail.run();
                return true;
            }
        });
        return web;
    }

    /** What the status bar, the navigation bar, a cutout and the keyboard cover, on each side. */
    static Rect bars(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            return new Rect(i.left, i.top, i.right, i.bottom);
        }
        return new Rect(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
    }

    @Override
    public void show() {
        activity.getApplication().registerActivityLifecycleCallbacks(life); // (here, not in the constructor: only a finished editor is closed by it)
        super.show();
        // the settings screen hidden before its first frame (VisualEditorEntry.preHide) is now the
        // editor's to show again when it closes (taken only once the editor is up, so a failed start
        // leaves it to VisualEditorEntry, which shows it again)
        View pre = VisualEditorEntry.takePreHidden();
        if (pre != null && hiddenList == null) hiddenList = pre;
        else if (pre != null) pre.setVisibility(View.VISIBLE);
        registerPredictiveBack();
    }

    /** Hides the settings list behind the editor once the editor covers it, so it never flashes. */
    private void hideList() {
        try {
            View list = activity.findViewById(android.R.id.content);
            if (list != null && list.getVisibility() == View.VISIBLE) {
                list.setVisibility(View.INVISIBLE);
                hiddenList = list;
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * The page says its first screen is laid out: the window shows once the WebView has that screen on its
     * next frame (its visual state callback), so the first frame seen is the finished one. A WebView that
     * never answers is shown after REVEAL_WAIT_MS anyway.
     */
    private void revealOnceDrawn() {
        if (revealed || destroyed) return;
        try {
            web.postVisualStateCallback(1, new WebView.VisualStateCallback() {
                @Override
                public void onComplete(long requestId) {
                    afterPresented(WebEditorDialog.this::reveal);
                }
            });
        } catch (Throwable ex) {
            afterPresented(this::reveal);
            return;
        }
        root.postDelayed(() -> afterPresented(this::reveal), REVEAL_WAIT_MS);
    }

    /**
     * Runs once the window's next frame has been handed to the screen, plus one more frame. The WebView having the
     * page's screen only means its NEXT frame shows it; the window's alpha goes through the window manager on its
     * own clock, so showing the window right away could show the frame before (phone round entry2: 3 of 10 light
     * runs still showed a dark undrawn frame for 34 to 56 ms, each when the page was ready early).
     */
    private void afterPresented(Runnable then) {
        // The visual state callback and its timeout race. Only the first should drive hidden redraws.
        if (presentationPending || revealed || destroyed) return;
        presentationPending = true;
        // the first editor since YouTube started (a cold WebView) draws more frames out of sight: entry4 filmed its
        // one remaining undrawn frame there
        // (over the empty screen an undrawn frame is not seen: it has the same colour)
        afterPresented(then, !MenuPicture.shown() ? 1 : coldStart ? PRESENTED_FRAMES_COLD : PRESENTED_FRAMES);
    }

    private void afterPresented(Runnable then, int frames) {
        if (destroyed) return;
        if (frames <= 0) {
            // never sooner than MIN_HIDDEN_MS after the editor was made: the WebView's first frames out of sight
            // can still be undrawn (phone round entry3: 1 dark frame, only in the 2 runs that were ready earliest)
            long wait = openedAt + MIN_HIDDEN_MS - SystemClock.uptimeMillis();
            Runnable last = () -> android.view.Choreographer.getInstance().postFrameCallback(t -> then.run());
            if (wait > 0) root.postDelayed(last, wait);
            else last.run();
            return;
        }
        // (the commit callback's thread is not promised: back to the main thread first)
        Runnable next = () -> root.post(() -> afterPresented(then, frames - 1));
        try {
            Window w = getWindow();
            if (Build.VERSION.SDK_INT >= 29 && w != null && w.getDecorView().isHardwareAccelerated()) {
                w.getDecorView().getViewTreeObserver().registerFrameCommitCallback(next);
                w.getDecorView().invalidate(); // a frame to commit, also when nothing else draws
                return;
            }
        } catch (Throwable ignored) {
        }
        android.view.Choreographer.getInstance().postFrameCallback(t -> next.run());
    }

    /** Frames the window draws out of sight after the WebView has the page's screen, before it shows. */
    private static final int PRESENTED_FRAMES = 3, PRESENTED_FRAMES_COLD = 6;
    /** No editor has shown in this process yet. */
    private static boolean firstInProcess = true;
    private final boolean coldStart = firstInProcess;
    /** The editor stays out of sight at least this long after it was made (its ready time was 114 to 275 ms on the phone). */
    private static final long MIN_HIDDEN_MS = 150;

    /** How long the reveal waits for the WebView's drawn frame at most (about 10 frames). */
    private static final long REVEAL_WAIT_MS = 160;

    private void reveal() {
        if (revealed || destroyed) return;
        revealed = true;
        firstInProcess = false;
        android.util.Log.i("MorpheVisualEditor", "ready after " + (SystemClock.uptimeMillis() - openedAt) + " ms");
        // the fade and lift of the whole WebView here hitched. The window is shown at once
        // (the page is drawn but out of sight) and the page grows itself in on its compositor: the
        // leave motion played backwards (app-post.js morpheEnter, Android's 450 ms screen timing). Then the window turns dark
        // and the list hides, as before.
        root.setTranslationY(0f);
        Window win = getWindow();
        if (win != null) {
            WindowManager.LayoutParams lp = win.getAttributes();
            lp.alpha = 1f;
            win.setAttributes(lp);
        }
        web.evaluateJavascript("window.morpheEnter && window.morpheEnter()", null);
        if (MenuPicture.shown()) {
            MenuPicture.passTap(web);
            root.postDelayed(() -> {
                if (!destroyed) MenuPicture.takeOff(backdrop); // (closed since: the next opening may wear one already)
            }, PICTURE_OFF_MS); // (under the editor by then: two windows, two clocks)
        }
        // The page tells when its motion has ended (Bridge.entered); this timer is the fallback, whichever comes first runs.
        root.postDelayed(this::settleAfterEnter, ENTER_MS + 30);
        root.postDelayed(this::letBarsGo, BARS_HOLD_MS);
    }

    /**
     * The bars' room of the last visit (keptBars), used until the opening is over; null: the room Android tells. The menu
     * fits its cards to the page's height, so a room that changes while the editor opens moves the whole menu up and down
     * again: a phone that hides its gesture bar can still tell a new window of the bar first, and one whose status bar is
     * higher than its cutout moves everything while that bar is missing.
     */
    @Nullable private Rect barsHeld;
    private static final long BARS_HOLD_MS = 1200;
    private static final String HIDE_STATUS_BAR = "app.morphe.extension.youtube.patches.HideStatusBarPatch";

    /** Morphe's "Hide status bar" is on since YouTube started. Read by name: older Morphe versions have no such patch. */
    static boolean statusBarHidden() {
        try {
            java.lang.reflect.Field on = Class.forName(HIDE_STATUS_BAR).getDeclaredField("HIDE_STATUS_BAR");
            on.setAccessible(true);
            return on.getBoolean(null);
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * Like Morphe's own settings pages: every window asks for its bars anew, so without this the status bar YouTube
     * hides came back as the editor opened, and went again as it closed (Max's phone, Dec 30).
     */
    private void hideStatusBar() {
        Window w = getWindow();
        if (w == null || !statusBarHidden()) return;
        // Morphe's call only counts once the window is laid out, and until then the bar was back (filmed: for 1.2 s). The
        // flag counts from the moment the window is there. Up to Android 14 a window without the bar would end below the camera.
        w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
            w.setAttributes(lp);
        }
        try {
            Class.forName(HIDE_STATUS_BAR).getMethod("hideStatusBar", android.app.Dialog.class).invoke(null, this);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: the status bar stays (" + ex + ")");
        }
    }

    private static final String BARS = "menu_bars";

    @Nullable
    static Rect keptBars(Activity activity) {
        String kept = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(BARS + MenuPicture.screen(activity), null);
        return kept == null ? null : Rect.unflattenFromString(kept);
    }

    /** The opening is over: the bars' room follows Android again, and is kept for the next opening. */
    private void letBarsGo() {
        if (destroyed) return;
        Rect held = barsHeld;
        barsHeld = null;
        root.requestApplyInsets();
        WindowInsets now = root.getRootWindowInsets();
        // (not with a keyboard up, which counts as a bar)
        if (now == null || Build.VERSION.SDK_INT >= 30 && now.isVisible(WindowInsets.Type.ime())) return;
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(BARS + MenuPicture.screen(activity), bars(now).flattenToString()).apply();
        if (held == null || held.equals(bars(now))) return;
        MenuPicture.drop(activity); // a picture made meanwhile has the menu at another height
        long touched = touchedAt;
        root.postDelayed(() -> {
            if (!destroyed) keepPicture(touched);
        }, 400); // (the menu has fitted its cards to the new room)
    }

    /** What the page last told of the resting menu; "": it is not at rest. */
    private String lookTold = "";

    /**
     * The room around the page counts as part of the look: the first visit guessed 103 px at the top, Android then gave 120,
     * and the picture of that first moment stayed for good, so the menu dropped by 17 px at every opening (filmed on Max's phone, Dec 30).
     */
    private void keepPicture(long touched) {
        String room = root.getPaddingLeft() + " " + root.getPaddingTop() + " " + root.getPaddingRight() + " " + root.getPaddingBottom();
        MenuPicture.take(activity, getWindow(), lookTold.isEmpty() ? "" : lookTold + "|" + room, () -> touchedAt == touched);
    }

    private static final long PICTURE_OFF_MS = 300;
    private boolean enterSettled;
    /** When a finger last touched the editor. */
    private volatile long touchedAt;
    /** This touch began on the menu's picture. */
    private boolean onPicture;

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        touchedAt = e.getEventTime();
        // on the menu's picture, seen through this window: the page gets the tap once it is in, so that a
        // card never opens out of sight
        if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) onPicture = !revealed && MenuPicture.shown();
        if (!onPicture) return super.dispatchTouchEvent(e);
        MenuPicture.touch(root, e);
        if (revealed) MenuPicture.passTap(web);
        return true;
    }

    private void settleAfterEnter() {
        if (destroyed || !revealed || enterSettled) return;
        enterSettled = true;
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(backdrop));
            w.setStatusBarColor(backdrop);
            w.setNavigationBarColor(backdrop);
        }
        hideList();
    }

    /** Length of the page's own entering motion: the same number as --enter-ms in web/css/base.css (app-post.js MOVE_MS reads it; Java cannot). */
    private static final long ENTER_MS = 450;

    // ------------------------------------------------------------------ files

    @Nullable
    private static WebResourceResponse serve(String url, boolean waits) {
        if (!url.startsWith(ORIGIN)) {
            // No network from inside YouTube's settings.
            return new WebResourceResponse("text/plain", "utf-8", 403, "Blocked", null, new ByteArrayInputStream(new byte[0]));
        }
        String path = url.substring(ORIGIN.length());
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        if (path.isEmpty()) path = "index.html";
        String[] parts = WebAssets.FILES.get(path);
        if (parts == null) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not found", null, new ByteArrayInputStream(new byte[0]));
        }
        try {
            byte[] file = unpack(parts);
            if (waits && path.equals("index.html")) file = EarlyPage.held(new String(file, "UTF-8")).getBytes("UTF-8");
            return new WebResourceResponse(mime(path), "utf-8", new ByteArrayInputStream(file));
        } catch (Exception ex) {
            Logger.printException(() -> "Visual editor: could not unpack " + url, ex);
            return null;
        }
    }

    private static byte[] unpack(String[] parts) throws java.io.IOException {
        StringBuilder b = new StringBuilder();
        for (String p : parts) b.append(p);
        byte[] gz = Base64.decode(b.toString(), Base64.DEFAULT);
        try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(gz))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(gz.length * 4);
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    private static String mime(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------------ bridge

    /** Called from the page's JavaScript thread: anything touching views goes to the main thread. */
    final class Bridge {
        /**
         * Live values, YouTube version and metadata. A setting whose value can't be read is left
         * out (the page then hides it); if nothing can be read, returns "" and the page goes back
         * to Morphe's regular list instead of showing an editor that could not save anything.
         */
        @JavascriptInterface
        public String state() {
            try {
                metaRead.await();
                JSONObject values = new JSONObject();
                // (a copy: this runs on the bridge's thread, and Morphe sorts and adds to its list on the main one)
                for (Setting<?> s : new java.util.ArrayList<>(Setting.allLoadedSettings())) {
                    if (!editable.contains(s.key)) continue;
                    try {
                        Object v = s.get();
                        if (v instanceof Enum<?> e) values.put(s.key, e.name());
                        else if (v instanceof Boolean || v instanceof Number) values.put(s.key, v);
                        else values.put(s.key, String.valueOf(v));
                    } catch (Exception ex) {
                        Logger.printException(() -> "Visual editor: could not read " + s.key, ex);
                    }
                }
                if (values.length() == 0) return "";
                JSONObject out = new JSONObject();
                out.put("values", values);
                out.put("version", appVersion(activity));
                out.put("meta", meta);
                out.put("summaries", LiveSettings.actionSummaries());
                out.put("confirmTitle", confirmTitle());
                out.put("ytDark", ytDark);
                // the colour behind everything, which the page wears from its first paint (app-pre.js)
                out.put("backdrop", String.format("#%06x", backdrop & 0xFFFFFF));
                // the menu's picture is on the screen already: the page comes in under it, without a motion
                out.put("picture", MenuPicture.shown());
                String accent = systemAccent(activity);
                if (accent != null) out.put("accent", accent);
                JSONObject device = deviceInfo(activity);
                if (device != null) out.put("device", device);
                out.put("captions", captionFacts());
                if (screen != null) out.put("screen", screen);
                return out.toString();
            } catch (Exception ex) {
                Logger.printException(() -> "Visual editor: state failed", ex);
                return "";
            }
        }

        @JavascriptInterface
        public void set(String key, String json) {
            Utils.runOnMainThread(() -> {
                Setting<?> s = editable.contains(key) ? Setting.getSettingFromPath(key) : null;
                if (s == null) return;
                String value = fromJson(s, json);
                if (value == null) {
                    sendBack(s);
                    return;
                }
                // turned on by Morphe's own row, which asks first, or says why it can't (incognito): off here until it is
                if (Boolean.TRUE.toString().equals(value) && !value.equals(String.valueOf(s.get())) && LiveSettings.runsItself(key)) {
                    sendBack(s);
                    action(key);
                    return;
                }
                bridge.save(activity, key, value, () -> saved(s, value));
            });
        }

        /**
         * A text box in a pop-up took the keyboard: the page keeps its height under it until the next text box in the
         * list. Ending the page at the keyboard and giving the room back drew everything again just as the pop-up
         * landed, and again while it was closing.
         */
        @JavascriptInterface
        public void overKeyboard(boolean on) {
            Utils.runOnMainThread(() -> { overKeyboard = on; root.requestApplyInsets(); });
        }

        /** One of many values the page changes together: a reset, an undo or an import ({@link SettingsBridge#saveBulk}). */
        @JavascriptInterface
        public void setBulk(String key, String json) {
            Utils.runOnMainThread(() -> {
                Setting<?> s = editable.contains(key) ? Setting.getSettingFromPath(key) : null;
                if (s == null) return;
                String value = fromJson(s, json);
                if (value == null) {
                    sendBack(s);
                    return;
                }
                bridge.saveBulk(key, value, () -> saved(s, value));
            });
        }

        /**
         * All values of such a change, {key: value}, saved with one write of Morphe's settings file ({@link
         * SettingsBridge#saveAll}). One piece of work on the main thread, like every call that leaves or restarts
         * (close, restart, savePending, resetPending): one of those sent after this runs after it.
         */
        @JavascriptInterface
        public void setBulkAll(String json) throws org.json.JSONException {
            JSONObject all = new JSONObject(json);
            Utils.runOnMainThread(() -> {
                java.util.Map<Setting<?>, String> values = new java.util.LinkedHashMap<>();
                java.util.List<Setting<?>> unusable = new java.util.ArrayList<>();
                for (java.util.Iterator<String> it = all.keys(); it.hasNext(); ) {
                    String key = it.next();
                    Setting<?> s = editable.contains(key) ? Setting.getSettingFromPath(key) : null;
                    if (s == null) continue;
                    String value = fromJson(s, all.opt(key));
                    if (value == null) unusable.add(s);
                    else values.put(s, value);
                }
                SettingsBridge.saveAll(values);
                sendBack(unusable);
                saved(values);
            });
        }

        /**
         * The page applied an Import text (setBulkAll): what Morphe does at the end of its own import follows. Its
         * callbacks load the SponsorBlock categories again, and turn an imported Yandex voice or proxy server off
         * until the user agrees to it.
         */
        @JavascriptInterface
        public void imported() {
            Utils.runOnMainThread(() -> {
                java.util.Map<String, String> before = snapshot();
                mirror.mark();
                try {
                    java.lang.reflect.Field f = Setting.class.getDeclaredField("importExportCallbacks");
                    f.setAccessible(true);
                    for (Object callback : new java.util.ArrayList<>((java.util.List<?>) f.get(null))) {
                        ((Setting.ImportExportCallback) callback).settingsImported(activity);
                    }
                } catch (Throwable ex) {
                    Logger.printException(() -> "Visual editor: Morphe's work after an import failed", ex);
                }
                actionRan = true;
                if (beforeAction == null) beforeAction = before;
                mirror.scanSoon();
                afterAction();
                js("window.morpheReloadValues && morpheReloadValues()");
            });
        }

        private void saved(Setting<?> s, String value) {
            saved(java.util.Collections.singletonMap(s, value));
        }

        /** After the page's change was saved, or refused: the page hears what Morphe kept. */
        private void saved(java.util.Map<Setting<?>, String> values) {
            java.util.List<Setting<?>> other = new java.util.ArrayList<>();
            boolean captions = false, liquidGlass = false;
            for (java.util.Map.Entry<Setting<?>, String> e : values.entrySet()) {
                Setting<?> s = e.getKey();
                // (a change made here is no change of a Morphe row: afterAction counted one put back as pending again)
                if (beforeAction != null) beforeAction.put(s.key, String.valueOf(s.get()));
                if (!e.getValue().equals(String.valueOf(asJsonValue(s)))) other.add(s);
                captions |= CAPTION_EDITOR_KEY.matcher(s.key).matches();
                liquidGlass |= s.key.startsWith("morphe_liquid_glass");
            }
            sendBack(other);
            if (captions) captionsChanged();
            if (liquidGlass) liquidGlassChanged();
            pushAvailability();
        }

        /**
         * Morphe keeps its own copy of the Liquid glass settings and writes that copy back when its pop-up
         * saves: it reads them again now, and the glass on screen follows, as after a change in the pop-up.
         */
        private void liquidGlassChanged() {
            try {
                Class<?> c = Class.forName("app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings");
                java.lang.reflect.Method load = c.getDeclaredMethod("load");
                load.setAccessible(true);
                load.invoke(null);
                java.lang.reflect.Method changed = c.getDeclaredMethod("notifyChanged");
                changed.setAccessible(true);
                changed.invoke(null);
            } catch (Throwable ignored) {
                // a Morphe that names them otherwise: the change shows after YouTube restarts
            }
        }

        /** The caption look changed: the captions on screen take it at once, as after Morphe's own editor closes. */
        private void captionsChanged() {
            try {
                Class.forName("app.morphe.extension.youtube.patches.captions.CaptionViewportPatch")
                        .getMethod("onAppearanceChanged").invoke(null);
            } catch (Throwable ignored) {
                // an older Morphe without the caption editor
            }
        }

        /** The page's background colour (#rrggbb): the window behind the page takes it, so coming in and leaving show no other colour. */
        @JavascriptInterface
        public void backdrop(String hex) {
            try {
                int c = 0xFF000000 | (Integer.parseInt(hex.replace("#", "").substring(0, 6), 16) & 0xFFFFFF);
                try {
                    activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(ytDark ? "backdrop_dark" : "backdrop_light", c).apply();
                } catch (Throwable ignored) {
                }
                if (c == backdrop) return;
                backdrop = c;
                Utils.runOnMainThread(() -> {
                    if (destroyed) return;
                    root.setBackgroundColor(c);
                    web.setBackgroundColor(c);
                    Window w = getWindow();
                    if (!revealed) {
                        // the settings screen behind, seen while it slides in, takes the page's exact colour too
                        try {
                            Window aw = activity.getWindow();
                            if (aw != null) aw.getDecorView().setBackgroundColor(c);
                        } catch (Throwable ignored) {
                        }
                    }
                    if (revealed && w != null) {
                        w.setBackgroundDrawable(new ColorDrawable(c));
                        w.setStatusBarColor(c);
                        w.setNavigationBarColor(c);
                    }
                });
            } catch (Exception ex) {
                Logger.printDebug(() -> "Visual editor: bad backdrop " + hex);
            }
        }

        @JavascriptInterface
        public String available() {
            return LiveSettings.available().toString();
        }

        /** The menu rests, and what it looks like; "": the menu was left with another design than its kept picture ({@link MenuPicture#take}). */
        @JavascriptInterface
        public void menuLook(String look) {
            long now = touchedAt;
            Utils.runOnMainThread(() -> {
                if (destroyed || !revealed) return;
                lookTold = look;
                keepPicture(now);
            });
        }

        /** The page's entering motion has ended (app-post.js morpheEnter). */
        @JavascriptInterface
        public void entered() {
            Utils.runOnMainThread(WebEditorDialog.this::settleAfterEnter);
        }

        @JavascriptInterface
        public void ready() {
            Utils.runOnMainThread(WebEditorDialog.this::revealOnceDrawn);
        }

        /**
         * Leave the editor. While the new design is on, the old Morphe list must never show, so
         * leaving goes straight back to YouTube's settings (the editor already asked for any restart).
         */
        @JavascriptInterface
        public void close() {
            Utils.runOnMainThread(() -> {
                afterAction();
                if (VisualEditorSettings.ENABLED.get()) leaveSettings();
                else dismiss();
            });
        }

        /** "Disable new design": switch the editor off and show the regular Morphe list. */
        /**
         * The page found this WebView too old to draw the editor: show Morphe's regular list for
         * now, without turning the editor's setting off, so it works again once WebView updates.
         */
        /** Runs one of Morphe's action rows (import / export, export logs, links...) as if tapped. */
        @JavascriptInterface
        public void action(String key) {
            Utils.runOnMainThread(() -> {
                afterAction(); // the row before this one: what an import must leave alone, this row may change
                java.util.Map<String, String> before = snapshot();
                mirror.mark();
                messagesToPage();
                if (LiveSettings.runAction(key)) {
                    actionRan = true;
                    if (beforeAction == null) beforeAction = before;
                    importRan = key != null && key.contains("import_export");
                    mirror.scanSoon();
                } else Utils.showToastShort("Not available right now");
            });
        }

        /**
         * Opens YouTube's own settings, over the editor (a setting that works only with one of YouTube's own
         * settings, such as Autoplay next video, leads there: its lock's "Take me"). The activity is named,
         * not imported, so the editor needs no stub of YouTube's classes; Back returns to the editor.
         */
        @JavascriptInterface
        public void ytSettings() {
            Utils.runOnMainThread(() -> {
                try {
                    android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_MAIN);
                    intent.setClassName(activity.getPackageName(), "com.google.android.apps.youtube.app.application.Shell_SettingsActivity");
                    activity.startActivity(intent);
                } catch (Exception ex) {
                    Logger.printException(() -> "ytSettings failure", ex);
                    Utils.showToastShort("Not available right now");
                }
            });
        }

        /** Android's caption settings ("Use Android caption style" is on), opened as Morphe's caption editor opens them. */
        @JavascriptInterface
        public void captionSettings() {
            Utils.runOnMainThread(() -> {
                try {
                    // (not from the activity: YouTube's own routes this intent back to its caption screen)
                    activity.getApplicationContext().startActivity(new android.content.Intent(
                            android.provider.Settings.ACTION_CAPTIONING_SETTINGS).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception ex) {
                    String text = LiveSettings.str("morphe_caption_appearance_android_unavailable");
                    Utils.showToastShort(text == null ? "Could not open Android caption settings" : text);
                }
            });
        }

        /** "1" in a debug run (debugRun): the page then records every frame (window.__trace). */
        @JavascriptInterface
        public String debug() {
            return debugRun() ? "1" : "0";
        }

        /**
         * One of the app's own icons as a PNG data URL, drawn the way Morphe's icon pickers draw it
         * (IconListPreference, NotificationIconListPreference), so the page's App icon and Notification
         * icon stories show the real icons: kind "app" is the launcher icon of an App icon choice (Morphe's
         * adaptive layers, or YouTube's own launcher icons for Original and its variants), kind "notif"
         * the white notification glyph of a Notification icon choice, kind "label" the launcher name of an
         * App name choice (value = its index; for Custom the name given in the "App name" patch option).
         * "" when the app has no such icon or name.
         */
        @JavascriptInterface
        public String icon(String kind, String value) {
            if (value == null) return "";
            try {
                String key = kind + "/" + value;
                String hit = ICON_CACHE.get(key);
                if (hit != null) return hit;
                if ("label".equals(kind)) {
                    String name = AppIcons.label(activity, value);
                    ICON_CACHE.put(key, name);
                    return name;
                }
                String url = AppIcons.dataUrl(activity, "notif".equals(kind), value.toLowerCase(java.util.Locale.US));
                ICON_CACHE.put(key, url);
                return url;
            } catch (Throwable ex) {
                Logger.printDebug(() -> "Visual editor: no icon " + value);
                return "";
            }
        }

        /** The page's trace, to the log: adb logcat -s MorpheVE */
        @JavascriptInterface
        public void trace(String lines) {
            if (lines == null) return;
            for (String line : lines.split("\n")) android.util.Log.i("MorpheVE", line);
        }

        /** A button of a Morphe dialog the page is showing in its own design (NativeDialogMirror). */
        @JavascriptInterface
        public void dialogButton(int id, int index, String inputsJson) {
            Utils.runOnMainThread(() -> mirror.button(id, index, inputsJson));
        }

        /** The page's copy of a Morphe dialog was dismissed (back, a tap beside it). */
        @JavascriptInterface
        public void dialogCancel(int id) {
            Utils.runOnMainThread(() -> mirror.cancel(id));
        }

        /**
         * Saves a change the page has already asked the user to confirm, in its own dialog with
         * Morphe's text (the setting's "confirm" in the metadata), so no second dialog is shown here.
         */
        @JavascriptInterface
        public void setConfirmed(String key, String json) {
            Utils.runOnMainThread(() -> {
                Setting<?> s = editable.contains(key) ? Setting.getSettingFromPath(key) : null;
                if (s == null) return;
                String value = fromJson(s, json);
                if (value == null) {
                    sendBack(s);
                    return;
                }
                bridge.saveConfirmedByPage(key, value, () -> saved(s, value));
            });
        }

        @JavascriptInterface
        public void fallback() {
            Utils.runOnMainThread(() -> {
                VisualEditorEntry.webViewTooOld = true;
                fail();
            });
        }

        @JavascriptInterface
        public void disableEditor() {
            Utils.runOnMainThread(() -> {
                VisualEditorSettings.ENABLED.save(false);
                VisualEditorEntry.syncRows();
                dismiss();
            });
        }

        @JavascriptInterface
        public void restart() {
            Utils.runOnMainThread(() -> {
                PendingChanges.clear();
                Utils.restartApp(activity);
            });
        }

        /**
         * Changes saved but not applied yet (they need a restart), as {key: value YouTube still runs
         * with}. Empty once YouTube has restarted. The page reads it when it opens.
         */
        @JavascriptInterface
        public String pending() {
            try {
                return PendingChanges.forPage().toString();
            } catch (Exception ex) {
                return "{}";
            }
        }

        /** "Save for later": the page's list of changes waiting for a restart, {key: running value}. */
        @JavascriptInterface
        public void savePending(String json) {
            Utils.runOnMainThread(() -> PendingChanges.merge(json, editable));
        }

        /**
         * "Reset": puts the changes waiting for a restart back to the values YouTube runs with. The
         * page gets the values back (morpheSetValues) and fresh availability.
         */
        @JavascriptInterface
        public void resetPending() {
            Utils.runOnMainThread(() -> {
                Iterable<Setting<?>> back = PendingChanges.reset();
                // (as saved(): afterAction would count the value put back as a new pending change)
                if (beforeAction != null) for (Setting<?> s : back) beforeAction.put(s.key, String.valueOf(s.get()));
                sendBack(back);
                pushAvailability();
            });
        }

        /**
         * Light taps under the finger (iOS-like feel): the system's own haptics, so they are
         * crisp on any motor and follow the phone's touch-feedback setting. toggle: a setting switched;
         * tick: a slider step; snap: a dragged tab or card took a new place; lock: a locked setting was
         * tried; lift: a hold picked something up.
         */
        @JavascriptInterface
        public void haptic(String kind) {
            final int c;
            final int sdk = Build.VERSION.SDK_INT;
            switch (kind == null ? "" : kind) {
                case "toggle": c = sdk >= 34 ? HapticFeedbackConstants.TOGGLE_ON : sdk >= 23 ? HapticFeedbackConstants.CONTEXT_CLICK : HapticFeedbackConstants.VIRTUAL_KEY; break;
                case "tick": c = sdk >= 34 ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK : HapticFeedbackConstants.CLOCK_TICK; break;
                case "snap": c = sdk >= 34 ? HapticFeedbackConstants.SEGMENT_TICK : HapticFeedbackConstants.CLOCK_TICK; break;
                case "lock": c = sdk >= 30 ? HapticFeedbackConstants.REJECT : HapticFeedbackConstants.LONG_PRESS; break;
                case "lift": c = HapticFeedbackConstants.LONG_PRESS; break;
                default: c = HapticFeedbackConstants.CLOCK_TICK;
            }
            Utils.runOnMainThread(() -> {
                try {
                    web.performHapticFeedback(c);
                } catch (Throwable ignored) {
                    // haptics are optional
                }
            });
        }

        /**
         * Battery saver and how hot the phone is, for the glass design's frame watch (layout.js glassBusyPhone):
         * frames timed while either holds back the phone say nothing about the glass, so they are not counted.
         * thermal: PowerManager.THERMAL_STATUS_* (0 none .. 6 shutdown), -1 when Android can't say (before 10).
         */
        @JavascriptInterface
        public String power() {
            try {
                PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
                if (pm == null) return "{}";
                JSONObject o = new JSONObject();
                o.put("save", pm.isPowerSaveMode());
                o.put("thermal", Build.VERSION.SDK_INT >= 29 ? pm.getCurrentThermalStatus() : -1);
                return o.toString();
            } catch (Throwable ex) {
                return "{}";
            }
        }

        @JavascriptInterface
        public void vibrate(int ms) {
            try {
                Vibrator v = (Vibrator) activity.getSystemService(Context.VIBRATOR_SERVICE);
                if (v == null) return;
                int d = Math.max(5, Math.min(ms, 500));
                if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(d, VibrationEffect.DEFAULT_AMPLITUDE));
                else v.vibrate(d);
            } catch (Throwable ignored) {
                // no vibrator, or no permission: haptics are optional
            }
        }
    }

    /** The JSON value the page sent, as the string Setting.saveFromString reads, or null if unusable. */
    @Nullable
    private static String fromJson(Setting<?> s, String json) {
        try {
            return fromJson(s, new JSONTokener(json).nextValue());
        } catch (Exception ex) {
            return null;
        }
    }

    @Nullable
    private static String fromJson(Setting<?> s, @Nullable Object v) {
        try {
            if (v == null || v == JSONObject.NULL) return null;
            if (s instanceof BooleanSetting) return String.valueOf(Boolean.parseBoolean(String.valueOf(v)));
            if (s instanceof IntegerSetting || s instanceof LongSetting) {
                return v instanceof Number n ? String.valueOf(n.longValue()) : String.valueOf(v);
            }
            if (s instanceof FloatSetting) return v instanceof Number n ? String.valueOf(n.floatValue()) : String.valueOf(v);
            return String.valueOf(v);
        } catch (Exception ex) {
            return null;
        }
    }

    private static Object asJsonValue(Setting<?> s) {
        Object v = s.get();
        return v instanceof Enum<?> e ? e.name() : v;
    }

    /** Sends Morphe's availability of every setting to the page after a change, once for changes that come together. */
    private void pushAvailability() {
        web.removeCallbacks(pushNow);
        web.post(pushNow);
    }

    private final Runnable pushNow = this::pushAvailabilityNow;

    private void pushAvailabilityNow() {
        if (destroyed) return;
        try {
            web.evaluateJavascript("window.morpheAvailability && morpheAvailability(" + LiveSettings.available() + ", " + LiveSettings.blocked() + ")", null);
        } catch (Exception ex) {
            Logger.printException(() -> "Visual editor: availability push failed", ex);
        }
    }

    /** Tells the page which value Morphe kept (a confirmation was declined or a value refused). */
    private void sendBack(Setting<?> s) {
        sendBack(java.util.Collections.singletonList(s));
    }

    /** {@link #sendBack(Setting)} for settings changed together: the page draws once. */
    private void sendBack(Iterable<Setting<?>> settings) {
        try {
            JSONObject kept = new JSONObject();
            for (Setting<?> s : settings) {
                Object v = asJsonValue(s);
                kept.put(s.key, (v instanceof Boolean || v instanceof Number) ? String.valueOf(v) : JSONObject.quote(String.valueOf(v)));
            }
            if (kept.length() == 0) return;
            web.evaluateJavascript("window.morpheSetValues && morpheSetValues(" + kept + ")", null);
        } catch (Exception ex) {
            Logger.printException(() -> "Visual editor: sendBack failed", ex);
        }
    }

    /**
     * What the glass design's device check (web/js/glassclass.js) can't read in a WebView: the exact RAM (the page only
     * gets a rounded power of two), Android's low-RAM flag, the media performance class a flagship declares (Android 12
     * and up, 0 otherwise) and the chip's name. Any part that can't be read is left out.
     */
    @Nullable
    private static JSONObject deviceInfo(Context c) {
        try {
            JSONObject o = new JSONObject();
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                if (mi.totalMem > 0) o.put("ram", mi.totalMem / (1024 * 1024));
                o.put("lowRam", am.isLowRamDevice());
            }
            if (Build.VERSION.SDK_INT >= 31) {
                o.put("mpc", Build.VERSION.MEDIA_PERFORMANCE_CLASS);
                o.put("soc", Build.SOC_MANUFACTURER + " " + Build.SOC_MODEL);
            } else {
                o.put("soc", Build.HARDWARE);
            }
            o.put("sdk", Build.VERSION.SDK_INT);
            return o;
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: device info failed", ex);
            return null;
        }
    }

    /**
     * How much of Customize captions works here, as Morphe's CaptionAppearanceEditor decides it: full (Android 10 and a
     * YouTube with its hooks; else only the size) and styling (fonts, colours, publisher styles). What this Morphe
     * doesn't tell is left out, and the page then shows it.
     */
    private static JSONObject captionFacts() throws org.json.JSONException {
        JSONObject o = new JSONObject();
        Boolean full = Build.VERSION.SDK_INT < 29 ? Boolean.FALSE
                : patchIncluded("app.morphe.extension.youtube.settings.preference.captions.CaptionAppearanceEditor");
        Boolean styling = patchIncluded("app.morphe.extension.youtube.patches.captions.CaptionAppearanceStyle");
        if (full != null) o.put("full", full);
        if (styling != null) o.put("styling", styling);
        return o;
    }

    /** By name: only newer Morphe versions have these classes. */
    @Nullable
    private static Boolean patchIncluded(String cls) {
        try {
            return (Boolean) Class.forName(cls).getMethod("isPatchIncluded").invoke(null);
        } catch (Throwable ex) {
            return null;
        }
    }

    private static String appVersion(Context c) {
        try {
            PackageInfo p = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return p.versionName == null ? "" : p.versionName;
        } catch (Exception ex) {
            return "";
        }
    }

    // ------------------------------------------------------------------ predictive back

    @Nullable private Object backCallback; // an OnBackAnimationCallback on Android 14+

    /**
     * Android 14+: forwards the Back gesture's progress and the finger's place to the page, so a screen
     * can follow the finger and show the card menu behind it while the gesture is held
     * (window.morpheBackStart / Progress / Cancel).
     * Letting go runs the usual Back. Where the app hasn't opted into predictive back, the system
     * ignores this and onBackPressed() is called as before.
     */
    /** Screen px to the page's px (CSS px), for the Back gesture's finger place. */
    private float pagePx(float px) {
        float d = activity.getResources().getDisplayMetrics().density;
        return d > 0 ? px / d : px;
    }

    private void registerPredictiveBack() {
        if (Build.VERSION.SDK_INT < 34 || backCallback != null) return;
        try {
            android.window.OnBackAnimationCallback cb = new android.window.OnBackAnimationCallback() {
                // the finger's place goes along in page px (the page is drawn at the screen's density),
                // so the screen can follow the finger exactly
                @Override public void onBackStarted(android.window.BackEvent e) {
                    note("Back gesture starts");
                    js("window.morpheBackStart && morpheBackStart(" + e.getSwipeEdge() + "," + pagePx(e.getTouchX()) + ")");
                }
                @Override public void onBackProgressed(android.window.BackEvent e) {
                    js("window.morpheBackProgress && morpheBackProgress(" + e.getProgress() + "," + pagePx(e.getTouchX()) + ")");
                }
                @Override public void onBackCancelled() {
                    note("Back gesture cancelled");
                    js("window.morpheBackCancel && morpheBackCancel()");
                }
                @Override public void onBackInvoked() {
                    onBackPressed();
                }
            };
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            backCallback = cb;
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: predictive back unavailable", ex);
        }
    }

    private void unregisterPredictiveBack() {
        if (Build.VERSION.SDK_INT < 34 || backCallback == null) return;
        try {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) backCallback);
        } catch (Throwable ignored) {
        }
        backCallback = null;
    }

    /** The redesign can't run here: close it, show the regular list, and say why (once per visit). */
    private void fail() {
        if (destroyed) return;
        VisualEditorEntry.unsupported(activity);
        dismiss();
        if (!revealed) VisualEditorEntry.openInList(screen);
    }

    /**
     * Debug runs only: when the app sent something to the page, by the app's clock. The page notes when it
     * arrived, so the trace shows how late (and in which order) Back reaches it.
     */
    private void note(String what) {
        if (destroyed || !debugRun()) return;
        web.evaluateJavascript("window.__trace && __trace.mark('app', " + JSONObject.quote(what + ", sent at " + android.os.SystemClock.uptimeMillis() + " (app clock)") + ")", null);
    }

    /** Morphe's own snackbar, while the editor stands in for it (Utils.snackbarPresenter; null: nothing to put back). */
    @Nullable private Object morphePresenter;
    private long actionAt;
    private static final long ACTION_MESSAGE_MS = 20_000;

    /**
     * What a tapped row answers with (Select music playlists: "not signed in", no playlists) goes to the page's own
     * message. Morphe shows it in YouTube's snackbar, which is behind the editor, so the tap looked dead. Reflection:
     * the presenter only exists since Morphe 2.9, and without it Morphe shows a toast, which is seen.
     */
    private void messagesToPage() {
        actionAt = SystemClock.uptimeMillis();
        if (morphePresenter != null) return;
        try {
            java.lang.reflect.Field f = Utils.class.getDeclaredField("snackbarPresenter");
            f.setAccessible(true);
            final Object own = f.get(null);
            if (own == null) return;
            Object ours = java.lang.reflect.Proxy.newProxyInstance(f.getType().getClassLoader(), new Class<?>[]{f.getType()}, (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    if (method.getName().equals("equals")) return proxy == args[0];
                    return method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy) : "VisualEditorMessages";
                }
                if (destroyed || SystemClock.uptimeMillis() - actionAt > ACTION_MESSAGE_MS) return method.invoke(own, args);
                js("window.morpheMessage && morpheMessage(" + JSONObject.quote(String.valueOf(args[0])) + ")");
                return true;
            });
            f.set(null, ours);
            morphePresenter = own;
        } catch (Throwable ignored) {
            // An older Morphe: it shows its messages as toasts.
        }
    }

    /** The editor closes: Morphe shows its messages in YouTube's snackbar again. */
    private void messagesBack() {
        if (morphePresenter == null) return;
        try {
            java.lang.reflect.Field f = Utils.class.getDeclaredField("snackbarPresenter");
            f.setAccessible(true);
            f.set(null, morphePresenter);
        } catch (Throwable ignored) {
            // Ours stays and hands every message on to Morphe's (destroyed).
        }
        morphePresenter = null;
    }

    private void js(String code) {
        if (!destroyed) web.evaluateJavascript(code, null);
    }

    /** Back from a Morphe row's dialog: the page re-reads the values that row may have changed. */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // another window took the focus: if it is a simple dialog of Morphe's, the page shows it instead
        if (!hasFocus && actionRan && !destroyed) mirror.scan();
        if (hasFocus && actionRan) {
            // not cleared: a row's dialog can open a second one (the file picker of an import)
            afterAction();
            js("window.morpheReloadValues && morpheReloadValues()");
        }
    }

    /** The title Morphe gives the question it asks before some changes ("Do you wish to proceed?"). */
    private static String confirmTitle() {
        String t = LiveSettings.str("morphe_settings_confirm_user_dialog_title");
        return t == null ? "" : t;
    }

    private static java.util.Map<String, String> snapshot() {
        java.util.Map<String, String> m = new java.util.HashMap<>();
        try {
            for (Setting<?> s : Setting.allLoadedSettings()) m.put(s.key, String.valueOf(s.get()));
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not read the settings", ex);
        }
        return m;
    }

    /**
     * A Morphe row's dialog may have changed settings behind the editor. Import is the one that
     * matters: it resets every setting its text does not name (this editor's own switch among them,
     * since older exports do not have it) and asks for Morphe's own restart dialog on leaving.
     * The redesign stays in charge instead: its switch stays on, the changes that need a restart
     * join the editor's own list (so its own prompt asks), and Morphe's dialog is called off.
     */
    private void afterAction() {
        java.util.Map<String, String> before = beforeAction;
        if (before == null) return;
        try {
            // The switch was on, or this editor would not be open. Morphe's toggle row can still
            // turn it off: that goes through disableEditor, which closes the editor first.
            if (!VisualEditorSettings.ENABLED.get()) {
                VisualEditorSettings.ENABLED.save(true);
                VisualEditorEntry.syncRows();
            }
            java.util.Map<Setting<?>, String> changed = new java.util.LinkedHashMap<>();
            for (Setting<?> s : Setting.allLoadedSettings()) {
                String was = before.get(s.key);
                if (was == null || was.equals(String.valueOf(s.get()))) continue;
                if (importRan && keepsInternalState(s, was)) continue;
                changed.put(s, was);
            }
            PendingChanges.saved(changed);
            clearMorpheRestart();
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not take over after a Morphe row", ex);
        }
        beforeAction = snapshot();
    }

    /**
     * Morphe's import writes every key its text names, also the ones Morphe itself never exports:
     * its internal state (the cached player script hash, sign-in tokens, client ids). A text from an
     * older Morphe can carry such a line, and an out-of-date player script hash stops every video a
     * few seconds in for up to three days. An import made from the editor leaves that
     * state as it was. Only state that existed before is put back: Morphe's old setting names are
     * also "not exported", empty until an import fills them, and must stay filled so Morphe moves
     * them to the new names at its next start.
     *
     * @return true if the setting was put back to its value from before the import.
     */
    private static boolean keepsInternalState(Setting<?> s, String was) {
        try {
            if (exported(s) || was.equals(String.valueOf(s.defaultValue))) return false;
            s.saveFromString(was);
            Logger.printDebug(() -> "Visual editor: the import did not change internal state " + s.key);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Logger.printDebug(() -> "Visual editor: could not tell if Morphe exports " + s.key + " (" + ex + ")");
            return false;
        }
    }

    /**
     * Whether Morphe's export writes this setting. Looked up by name: the field is the boolean
     * includeWithImportExport up to morphe-patches-library 2.5.0-dev.2 and the enum importExport
     * (INCLUDE, EXCLUDE, INCLUDE_SENSITIVE) after it, and one build of the editor runs on both.
     */
    private static boolean exported(Setting<?> s) throws ReflectiveOperationException {
        try {
            return Setting.class.getField("includeWithImportExport").getBoolean(s);
        } catch (NoSuchFieldException newer) {
            return !"EXCLUDE".equals(String.valueOf(Setting.class.getField("importExport").get(s)));
        }
    }

    /** Morphe's "restart needed" flag is private: without it, its dialog does not show on leaving. */
    private static void clearMorpheRestart() {
        try {
            // Looked up by name: the class is in the official Morphe Patches extensions, not in a library.
            java.lang.reflect.Field f = Class.forName("app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment")
                    .getDeclaredField("restartNeeded");
            f.setAccessible(true);
            f.setBoolean(null, false);
        } catch (Throwable ex) {
            // A Morphe build without the field: its own dialog may still show, nothing else breaks.
            Logger.printDebug(() -> "Visual editor: Morphe's restart flag was not found");
        }
    }

    @Override
    public void onBackPressed() {
        note("Back");
        web.evaluateJavascript("window.morpheBack ? (morpheBack(), 'ok') : 'none'", r -> {
            if (r == null || r.contains("none")) {
                afterAction();
                if (VisualEditorSettings.ENABLED.get()) leaveSettings();
                else dismiss();
            }
        });
    }

    private boolean destroyed;
    /** Editors made and not closed yet. */
    static int open;

    /** Closes the editor together with the Morphe settings screen, without showing the list. */
    private void leaveSettings() {
        hiddenList = null; // stays hidden: the activity is finishing
        // leaving went white, then animated. The page has already faded into the editor's dark
        // background; the settings screen under the editor is made that same dark, with its own views hidden,
        // so taking the editor's window away shows no change and the screen then closes as one dark page.
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content != null) content.setVisibility(View.INVISIBLE);
            Window aw = activity.getWindow();
            if (aw != null) aw.getDecorView().setBackgroundColor(backdrop);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: could not darken the settings screen");
        }
        dismiss();
        try {
            if (!activity.isFinishing()) activity.finish();
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not close settings", ex);
        }
    }

    /**
     * The activity recreated under the editor (dark mode, font size, language or display size changed, split
     * screen resized): the editor closes with it. It was left behind, its window leaked, and its page and
     * bridge kept running unseen while a second editor opened.
     */
    private final android.app.Application.ActivityLifecycleCallbacks life = new android.app.Application.ActivityLifecycleCallbacks() {
        @Override public void onActivityCreated(Activity a, android.os.Bundle b) { }
        @Override public void onActivityStarted(Activity a) { if (a == activity) uncoverOnceDrawn(); }
        @Override public void onActivityResumed(Activity a) { if (a == activity && cover == null) leaving = null; } // paused only, never out of sight
        @Override public void onActivityPaused(Activity a) { if (a == activity) keepPicture(); }
        @Override public void onActivityStopped(Activity a) { if (a == activity) coverPage(); }
        @Override public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) { }
        @Override public void onActivityDestroyed(Activity a) { if (a == activity) dismiss(); }
    };

    // ---- coming back to YouTube. Android's WebView throws its drawn page away a while after its app went out of sight
    // (or when memory runs short) and draws it again on return. Android's own picture of the app is gone by then, so an
    // empty background showed until the page was drawn (Dec 24, Max: "returning causes the whole redesign area to flash
    // as if refreshing"). The page's last picture stands over it until it is drawn: the page underneath gets every touch.
    // The settings screen under the editor shows it too: its window is drawn first, white, while the editor's is still to come.
    /** The page as it was when the activity paused, at its place in the window. */
    @Nullable
    private BitmapDrawable leaving;
    @Nullable
    private ImageView cover;
    @Nullable
    private BitmapDrawable coverUnder;
    /** The longest the picture stands over the page after a return, should the WebView never answer. */
    private static final long COVER_MAX_MS = 1500;

    private void keepPicture() {
        leaving = null;
        Window w = getWindow();
        if (w == null || destroyed || !revealed || cover != null || web.getWidth() == 0 || web.getHeight() == 0) return;
        try {
            int[] at = new int[2];
            web.getLocationInWindow(at);
            Rect place = new Rect(at[0], at[1], at[0] + web.getWidth(), at[1] + web.getHeight());
            Bitmap picture = Bitmap.createBitmap(place.width(), place.height(), Bitmap.Config.ARGB_8888);
            PixelCopy.request(w, place, picture, result -> {
                if (result != PixelCopy.SUCCESS) return;
                leaving = new BitmapDrawable(activity.getResources(), picture);
                leaving.setBounds(place);
            }, root.getHandler());
        } catch (Throwable ex) { // no memory for it, or no surface: the return shows as before
            Logger.printDebug(() -> "Visual editor: no picture of the page (" + ex + ")");
        }
    }

    private void coverPage() {
        if (leaving == null || cover != null || destroyed) return;
        Rect place = leaving.getBounds();
        cover = new ImageView(activity);
        cover.setScaleType(ImageView.ScaleType.FIT_XY);
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        cover.setImageBitmap(leaving.getBitmap());
        root.addView(cover, new FrameLayout.LayoutParams(place.width(), place.height()));
        coverUnder = leaving;
        activity.getWindow().getDecorView().getOverlay().add(coverUnder);
        leaving = null;
    }

    private void uncover() {
        if (cover == null) return;
        root.removeView(cover);
        activity.getWindow().getDecorView().getOverlay().remove(coverUnder);
        cover = null;
        coverUnder = null;
    }

    private void uncoverOnceDrawn() {
        ImageView c = cover;
        if (c == null) return;
        Runnable done = () -> { // (not the picture of a later leave)
            if (cover == c) uncover();
        };
        root.postDelayed(done, COVER_MAX_MS);
        // The WebView can only draw again once it has been part of a frame, so it is asked after the first one
        afterPresented(() -> {
            if (!destroyed) web.postVisualStateCallback(2, new WebView.VisualStateCallback() {
                @Override
                public void onComplete(long requestId) {
                    afterPresented(done, 2);
                }
            });
        }, 1);
    }

    @Override
    public void dismiss() {
        activity.getApplication().unregisterActivityLifecycleCallbacks(life);
        uncover();
        MenuPicture.takeOff(backdrop);
        unregisterPredictiveBack();
        messagesBack();
        mirror.revealAll(); // a Morphe dialog the page was showing is Morphe's again, never left unseen
        super.dismiss();
        if (hiddenList != null) {
            hiddenList.setVisibility(View.VISIBLE);
            hiddenList = null;
        }
        if (destroyed) return;
        destroyed = true;
        open--;
        try {
            web.stopLoading();
            web.destroy();
        } catch (Throwable ignored) {
        }
        // A restart left for later: Morphe's own settings ask for it when they are closed.
    }

    /** A debug run, asked for over adb (debug.morphe.ve = 1): never set on a phone in normal use. */
    private static boolean debugRun() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Object v = sp.getMethod("get", String.class).invoke(null, "debug.morphe.ve");
            return "1".equals(v);
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * Whether YouTube shows its dark theme. Morphe's own answer first (Utils.isDarkModeEnabled, which
     * follows YouTube's Appearance setting), read by reflection so a Morphe without it still works;
     * otherwise the settings screen's own configuration, which YouTube's night mode sets.
     */
    /**
     * The background YouTube's settings have right now: Morphe's own colour for it (its light or dark theme colour
     * setting) when this Morphe build offers it, else YouTube's plain light or dark. The page sends the exact one
     * once it has loaded (MorpheApp.backdrop); until then everything behind it wears this one (a black
     * screen showed while the editor came in on a light YouTube).
     */
    static int themeBackground(Activity activity) {
        // The page's own colour from the last visit in this theme (it can differ from Morphe's: phone round entry2
        // filmed Morphe's pure black under the page's own dark colour for 100 ms)
        boolean dark = isYouTubeDark(activity);
        try {
            int seen = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(dark ? "backdrop_dark" : "backdrop_light", 0);
            if (seen != 0) return seen;
        } catch (Throwable ignored) {
        }
        // Morphe keeps it in ThemeUtils (its theme colour settings); older builds had it in Utils.
        for (String owner : new String[]{"app.morphe.extension.shared.theme.ThemeUtils", "app.morphe.extension.shared.Utils"}) {
            try {
                Object v = Class.forName(owner).getMethod("getAppBackgroundColor").invoke(null);
                if (v instanceof Integer c) return 0xFF000000 | c;
            } catch (Throwable ignored) {
            }
        }
        return dark ? 0xFF0F0F0F : 0xFFFFFFFF;
    }

    /** Where the page's last colour is kept per theme (two ints), and what the menu's picture looks like (MenuPicture). */
    static final String PREFS = "morphe_visual_editor_entry";

    static boolean isYouTubeDark(Activity activity) {
        try {
            Object v = Utils.class.getMethod("isDarkModeEnabled").invoke(null);
            if (v instanceof Boolean b) return b;
        } catch (Throwable ignored) {
        }
        try {
            int night = activity.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return night != android.content.res.Configuration.UI_MODE_NIGHT_NO;
        } catch (Throwable ex) {
            return true;
        }
    }

    /** The phone's Material You accent (system_accent1_500) as #rrggbb, or null before Android 12. */
    @Nullable
    private static String systemAccent(Context c) {
        if (Build.VERSION.SDK_INT < 31) return null;
        try {
            return String.format("#%06x", c.getColor(android.R.color.system_accent1_500) & 0xFFFFFF);
        } catch (Throwable ex) {
            return null;
        }
    }

    private static boolean isEmulator() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Object v = sp.getMethod("get", String.class).invoke(null, "ro.kernel.qemu");
            return "1".equals(v);
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * The lowest Chromium the page is written for (138, the last version Android 8 and
     * 9 get, so only a WebView that never updates is older). The page checks it too (index.html),
     * for a WebView that does not say its version.
     */
    static final int MIN_CHROMIUM = 138;

    static boolean available() {
        try {
            // Throws if no WebView provider is installed or it is being updated.
            android.webkit.CookieManager.getInstance();
        } catch (Throwable ex) {
            return false;
        }
        int major = webViewMajor();
        if (major > 0 && major < MIN_CHROMIUM) {
            // the regular list for this visit, with the "unsupported" toast; the setting stays on, so
            // the redesign comes back once WebView updates
            VisualEditorEntry.webViewTooOld = true;
            return false;
        }
        return true;
    }

    /** The installed WebView's Chromium version (138 from "138.0.7204.63"), or 0 if it can't be read. */
    static int webViewMajor() {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return 0;
            PackageInfo p = WebView.getCurrentWebViewPackage();
            String v = p == null ? null : p.versionName;
            if (v == null) return 0;
            int dot = v.indexOf('.');
            return Integer.parseInt((dot > 0 ? v.substring(0, dot) : v).trim());
        } catch (Throwable ex) {
            return 0;
        }
    }
}
