package app.chatreplay.extension;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Shows the chatreplay.stream Twitch chat replay for supported YouTube videos.
 * <p>
 * Only MainActivity.onCreate is hooked. The current video, time, seeking and player state come
 * from the official Morphe YouTube patches (VideoInformation, PlayerType, VideoState), which are
 * called through reflection, so this bundle has no fingerprints that break on YouTube updates.
 * <p>
 * The chat itself is ChatReplay's own chat page (the one its browser extension embeds), hosted in
 * a WebView. A small wrapper page speaks the extension's postMessage protocol with it and answers
 * from the real player.
 */
@SuppressWarnings("unused")
public final class ChatReplayPatch {
    static final String TAG = "ChatReplay";

    private static boolean callbacksRegistered;
    private static final WeakHashMap<Activity, Controller> controllers = new WeakHashMap<>();

    private ChatReplayPatch() {
    }

    /**
     * Injection point: start of MainActivity.onCreate. The UI is attached later, once resumed.
     */
    public static void onCreate(Activity activity) {
        try {
            if (callbacksRegistered) return;
            callbacksRegistered = true;
            activity.getApplication().registerActivityLifecycleCallbacks(new Lifecycle());
        } catch (Throwable t) {
            Log.e(TAG, "onCreate failure", t);
        }
    }

    private static boolean isMainActivity(Activity activity) {
        return activity.getClass().getName().endsWith(".MainActivity");
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!isMainActivity(activity)) return;
            try {
                Controller c = controllers.get(activity);
                if (c == null) {
                    c = new Controller(activity);
                    controllers.put(activity, c);
                }
                c.start();
            } catch (Throwable t) {
                Log.e(TAG, "resume failure", t);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            Controller c = controllers.get(activity);
            // Keep polling while in picture in picture, the chat may be open.
            if (c != null && !(Build.VERSION.SDK_INT >= 24 && activity.isInPictureInPictureMode())) {
                c.stop();
            }
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Controller c = controllers.remove(activity);
            if (c != null) c.destroy();
        }

        @Override public void onActivityCreated(Activity a, Bundle b) { }
        @Override public void onActivityStarted(Activity a) { }
        @Override public void onActivityStopped(Activity a) {
            Controller c = controllers.get(a);
            if (c != null) c.stop();
        }
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
    }

    // ---------------------------------------------------------------------------------------------
    // Morphe bridge (reflection).
    // ---------------------------------------------------------------------------------------------

    static final class Morphe {
        private static boolean initialized;
        private static boolean available;
        private static Method getVideoId;
        private static Method getVideoTime;
        private static Method seekTo;
        private static Method playerTypeCurrent;
        private static Method videoStateCurrent;

        static boolean isAvailable() {
            if (!initialized) {
                initialized = true;
                try {
                    ClassLoader cl = ChatReplayPatch.class.getClassLoader();
                    Class<?> info = Class.forName("app.morphe.extension.youtube.patches.VideoInformation", true, cl);
                    getVideoId = info.getMethod("getVideoId");
                    getVideoTime = info.getMethod("getVideoTime");
                    seekTo = info.getMethod("seekTo", long.class);
                    playerTypeCurrent = Class.forName("app.morphe.extension.youtube.shared.PlayerType", true, cl)
                            .getMethod("getCurrent");
                    try {
                        videoStateCurrent = Class.forName("app.morphe.extension.youtube.shared.VideoState", true, cl)
                                .getMethod("getCurrent");
                    } catch (Throwable t) {
                        Log.w(TAG, "VideoState not found, play/pause sync off", t);
                    }
                    available = true;
                } catch (Throwable t) {
                    Log.e(TAG, "Morphe YouTube extension not found", t);
                }
            }
            return available;
        }

        static String videoId() {
            try {
                Object id = getVideoId.invoke(null);
                return id == null ? "" : id.toString();
            } catch (Throwable t) {
                return "";
            }
        }

        static long timeMs() {
            try {
                return (Long) getVideoTime.invoke(null);
            } catch (Throwable t) {
                return -1;
            }
        }

        /** Must be called on the main thread. */
        static void seek(long ms) {
            try {
                seekTo.invoke(null, ms);
            } catch (Throwable t) {
                Log.e(TAG, "seek failure", t);
            }
        }

        static String playerType() {
            try {
                Object type = playerTypeCurrent.invoke(null);
                return type == null ? "" : type.toString();
            } catch (Throwable t) {
                return "";
            }
        }

        /** @return 1 playing, 0 not playing, -1 unknown. */
        static int playing() {
            if (videoStateCurrent == null) return -1;
            try {
                Object state = videoStateCurrent.invoke(null);
                return state == null ? -1 : ("PLAYING".equals(state.toString()) ? 1 : 0);
            } catch (Throwable t) {
                return -1;
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Per activity controller.
    // ---------------------------------------------------------------------------------------------

    private static final class Controller {
        private static final long TICK_MS = 250;
        private static final String CHAT_URL = "https://chatreplay.stream/chat/0.4.3/";
        private static final String BUTTON_TAG = "chatreplay_button";

        private final WeakReference<Activity> activityRef;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private boolean running;
        private boolean warnedMissingMorphe;

        // Chat state.
        private WebView web;
        /** Increased with every loaded video, so late callbacks of a previous video are ignored. */
        private int generation;
        private String loadedVideoId = "";
        private boolean supported;
        private boolean chatReady;
        private int lastPlaying = -2;
        private boolean lastDark;

        // UI.
        private ChatPanel panel;
        private boolean panelOpen;
        private WeakReference<ImageView> buttonRef = new WeakReference<>(null);
        private WeakReference<View> controlsRef = new WeakReference<>(null);
        private Object backCallback;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!running) return;
                try {
                    update();
                } catch (Throwable t) {
                    Log.e(TAG, "update failure", t);
                }
                handler.postDelayed(this, TICK_MS);
            }
        };

        Controller(Activity activity) {
            activityRef = new WeakReference<>(activity);
        }

        void start() {
            if (running) return;
            running = true;
            handler.post(tick);
        }

        void stop() {
            running = false;
            handler.removeCallbacks(tick);
        }

        void destroy() {
            stop();
            unregisterBack();
            if (web != null) {
                try {
                    web.destroy();
                } catch (Throwable ignored) {
                }
                web = null;
            }
        }

        // ---- main loop ----

        private void update() {
            Activity activity = activityRef.get();
            if (activity == null) return;

            if (!Morphe.isAvailable()) {
                if (!warnedMissingMorphe) {
                    warnedMissingMorphe = true;
                    Toast.makeText(activity, "ChatReplay needs the official Morphe YouTube patches",
                            Toast.LENGTH_LONG).show();
                }
                return;
            }

            final String playerType = Morphe.playerType();
            final boolean playerOpen = playerType.equals("WATCH_WHILE_MAXIMIZED")
                    || playerType.equals("WATCH_WHILE_FULLSCREEN")
                    || playerType.equals("WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN")
                    || playerType.equals("WATCH_WHILE_PICTURE_IN_PICTURE");

            final String videoId = Morphe.videoId();
            if (playerOpen && !videoId.isEmpty() && !videoId.equals(loadedVideoId)) {
                loadVideo(activity, videoId);
            }

            ImageView button = playerOpen ? ensureButton(activity) : buttonRef.get();
            if (button != null) {
                button.setVisibility(supported ? View.VISIBLE : View.GONE);
                if (supported) keepContainerVisible(button);
            }

            // Play / pause.
            if (chatReady) {
                final int playing = Morphe.playing();
                if (playing != -1 && playing != lastPlaying) {
                    lastPlaying = playing;
                    js("crSend(102," + playing + ")");
                }
                final boolean dark = isDark(activity);
                if (dark != lastDark) {
                    lastDark = dark;
                    js("crSend(103," + dark + ")");
                    if (panel != null) panel.applyTheme(dark);
                }
            }

            // Panel.
            final boolean show = panelOpen && supported && playerOpen;
            if (show) {
                ChatPanel p = getPanel(activity);
                p.layout(activity, controlsRef.get(), playerType.contains("FULLSCREEN")
                        || activity.getResources().getConfiguration().orientation
                        == Configuration.ORIENTATION_LANDSCAPE);
                if (p.getVisibility() != View.VISIBLE) p.setVisibility(View.VISIBLE);
            } else if (panel != null && panel.getVisibility() == View.VISIBLE) {
                panel.setVisibility(View.GONE);
            }
            if (show) registerBack(activity);
            else unregisterBack();
        }

        // ---- chat WebView ----

        @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
        private WebView getWeb(Activity activity) {
            if (web != null) return web;
            WebView w = new WebView(activity);
            WebSettings s = w.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            s.setSupportMultipleWindows(false);
            w.setBackgroundColor(Color.TRANSPARENT);
            w.setWebViewClient(new WebViewClient());
            w.setWebChromeClient(new WebChromeClient());
            CookieManager cookies = CookieManager.getInstance();
            cookies.setAcceptCookie(true);
            cookies.setAcceptThirdPartyCookies(w, true);
            w.addJavascriptInterface(new Bridge(this), "CR");
            web = w;
            return w;
        }

        private void loadVideo(Activity activity, String videoId) {
            generation++;
            loadedVideoId = videoId;
            supported = false;
            chatReady = false;
            lastPlaying = -2;
            panelOpen = false;
            lastDark = isDark(activity);

            WebView w = getWeb(activity);
            // The WebView lives in the panel (hidden until opened) so its scripts keep running.
            getPanel(activity);
            w.loadDataWithBaseURL("https://www.youtube.com/watch?v=" + videoId,
                    wrapperHtml(videoId, generation, lastDark), "text/html", "utf-8", null);
            Log.d(TAG, "Checking " + videoId);
        }

        void onInit(int gen, boolean ok) {
            if (gen != generation) return;
            supported = ok;
            chatReady = ok;
            Log.d(TAG, "Video " + loadedVideoId + (ok ? " has" : " has no") + " chat replay");
        }

        void onClose(int gen) {
            if (gen != generation) return;
            panelOpen = false;
        }

        private void js(String script) {
            if (web != null) web.evaluateJavascript(script, null);
        }

        private static String wrapperHtml(String videoId, int gen, boolean dark) {
            return "<!doctype html><html><head>"
                    + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                    + "<style>html,body{margin:0;height:100%;overflow:hidden;background:transparent}"
                    + "iframe{border:0;width:100%;height:100%;display:block}</style></head><body>"
                    + "<iframe id=\"f\" allow=\"autoplay; clipboard-write\" src=\"" + CHAT_URL + "\"></iframe>"
                    + "<script>(function(){"
                    + "var VID=" + jsString(videoId) + ",GEN=" + gen + ",DARK=" + dark + ";"
                    + "var f=document.getElementById('f'),nextId=1000000,pending={};"
                    + "function m(id,type,comm,data){return{s:'wm',id:id,cId:'ext',type:type,comm:comm,data:data};}"
                    + "function send(comm,data){var id=++nextId;var p=new Promise(function(r){pending[id]=r;});"
                    + "f.contentWindow.postMessage(m(id,0,comm,data),'*');return p;}"
                    + "window.crSend=function(c,d){send(c,d);};"
                    // Requests from the chat page, answered like the browser extension does.
                    + "async function handle(d){switch(d.comm){"
                    + "case 201:send(103,DARK);send(104);var st=await send(101,VID);"
                    + "CR.onInit(GEN,!!st);if(st){var p=CR.playing();if(p>=0)send(102,p);}return;"
                    + "case 202:case 205:CR.close(GEN);return;"
                    + "case 203:CR.seek(GEN,+d.data);return;"
                    + "case 204:return CR.time();"
                    + "}}"
                    + "window.addEventListener('message',function(e){"
                    + "if(e.source!==f.contentWindow)return;var d=e.data;if(!d||d.s!=='wm')return;"
                    + "if(d.type===1){var l=pending[d.id];if(l){delete pending[d.id];l(d.data);}return;}"
                    + "var src=e.source;Promise.resolve(handle(d)).then(function(r){"
                    + "src.postMessage(m(d.id,1,d.comm,r),'*');});});"
                    // No answer at all, such as the site being down: treat as unsupported.
                    + "setTimeout(function(){if(Object.keys(pending).length===0&&nextId===1000000)CR.onInit(GEN,false);},30000);"
                    + "})();</script></body></html>";
        }

        private static String jsString(String s) {
            StringBuilder b = new StringBuilder("\"");
            for (char c : s.toCharArray()) {
                if (Character.isLetterOrDigit(c) || c == '-' || c == '_') b.append(c);
            }
            return b.append('"').toString();
        }

        // ---- player button ----

        private ImageView ensureButton(Activity activity) {
            ImageView existing = buttonRef.get();
            if (existing != null && existing.isAttachedToWindow()) return existing;

            View root = activity.getWindow().getDecorView();
            Resources res = activity.getResources();
            final int controlsId = id(res, activity, "controls_layout");
            View controls = controlsId != 0 ? findShown(root, controlsId) : null;
            if (controls == null) return null;
            controlsRef = new WeakReference<>(controls);

            ViewGroup target = null;
            int index = 0;
            final int containerId = id(res, activity, "player_additional_view_container");
            if (containerId != 0 && controls.findViewById(containerId) instanceof LinearLayout) {
                target = controls.findViewById(containerId);
            } else {
                final int overflowId = id(res, activity, "player_overflow_button");
                View overflow = overflowId != 0 ? controls.findViewById(overflowId) : null;
                if (overflow != null && overflow.getParent() instanceof LinearLayout) {
                    target = (ViewGroup) overflow.getParent();
                    index = target.indexOfChild(overflow);
                }
            }
            if (target == null) return null;

            View old = target.findViewWithTag(BUTTON_TAG);
            if (old instanceof ImageView) {
                buttonRef = new WeakReference<>((ImageView) old);
                return (ImageView) old;
            }

            ImageView button = createButton(activity, target);
            target.addView(button, index, buttonParams(activity, target));
            buttonRef = new WeakReference<>(button);
            return button;
        }

        private ImageView createButton(Activity activity, ViewGroup container) {
            ImageView button = new ImageView(activity);
            button.setTag(BUTTON_TAG);
            button.setContentDescription("Chat replay");
            button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            button.setFocusable(true);
            button.setClickable(true);
            button.setVisibility(View.GONE);

            Drawable icon = appDrawable(activity,
                    "yt_outline_message_bubble_left_vd_theme_24",
                    "yt_outline_message_bubble_left_white_24",
                    "yt_outline_message_bubble_left_black_24");
            if (icon != null) {
                button.setImageDrawable(icon);
                button.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            } else {
                button.setImageDrawable(new ChatIcon(activity));
            }

            // Same background as the app's own player buttons.
            final int attr = activity.getResources().getIdentifier(
                    "ytPlayerOverlayButtonBackground", "attr", resPackage(activity));
            if (attr != 0) {
                TypedValue value = new TypedValue();
                if (activity.getTheme().resolveAttribute(attr, value, true) && value.resourceId != 0) {
                    button.setBackgroundResource(value.resourceId);
                }
            }

            // Same size and padding as a sibling button of the app, if there is one.
            for (int i = 0; i < container.getChildCount(); i++) {
                View sibling = container.getChildAt(i);
                if (sibling instanceof ImageView && sibling.getWidth() > 0) {
                    button.setPadding(sibling.getPaddingLeft(), sibling.getPaddingTop(),
                            sibling.getPaddingRight(), sibling.getPaddingBottom());
                    break;
                }
            }
            if (button.getPaddingTop() == 0) {
                final int padding = dimen(activity, "controls_overlay_action_button_padding", dp(activity, 12));
                button.setPadding(padding, padding, padding, padding);
            }

            button.setOnClickListener(v -> {
                panelOpen = !panelOpen;
                handler.removeCallbacks(tick);
                handler.post(tick);
            });
            return button;
        }

        private LinearLayout.LayoutParams buttonParams(Activity activity, ViewGroup container) {
            for (int i = 0; i < container.getChildCount(); i++) {
                View sibling = container.getChildAt(i);
                if (sibling instanceof ImageView
                        && sibling.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams copy =
                            new LinearLayout.LayoutParams((LinearLayout.LayoutParams) sibling.getLayoutParams());
                    copy.weight = 0;
                    return copy;
                }
            }
            final int size = dimen(activity, "controls_overlay_action_button_size", dp(activity, 48));
            return new LinearLayout.LayoutParams(size, size);
        }

        /**
         * The app hides its button container while it has nothing to show (no captions, no cast).
         * Show it while the player controls are shown, so the chat button can be seen.
         */
        private void keepContainerVisible(View button) {
            ViewParent parent = button.getParent();
            if (!(parent instanceof View container) || container.getVisibility() == View.VISIBLE) return;
            View controls = controlsRef.get();
            Activity activity = activityRef.get();
            if (controls == null || activity == null) return;
            final int overflowId = id(activity.getResources(), activity, "player_overflow_button");
            View overflow = overflowId != 0 ? controls.findViewById(overflowId) : null;
            if (overflow != null && overflow.getVisibility() == View.VISIBLE && overflow.getAlpha() > 0) {
                container.setVisibility(View.VISIBLE);
            }
        }

        // ---- panel ----

        private ChatPanel getPanel(Activity activity) {
            if (panel != null && panel.isAttachedToWindow()) return panel;
            FrameLayout content = activity.findViewById(android.R.id.content);
            if (panel == null) {
                panel = new ChatPanel(activity, getWeb(activity), () -> {
                    panelOpen = false;
                    handler.removeCallbacks(tick);
                    handler.post(tick);
                });
                panel.applyTheme(isDark(activity));
            }
            if (panel.getParent() instanceof ViewGroup parent) parent.removeView(panel);
            content.addView(panel);
            return panel;
        }

        // ---- back button closes the chat ----

        private void registerBack(Activity activity) {
            if (backCallback != null || Build.VERSION.SDK_INT < 33) return;
            OnBackInvokedCallback cb = () -> {
                panelOpen = false;
                handler.removeCallbacks(tick);
                handler.post(tick);
            };
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb);
            backCallback = cb;
        }

        private void unregisterBack() {
            if (backCallback == null || Build.VERSION.SDK_INT < 33) return;
            Activity activity = activityRef.get();
            if (activity != null) {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (OnBackInvokedCallback) backCallback);
            }
            backCallback = null;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // JavaScript bridge. Called on a WebView thread.
    // ---------------------------------------------------------------------------------------------

    private static final class Bridge {
        private final WeakReference<Controller> controller;
        private final Handler main = new Handler(Looper.getMainLooper());

        Bridge(Controller controller) {
            this.controller = new WeakReference<>(controller);
        }

        @JavascriptInterface
        public double time() {
            final long ms = Morphe.timeMs();
            return ms < 0 ? 0 : ms / 1000.0;
        }

        @JavascriptInterface
        public int playing() {
            return Morphe.playing();
        }

        @JavascriptInterface
        public void seek(int gen, double seconds) {
            main.post(() -> {
                Controller c = controller.get();
                if (c != null && c.generation == gen && seconds >= 0) Morphe.seek((long) (seconds * 1000));
            });
        }

        @JavascriptInterface
        public void onInit(int gen, boolean ok) {
            main.post(() -> {
                Controller c = controller.get();
                if (c != null) c.onInit(gen, ok);
            });
        }

        @JavascriptInterface
        public void close(int gen) {
            main.post(() -> {
                Controller c = controller.get();
                if (c != null) c.onClose(gen);
            });
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Chat panel, styled like the app's live chat panel.
    // ---------------------------------------------------------------------------------------------

    @SuppressLint("ViewConstructor")
    private static final class ChatPanel extends LinearLayout {
        private final View handle;
        private final LinearLayout header;
        private final TextView title;
        private final TextView subtitle;
        private final ImageView close;
        private final View divider;
        private final FrameLayout body;
        private boolean dark = true;
        private boolean overlay;

        ChatPanel(Activity activity, WebView web, Runnable onClose) {
            super(activity);
            setOrientation(VERTICAL);
            setClickable(true); // Do not pass touches to the app below.
            setVisibility(GONE);
            setElevation(dp(activity, 16));
            setTranslationZ(dp(activity, 16));

            handle = new View(activity);
            LayoutParams handleParams = new LayoutParams(dp(activity, 40), dp(activity, 4));
            handleParams.gravity = Gravity.CENTER_HORIZONTAL;
            handleParams.topMargin = dp(activity, 8);
            addView(handle, handleParams);

            header = new LinearLayout(activity);
            header.setOrientation(HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(activity, 16), 0, dp(activity, 4), 0);

            LinearLayout titles = new LinearLayout(activity);
            titles.setOrientation(VERTICAL);
            title = new TextView(activity);
            title.setText("Live chat replay");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            title.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            titles.addView(title);
            subtitle = new TextView(activity);
            subtitle.setText("Twitch chat · ChatReplay");
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            titles.addView(subtitle);
            header.addView(titles, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            close = new ImageView(activity);
            close.setContentDescription("Close");
            close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            Drawable x = appDrawable(activity, "yt_outline_x_vd_theme_24", "yt_outline_x_white_24",
                    "yt_outline_x_black_24");
            close.setImageDrawable(x != null ? x : new CloseIcon(activity));
            TypedValue ripple = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
                close.setBackgroundResource(ripple.resourceId);
            }
            close.setOnClickListener(v -> onClose.run());
            header.addView(close, new LayoutParams(dp(activity, 48), dp(activity, 48)));
            addView(header, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 52)));

            divider = new View(activity);
            addView(divider, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1) / 2)));

            body = new FrameLayout(activity);
            if (web.getParent() instanceof ViewGroup parent) parent.removeView(web);
            body.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            addView(body, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        }

        void applyTheme(boolean dark) {
            this.dark = dark;
            final int text = dark ? Color.WHITE : 0xFF0F0F0F;
            final int secondary = dark ? 0xFFAAAAAA : 0xFF606060;
            title.setTextColor(text);
            subtitle.setTextColor(secondary);
            close.setImageTintList(ColorStateList.valueOf(text));
            divider.setBackgroundColor(dark ? 0x33FFFFFF : 0x1A000000);
            GradientDrawable handleBg = new GradientDrawable();
            handleBg.setCornerRadius(dp(getContext(), 2));
            handleBg.setColor(dark ? 0x66FFFFFF : 0x33000000);
            handle.setBackground(handleBg);
            updateBackground();
        }

        private void updateBackground() {
            GradientDrawable bg = new GradientDrawable();
            final float r = dp(getContext(), 12);
            if (overlay) {
                bg.setColor(0xE60F0F0F);
                bg.setCornerRadius(r);
            } else {
                bg.setColor(dark ? 0xFF0F0F0F : Color.WHITE);
                bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
            }
            setBackground(bg);
            setClipToOutline(true);
        }

        /**
         * Portrait: fills the space under the player, like the app's live chat panel.
         * Fullscreen or landscape: see-through overlay on the right of the video.
         */
        void layout(Activity activity, View player, boolean fullscreen) {
            View content = (View) getParent();
            if (content == null) return;
            final int contentW = content.getWidth();
            final int contentH = content.getHeight();
            if (contentW == 0 || contentH == 0) return;

            if (fullscreen != overlay) {
                overlay = fullscreen;
                handle.setVisibility(overlay ? GONE : VISIBLE);
                if (overlay) {
                    title.setTextColor(Color.WHITE);
                    subtitle.setTextColor(0xFFAAAAAA);
                    close.setImageTintList(ColorStateList.valueOf(Color.WHITE));
                    divider.setBackgroundColor(0x33FFFFFF);
                    updateBackground();
                } else {
                    applyTheme(dark);
                }
            }

            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
            int width, height, top, margin;
            if (overlay) {
                margin = dp(activity, 8);
                width = Math.min(contentW * 2 / 5, dp(activity, 400));
                width = Math.max(width, Math.min(contentW / 2, dp(activity, 300)));
                height = contentH - 2 * margin;
                top = margin;
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.rightMargin = margin;
            } else {
                int playerBottom = -1;
                if (player != null && player.isAttachedToWindow() && player.getHeight() > 0) {
                    int[] p = new int[2];
                    int[] c = new int[2];
                    player.getLocationInWindow(p);
                    content.getLocationInWindow(c);
                    playerBottom = p[1] - c[1] + player.getHeight();
                }
                if (playerBottom <= 0 || playerBottom > contentH * 3 / 4) {
                    playerBottom = contentW * 9 / 16;
                }
                width = contentW;
                top = playerBottom;
                height = contentH - top;
                lp.gravity = Gravity.TOP | Gravity.START;
                lp.rightMargin = 0;
            }
            if (lp.width != width || lp.height != height || lp.topMargin != top) {
                lp.width = width;
                lp.height = height;
                lp.topMargin = top;
                setLayoutParams(lp);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers.
    // ---------------------------------------------------------------------------------------------

    static String resPackage(Activity activity) {
        // The resources keep the original package name even if the app package was renamed.
        Resources res = activity.getResources();
        if (res.getIdentifier("controls_layout", "id", "com.google.android.youtube") != 0) {
            return "com.google.android.youtube";
        }
        return activity.getPackageName();
    }

    static int id(Resources res, Activity activity, String name) {
        return res.getIdentifier(name, "id", resPackage(activity));
    }

    /** Like findViewById, but prefers a view that is laid out and shown, as players have several layouts. */
    static View findShown(View root, int id) {
        View[] best = new View[2];
        collect(root, id, best);
        return best[0] != null ? best[0] : best[1];
    }

    private static void collect(View view, int id, View[] best) {
        if (best[0] != null) return;
        if (view.getId() == id) {
            if (view.getWidth() > 0 && view.isShown()) {
                best[0] = view;
                return;
            }
            if (best[1] == null) best[1] = view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), id, best);
        }
    }

    static int dimen(Activity activity, String name, int fallback) {
        final int id = activity.getResources().getIdentifier(name, "dimen", resPackage(activity));
        if (id == 0) return fallback;
        try {
            return activity.getResources().getDimensionPixelSize(id);
        } catch (Throwable t) {
            return fallback;
        }
    }

    static Drawable appDrawable(Activity activity, String... names) {
        for (String name : names) {
            final int id = activity.getResources().getIdentifier(name, "drawable", resPackage(activity));
            if (id == 0) continue;
            try {
                Drawable d = activity.getDrawable(id);
                if (d != null) return d.mutate();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    static boolean isDark(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                != Configuration.UI_MODE_NIGHT_NO;
    }

    static int dp(android.content.Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /** Outline speech bubble, used if the app's own icon is not found. */
    private static class ChatIcon extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int size;

        ChatIcon(android.content.Context context) {
            size = dp(context, 24);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(context, 2));
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(Color.WHITE);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = getBounds().width() / 24f;
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            Path p = new Path();
            p.moveTo(4 * s, 4 * s);
            p.lineTo(20 * s, 4 * s);
            p.lineTo(20 * s, 16 * s);
            p.lineTo(8 * s, 16 * s);
            p.lineTo(4 * s, 20 * s);
            p.close();
            canvas.drawPath(p, paint);
            canvas.restore();
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class CloseIcon extends ChatIcon {
        CloseIcon(android.content.Context context) {
            super(context);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = getBounds().width() / 24f;
            float l = getBounds().left, t = getBounds().top;
            canvas.drawLine(l + 6 * s, t + 6 * s, l + 18 * s, t + 18 * s, paint);
            canvas.drawLine(l + 18 * s, t + 6 * s, l + 6 * s, t + 18 * s, paint);
        }
    }
}
