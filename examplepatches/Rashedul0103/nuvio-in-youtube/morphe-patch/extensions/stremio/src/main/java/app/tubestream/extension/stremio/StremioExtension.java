package app.tubestream.extension.stremio;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.ActionMode;
import android.view.DisplayCutout;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Isolated entry point called by the Morphe bytecode hook inside YouTube's MainActivity.
 *
 * Makes tapping the top-left logo (YouTube, Premium, Music, or ANY custom Morphe branding)
 * open Nuvio/Stremio with ZERO visual changes using TWO layered mechanisms:
 *   1. Direct OnClickListener binding on the discovered logo view (+ nested views/small wrapper).
 *   2. A transparent, non-destructive Window.Callback top-left logo tap interceptor that catches
 *      taps even on Litho/Canvas-rendered headers or swapped Morphe branding views —
 *      gated to when a top bar is visible (never interferes with
 *      the video player, fullscreen, or Back/Navigate Up buttons).
 *
 * Every public method catches Throwable so YouTube can never crash.
 */
public final class StremioExtension {
    private static final String TAG = "TubeStream";
    private static final String PREF_HOST = "tubestream_host_state";
    private static final String KEY_DARK_MODE = "youtube_dark_mode";
    private static final String KEY_HOST_BG = "youtube_background_color";
    private static final int MENU_ID_STREMIO = 0x5354524D; // "STRM"
    private static final long OPEN_DEBOUNCE_MS = 700L;
    private static final String SHORTCUT_ID_HOME = "tubestream_home";
    private static final String SHORTCUT_ACTION_OPEN_HOME = "app.tubestream.action.OPEN_HOME";
    private static volatile boolean shortcutRegistered = false;

    private static final Set<ViewGroup> WATCHED_TOOLBARS =
        Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Activity> ATTACHED_ACTIVITIES =
        Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private static final String[] LOGO_ID_CANDIDATES = {
        "youtube_logo", "header_logo", "yt_toolbar_logo", "topbar_logo",
        "toolbar_logo", "action_bar_logo", "logo", "youtube_logo_container",
        "logo_container", "yt_premium_logo", "youtube_premium_logo", "header_brand",
        "header_logo_container", "toolbar_logo_container", "branding_logo",
        "custom_branding_logo", "revanced_custom_header", "morphe_custom_header",
        "app_bar_logo", "toolbar_branding", "logo_view"
    };

    private static volatile WeakReference<Context> lastHostContext = new WeakReference<>(null);
    private static volatile long lastOpenElapsedMs = 0L;
    private static volatile long lastBindElapsedMs = 0L;
    private static volatile boolean missedHeaderReported = false;
    private static volatile String cachedResPkg = null;
    private static volatile int[] cachedLogoResIds = null;
    private static volatile int[] cachedHeaderResIds = null;

    private static final String[] HEADER_ID_CANDIDATES = {
        "toolbar", "app_bar_layout", "appbar_layout", "action_bar", "toolbar_container"
    };

    private StremioExtension() {}

    /**
     * Primary hook target invoked from YouTube's MainActivity lifecycle (onResume / onPostCreate / onStart).
     */
    public static void onHostActivityResume(Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (activity instanceof StremioActivity || activity instanceof YouTubeStyledPlayerActivity) return;
            String clsName = activity.getClass().getName();
            if (!clsName.contains("MainActivity") && !clsName.contains("WatchWhileActivity")) return;

            lastHostContext = new WeakReference<>(activity.getApplicationContext());
            installLogoTouchInterceptor(activity);
            syncHostTheme(activity);
            registerLauncherShortcut(activity);
            AddonStore.getInstance(activity).ensureInitializedAsync();

            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;

            decor.post(() -> {
                installLogoTouchInterceptor(activity);
                bindLogoInActivityRoot(activity);
            });
            if (ATTACHED_ACTIVITIES.add(activity)) {
                final WeakReference<Activity> ref = new WeakReference<>(activity);
                final WeakReference<View> decorRef = new WeakReference<>(decor);
                final android.view.ViewTreeObserver.OnGlobalLayoutListener[] holder =
                    new android.view.ViewTreeObserver.OnGlobalLayoutListener[1];
                holder[0] = () -> {
                    Activity act = ref.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        View d = decorRef.get();
                        if (d != null && d.getViewTreeObserver().isAlive() && holder[0] != null) {
                            d.getViewTreeObserver().removeOnGlobalLayoutListener(holder[0]);
                        }
                        return;
                    }
                    installLogoTouchInterceptor(act);
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastBindElapsedMs < 350L) return;
                    lastBindElapsedMs = now;
                    bindLogoInActivityRoot(act);
                };
                decor.getViewTreeObserver().addOnGlobalLayoutListener(holder[0]);
            }
            Log.d(TAG, "Hook attached to " + clsName);
        } catch (Throwable t) {
            Log.d(TAG, "onHostActivityResume error: " + t.getClass().getSimpleName());
        }
    }

    /** Backwards-compatible toolbar hook helper. */
    public static void attachLogoEntry(ViewGroup toolbar) {
        try {
            if (toolbar == null) return;
            Context ctx = toolbar.getContext();
            if (ctx != null) lastHostContext = new WeakReference<>(ctx.getApplicationContext());

            if (ctx instanceof Activity activity) {
                installLogoTouchInterceptor(activity);
            }

            if (WATCHED_TOOLBARS.add(toolbar)) {
                final WeakReference<ViewGroup> tbRef = new WeakReference<>(toolbar);
                final long[] lastToolbarBindMs = {0L};
                final View.OnLayoutChangeListener layoutChangeListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                    ViewGroup tb = tbRef.get();
                    if (tb == null || r - l <= 0) return;
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastToolbarBindMs[0] < 350L) return;
                    lastToolbarBindMs[0] = now;
                    bindTopLeftLogoSafely(tb);
                };
                final android.view.ViewTreeObserver.OnGlobalLayoutListener globalListener = () -> {
                    ViewGroup tb = tbRef.get();
                    if (tb == null) return;
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastToolbarBindMs[0] < 350L) return;
                    lastToolbarBindMs[0] = now;
                    bindTopLeftLogoSafely(tb);
                };
                toolbar.addOnLayoutChangeListener(layoutChangeListener);
                toolbar.getViewTreeObserver().addOnGlobalLayoutListener(globalListener);
                toolbar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {}
                    @Override public void onViewDetachedFromWindow(View v) {
                        v.removeOnLayoutChangeListener(layoutChangeListener);
                        if (v.getViewTreeObserver().isAlive()) {
                            v.getViewTreeObserver().removeOnGlobalLayoutListener(globalListener);
                        }
                        v.removeOnAttachStateChangeListener(this);
                        ViewGroup tb = tbRef.get();
                        if (tb != null) WATCHED_TOOLBARS.remove(tb);
                    }
                });
            }
            toolbar.post(() -> bindTopLeftLogoSafely(toolbar));
        } catch (Throwable ignored) {}
    }

    private static void bindLogoInActivityRoot(Activity activity) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup root)) return;
            if (isFullscreenHost(activity)) return;
            bindTopLeftLogoSafely(root);
        } catch (Throwable ignored) {}
    }

    private static void bindTopLeftLogoSafely(ViewGroup root) {
        try {
            if (root == null) return;
            // Bind only a view found by a logo resource ID. Guessed views (feed thumbnails,
            // avatars, other patches' buttons) are recycled and must keep their own listeners.
            View slot = findLogoById(root);
            if (slot != null) attachOpenListener(slot);
        } catch (Throwable ignored) {}
    }

    private static void attachOpenListener(View v) {
        v.setClickable(true);
        v.setFocusable(true);
        v.setOnClickListener(clicked -> openStremio(clicked.getContext()));
    }

    private static void installLogoTouchInterceptor(Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            Window.Callback existing = window.getCallback();
            if (existing == null || existing instanceof LogoTapWindowCallback) return;
            window.setCallback(new LogoTapWindowCallback(activity, existing));
            Log.d(TAG, "Wrapped Window.Callback (" + existing.getClass().getSimpleName() + ")");
        } catch (Throwable t) {
            Log.d(TAG, "installLogoTouchInterceptor error: " + t.getClass().getSimpleName());
        }
    }

    /** Returns the view's exact screen-space rectangle matching MotionEvent.getRawX()/getRawY(). */
    private static boolean getScreenRect(View view, Rect out) {
        if (view == null) return false;
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) return false;
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        out.set(loc[0], loc[1], loc[0] + w, loc[1] + h);
        return true;
    }

    /** Strict visibility check that ignores ghost/alpha=0/hidden ancestor views in YouTube's stack. */
    private static boolean isActuallyVisible(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.1f) {
            return false;
        }
        if (!view.isShown()) return false;
        ViewParent parent = view.getParent();
        while (parent instanceof View pv) {
            if (pv.getVisibility() != View.VISIBLE || pv.getAlpha() <= 0.1f) return false;
            parent = pv.getParent();
        }
        return true;
    }

    private static boolean isTopLeftLogoHit(Activity activity, float rawX, float rawY) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            if (isFullscreenHost(activity)) return false;

            float density = activity.getResources().getDisplayMetrics().density;
            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            // Fast reject before inspecting window insets or walking the view tree
            if (rawX < 0 || rawX > screenW * 0.46f || rawY < 0 || rawY > 152f * density) return false;
            int statusBarH = getStatusBarHeight(activity);

            int minZoneY = Math.max(0, statusBarH - Math.round(8 * density));
            int maxZoneY = statusBarH + Math.round(88 * density);

            // Quick reject outside the top header strip & left 46% of the screen
            if (rawY < minZoneY || rawY > maxZoneY) return false;
            if (rawX < 0 || rawX > screenW * 0.46f) return false;

            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup root)) return false;

            // Never intercept when a real visible clickable Back / Navigate Up / Collapse button is at top-left
            if (hasVisibleTopLeftBackButton(root, screenW, statusBarH, density)) {
                Log.d(TAG, "Logo tap ignored: visible top-left back/collapse button");
                return false;
            }

            // A video drawn over the header owns the tap (watch page, miniplayer)
            if (isVideoAt(root, Math.round(rawX), Math.round(rawY))) return false;

            // 1. A logo found by resource ID: its own rectangle, plus some padding
            View logo = findLogoById(root);
            if (logo != null) {
                Rect rect = new Rect();
                if (getScreenRect(logo, rect)) {
                    int pad = Math.round(10 * density);
                    rect.inset(-pad, -pad);
                    if (rect.contains(Math.round(rawX), Math.round(rawY))) return true;
                }
            }

            // 2. Custom, Premium or canvas-drawn headers: the logo area of a visible top bar.
            //    The bar itself is enough, so hidden or moved buttons do not matter.
            int bottom = statusBarH + Math.round(64 * density);
            if (rawY < statusBarH || rawY > bottom || rawX > screenW * 0.40f) return false;

            HeaderBounds header = findVisibleHeaderBounds(root, screenW, statusBarH, density);
            if (header != null) {
                return header.searchLeft <= 0 || rawX < header.searchLeft - Math.round(2 * density);
            }
            if (hasVisibleHeaderBar(root, statusBarH, density)) return true;

            reportMissedHeader(activity);
            return false;
        } catch (Throwable t) {
            Log.d(TAG, "isTopLeftLogoHit error: " + t.getClass().getSimpleName());
            return false;
        }
    }

    private static final class HeaderBounds {
        int top = Integer.MAX_VALUE;
        int bottom = 0;
        int searchLeft = 0;
        boolean hasAction = false;
    }

    private static HeaderBounds findVisibleHeaderBounds(ViewGroup root, int screenW, int statusBarH, float density) {
        HeaderBounds hb = new HeaderBounds();
        int minY = Math.max(0, statusBarH - Math.round(8 * density));
        int maxY = statusBarH + Math.round(92 * density);
        scanHeaderActions(root, screenW, minY, maxY, density, hb);
        if (!hb.hasAction || hb.top == Integer.MAX_VALUE || hb.bottom <= hb.top) return null;
        return hb;
    }

    private static void scanHeaderActions(View view, int screenW, int minY, int maxY, float density, HeaderBounds hb) {
        if (view == null || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.1f) return;

        Rect r = new Rect();
        boolean hasRect = getScreenRect(view, r);
        if (hasRect && r.top > maxY) return;

        if (hasRect && r.bottom >= minY && r.bottom <= maxY) {
            String desc = view.getContentDescription() != null
                ? view.getContentDescription().toString().toLowerCase() : "";
            String entry = "";
            int id = view.getId();
            if (id != View.NO_ID) {
                try {
                    entry = view.getResources().getResourceEntryName(id).toLowerCase();
                } catch (Throwable ignored) {}
            }

            boolean isSearch = desc.contains("search") || entry.contains("search");
            boolean isNamedHeaderAction = isSearch
                || desc.contains("notification") || entry.contains("notification")
                || desc.contains("settings") || entry.contains("settings")
                || desc.contains("gear") || entry.contains("gear")
                || desc.contains("cast") || entry.contains("media_route")
                || desc.contains("account") || entry.contains("account")
                || desc.contains("create") || desc.contains("upload");

            int minIconPx = Math.round(18 * density);
            int maxIconW = Math.round(76 * density);
            boolean isTopRightClickableIcon = view.isClickable()
                && r.left >= screenW * 0.50f
                && r.width() >= minIconPx && r.width() <= maxIconW
                && r.height() >= minIconPx && r.height() <= Math.round(64 * density);

            if ((isNamedHeaderAction && r.right > screenW * 0.25f) || isTopRightClickableIcon) {
                hb.hasAction = true;
                hb.top = Math.min(hb.top, r.top);
                hb.bottom = Math.max(hb.bottom, r.bottom);
                if (isSearch && (hb.searchLeft == 0 || r.left < hb.searchLeft)) {
                    hb.searchLeft = r.left;
                }
            }
        }

        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanHeaderActions(vg.getChildAt(i), screenW, minY, maxY, density, hb);
            }
        }
    }

    private static boolean hasVisibleTopLeftBackButton(View view, int screenW, int statusBarH, float density) {
        if (view == null || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.1f) return false;
        int minY = Math.max(0, statusBarH - Math.round(12 * density));
        int maxY = statusBarH + Math.round(88 * density);
        int maxX = Math.round(screenW * 0.18f);
        int maxBtnW = Math.round(screenW * 0.22f);
        int maxBtnH = Math.round(72 * density);

        Rect r = new Rect();
        boolean hasRect = getScreenRect(view, r);
        if (hasRect && r.top > maxY) return false;

        if (hasRect && view.isClickable() && r.left >= 0 && r.left < maxX
            && r.top >= minY && r.bottom <= maxY
            && r.width() > 0 && r.width() <= maxBtnW && r.height() > 0 && r.height() <= maxBtnH) {
            CharSequence cd = view.getContentDescription();
            if (cd != null && isActuallyVisible(view)) {
                String lower = cd.toString().toLowerCase();
                String localUp = hostString(view.getContext(), "abc_action_bar_up_description");
                if ((!localUp.isEmpty() && lower.equals(localUp))
                    || lower.contains("navigate up") || lower.equals("back")
                    || lower.contains("collapse") || lower.contains("minimize")
                    || (view instanceof ImageView && lower.equals("close"))) {
                    return true;
                }
            }
        }

        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasVisibleTopLeftBackButton(vg.getChildAt(i), screenW, statusBarH, density)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String hostString(Context ctx, String name) {
        try {
            int id = ctx.getResources().getIdentifier(name, "string", ctx.getPackageName());
            return id != 0 ? ctx.getString(id).toLowerCase() : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static boolean isVideoAt(View view, int x, int y) {
        if (view == null || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.1f) return false;
        if (view instanceof android.view.SurfaceView || view instanceof android.view.TextureView) {
            Rect r = new Rect();
            return getScreenRect(view, r) && r.contains(x, y);
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (isVideoAt(vg.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }

    private static void ensureCachedResIds(Context ctx) {
        String pkg = ctx.getPackageName();
        if (pkg.equals(cachedResPkg) && cachedLogoResIds != null && cachedHeaderResIds != null) return;
        java.util.ArrayList<Integer> logos = new java.util.ArrayList<>();
        for (String name : LOGO_ID_CANDIDATES) {
            int id = ctx.getResources().getIdentifier(name, "id", pkg);
            if (id != 0) logos.add(id);
        }
        java.util.ArrayList<Integer> headers = new java.util.ArrayList<>();
        for (String name : HEADER_ID_CANDIDATES) {
            int id = ctx.getResources().getIdentifier(name, "id", pkg);
            if (id != 0) headers.add(id);
        }
        int[] logoArr = new int[logos.size()];
        for (int i = 0; i < logos.size(); i++) logoArr[i] = logos.get(i);
        int[] headerArr = new int[headers.size()];
        for (int i = 0; i < headers.size(); i++) headerArr[i] = headers.get(i);
        cachedLogoResIds = logoArr;
        cachedHeaderResIds = headerArr;
        cachedResPkg = pkg;
    }

    private static View findLogoById(ViewGroup root) {
        Context ctx = root.getContext();
        ensureCachedResIds(ctx);
        int[] ids = cachedLogoResIds;
        if (ids == null || ids.length == 0) return null;
        int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
        float density = ctx.getResources().getDisplayMetrics().density;
        int statusBarH = getStatusBarHeight(ctx);
        int minY = Math.max(0, statusBarH - Math.round(8 * density));
        int maxY = statusBarH + Math.round(92 * density);
        // Premium and custom header art is much wider than the stock logo
        int maxRight = Math.round(screenW * 0.70f);

        for (int resId : ids) {
            View found = root.findViewById(resId);
            if (found != null && isActuallyVisible(found) && isInsideTopLeftZone(found, maxRight, minY, maxY)) {
                return found;
            }
        }
        return null;
    }

    private static boolean hasVisibleHeaderBar(ViewGroup root, int statusBarH, float density) {
        Context ctx = root.getContext();
        ensureCachedResIds(ctx);
        int[] ids = cachedHeaderResIds;
        if (ids == null || ids.length == 0) return false;
        Rect r = new Rect();
        for (int resId : ids) {
            View bar = root.findViewById(resId);
            if (bar != null && isActuallyVisible(bar) && getScreenRect(bar, r)
                && r.bottom > statusBarH && r.top <= statusBarH + Math.round(16 * density)) {
                return true;
            }
        }
        return false;
    }

    /** Tells the user once per launch why a tap in the logo area did nothing. */
    private static void reportMissedHeader(Activity activity) {
        Log.d(TAG, "Logo tap ignored: top bar not detected");
        if (missedHeaderReported) return;
        missedHeaderReported = true;
        Toast.makeText(activity, "TubeStream: could not detect YouTube's top bar.", Toast.LENGTH_LONG).show();
    }

    private static boolean isInsideTopLeftZone(View view, int maxRight, int minY, int maxY) {
        Rect r = new Rect();
        if (!getScreenRect(view, r)) return false;
        return r.bottom >= minY && r.bottom <= maxY && r.left >= 0 && r.right <= maxRight;
    }

    private static int getStatusBarHeight(Context ctx) {
        int inset = 0;
        float density = ctx.getResources().getDisplayMetrics().density;
        try {
            if (ctx instanceof Activity activity && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                WindowInsets wi = decor != null ? decor.getRootWindowInsets() : null;
                if (wi != null) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        inset = Math.max(inset, wi.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top);
                    } else {
                        inset = Math.max(inset, wi.getSystemWindowInsetTop());
                        if (Build.VERSION.SDK_INT >= 28) {
                            DisplayCutout cutout = wi.getDisplayCutout();
                            if (cutout != null) inset = Math.max(inset, cutout.getSafeInsetTop());
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (inset <= 0) {
            try {
                int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (resId > 0) inset = ctx.getResources().getDimensionPixelSize(resId);
            } catch (Throwable ignored) {}
        }
        int maxReasonable = Math.round(64 * density);
        return Math.max(0, Math.min(inset, maxReasonable));
    }

    private static boolean isFullscreenHost(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            boolean immersive = (flags & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0
                || (flags & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) != 0;
            boolean landscape = activity.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
            return immersive && landscape;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Alternative strategy: adds a single icon reusing YT's movie/library drawable. */
    public static void attachTopBarEntry(Object menuHost) {
        try {
            if (!(menuHost instanceof Menu menu)) return;
            if (menu.findItem(MENU_ID_STREMIO) != null) return;

            MenuItem item = menu.add(Menu.NONE, MENU_ID_STREMIO, Menu.CATEGORY_SECONDARY, "TubeStream");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
            Context ctx = lastHostContext.get();
            if (ctx != null) {
                Drawable hostIcon = HostUiBridge.resolveDrawable(ctx, HostUiBridge.ICON_TAB_STREMIO);
                if (hostIcon != null) item.setIcon(hostIcon);
            }
            item.setOnMenuItemClickListener(clicked -> {
                Context target = null;
                View actionView = clicked.getActionView();
                if (actionView != null) target = actionView.getContext();
                if (target == null) target = lastHostContext.get();
                if (target != null) openStremio(target);
                return true;
            });
        } catch (Throwable ignored) {}
    }

    /** Safest fallback strategy: registers context for the "You" / Library menu entry row. */
    public static void attachYouMenuEntry(Context context) {
        try {
            if (context == null) return;
            lastHostContext = new WeakReference<>(context.getApplicationContext());
            AddonStore.getInstance(context).ensureInitializedAsync();
        } catch (Throwable ignored) {}
    }

    /** Hooked into YouTube's native CC overlay button. Returns true to consume the tap for addon subtitles. */
    public static boolean onHostCaptionButtonClicked(View button) {
        return HostUiBridge.handleCaptionButtonClick(button);
    }

    /** Hooked into YouTube's native Settings/Gear overlay button. Returns true to consume the tap. */
    public static boolean onHostSettingsButtonClicked(View button) {
        return HostUiBridge.handleSettingsButtonClick(button);
    }

    /** Called by SponsorBlock / RYD guard so Stremio HTTP streams skip irrelevant YT lookups. */
    public static boolean isStremioVideoId(String videoId) {
        return HostUiBridge.isStremioVideoId(videoId);
    }

    public static void syncHostTheme(Context context) {
        resolveAndSaveHostDarkMode(context);
    }

    private static boolean resolveAndSaveHostDarkMode(Context context) {
        boolean isDark = true;
        try {
            if (context == null) return true;
            lastHostContext = new WeakReference<>(context.getApplicationContext());
            Boolean detected = null;
            Activity host = findActivity(context);
            if (host != null) context = host;

            // The theme YouTube applied to itself, including colors changed by theme patches
            Integer hostBg = host != null ? readHostThemeBackground(host) : null;
            if (hostBg != null) detected = HostUiBridge.isColorDark(hostBg);

            if (detected == null && host != null && host.getWindow() != null) {
                Activity activity = host;
                Window window = activity.getWindow();
                View decor = window.getDecorView();

                // 1. Most reliable on Android 11+ (API 30+): YouTube sets APPEARANCE_LIGHT_STATUS_BARS
                //    ONLY in Light mode and clears it in Dark mode, independent of the phone theme.
                if (Build.VERSION.SDK_INT >= 30 && decor != null) {
                    try {
                        android.view.WindowInsetsController ctrl = decor.getWindowInsetsController();
                        if (ctrl != null) {
                            int app = ctrl.getSystemBarsAppearance();
                            if ((app & android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0) {
                                detected = false;
                            } else {
                                // Only trust "not light" when the window is dark-tinted or system bar isn't white
                                int sb = window.getStatusBarColor();
                                int nb = window.getNavigationBarColor();
                                if ((android.graphics.Color.alpha(sb) > 200 && HostUiBridge.isColorDark(sb))
                                    || (android.graphics.Color.alpha(nb) > 200 && HostUiBridge.isColorDark(nb))) {
                                    detected = true;
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }

                // 2. Check legacy light status bar flag (reliable on API 23-29 and some OEM skins)
                if (detected == null && decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    if ((flags & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0) {
                        detected = false;
                    }
                }

                // 3. Check opaque status/navigation bar color set by YouTube's active theme
                if (detected == null) {
                    int sb = window.getStatusBarColor();
                    if (android.graphics.Color.alpha(sb) > 200 && sb != 0) {
                        detected = HostUiBridge.isColorDark(sb);
                    }
                }
                if (detected == null) {
                    int nb = window.getNavigationBarColor();
                    if (android.graphics.Color.alpha(nb) > 200 && nb != 0) {
                        detected = HostUiBridge.isColorDark(nb);
                    }
                }

                // 4. Sample YouTube's real visible toolbar / app bar / bottom bar (NOT bare DecorView white)
                if (detected == null) {
                    Integer chromeBg = findVisibleChromeBackground(activity);
                    if (chromeBg != null) {
                        detected = HostUiBridge.isColorDark(chromeBg);
                    }
                }
            }

            // Light text means a dark theme, whatever the phone is set to
            if (detected == null && host != null) {
                Integer text = HostUiBridge.resolveThemeAttrColor(host, android.R.attr.textColorPrimary);
                if (text != null) detected = !HostUiBridge.isColorDark(text);
            }

            // 5. Check YouTube's own SharedPreferences appearance keys if present
            if (detected == null) {
                detected = readYouTubeThemePref(context);
            }

            // 6. Final fallback: Android system night mode (default dark if undetermined)
            if (detected == null) {
                int nightMask = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
                detected = (nightMask != Configuration.UI_MODE_NIGHT_NO);
            }

            isDark = detected;
            SharedPreferences prefs = context.getSharedPreferences(PREF_HOST, Context.MODE_PRIVATE);
            SharedPreferences.Editor edit = prefs.edit().putBoolean(KEY_DARK_MODE, isDark);
            if (hostBg != null) edit.putInt(KEY_HOST_BG, hostBg);
            else if (host != null) edit.remove(KEY_HOST_BG);
            edit.apply();
        } catch (Throwable ignored) {}
        return isDark;
    }

    private static Activity findActivity(Context context) {
        while (context instanceof android.content.ContextWrapper wrapper) {
            if (context instanceof Activity activity) return activity;
            context = wrapper.getBaseContext();
        }
        return null;
    }

    private static Integer readHostThemeBackground(Activity activity) {
        String[] names = {"ytBaseBackground", "ytBrandBackgroundSolid", "ytGeneralBackgroundA"};
        for (String name : names) {
            int attr = activity.getResources().getIdentifier(name, "attr", activity.getPackageName());
            if (attr == 0) continue;
            Integer color = HostUiBridge.resolveThemeAttrColor(activity, attr);
            if (color != null && android.graphics.Color.alpha(color) > 200) return color;
        }
        return null;
    }

    /** YouTube's background color as last seen, or null if it could not be read. */
    static Integer hostBackgroundColor(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_HOST, Context.MODE_PRIVATE);
        return prefs.contains(KEY_HOST_BG) ? prefs.getInt(KEY_HOST_BG, 0) : null;
    }

    private static Integer findVisibleChromeBackground(Activity activity) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup root)) return null;
            String pkg = activity.getPackageName();
            String[] chromeIds = {
                "toolbar", "app_bar_layout", "appbar_layout", "pivot_bar", "toolbar_container"
            };
            for (String name : chromeIds) {
                int id = activity.getResources().getIdentifier(name, "id", pkg);
                if (id == 0) continue;
                View v = root.findViewById(id);
                if (v != null && isActuallyVisible(v)) {
                    Integer bg = extractSolidBg(v);
                    if (bg != null) return bg;
                }
            }
            // Walk a shallow breadth of visible full-width containers under content
            return findDeepOpaqueBg(root, 0, Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.85f));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Integer findDeepOpaqueBg(View view, int depth, int minWidth) {
        if (view == null || depth > 4 || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.1f) return null;
        Integer found = null;
        if (view.getWidth() >= minWidth && depth >= 1) {
            Integer bg = extractSolidBg(view);
            if (bg != null) found = bg;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                Integer child = findDeepOpaqueBg(vg.getChildAt(i), depth + 1, minWidth);
                if (child != null) return child;
            }
        }
        return found;
    }

    private static Boolean readYouTubeThemePref(Context context) {
        String[] prefFiles = {"youtube", context.getPackageName() + "_preferences"};
        String[] boolKeys = {"app_theme_appearance_dark", "dark_theme", "app_theme_dark", "enable_dark_theme"};
        for (String file : prefFiles) {
            try {
                SharedPreferences sp = context.getSharedPreferences(file, Context.MODE_PRIVATE);
                for (String key : boolKeys) {
                    if (sp.contains(key)) {
                        try {
                            return sp.getBoolean(key, true);
                        } catch (Throwable ignored) {}
                    }
                }
                if (sp.contains("app_theme_appearance")) {
                    try {
                        int v = sp.getInt("app_theme_appearance", -1);
                        if (v == 1) return false;
                        if (v == 2) return true;
                    } catch (Throwable ignored) {
                        try {
                            String s = sp.getString("app_theme_appearance", "");
                            if (s != null) {
                                String l = s.toLowerCase(java.util.Locale.US);
                                if (l.contains("dark")) return true;
                                if (l.contains("light")) return false;
                            }
                        } catch (Throwable ignored2) {}
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Integer extractSolidBg(View view) {
        if (view == null) return null;
        Drawable d = view.getBackground();
        if (d instanceof android.graphics.drawable.ColorDrawable cd) {
            int color = cd.getColor();
            if (android.graphics.Color.alpha(color) > 200) return color;
        }
        return null;
    }

    public static boolean isDarkMode(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_HOST, Context.MODE_PRIVATE);
            if (prefs.contains(KEY_DARK_MODE)) {
                return prefs.getBoolean(KEY_DARK_MODE, true);
            }
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    public static void openStremio(Context context) {
        try {
            if (context == null) return;
            long now = SystemClock.elapsedRealtime();
            if (now - lastOpenElapsedMs < OPEN_DEBOUNCE_MS) return;
            lastOpenElapsedMs = now;

            // Sample YouTube's live theme right as the user taps the logo
            boolean hostDark = resolveAndSaveHostDarkMode(context);

            Intent intent = new Intent(context, StremioActivity.class);
            intent.putExtra("host_dark_mode", hostDark);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            try {
                Toast.makeText(
                    context,
                    "Could not open TubeStream (" + t.getClass().getSimpleName() + ").",
                    Toast.LENGTH_SHORT
                ).show();
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Registers a single dynamic "TubeStream" shortcut alongside YouTube's static
     * long-press icon shortcuts using a programmatic adaptive icon (zero APK image bloat).
     */
    private static void registerLauncherShortcut(Context context) {
        if (shortcutRegistered || context == null || Build.VERSION.SDK_INT < 25) return;
        try {
            Context appCtx = context.getApplicationContext();
            ShortcutManager sm = appCtx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            int maxCount = sm.getMaxShortcutCountPerActivity();
            if (maxCount <= 0) {
                shortcutRegistered = true;
                return;
            }

            Intent shortcutIntent = new Intent(appCtx, TubeStreamShortcutActivity.class);
            shortcutIntent.setAction(SHORTCUT_ACTION_OPEN_HOME);

            Icon icon = buildShortcutIcon();
            ShortcutInfo info = new ShortcutInfo.Builder(appCtx, SHORTCUT_ID_HOME)
                .setShortLabel("TubeStream")
                .setLongLabel("Open TubeStream")
                .setRank(0)
                .setIcon(icon)
                .setIntent(shortcutIntent)
                .build();

            sm.addDynamicShortcuts(Collections.singletonList(info));
            shortcutRegistered = true;
        } catch (Throwable t) {
            shortcutRegistered = true;
            Log.d(TAG, "registerLauncherShortcut error: " + t.getClass().getSimpleName());
        }
    }

    private static Icon buildShortcutIcon() {
        int size = 108;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Solid deep charcoal full-bleed background so every launcher mask crops cleanly
        paint.setColor(Color.parseColor("#121216"));
        canvas.drawRect(0f, 0f, size, size, paint);

        // Rounded TubeStream accent badge inside the 72x72 adaptive safe zone (18..90)
        paint.setColor(Color.parseColor("#FF0033"));
        canvas.drawRoundRect(new RectF(26f, 26f, 82f, 82f), 16f, 16f, paint);

        // Optically centered crisp white play triangle
        Path play = new Path();
        play.moveTo(47f, 40f);
        play.lineTo(68f, 54f);
        play.lineTo(47f, 68f);
        play.close();
        paint.setColor(Color.WHITE);
        canvas.drawPath(play, paint);

        if (Build.VERSION.SDK_INT >= 26) {
            return Icon.createWithAdaptiveBitmap(bmp);
        }
        return Icon.createWithBitmap(bmp);
    }

    /**
     * Transparent Window.Callback wrapper forwarding every event verbatim to YouTube,
     * only intercepting a clean short tap directly on the visible top-left logo box.
     */
    private static final class LogoTapWindowCallback implements Window.Callback {
        private final WeakReference<Activity> activityRef;
        private final Window.Callback delegate;
        private boolean armed = false;
        private float downX = 0f;
        private float downY = 0f;
        private long downTime = 0L;

        LogoTapWindowCallback(Activity activity, Window.Callback delegate) {
            this.activityRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            try {
                Activity activity = activityRef.get();
                if (activity != null && event != null) {
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        downX = event.getRawX();
                        downY = event.getRawY();
                        downTime = event.getEventTime();
                        armed = isTopLeftLogoHit(activity, downX, downY);
                    } else if (action == MotionEvent.ACTION_MOVE && armed) {
                        float slop = 18f * activity.getResources().getDisplayMetrics().density;
                        if (Math.hypot(event.getRawX() - downX, event.getRawY() - downY) > slop) {
                            armed = false;
                        }
                    } else if (action == MotionEvent.ACTION_UP && armed) {
                        armed = false;
                        long held = event.getEventTime() - downTime;
                        if (held < 800L && isTopLeftLogoHit(activity, event.getRawX(), event.getRawY())) {
                            MotionEvent cancel = MotionEvent.obtain(event);
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            delegate.dispatchTouchEvent(cancel);
                            cancel.recycle();
                            openStremio(activity);
                            return true;
                        }
                    } else if (action == MotionEvent.ACTION_CANCEL) {
                        armed = false;
                    }
                }
            } catch (Throwable t) {
                armed = false;
                Log.d(TAG, "dispatchTouchEvent error: " + t.getClass().getSimpleName());
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
        @Override public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            if (Build.VERSION.SDK_INT >= 24) {
                delegate.onProvideKeyboardShortcuts(data, menu, deviceId);
            }
        }
        @Override public void onPointerCaptureChanged(boolean hasCapture) {
            if (Build.VERSION.SDK_INT >= 26) {
                delegate.onPointerCaptureChanged(hasCapture);
            }
        }
    }
}
