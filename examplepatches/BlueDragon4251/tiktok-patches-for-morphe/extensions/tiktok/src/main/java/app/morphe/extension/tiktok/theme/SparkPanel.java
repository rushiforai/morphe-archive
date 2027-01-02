package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.webkit.WebView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.net.URI;
import java.util.WeakHashMap;

/** UI thread only. Spark also hosts unrelated pages, so the shared frame IDs alone never opt in. */
@SuppressWarnings("deprecation")
public final class SparkPanel {
    private static final String ACTIVITY = "com.bytedance.hybrid.spark.page.SparkActivity";
    private static final WeakHashMap<Activity, Binding> ACTIVE = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> FROM_PREFERENCES = new WeakHashMap<>();
    private static final WeakHashMap<Activity, WeakReference<View>> FROM_CENTER = new WeakHashMap<>();
    private static long preferencesUntil;
    private static volatile long centerRequestUntil;
    private static long pressedUntil, fromDrawerUntil, returningUntil;
    private static WeakReference<Activity> lastWeb = new WeakReference<>(null);
    private static final WeakHashMap<Activity, Long> CHECK_DRAWER = new WeakHashMap<>();
    private static final WeakHashMap<View, Long> NEXT_CHECK = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> MATCHED = new WeakHashMap<>();

    private SparkPanel() { }

    // Called only at EnterActivityCenterAction.getSchema, before optional gate overrides.
    // The WebKit renderer may use a CDN alias. No schema or URL is retained.
    public static void enteringCenter() {
        centerRequestUntil = SystemClock.uptimeMillis() + 5000L;
    }

    // The drawer can disappear before onPause, and the launcher class can be an
    // alias. Observe the existing sidebar draw pass without replacing any listeners.
    static void visibleDrawer(View sidebar) {
        long now = SystemClock.uptimeMillis();
        fromDrawerUntil = now + 8000L;
        View rows = sidebar.findViewById(0x7f0a64c9); // v90
        if (rows instanceof ViewGroup && centerPressed((ViewGroup) rows)) pressedUntil = now + 2200L;
    }

    static boolean centerPressed(ViewGroup rows) {
        // v90 -> section -> row -> g94 -> title_tv. Only inspect the fixed
        // navigation label of a pressed cell, never its accessory value.
        for (int i = 0; i < Math.min(rows.getChildCount(), 16); i++) {
            View section = rows.getChildAt(i);
            if (!(section instanceof ViewGroup) || section.getVisibility() != View.VISIBLE) continue;
            ViewGroup group = (ViewGroup) section;
            for (int k = 0; k < Math.min(group.getChildCount(), 16); k++) {
                View row = group.getChildAt(k);
                if (row.getVisibility() != View.VISIBLE) continue;
                View cell = row.findViewById(0x7f0a1498);
                if (cell == null || !(row.isPressed() || cell.isPressed()
                        || cell.getParent() instanceof View && ((View) cell.getParent()).isPressed())) continue;
                View title = cell.findViewById(0x7f0a8692);
                return title instanceof android.widget.TextView
                        && menuTitle(((android.widget.TextView) title).getText());
            }
        }
        return false;
    }

    // The keyword renderer has no native title. Only admit it on the next navigation out
    // of the content preferences list. Never inspect a keyword or the destination URL.
    static void departing(Activity activity) {
        preferencesUntil = 0;
        try {
            long now = SystemClock.uptimeMillis();
            returningUntil = 0;
            if (ACTIVITY.equals(activity.getClass().getName())) {
                lastWeb = new WeakReference<>(activity);
                return;
            }
            if ("com.ss.android.ugc.aweme.splash.SplashActivity".equals(activity.getClass().getName())) {
                View drawer = activity.getWindow().getDecorView().findViewById(0x7f0a6de3); // wxz
                View rows = drawer == null ? null : drawer.findViewById(0x7f0a64c9); // v90
                // The profile drawer may already be sliding out when onPause runs.
                // Its presence alone allows a bounded menu check, never a color change.
                if (rows != null) {
                    fromDrawerUntil = now + 10000L;
                }
                return;
            }
            if (!"com.ss.android.ugc.aweme.host.TikTokHostActivity".equals(activity.getClass().getName())) return;
            View root = activity.getWindow().getDecorView();
            if (root.findViewById(0x7f0a8005) != null && root.findViewById(0x7f0a2f57) != null
                    && root.findViewById(0x7f0a524a) != null) returningUntil = now + 2400L;
            View first = root.findViewById(0x7f0a2c30); // knc
            View second = root.findViewById(0x7f0a6bb4); // wiv
            if (first != null && second != null && first.getParent() == second.getParent()) {
                preferencesUntil = SystemClock.uptimeMillis() + 10000L;
            }
        } catch (RuntimeException | LinkageError ignored) { }
    }

    static void apply(Activity activity) {
        if (activity == null || !ACTIVITY.equals(activity.getClass().getName())) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            if (!FROM_PREFERENCES.containsKey(activity)) {
                FROM_PREFERENCES.put(activity, preferencesUntil > SystemClock.uptimeMillis());
                long now = SystemClock.uptimeMillis();
                // Consume only on the next Spark launch. An intervening pause (e.g.
                // a proxy activity) must not discard the action-specific signal.
                if (pressedUntil > now || centerRequestUntil > now) FROM_CENTER.put(activity, null);
                if (fromDrawerUntil > now) CHECK_DRAWER.put(activity, now + 6500L);
                pressedUntil = 0;
                centerRequestUntil = 0;
                fromDrawerUntil = 0;
                preferencesUntil = 0;
            }
            Binding binding = ACTIVE.get(activity);
            boolean enabled = !activity.isFinishing() && !"default".equals(ThemeStateStore.currentPreset(activity))
                    && ThemeEngine.isDarkUi(activity);
            View frame = enabled ? frame(window.getDecorView(), activity) : null;
            if (binding != null && (frame == null || binding.target.get() != frame)) {
                ACTIVE.remove(activity);
                binding.restore(window);
                binding = null;
            }
            if (frame == null) return;

            if (binding == null) {
                if (frame.getLayerType() != View.LAYER_TYPE_NONE || !frame.isHardwareAccelerated()) return;
                binding = new Binding(frame, window);
                ACTIVE.put(activity, binding);
            }
            int bg = ThemeEngine.backgroundColor(activity) | Color.BLACK;
            int fg = ThemeEngine.textColor(activity) | Color.BLACK;
            binding.update(window, frame, bg, fg);
            View host = "0BED".equals(frame.getClass().getSimpleName()) ? frame : child(frame, "0BED");
            binding.history(host == null ? null : child(host, "WebKitView"));
        } catch (RuntimeException | LinkageError ignored) {
            Binding binding = ACTIVE.remove(activity);
            if (binding != null) {
                try { binding.restore(activity.getWindow()); } catch (RuntimeException | LinkageError ignoredAgain) { }
            }
        }
    }

    // A WebKit route change can finish between two of the normal panel
    // scans, without a new Android layout or another frame afterwards.
    static void webDraw(Activity activity) {
        Binding binding = ACTIVE.get(activity);
        if (binding != null && binding.browserRef != null) binding.queueCheck();
    }

    private static View frame(View root, Activity activity) {
        View frame = root.findViewById(0x7f0a6dd0); // wxg, including the edge-to-edge insets
        if (frame == null || !frame.isShown() || frame.getWidth() == 0) return null;
        View content = frame.findViewById(0x7f0a0180); // cnz
        if (content == null || !content.isShown()) return null;
        View host = child(content, "0BED");
        if (host == null) return null;
        View browser = child(host, "WebKitView");
        if (browser != null) {
            // Target the immediate WebKit container, as in the verified advertising
            // page. The outer Spark frame may already use its own hardware layer.
            View plane = host;
            Binding active = ACTIVE.get(activity);
            if (host.getLayerType() != View.LAYER_TYPE_NONE && (active == null || active.target.get() != host)) {
                plane = content;
            }
            if (activity == lastWeb.get() && activity.hasWindowFocus()
                    && returningUntil > SystemClock.uptimeMillis()) {
                // A return from the native ad-history screen identifies the same
                // Activity center document even on devices with opaque WebKit URLs.
                MATCHED.put(browser, true);
                returningUntil = 0;
            }
            if (Boolean.TRUE.equals(MATCHED.get(browser))) return plane;
            if (FROM_CENTER.containsKey(activity) && FROM_CENTER.get(activity) == null) {
                FROM_CENTER.put(activity, new WeakReference<>(browser));
            }
            if (activityCenter(activity, browser)) return plane;
            return null;
        }
        return Boolean.TRUE.equals(FROM_PREFERENCES.get(activity))
                && keywordPanel(child(host, "0D60")) ? frame : null;
    }

    // The activity-center landing page can use an opaque local URL and no document
    // title. Only compare three fixed menu labels on the initial drawer destination.
    // No bridge, page mutation, script enabling, history inspection or returned text.
    private static final String CENTER_MENU =
            "(()=>{const root=document.body;if(!root)return false;" +
            "const has=s=>document.evaluate(\"boolean(.//text()[normalize-space(.)='\"+s+\"'])\"," +
            "root,null,XPathResult.BOOLEAN_TYPE,null).booleanValue;" +
            "return (has('Aufrufverlauf')&&has('Kommentarverlauf')&&has('Suchverlauf'))||" +
            "(has('Watch history')&&has('Comment history')&&has('Search history'));})()";

    private static void confirmCenterMenu(Activity activity, View browser) {
        long now = SystemClock.uptimeMillis();
        Long next = NEXT_CHECK.get(browser);
        if (next != null && next > now) return;
        NEXT_CHECK.put(browser, now + 350L);
        try {
            android.webkit.ValueCallback<String> result = answer -> {
                if (!"true".equals(answer) || activity.isFinishing() || !browser.isAttachedToWindow()
                        || !browser.isShown() || browser.getRootView() != activity.getWindow().getDecorView()) return;

                MATCHED.put(browser, true);
                apply(activity);
            };
            evaluate(browser, CENTER_MENU, result);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void evaluate(View browser, String script, android.webkit.ValueCallback<String> result)
            throws ReflectiveOperationException {
        Class<?> type = browser instanceof WebView ? WebView.class : browser.getClass();
        type.getMethod("evaluateJavascript", String.class, android.webkit.ValueCallback.class)
                .invoke(browser, script, result);
    }

    // In 48.4.2, #video-list is drawn inside the same WebKit plane as the
    // toolbar. A colour matrix applied to that plane cannot preserve cover
    // pixels. Style only the surrounding chrome in this one activity-center
    // view, including the sticky banner. Only the presence of the grid is
    // returned, never an entry, image source or text.
    private static final String STYLE_ID = "blueit-watch-chrome";
    private static final String HISTORY_SCOPE =
            "const h=location.hostname,p=location.protocol;"
            + "if(p!=='file:'&&p!=='about:'&&(p!=='https:'||"
            + "!/(^|[.])(tiktok[.]com|tiktokcdn[.]com|tiktokv[.]com|ttwstatic[.]com)$/.test(h)))return false;";
    private static final String CLEAR_HISTORY_STYLE =
            "(()=>{" + HISTORY_SCOPE + "document.querySelector('style#" + STYLE_ID + "')?.remove()})()";
    private static final String GRID_PRESENT =
            "document.head&&document.querySelector('#root #video-list')&&document.querySelector('#root #top-banner')";
    // Warm covers can be ready on the very first web frame, before Android
    // sees the route change. Arm this rule on the menu, not in the callback.
    // The real grid stylesheet replaces it immediately. With no callback
    // the one-shot animation expires by itself, leaving no hidden content.
    private static final String ARM_GRID =
            "if(document.head&&document.getElementById('root')&&!document.querySelector('style#" + STYLE_ID + "')){"
            + "const guard=document.createElement('style');guard.id='" + STYLE_ID + "';"
            + "guard.textContent='@keyframes blueitWatchReady{from{opacity:0}to{opacity:1}}"
            + "#root:has(#top-banner) #video-list{animation:blueitWatchReady 450ms steps(1,end)}';"
            + "document.head.appendChild(guard)}";
    private static final String CHECK_GRID = "(()=>{" + HISTORY_SCOPE + ARM_GRID
            + "return !!(" + GRID_PRESENT + ")})()";

    static String historyStyle(int background, int foreground) {
        String bg = cssColor(background), fg = cssColor(foreground);
        // The fixed title has nested white backing views above #top-banner.
        // Limit the backing overrides to chrome, leaving action states
        // alone. A blank cover should show the grid's paper,
        // without replacing its background-image, gradients or media pixels.
        String scope = "#root:has(#video-list) ";
        // The date sheet is mounted outside #root. Its generated IDs
        // change every time, so use the dialog role and radio group.
        String dates = "html:has(#root #video-list) :is([role=dialog],[role=alertdialog],[aria-modal=true])"
                + ":has(:is([role=radio],input[type=radio]))";
        String css = "html:has(#root #video-list),html:has(#root #video-list) body,"
                + "#root:has(#video-list),#root :has(#video-list),#root #video-list,"
                + scope + "#top-banner," + scope + ":is(header,nav,[role=banner])"
                + "{background-color:" + bg + "!important;color:" + fg + "!important}"
                + scope + ":is(div,main,section):not(:has(#video-list),#video-list,#video-list *,"
                + "#top-banner,#top-banner *,[role=dialog],[role=dialog] *)"
                + "{background-color:transparent!important}"
                + scope + ":not(#video-list,#video-list *,[role=dialog],[role=dialog] *)"
                + "{color:" + fg + "!important}"
                + "#root #video-list :is(div,li,span,img,picture):not([role=button],[role=checkbox])"
                + "{background-color:transparent!important}"
                + scope + "svg:not(#video-list *,[fill=none]),"
                + scope + "svg [fill]:not(#video-list *,[fill=none],[fill=transparent])"
                + "{fill:currentColor!important}"
                + dates + "{background-color:" + bg + "!important;color:" + fg + "!important}"
                + dates + " :is(div,section,header,span,label,p,h1,h2,h3)"
                + ":not(button *,[role=button],[role=button] *,[role=radio],[role=radio] *)"
                + "{background-color:transparent!important;color:" + fg + "!important}"
                + dates + " button:not(:has(svg,img)):not([aria-label])"
                + "{background-color:#fe2c55!important;color:white!important;border-radius:999px!important}"
                + dates + " svg:not([role=radio] *,[aria-checked] *){color:" + fg + "!important}"
                + dates + " svg :is([fill=black],[fill=\"#161823\" i],[fill=\"#000\"],[fill=\"#000000\"])"
                + "{fill:currentColor!important}";
        return "(()=>{" + HISTORY_SCOPE + "const d=document,s=d.querySelector('style#" + STYLE_ID + "');"
                + "if(!(" + GRID_PRESENT + "))"
                + "{if(s)s.remove();" + ARM_GRID + "return false}"
                + "if(!CSS.supports('selector(:has(*))'))return true;"
                + "const el=s||d.createElement('style'),css='" + css + "';"
                + "if(!s){el.id='" + STYLE_ID + "';d.head.appendChild(el)}"
                + "if(el.textContent!==css)el.textContent=css;"
                + "return true})()";
    }

    private static String cssColor(int color) {
        return "#" + Integer.toHexString(color | Color.BLACK).substring(2);
    }

    private static boolean activityCenter(Activity activity, View browser) {
        // Never consult the initial SparkContext after the visible renderer navigates away.
        // WebKitView can also be a wrapper, not an android.webkit.WebView.
        String current = null;
        try {
            Object value = browser instanceof WebView ? ((WebView) browser).getUrl()
                    : browser.getClass().getMethod("getUrl").invoke(browser);
            if (value instanceof String) current = (String) value;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        WeakReference<View> original = FROM_CENTER.get(activity);
        boolean launched = original != null && original.get() == browser;
        Long deadline = CHECK_DRAWER.get(activity);
        boolean fromDrawer = deadline != null && deadline > SystemClock.uptimeMillis();
        if (launched && (!(browser instanceof WebView) || !((WebView) browser).canGoBack())) return true;
        if (current != null && !current.isEmpty() && !"about:blank".equals(current)) {
            if (centerRoute(current)) return true;
            if (sparkCenterRoute(activity) && (launched || CHECK_DRAWER.containsKey(activity))) return true;
            // Do not reject an embedded Activity center subpage just because it has
            // a fragment or the app loaded its document through a CDN alias.
            if (launched && sameDocument(browser, current)) return true;
            if (!trustedPage(current)) {
                if (fromDrawer && (current.startsWith("file:") || current.startsWith("about:"))) {
                    confirmCenterMenu(activity, browser);
                }
                return false;
            }
        } else if (launched || sparkCenterRoute(activity)) {
            return true;
        }
        if (fromDrawer) confirmCenterMenu(activity, browser);
        CharSequence title = browser instanceof WebView ? ((WebView) browser).getTitle() : null;
        return centerTitle(title == null || title.length() == 0 ? activity.getTitle() : title);
    }

    private static boolean sameDocument(View browser, String current) {
        try {
            Object value = browser.getClass().getMethod("getOriginalUrl").invoke(browser);
            if (value instanceof String && !((String) value).isEmpty()) {
                return document((String) value).equals(document(current));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return browser instanceof WebView && !((WebView) browser).canGoBack();
    }

    private static String document(String url) {
        int end = url.length();
        int query = url.indexOf('?'), fragment = url.indexOf('#');
        if (query >= 0) end = Math.min(end, query);
        if (fragment >= 0) end = Math.min(end, fragment);
        return url.substring(0, end);
    }

    private static boolean trustedPage(String url) {
        try {
            URI route = URI.create(document(url));
            String host = route.getHost();
            if (!"https".equalsIgnoreCase(route.getScheme()) || host == null
                    || route.getRawUserInfo() != null || (route.getPort() != -1 && route.getPort() != 443)) return false;
            return host.equals("tiktok.com") || host.endsWith(".tiktok.com")
                    || host.endsWith(".tiktokcdn.com") || host.endsWith(".tiktokv.com")
                    || host.endsWith(".ttwstatic.com");
        } catch (IllegalArgumentException ignored) { return false; }
    }

    // All activity center tabs can share a single document. Do not match references
    // inside unrelated query parameters or allow a different site's copy of the path.
    static boolean centerRoute(String url) {
        if (url == null || !trustedPage(url)) return false;
        String path = URI.create(document(url)).normalize().getRawPath();
        if (path == null) return false;
        return path.contains("/activity_center/") || path.endsWith("/activity_center")
                || path.endsWith("/activity_center.html") || path.contains("/activity-center/")
                || path.contains("/tiktok_activity_center/") || path.contains("/pns_activity_center/");
    }

    // Same typed SparkContext field used by the existing external-browser patch. Only
    // a boolean leaves this method. No route, form values or page contents are retained.
    private static boolean sparkCenterRoute(Activity activity) {
        try {
            for (Class<?> type = activity.getClass(); type != null && type != Activity.class; type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (!"com.bytedance.hybrid.spark.SparkContext".equals(field.getType().getName())) continue;
                    field.setAccessible(true);
                    Object context = field.get(activity);
                    if (context == null) continue;
                    for (Class<?> c = context.getClass(); c != null; c = c.getSuperclass()) {
                        try {
                            Field route = c.getDeclaredField("url");
                            if (route.getType() != String.class) return false;
                            route.setAccessible(true);
                            String value = (String) route.get(context);
                            return value != null && centerRoute(value);
                        } catch (NoSuchFieldException ignored) { }
                    }
                }
            }
        } catch (IllegalAccessException | RuntimeException | LinkageError ignored) { }
        return false;
    }

    private static boolean menuTitle(CharSequence title) {
        return title != null && ("Aktivitätszentrum".contentEquals(title)
                || "Aktivitätscenter".contentEquals(title) || "Activity center".contentEquals(title)
                || "Activity Center".contentEquals(title) || "Activity centre".contentEquals(title));
    }

    private static boolean centerTitle(CharSequence title) {
        return title != null && (menuTitle(title) || "Aufrufverlauf".contentEquals(title) || "Watch history".contentEquals(title)
                || "Kommentarverlauf".contentEquals(title) || "Comment history".contentEquals(title)
                || "Suchverlauf".contentEquals(title) || "Search history".contentEquals(title)
                || "Verlauf von Erwähnungen".contentEquals(title) || "Mention history".contentEquals(title)
                || "Kontoverlauf".contentEquals(title) || "Account history".contentEquals(title)
                || "Verlauf für die Wiederverwendung von Inhalten".contentEquals(title)
                || "Reuse of content history".contentEquals(title));
    }

    private static View child(View view, String name) {
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < Math.min(8, group.getChildCount()); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE && name.equals(child.getClass().getSimpleName())) return child;
        }
        return null;
    }

    private static boolean keywordPanel(View renderer) {
        if (!(renderer instanceof ViewGroup) || child(renderer, "1Oar") == null) return false;
        int width = renderer.getWidth(), height = renderer.getHeight();
        View back = child(renderer, "0E0e");
        if (back == null || back.getLeft() > width / 4 || back.getTop() > height / 4) return false;
        ViewGroup group = (ViewGroup) renderer;
        boolean header = false, action = false;
        for (int i = 0; i < Math.min(8, group.getChildCount()); i++) {
            View part = group.getChildAt(i);
            if (part.getVisibility() != View.VISIBLE || !"AndroidView".equals(part.getClass().getSimpleName())) continue;
            if (part.getTop() < height / 4 && part.getWidth() >= width * .9f) header = true;
            if (part.getTop() > height * .65f && part.getWidth() > width * .6f
                    && child(part, "0DWS") != null) action = true;
        }
        return header && action;
    }

    // Map black ink to the theme foreground and white paper to its background in one draw.
    // Keep each channel's offset from luma so coloured controls are not turned into negatives.
    static Paint palette(int background, int foreground) {
        float[] matrix = new float[20];
        for (int row = 0; row < 3; row++) {
            int shift = 16 - 8 * row;
            int ink = (foreground >>> shift) & 255;
            float delta = (((background >>> shift) & 255) - ink) / 255f - 1f;
            int i = row * 5;
            matrix[i] = delta * .2126f;
            matrix[i + 1] = delta * .7152f;
            matrix[i + 2] = delta * .0722f;
            matrix[i + row] += 1f;
            matrix[i + 4] = ink;
        }
        matrix[18] = 1f;
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(matrix));
        return paint;
    }

    static final class Binding {
        final WeakReference<View> target;
        final int nativeStatus, nativeNav, nativeIcons;
        ColorDrawable backing;
        int bg, fg;
        private WeakReference<View> browserRef;
        private String style;
        private boolean media;
        private long nextCheck;
        private int request;
        private boolean queued;
        private Runnable reveal;
        private final Runnable check = () -> {
            queued = false;
            View browser = browserRef == null ? null : browserRef.get();
            if (browser != null && browser.isAttachedToWindow() && browser.isShown()) history(browser);
        };

        Binding(View frame, Window window) {
            target = new WeakReference<>(frame);
            nativeStatus = window.getStatusBarColor();
            nativeNav = window.getNavigationBarColor();
            nativeIcons = icons(window, -1);
        }

        void update(Window window, View frame, int background, int foreground) {
            if (bg != background || fg != foreground) {
                cancelReveal(frame);
                bg = background;
                fg = foreground;
                style = null;
                nextCheck = 0;
                request++;
                paint(frame);
            } else if (!media && frame.getLayerType() == View.LAYER_TYPE_NONE) {
                paint(frame);
            }
            // The navigation/status protection is a sibling of the web content.
            ThemePanelContrast.sparkInsets(window.getDecorView(), frame);
            if (window.getStatusBarColor() != bg) window.setStatusBarColor(bg);
            if (window.getNavigationBarColor() != bg) window.setNavigationBarColor(bg);
            icons(window, 0);
        }

        private void paint(View frame) {
            if (frame.getBackground() == null) frame.setBackground(backing = new ColorDrawable(Color.WHITE));
            if (backing != null) backing.setColor(media ? bg : Color.WHITE);
            if (media) frame.setLayerType(View.LAYER_TYPE_NONE, null);
            else frame.setLayerType(View.LAYER_TYPE_HARDWARE, palette(bg, fg));
        }

        // The menu and the grid can share a WebView, including on Back.
        // Re-use Spark's draw-triggered checks. No timers in the web document,
        // JavaScript bridge, or access to the user's watch history.
        void history(View browser) {
            View frame = target.get();
            if (frame == null) return;
            if (browserRef != null && browserRef.get() != browser) {
                clearHistory();
                if (media || reveal != null) {
                    cancelReveal(frame);
                    media = false;
                    paint(frame);
                }
            }
            if (browser == null || reveal != null) return;
            long now = SystemClock.uptimeMillis();
            if (nextCheck > now) {
                queueCheck();
                return;
            }
            nextCheck = now + (media ? 200 : 80);
            if (browserRef == null) browserRef = new WeakReference<>(browser);
            if (queued) {
                browser.removeCallbacks(check);
                queued = false;
            }
            if (style == null) style = historyStyle(bg, fg);
            int token = ++request;
            try {
                boolean opening = !media && browser instanceof WebView && Build.VERSION.SDK_INT >= 23;
                evaluate(browser, opening ? CHECK_GRID : style, value -> {
                    if (token != request || !browser.isAttachedToWindow()
                            || browser.getRootView() != frame.getRootView()) return;
                    boolean grid = "true".equals(value);
                    if (grid == media) return;
                    if (grid && opening) {
                        openGrid(frame, (WebView) browser, token);
                        return;
                    }
                    media = grid;
                    paint(frame);
                });
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }

        // The menu filter turns the new dark CSS into a light negative if
        // Chromium submits the grid before the visual-state callback. Replace
        // the filter with the theme's blank surface *before* installing CSS.
        // Keep drawing: setting visibility would stall WebKit's compositor.
        private void openGrid(View frame, WebView browser, int token) {
            Paint loading = new Paint();
            loading.setColorFilter(new android.graphics.PorterDuffColorFilter(bg, android.graphics.PorterDuff.Mode.SRC));
            frame.setLayerPaint(loading);
            Runnable finish = () -> {
                if (request != token || reveal == null) return;
                cancelReveal(frame);
                media = true;
                paint(frame);
                nextCheck = 0;
                queueCheck();
            };
            reveal = finish;
            // A renderer that was paused mid-navigation must not leave the
            // activity covered. Revalidate the route after either completion.
            frame.postDelayed(finish, 450);
            try {
                evaluate(browser, style, value -> {
                    if (request != token || reveal != finish) return;
                    if (!"true".equals(value)) {
                        cancelReveal(frame);
                        paint(frame);
                        return;
                    }
                    try {
                        browser.postVisualStateCallback(token, new WebView.VisualStateCallback() {
                            @Override public void onComplete(long id) { finish.run(); }
                        });
                    } catch (RuntimeException ignored) { finish.run(); }
                });
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                cancelReveal(frame);
                paint(frame);
            }
        }

        private void cancelReveal(View frame) {
            if (reveal != null) frame.removeCallbacks(reveal);
            reveal = null;
        }

        private void queueCheck() {
            if (queued || browserRef == null) return;
            View browser = browserRef.get();
            if (browser != null && browser.isAttachedToWindow()) {
                queued = browser.postDelayed(check, Math.max(0, nextCheck - SystemClock.uptimeMillis()));
            }
        }

        private void clearHistory() {
            request++;
            nextCheck = 0;
            View browser = browserRef == null ? null : browserRef.get();
            browserRef = null;
            queued = false;
            if (browser != null) {
                browser.removeCallbacks(check);
                try { evaluate(browser, CLEAR_HISTORY_STYLE, null); }
                catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
        }

        void restore(Window window) {
            clearHistory();
            ThemePanelContrast.restore(window.getDecorView());
            View frame = target.get();
            if (frame != null) {
                cancelReveal(frame);
                if (frame.getLayerType() == View.LAYER_TYPE_HARDWARE) frame.setLayerType(View.LAYER_TYPE_NONE, null);
                if (backing != null && frame.getBackground() == backing) frame.setBackground(null);
            }
            if (window.getStatusBarColor() == bg) window.setStatusBarColor(nativeStatus);
            if (window.getNavigationBarColor() == bg) window.setNavigationBarColor(nativeNav);
            if (icons(window, -1) == 0) icons(window, nativeIcons);
        }
    }

    private static int icons(Window window, int desired) {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return -1;
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            int current = controller.getSystemBarsAppearance() & mask;
            if (desired >= 0 && current != desired) controller.setSystemBarsAppearance(desired, mask);
            return current;
        }
        View decor = window.getDecorView();
        int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int current = decor.getSystemUiVisibility();
        if (desired >= 0 && (current & mask) != desired) decor.setSystemUiVisibility((current & ~mask) | desired);
        return current & mask;
    }
}
