package dev.materialtidal.extension.tidal.home;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverPlaybackBus;
import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Pure Android-SDK-only bridge for Material 3 Expressive Homepage customization.
 * Provides geometry constants, Monet tonal colors, native Compose color longs,
 * pull-to-refresh enablement, homepage declutter toggles, and patch-populated
 * Compose modifier/chrome helpers supporting both Expressive and Clean M3 presets.
 */
@SuppressWarnings("unused")
public final class ExpressiveHomeBridge {

    private static final int SHORTCUT_CORNER_TOP_START = 1;
    private static final int SHORTCUT_CORNER_TOP_END = 2;
    private static final int SHORTCUT_CORNER_BOTTOM_END = 4;
    private static final int SHORTCUT_CORNER_BOTTOM_START = 8;
    private static final int SHORTCUT_CORNER_ALL = 0xF;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ConcurrentHashMap<Class<?>, CapturedMeta> CAPTURED_META_CACHE =
            new ConcurrentHashMap<>();
    private static final class ShortcutItemIdAccessor {
        final Method method;
        final Field field;

        ShortcutItemIdAccessor(Method method, Field field) {
            this.method = method;
            this.field = field;
        }
    }

    private static final ConcurrentHashMap<Class<?>, ShortcutItemIdAccessor> SHORTCUT_ITEM_ID_ACCESSOR_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> SHORTCUT_CORNER_MASKS =
            new ConcurrentHashMap<>();
    private static final WeakHashMap<Object, ExpressiveHomeTopBlurDrawAdapter> TOP_BLUR_ADAPTERS =
            new WeakHashMap<>();
    private static final Object FALLBACK_LIST_STATE_KEY = new Object();

    private static volatile WeakReference<Object> activeHomeTopBarBehaviorRef =
            new WeakReference<>(null);

    private static volatile Object composePlayGenState;
    private static volatile Object composeAnimTickState;
    private static volatile long lastPlayingRenderUptimeMs;
    private static volatile boolean choreoRunning;
    private static float playGenCounter = 1f;
    private static float animTickCounter = 0f;

    private static final Choreographer.FrameCallback CHOREO_TICK = frameTimeNanos -> {
        if (!choreoRunning) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (!ExpressiveCoverPlaybackBus.isPlaying()
                || !MaterialYouConfig.isExpressiveCoverSpinEnabled()
                || (now - lastPlayingRenderUptimeMs) > 350L) {
            choreoRunning = false;
            return;
        }
        animTickCounter = (animTickCounter + 1f) % 100000f;
        Object tickState = composeAnimTickState;
        if (tickState != null) {
            writeComposeFloatState(tickState, animTickCounter);
        }
        Choreographer.getInstance().postFrameCallback(ExpressiveHomeBridge.CHOREO_TICK);
    };

    private static final class CapturedMeta {
        final Field[] fields;

        CapturedMeta(Class<?> cls) {
            Field[] declared = cls.getDeclaredFields();
            for (Field f : declared) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    try {
                        f.setAccessible(true);
                    } catch (Throwable ignored) {
                    }
                }
            }
            this.fields = declared;
        }
    }

    private ExpressiveHomeBridge() {
    }

    /**
     * Converts a standard 32-bit Android ARGB color int to Compose's packed 64-bit
     * {@code Color.value} representation ({@code ColorKt.Color(int)} shifts left by 32).
     */
    public static long argbToComposeColor(int argb) {
        return ((long) argb) << 32;
    }

    // ---- Shortcut Cards (2-column quick access row at top of Home) ----

    public static float getShortcutCardHeightDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 60f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 66f : 62f;
    }

    public static float getShortcutCardCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 8f;
        }
        float configured = MaterialYouConfig.getHomeShortcutCornerRadiusDp();
        return MaterialYouConfig.isHomeExpressivePreset()
                ? Math.max(22f, configured)
                : Math.max(16f, configured);
    }

    public static float getShortcutCardInnerCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 8f;
        }
        float inner = MaterialYouConfig.isHomeExpressivePreset() ? 5f : 4f;
        return Math.min(inner, getShortcutCardCornerRadiusDp());
    }

    public static float getShortcutCardInnerPaddingDp() {
        return MaterialYouConfig.isExpressiveHomeEnabled() ? 6f : 8f;
    }

    public static float getShortcutArtworkCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 4f;
        }
        return Math.min(12f, Math.max(8f, getShortcutCardCornerRadiusDp() - getShortcutCardInnerPaddingDp()));
    }

    public static float resolveShortcutGridGapDp(float originalDp) {
        return MaterialYouConfig.isExpressiveHomeEnabled() ? 4f : originalDp;
    }

    public static long getShortcutCardBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeShortcutCardBg());
    }

    public static long getShortcutCardBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    public static void registerShortcutGridRows(Object rowsObj, String moduleUuid) {
        if (!(rowsObj instanceof List<?>)) {
            return;
        }
        List<?> rows = (List<?>) rowsObj;
        if (SHORTCUT_CORNER_MASKS.size() > 128) {
            SHORTCUT_CORNER_MASKS.clear();
        }
        String prefix = moduleUuid != null ? moduleUuid : "";
        int rowCount = rows.size();
        for (int r = 0; r < rowCount; r++) {
            Object rowObj = rows.get(r);
            if (!(rowObj instanceof List<?>)) {
                continue;
            }
            List<?> row = (List<?>) rowObj;
            int rowSize = row.size();
            int nextRowSize = 0;
            if (r + 1 < rowCount) {
                Object nextRowObj = rows.get(r + 1);
                if (nextRowObj instanceof List<?>) {
                    nextRowSize = ((List<?>) nextRowObj).size();
                }
            }
            for (int c = 0; c < rowSize; c++) {
                String itemId = extractShortcutItemId(row.get(c));
                if (itemId == null || itemId.isEmpty()) {
                    continue;
                }
                int mask = 0;
                if (r == 0 && c == 0) {
                    mask |= SHORTCUT_CORNER_TOP_START;
                }
                if (r == 0 && c == rowSize - 1) {
                    mask |= SHORTCUT_CORNER_TOP_END;
                }
                if (r == rowCount - 1 && c == 0) {
                    mask |= SHORTCUT_CORNER_BOTTOM_START;
                }
                if (c == rowSize - 1 && (r == rowCount - 1 || c >= nextRowSize)) {
                    mask |= SHORTCUT_CORNER_BOTTOM_END;
                }
                SHORTCUT_CORNER_MASKS.put(prefix + "\u0000" + itemId, mask);
                SHORTCUT_CORNER_MASKS.put(itemId, mask);
            }
        }
    }

    private static String extractShortcutItemId(Object item) {
        if (item == null) {
            return null;
        }
        Class<?> cls = item.getClass();
        ShortcutItemIdAccessor accessor = SHORTCUT_ITEM_ID_ACCESSOR_CACHE.get(cls);
        if (accessor != null) {
            try {
                Object id = null;
                if (accessor.method != null) {
                    id = accessor.method.invoke(item);
                } else if (accessor.field != null) {
                    id = accessor.field.get(item);
                }
                return (id instanceof String && !((String) id).isEmpty()) ? (String) id : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        // Try getItemId() first; R8 may gut it to `throw null` on Deeplink/Task models.
        try {
            Method method = cls.getMethod("getItemId");
            Object id = method.invoke(item);
            if (id instanceof String && !((String) id).isEmpty()) {
                SHORTCUT_ITEM_ID_ACCESSOR_CACHE.put(cls, new ShortcutItemIdAccessor(method, null));
                return (String) id;
            }
        } catch (Throwable ignored) {
        }
        Field field = findShortcutItemIdField(cls);
        if (field != null) {
            try {
                field.setAccessible(true);
                SHORTCUT_ITEM_ID_ACCESSOR_CACHE.put(cls, new ShortcutItemIdAccessor(null, field));
                Object id = field.get(item);
                return (id instanceof String && !((String) id).isEmpty()) ? (String) id : null;
            } catch (Throwable ignored) {
            }
        }
        SHORTCUT_ITEM_ID_ACCESSOR_CACHE.put(cls, new ShortcutItemIdAccessor(null, null));
        return null;
    }

    private static Field findShortcutItemIdField(Class<?> cls) {
        try {
            Field f = cls.getDeclaredField("a");
            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) {
                return f;
            }
        } catch (Throwable ignored) {
        }
        for (Field f : cls.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) {
                return f;
            }
        }
        return null;
    }

    public static int getShortcutCardCornerMask(String moduleUuid, String itemId) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled() || itemId == null || itemId.isEmpty()) {
            return SHORTCUT_CORNER_ALL;
        }
        String prefix = moduleUuid != null ? moduleUuid : "";
        Integer mask = SHORTCUT_CORNER_MASKS.get(prefix + "\u0000" + itemId);
        if (mask == null) {
            mask = SHORTCUT_CORNER_MASKS.get(itemId);
        }
        return mask != null ? mask : SHORTCUT_CORNER_ALL;
    }

    public static float getShortcutCardCornerDp(int mask, int cornerBit) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 8f;
        }
        return (mask & cornerBit) != 0
                ? getShortcutCardCornerRadiusDp()
                : getShortcutCardInnerCornerRadiusDp();
    }

    // ---- Grid & Carousel Album / Playlist / Mix Artwork Corners ----

    public static float getGridCoverCornerRadiusDp() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                ? MaterialYouConfig.getHomeCoverCornerRadiusDp()
                : 2f;
    }

    public static float getHeroCardCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 16f;
        }
        float base = MaterialYouConfig.getHomeCoverCornerRadiusDp();
        return MaterialYouConfig.isHomeExpressivePreset()
                ? Math.max(24f, base + 6f)
                : Math.max(18f, base + 2f);
    }

    public static float getMixCardWidthDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 236f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 248f : 236f;
    }

    public static float getMixCardHeightDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 328f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 332f : 324f;
    }

    // ---- Vibe Picker Filter Chips ----

    public static long getVibeChipSelectedBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVibeSelectedBg());
    }

    public static int getVibeChipSelectedTextArgb() {
        return MaterialYouColorEngine.getHomeVibeSelectedText();
    }

    public static long getVibeChipUnselectedBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVibeUnselectedBg());
    }

    public static int getVibeChipUnselectedTextArgb() {
        return MaterialYouColorEngine.getHomeVibeUnselectedText();
    }

    public static float getVibeChipCornerRadiusDp(boolean isSelected) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 68f;
        }
        if (isSelected) {
            return 24f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 12f : 16f;
    }

    public static boolean shouldDrawVibeChipBorder(boolean isSelected) {
        return false;
    }

    public static long getVibeChipBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    // ---- Homepage Top App Bar & Ambient Glow ----

    public static String resolveHomeTopBarTitle(String original) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()
                || MaterialYouConfig.getEffectiveHomeHeaderStyle() != MaterialYouConfig.HOME_HEADER_GREETING) {
            return original;
        }
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean de = Locale.getDefault().getLanguage().startsWith("de");
        if (hour >= 5 && hour <= 10) {
            return de ? "Guten Morgen" : "Good morning";
        }
        if (hour >= 11 && hour <= 16) {
            return de ? "Guten Tag" : "Good afternoon";
        }
        if (hour >= 17 && hour <= 21) {
            return de ? "Guten Abend" : "Good evening";
        }
        return de ? "Gute Nacht" : "Late night";
    }

    public static boolean shouldStyleAppBarIcons() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                && MaterialYouConfig.getEffectiveHomeHeaderStyle() != MaterialYouConfig.HOME_HEADER_MINIMAL;
    }

    public static long getHomeAppBarIconBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeAppBarIconBg());
    }

    public static long getHomeAppBarIconBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeAppBarIconBorder());
    }

    public static float getHomeAppBarIconCornerRadiusDp() {
        return MaterialYouConfig.isHomeExpressivePreset() ? 14f : 100f;
    }

    public static boolean isHomeAmbientGlowEnabled() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                && MaterialYouConfig.getEffectiveHomeAmbientGlow() != MaterialYouConfig.HOME_GLOW_OFF;
    }

    public static long getHomeAmbientGlowTopCompose() {
        int glowMode = MaterialYouConfig.getEffectiveHomeAmbientGlow();
        return argbToComposeColor(MaterialYouColorEngine.getHomeAmbientGlowTopColor(glowMode));
    }

    public static long getHomeTopBarBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarBg());
    }

    public static boolean isHomeTopBlurActive() {
        return MaterialYouConfig.isMaterialYouEnabled()
                && MaterialYouConfig.isExpressiveHomeEnabled()
                && ExpressiveBlurKit.isHardwareBlurSupported()
                && MaterialYouConfig.isExpressiveBlurEnabled()
                && !MaterialYouColorEngine.isEffectiveAmoledBlack();
    }

    public static boolean isCollectionTopBlurActive() {
        return MaterialYouConfig.isMaterialYouEnabled()
                && MaterialYouConfig.isExpressiveCollectionEnabled()
                && ExpressiveBlurKit.isHardwareBlurSupported()
                && MaterialYouConfig.isExpressiveBlurEnabled()
                && !MaterialYouColorEngine.isEffectiveAmoledBlack();
    }

    public static boolean isTopBlurActiveForState(Object scrollState) {
        if (scrollState != null && scrollState.getClass().getName().startsWith(
                "androidx.compose.foundation.lazy")) {
            return isHomeTopBlurActive();
        }
        return isCollectionTopBlurActive();
    }

    public static void onHomeTopBarComposed(Object scrollBehavior) {
        activeHomeTopBarBehaviorRef = new WeakReference<>(scrollBehavior);
    }

    public static Object getOrCreateTopBlurDrawAdapter(Object lazyListState) {
        Object key = lazyListState != null ? lazyListState : FALLBACK_LIST_STATE_KEY;
        synchronized (TOP_BLUR_ADAPTERS) {
            ExpressiveHomeTopBlurDrawAdapter adapter = TOP_BLUR_ADAPTERS.get(key);
            if (adapter == null) {
                adapter = new ExpressiveHomeTopBlurDrawAdapter(lazyListState);
                TOP_BLUR_ADAPTERS.put(key, adapter);
            }
            return adapter;
        }
    }

    public static long getHomeTopBarUnscrolledBgCompose() {
        if (isHomeTopBlurActive()) {
            return 0L;
        }
        return isHomeAmbientGlowEnabled()
                ? getHomeAmbientGlowTopCompose()
                : getHomeTopBarBgCompose();
    }

    public static long getHomeTopBarScrolledBgCompose() {
        if (isHomeTopBlurActive()) {
            return 0L;
        }
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarScrolledBg());
    }

    public static long getHomeFeedLazyColumnBgCompose() {
        return getHomeTopBarBgCompose();
    }

    public static long getHomeTopBarContentCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarContent());
    }

    // ---- Section Headers, Quick-Play, VerticalListCard & Artists ----

    public static long getViewAllPillBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeViewAllPillBg());
    }

    public static int getViewAllPillTextArgb() {
        return MaterialYouColorEngine.getHomeViewAllPillText();
    }

    public static long getQuickPlayBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeQuickPlayBg());
    }

    public static long getQuickPlayIconTintCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeQuickPlayIconTint());
    }

    public static float getQuickPlayCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 100f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 14f : 100f;
    }

    public static long getVerticalListCardBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVerticalListCardBg());
    }

    public static long getCardBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    public static int getEffectiveHomeArtistShape() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return MaterialYouConfig.HOME_ARTIST_SHAPE_CIRCLE_PLAIN;
        }
        return MaterialYouConfig.getEffectiveHomeArtistShape();
    }

    public static long getArtistRingColorCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeArtistRingColor());
    }

    public static float getArtistRingWidthDp() {
        return MaterialYouConfig.isHomeExpressivePreset() ? 1.5f : 1.25f;
    }

    // ---- Native Pull-to-Refresh & Homepage Decluttering ----

    public static boolean isPullToRefreshEnabled() {
        return MaterialYouConfig.isHomePullToRefreshEnabled();
    }

    public static boolean shouldHideHeadlinersBanner() {
        return MaterialYouConfig.isHideHomeHeadlinersBanner();
    }

    public static boolean shouldHidePromoModules() {
        return MaterialYouConfig.isHideHomePromoModules();
    }

    public static boolean shouldHideMerchModules() {
        return MaterialYouConfig.isHideHomeMerchModules();
    }

    // ---- Patch-Populated Compose Helpers (bodies replaced at patch time) ----

    public static Object applyHomeRootBackground(Object modifier, Object lazyListState) {
        return modifier;
    }

    public static int readLazyListFirstVisibleIndex(Object lazyListState) {
        return 0;
    }

    public static int readLazyListFirstVisibleOffset(Object lazyListState) {
        return 0;
    }

    public static int readComposeScrollStateValue(Object scrollState) {
        if (scrollState == null) {
            return 0;
        }
        try {
            Method method = scrollState.getClass().getMethod("getValue");
            Object value = method.invoke(scrollState);
            if (value instanceof Integer) {
                return (Integer) value;
            }
        } catch (Throwable ignored) {
        }
        try {
            Method method = scrollState.getClass().getMethod("getValue");
            Object value = method.invoke(scrollState);
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    public static float readTopBarHeightOffset(Object scrollBehavior) {
        return 0f;
    }

    public static float readTopBarHeightOffsetLimit(Object scrollBehavior) {
        return 0f;
    }

    public static float readActiveHomeTopBarHeightOffset() {
        return readTopBarHeightOffset(activeHomeTopBarBehaviorRef.get());
    }

    public static float readActiveHomeTopBarHeightOffsetLimit() {
        return readTopBarHeightOffsetLimit(activeHomeTopBarBehaviorRef.get());
    }

    public static Object applyHomeAppBarIconOuter(Object modifier, float originalPaddingDp) {
        return modifier;
    }

    public static Object applyHomeAppBarIconInnerPadding(Object modifier) {
        return modifier;
    }

    public static Object applyViewAllPillBackground(Object modifier) {
        return modifier;
    }

    public static Object applyViewAllPillPadding(Object modifier) {
        return modifier;
    }

    public static Object applyVibeChipBorder(Object modifier, Object shape, boolean isSelected) {
        return modifier;
    }

    public static Object applyShortcutCardBorder(Object modifier, Object shape) {
        return modifier;
    }

    public static Object getShortcutCardShape(String moduleUuid, String itemId) {
        return null;
    }

    /** Replaces BorderKt.border(modifier, width, color, shape): returns the modifier without a border. */
    public static Object stripBorder(Object modifier, float widthDp, long colorCompose, Object shape) {
        return modifier;
    }

    public static Object applyQuickPlayIconColorFilter() {
        return null;
    }

    public static Object applyArtistArtworkShapeAndRing(Object modifier) {
        return modifier;
    }

    public static Object applyArtistGridCardOuterModifier(
            Object modifier, float widthDp, long colorCompose, Object shape) {
        return modifier;
    }

    // ---- Expressive Cover Shapes & Live Playback Spin for Compose SquareArtwork ----

    public static Object applyExpressiveSquareArtworkModifier(
            Object modifier,
            Object imageLoader,
            Object imageKey
    ) {
        return modifier;
    }

    public static Object createComposeFloatState(float initial) {
        return null;
    }

    public static float readComposeFloatState(Object state) {
        return 0f;
    }

    public static void writeComposeFloatState(Object state, float value) {
    }

    public static Object getComposePlayGenState() {
        Object s = composePlayGenState;
        if (s == null) {
            s = createComposeFloatState(playGenCounter);
            composePlayGenState = s;
        }
        return s;
    }

    public static Object getComposeAnimTickState() {
        Object s = composeAnimTickState;
        if (s == null) {
            s = createComposeFloatState(animTickCounter);
            composeAnimTickState = s;
        }
        return s;
    }

    public static void onPlaybackStateChanged() {
        Runnable update = () -> {
            playGenCounter = (playGenCounter + 1f) % 100000f;
            Object genState = composePlayGenState;
            if (genState != null) {
                writeComposeFloatState(genState, playGenCounter);
            }
            if (ExpressiveCoverPlaybackBus.isPlaying()
                    && MaterialYouConfig.isExpressiveCoverSpinEnabled()) {
                lastPlayingRenderUptimeMs = SystemClock.uptimeMillis();
                ensureChoreoRunning();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            MAIN_HANDLER.post(update);
        }
    }

    private static void ensureChoreoRunning() {
        if (choreoRunning) {
            return;
        }
        choreoRunning = true;
        Choreographer.getInstance().postFrameCallback(CHOREO_TICK);
    }

    public static int computeComposeCoverSeed(Object imageKey, Object imageLoader) {
        if (imageKey != null) {
            String s = imageKey.toString();
            if (!s.isEmpty()) {
                return ExpressiveCoverShapes.pickExpressiveShape(s);
            }
        }
        String captured = extractSeedStringFromCaptured(imageLoader);
        if (captured != null && !captured.isEmpty()) {
            return ExpressiveCoverShapes.pickExpressiveShape(captured);
        }
        return ExpressiveCoverShapes.SHAPE_SQUIRCLE;
    }

    public static boolean isComposeCoverPlaying(Object imageKey, Object imageLoader) {
        if (!ExpressiveCoverPlaybackBus.isPlaying()
                || !MaterialYouConfig.isExpressiveCoverSpinEnabled()) {
            return false;
        }
        boolean match = ExpressiveCoverPlaybackBus.matchesCurrentCoverId(imageKey);
        if (!match && imageLoader != null) {
            match = matchesCapturedLoaderItem(imageLoader, 0);
        }
        if (match) {
            lastPlayingRenderUptimeMs = SystemClock.uptimeMillis();
            if (Looper.myLooper() == Looper.getMainLooper()) {
                ensureChoreoRunning();
            } else {
                MAIN_HANDLER.post(ExpressiveHomeBridge::ensureChoreoRunning);
            }
        }
        return match;
    }

    private static String extractSeedStringFromCaptured(Object obj) {
        if (obj == null) {
            return null;
        }
        CapturedMeta meta = CAPTURED_META_CACHE.computeIfAbsent(obj.getClass(), CapturedMeta::new);
        for (Field f : meta.fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            try {
                Object v = f.get(obj);
                if (v == null) {
                    continue;
                }
                if (v instanceof String) {
                    String s = (String) v;
                    if (!s.isEmpty()) {
                        return s;
                    }
                } else if (!v.getClass().getName().startsWith("java.")
                        && !v.getClass().getName().startsWith("androidx.")) {
                    CapturedMeta nested = CAPTURED_META_CACHE.computeIfAbsent(v.getClass(), CapturedMeta::new);
                    for (Field nf : nested.fields) {
                        if (!Modifier.isStatic(nf.getModifiers()) && nf.getType() == String.class) {
                            Object sv = nf.get(v);
                            if (sv instanceof String && !((String) sv).isEmpty()) {
                                return (String) sv;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static boolean matchesCapturedLoaderItem(Object obj, int depth) {
        if (obj == null || depth > 2) {
            return false;
        }
        CapturedMeta meta = CAPTURED_META_CACHE.computeIfAbsent(obj.getClass(), CapturedMeta::new);
        String firstStr = null;
        String secondStr = null;
        for (Field f : meta.fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            try {
                Object v = f.get(obj);
                if (v == null) {
                    continue;
                }
                String typeName = v.getClass().getName();
                if ("com.tidal.android.catalogue.ui.ItemPlayState".equals(typeName)) {
                    String enumName = v.toString();
                    if ("ACTIVE".equals(enumName) || "ACTIVE_MAX".equals(enumName)) {
                        return true;
                    }
                } else if (v instanceof String) {
                    String s = (String) v;
                    if (!s.isEmpty()) {
                        if (ExpressiveCoverPlaybackBus.matchesCurrentCoverId(s)
                                || ExpressiveCoverPlaybackBus.matchesCurrentSource(s)) {
                            return true;
                        }
                        if (firstStr == null) {
                            firstStr = s;
                        } else if (secondStr == null) {
                            secondStr = s;
                        }
                    }
                } else if (depth < 2
                        && !typeName.startsWith("java.")
                        && !typeName.startsWith("android.")
                        && !typeName.startsWith("androidx.")
                        && !typeName.startsWith("kotlin.")) {
                    if (matchesCapturedLoaderItem(v, depth + 1)) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (firstStr != null
                && (ExpressiveCoverPlaybackBus.matchesCurrentTrack(firstStr, secondStr)
                || ExpressiveCoverPlaybackBus.matchesCurrentTrack(secondStr, firstStr))) {
            return true;
        }
        return false;
    }
}
