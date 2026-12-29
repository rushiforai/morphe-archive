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
        } catch (RuntimeException | LinkageError ignored) {
            Binding binding = ACTIVE.remove(activity);
            if (binding != null) {
                try { binding.restore(activity.getWindow()); } catch (RuntimeException | LinkageError ignoredAgain) { }
            }
        }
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
            Class<?> type = browser instanceof WebView ? WebView.class : browser.getClass();
            type.getMethod("evaluateJavascript", String.class, android.webkit.ValueCallback.class)
                    .invoke(browser, CENTER_MENU, result);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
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

    private static final class Binding {
        final WeakReference<View> target;
        final int nativeStatus, nativeNav, nativeIcons;
        ColorDrawable backing;
        int bg, fg;

        Binding(View frame, Window window) {
            target = new WeakReference<>(frame);
            nativeStatus = window.getStatusBarColor();
            nativeNav = window.getNavigationBarColor();
            nativeIcons = icons(window, -1);
        }

        void update(Window window, View frame, int background, int foreground) {
            if (bg != background || fg != foreground || frame.getLayerType() != View.LAYER_TYPE_HARDWARE) {
                if (frame.getBackground() == null) frame.setBackground(backing = new ColorDrawable(Color.WHITE));
                frame.setLayerType(View.LAYER_TYPE_HARDWARE, palette(background, foreground));
                bg = background;
                fg = foreground;
            }
            // The navigation/status protection is a sibling of the web content.
            ThemePanelContrast.sparkInsets(window.getDecorView(), frame);
            if (window.getStatusBarColor() != bg) window.setStatusBarColor(bg);
            if (window.getNavigationBarColor() != bg) window.setNavigationBarColor(bg);
            icons(window, 0);
        }

        void restore(Window window) {
            ThemePanelContrast.restore(window.getDecorView());
            View frame = target.get();
            if (frame != null) {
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
