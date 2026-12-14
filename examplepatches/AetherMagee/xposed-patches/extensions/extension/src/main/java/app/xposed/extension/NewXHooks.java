package app.xposed.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Entry points and Compose integration for NewX. Shares Lookup, Filters, Settings, Stats,
 * BadgeDrawable, BadgeSheet, SettingsScreen, XAboutApi and Engagement with the legacy X hooks.
 */
@SuppressWarnings("unused")
public final class NewXHooks {
    private static final String SENTINEL_PREFIX = "xposed://";
    private static final int HANDLE_STATE_LIMIT = 2000;
    private static final int REVEALED_QUOTE_LIMIT = 500;
    private static final int OUTER_HIGHLIGHTED_LIMIT = 64;
    private static final float BADGE_START_PAD_DP = 3f;
    private static final float QUOTE_CORNER_RADIUS_DP = 12f;
    private static final float HIDDEN_QUOTE_HEIGHT_DP = 44f;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile Application appContext;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile Object settingsVersionState;
    private static volatile int settingsVersion;

    // Strong reference so SharedPreferences keeps the listener registered.
    private static SharedPreferences.OnSharedPreferenceChangeListener themeListener;

    private static final Map<String, Object> handleStates =
            new LinkedHashMap<String, Object>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > HANDLE_STATE_LIMIT;
                }
            };

    private static final Map<String, Boolean> revealedQuotes =
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > REVEALED_QUOTE_LIMIT;
                }
            };

    @SuppressWarnings("unchecked")
    private static final WeakReference<Object>[] outerHighlightedQuotes = new WeakReference[OUTER_HIGHLIGHTED_LIMIT];
    private static int outerHighlightedCursor;

    // Main-thread scratch objects for highlight overlays and hidden quote placeholders.
    private static final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path clipPath = new Path();
    private static final RectF clipRect = new RectF();
    private static FilterViews.Placeholder quotePlaceholder;
    private static int quotePlaceholderBg;
    private static float quotePlaceholderDensity;
    private static final kotlin.jvm.functions.Function1<Object, Object> HIGHLIGHT_POST_DRAW = scope -> {
        NewXCompose.drawContent(scope);
        drawHighlight(scope, 0f);
        return NewXCompose.unit();
    };
    private static final kotlin.jvm.functions.Function1<Object, Object> HIGHLIGHT_QUOTE_DRAW = scope -> {
        NewXCompose.drawContent(scope);
        drawHighlight(scope, QUOTE_CORNER_RADIUS_DP);
        return NewXCompose.unit();
    };
    private static final kotlin.jvm.functions.Function1<Object, Object> HIDDEN_QUOTE_DRAW = scope -> {
        drawHiddenQuote(scope);
        return NewXCompose.unit();
    };

    private NewXHooks() {
    }

    /** Called at the end of XApplication.onCreate(). */
    public static void onAppCreate(Application app) {
        if (app == null || appContext != null) return;
        appContext = app;
        try {
            Lookup.init(app);
            Settings.init(app);
            Stats.init(app);
            settingsVersionState = NewXCompose.newIntState();
            Lookup.addListener(NewXHooks::onAccountUpdated);
            HeaderBadges.setRefreshCallback(NewXHooks::bumpSettingsVersion);
            watchHostTheme(app);
            app.registerActivityLifecycleCallbacks(new ActivityTracker());
        } catch (Throwable t) {
            Log.e(Hooks.TAG, "Failed to initialize NewX hooks", t);
        }
    }

    /**
     * Hooked at entry of NewX's single-line header composable.
     * Returns a replacement PersistentList (caller must clear default bit 2 on i3), or null to keep unchanged.
     */
    public static Object withBadgesSingleLine(Object badges, String username, int defaultMask) {
        if ((defaultMask & 8) != 0) return null; // username parameter was defaulted (omitted)
        boolean badgesDefaulted = (defaultMask & 4) != 0;
        Object result = withBadges(badgesDefaulted ? null : badges, username);
        if (result != null) return result;
        // Keep Compose's defaultMask bit 2 consistently cleared across recompositions at this call site
        // so changedInstance(badges) always consumes the same slot-table entry.
        return badgesDefaulted ? NewXCompose.toPersistentList(Collections.emptyList()) : null;
    }

    /**
     * Hooked at entry of NewX's two-line focal header composable (and delegated from single-line).
     * Returns a replacement PersistentList, or null if the existing list should be kept as-is.
     */
    public static Object withBadges(Object badges, String username) {
        try {
            Context ctx = currentContext();
            if (ctx == null || username == null || !username.startsWith("@")) return null;
            String handle = HeaderBadges.normalizeHandle(username);
            if (handle == null) return null;

            observe(handle);
            AccountInfo info = Lookup.get(handle);

            String desiredUrl = null;
            String description = null;
            if (info != null && !info.isEmpty() && BadgeDrawable.create(ctx, info) != null) {
                desiredUrl = SENTINEL_PREFIX + handle + "#" + badgeKey(ctx, info);
                description = describe(info);
            }

            List<?> existing = badges instanceof List<?> ? (List<?>) badges : null;
            int size = existing != null ? existing.size() : 0;

            // Fast path: check whether the list already matches the desired state.
            boolean hasAnySentinel = false;
            boolean exactMatch = false;
            for (int i = 0; i < size; i++) {
                String url = NewXCompose.imageBadgeUrl(existing.get(i));
                if (url != null && url.startsWith(SENTINEL_PREFIX)) {
                    if (desiredUrl != null && i == size - 1 && !hasAnySentinel && desiredUrl.equals(url)) {
                        exactMatch = true;
                    }
                    hasAnySentinel = true;
                }
            }
            if (desiredUrl == null && !hasAnySentinel) return null;
            if (exactMatch) return null;

            List<Object> updated = new ArrayList<>(size + (desiredUrl != null ? 1 : 0));
            for (int i = 0; i < size; i++) {
                Object item = existing.get(i);
                String url = NewXCompose.imageBadgeUrl(item);
                if (url == null || !url.startsWith(SENTINEL_PREFIX)) {
                    updated.add(item);
                }
            }
            if (desiredUrl != null) {
                Object sentinel = NewXCompose.newImageBadge(description, desiredUrl);
                if (sentinel != null) updated.add(sentinel);
            }
            return NewXCompose.toPersistentList(updated);
        } catch (Throwable t) {
            Log.e(Hooks.TAG, "Failed to inject NewX badge", t);
            return null;
        }
    }

    /**
     * Hooked inside NewX's ImageBadge composable. Renders our vector BadgeDrawable inside a
     * clickable Compose Box if imageBadge is our sentinel; returns true if handled.
     */
    public static boolean renderBadge(Object imageBadge, float fontSizeDp, Object composer) {
        try {
            String url = NewXCompose.imageBadgeUrl(imageBadge);
            if (url == null || !url.startsWith(SENTINEL_PREFIX)) return false;

            int hash = url.indexOf('#', SENTINEL_PREFIX.length());
            String handle = hash > 0
                    ? url.substring(SENTINEL_PREFIX.length(), hash)
                    : url.substring(SENTINEL_PREFIX.length());
            Context ctx = currentContext();
            AccountInfo info = Lookup.peek(handle);
            if (ctx == null || info == null || info.isEmpty()) return true;

            BadgeDrawable badge = BadgeDrawable.create(ctx, info);
            if (badge == null) return true;

            float baseDp = fontSizeDp > 0f ? fontSizeDp : 15f;
            float heightDp = baseDp * 1.45f * badge.spanScale();
            float widthDp = heightDp * ((float) badge.getIntrinsicWidth() / badge.getIntrinsicHeight());
            float totalWidthDp = widthDp + BADGE_START_PAD_DP;

            Object mod = NewXCompose.modifierCompanion();
            mod = NewXCompose.modifierSize(mod, totalWidthDp, heightDp);
            mod = NewXCompose.modifierClickable(mod, describe(info), () -> {
                openSheet(handle);
                return NewXCompose.unit();
            });
            mod = NewXCompose.modifierDrawWithContent(mod, scope -> {
                drawBadge(scope, badge, BADGE_START_PAD_DP, totalWidthDp);
                return NewXCompose.unit();
            });
            NewXCompose.emitBox(mod, composer);
            return true;
        } catch (Throwable t) {
            Log.e(Hooks.TAG, "Failed to render NewX badge", t);
            return false;
        }
    }

    /**
     * Hooked at entry of TimelinePostState.Content.
     * Returns null when the post should be hidden, a highlight-wrapped Modifier when highlighted,
     * or the original modifier otherwise.
     */
    public static Object onTimelinePost(Object postState, Object modifier) {
        try {
            if (postState == null || appContext == null) return modifier;
            Filters.Action action = evaluatePost(postState);

            Object quoted = NewXCompose.quotedPost(postState);
            if (quoted != null) {
                if (Settings.quoteAffectsPost()) {
                    Filters.Action quotedAction = evaluatePost(quoted);
                    if (action == Filters.Action.NONE) action = quotedAction;
                } else {
                    registerAuthor(quoted);
                }
            }

            if (action == Filters.Action.HIDE) return null;
            if (action == Filters.Action.HIGHLIGHT) {
                if (quoted != null) markOuterHighlighted(quoted);
                return NewXCompose.modifierDrawWithContent(modifier, HIGHLIGHT_POST_DRAW);
            }
            return modifier;
        } catch (Throwable t) {
            Log.e(Hooks.TAG, "Failed to filter NewX post", t);
            return modifier;
        }
    }

    /**
     * Hooked before the inner quote renderer call in NewX's quote composable.
     * Returns null when the quote is hidden (emitting a tap-to-reveal placeholder bar into composer),
     * a rounded highlight Modifier when highlighted, or the original modifier otherwise.
     */
    public static Object onQuotePost(Object postState, Object modifier, Object composer) {
        try {
            if (postState == null || appContext == null) return modifier;
            String handle = registerAuthor(postState);
            if (handle == null) return modifier;

            observe(handle);
            // Outer timeline post is already highlighted (either directly or via quote_scope=post);
            // skip nested styling on this quote card, while still filtering quotes inside focal posts.
            if (isOuterHighlighted(postState)) return modifier;

            AccountInfo info = Lookup.get(handle);
            Filters.Action action = Filters.actionFor(info);
            if (action == Filters.Action.HIDE) {
                String key = quoteKey(postState, handle);
                if (isQuoteRevealed(key)) return modifier;
                Object mod = NewXCompose.modifierFillMaxWidth(modifier);
                mod = NewXCompose.modifierSize(mod, Float.NaN, HIDDEN_QUOTE_HEIGHT_DP);
                mod = NewXCompose.modifierClickable(mod, "Show hidden quoted post", () -> {
                    revealQuote(key, handle);
                    return NewXCompose.unit();
                });
                mod = NewXCompose.modifierDrawWithContent(mod, HIDDEN_QUOTE_DRAW);
                NewXCompose.emitBox(mod, composer);
                return null;
            }
            if (action == Filters.Action.HIGHLIGHT) {
                return NewXCompose.modifierDrawWithContent(modifier, HIGHLIGHT_QUOTE_DRAW);
            }
            return modifier;
        } catch (Throwable t) {
            Log.e(Hooks.TAG, "Failed to filter NewX quote post", t);
            return modifier;
        }
    }

    private static Filters.Action evaluatePost(Object postState) {
        String handle = registerAuthor(postState);
        if (handle == null) return Filters.Action.NONE;
        observe(handle);
        return Filters.actionFor(Lookup.get(handle));
    }

    private static String registerAuthor(Object postState) {
        String rawHandle = NewXCompose.postAuthorHandle(postState);
        if (rawHandle == null) return null;
        String handle = HeaderBadges.normalizeHandle(rawHandle);
        if (handle == null) return null;
        long userId = NewXCompose.postAuthorUserId(postState);
        if (userId != 0L) Users.put(userId, handle);
        return handle;
    }

    private static String quoteKey(Object postState, String handle) {
        String entryId = NewXCompose.postEntryId(postState);
        return entryId != null && !entryId.isEmpty() ? entryId + "|" + handle : handle;
    }

    private static boolean isQuoteRevealed(String key) {
        synchronized (revealedQuotes) {
            return revealedQuotes.containsKey(key);
        }
    }

    private static void revealQuote(String key, String handle) {
        synchronized (revealedQuotes) {
            revealedQuotes.put(key, Boolean.TRUE);
        }
        onAccountUpdated(handle);
    }

    private static void markOuterHighlighted(Object quoted) {
        synchronized (outerHighlightedQuotes) {
            for (WeakReference<Object> ref : outerHighlightedQuotes) {
                if (ref != null && ref.get() == quoted) return;
            }
            outerHighlightedQuotes[outerHighlightedCursor] = new WeakReference<>(quoted);
            outerHighlightedCursor = (outerHighlightedCursor + 1) % OUTER_HIGHLIGHTED_LIMIT;
        }
    }

    private static boolean isOuterHighlighted(Object quoted) {
        synchronized (outerHighlightedQuotes) {
            for (WeakReference<Object> ref : outerHighlightedQuotes) {
                if (ref != null && ref.get() == quoted) return true;
            }
            return false;
        }
    }

    private static void clearOuterHighlighted() {
        synchronized (outerHighlightedQuotes) {
            for (int i = 0; i < OUTER_HIGHLIGHTED_LIMIT; i++) outerHighlightedQuotes[i] = null;
            outerHighlightedCursor = 0;
        }
    }

    private static void drawHiddenQuote(Object scope) {
        Object version = settingsVersionState;
        if (version != null) NewXCompose.readIntState(version);
        Context ctx = currentContext();
        Canvas canvas = NewXCompose.nativeCanvas(scope);
        if (ctx == null || canvas == null) return;
        long size = NewXCompose.drawSize(scope);
        int w = Math.round(Float.intBitsToFloat((int) (size >>> 32)));
        int h = Math.round(Float.intBitsToFloat((int) size));
        if (w <= 0 || h <= 0) return;

        int bg = Ui.themeBackground(ctx);
        float density = ctx.getResources().getDisplayMetrics().density;
        if (quotePlaceholder == null || quotePlaceholderBg != bg || quotePlaceholderDensity != density) {
            quotePlaceholder = new FilterViews.Placeholder(ctx, 0);
            quotePlaceholderBg = bg;
            quotePlaceholderDensity = density;
        }
        quotePlaceholder.setBounds(0, 0, w, h);
        quotePlaceholder.draw(canvas);
    }

    private static void drawBadge(Object scope, BadgeDrawable badge, float startPadDp, float totalWidthDp) {
        Canvas canvas = NewXCompose.nativeCanvas(scope);
        if (canvas == null) return;
        long size = NewXCompose.drawSize(scope);
        float w = Float.intBitsToFloat((int) (size >>> 32));
        float h = Float.intBitsToFloat((int) size);
        if (w <= 0f || h <= 0f) return;
        int left = Math.round(w * (startPadDp / totalWidthDp));
        int right = Math.round(w);
        int bottom = Math.round(h);
        if (right <= left || bottom <= 0) return;
        badge.setBounds(left, 0, right, bottom);
        badge.draw(canvas);
    }

    private static void drawHighlight(Object scope, float cornerRadiusDp) {
        // Subscribe the Compose draw phase so contrast and theme changes redraw immediately.
        Object version = settingsVersionState;
        if (version != null) NewXCompose.readIntState(version);
        Context ctx = currentContext();
        Canvas canvas = NewXCompose.nativeCanvas(scope);
        if (ctx == null || canvas == null) return;
        long size = NewXCompose.drawSize(scope);
        float w = Float.intBitsToFloat((int) (size >>> 32));
        float h = Float.intBitsToFloat((int) size);
        if (w <= 0f || h <= 0f) return;

        boolean dark = Ui.isDark(ctx);
        float density = ctx.getResources().getDisplayMetrics().density;
        float[] contrast = Settings.highlightContrast();
        int accent = dark ? 0xC3A06C : 0x906124;
        float alpha = Math.min(1f, (dark ? 0.06f : 0.045f) * contrast[0]);
        float railWidth = contrast[1] * density;

        boolean clipped = cornerRadiusDp > 0f;
        if (clipped) {
            float r = cornerRadiusDp * density;
            clipPath.rewind();
            clipRect.set(0f, 0f, w, h);
            clipPath.addRoundRect(clipRect, r, r, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clipPath);
        }

        highlightPaint.setStyle(Paint.Style.FILL);
        highlightPaint.setColor(Math.round(alpha * 255) << 24 | accent);
        canvas.drawRect(0f, 0f, w, h, highlightPaint);
        highlightPaint.setColor(0xFF000000 | accent);
        canvas.drawRect(0f, 0f, railWidth, h, highlightPaint);

        if (clipped) {
            canvas.restore();
        }
    }

    /** Subscribes the active Compose RecomposeScope to global settings changes and handle updates. */
    private static void observe(String handle) {
        Object version = settingsVersionState;
        if (version != null) NewXCompose.readIntState(version);
        Object state = handleState(handle, true);
        if (state != null) NewXCompose.readIntState(state);
    }

    private static Object handleState(String handle, boolean create) {
        synchronized (handleStates) {
            Object state = handleStates.get(handle);
            if (state == null && create) {
                state = NewXCompose.newIntState();
                if (state != null) handleStates.put(handle, state);
            }
            return state;
        }
    }

    private static void onAccountUpdated(String handle) {
        if (handle == null) {
            bumpSettingsVersion();
            return;
        }
        Object state = handleState(handle, false);
        if (state == null) return;
        Runnable update = () -> {
            try {
                int current = NewXCompose.readIntState(state);
                NewXCompose.writeIntState(state, current + 1);
            } catch (Throwable t) {
                Log.e(Hooks.TAG, "Failed to invalidate handle state", t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            main.post(update);
        }
    }

    private static void bumpSettingsVersion() {
        synchronized (revealedQuotes) {
            revealedQuotes.clear();
        }
        clearOuterHighlighted();
        Object state = settingsVersionState;
        if (state == null) return;
        Runnable update = () -> {
            try {
                NewXCompose.writeIntState(state, ++settingsVersion);
            } catch (Throwable t) {
                Log.e(Hooks.TAG, "Failed to invalidate settings state", t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            main.post(update);
        }
    }

    private static void openSheet(String handle) {
        Activity activity = currentActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        BadgeSheet.show(activity, handle);
    }

    private static Context currentContext() {
        Activity activity = currentActivity.get();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) return activity;
        return appContext;
    }

    private static String badgeKey(Context ctx, AccountInfo info) {
        Settings.Badge b = Settings.badge();
        String country = info.country();
        return b.size.ordinal()
                + (b.background ? "b" : "")
                + (b.flags ? "f" : "")
                + (b.devices ? "d" : "")
                + (b.vpn ? "v" : "")
                + (b.info ? "i" : "")
                + (Ui.isDark(ctx) ? "D" : "L")
                + "|" + (country == null ? "" : country)
                + "|" + (info.source == null ? "" : info.source)
                + "|" + (info.hasLocationWarning() ? "1" : "0");
    }

    private static String describe(AccountInfo info) {
        String country = info.country();
        return country != null ? "Account based in " + country : "Account details";
    }

    private static void watchHostTheme(Application app) {
        themeListener = (prefs, key) -> {
            if ("dark_mode_state".equals(key) || "dark_mode_appearance".equals(key)) {
                bumpSettingsVersion();
            }
        };
        app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(themeListener);
        app.getSharedPreferences("x_app_preferences", Context.MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(themeListener);
    }

    private static final class ActivityTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            currentActivity = new WeakReference<>(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
            currentActivity = new WeakReference<>(activity);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            currentActivity = new WeakReference<>(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (currentActivity.get() == activity) {
                currentActivity = new WeakReference<>(null);
            }
        }
    }
}
