package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.RectShape;
import android.graphics.drawable.shapes.RoundRectShape;
import android.graphics.drawable.shapes.Shape;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime helpers for Wave 3 Appearance, Navigation, Themes & Polish:
 * MaterialYouTheme, FloatingTabBar, HideTabBarWhileScrolling, SeeThroughTabBar,
 * SwipeBetweenTabs, CustomTabIcons, TranslucentChatBars (iOS bars), SquareProfilePictures,
 * SmallerStoriesRow, UseOwnFont, and InvisibleButtons.
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerAppearanceWave3Helpers {
    private static volatile String tabSwipeRouteStr = "";
    private static volatile int cachedAccent = 0xFF3B82F6;
    private static volatile int cachedSurface = 0xFF0B1120;
    private static volatile int cachedSurfaceCard = 0xFF141C2E;
    private static volatile boolean monetLoaded = false;
    private static volatile Typeface cachedCustomFont;
    private static volatile boolean customFontLoaded;

    private static final Map<View, Float> SAVED_BUTTON_ALPHAS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Float> SAVED_STORY_SCALES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Drawable> SAVED_BAR_BGS = Collections.synchronizedMap(new WeakHashMap<>());

    // Volatile dark surface constants remapped dynamically by MaterialYouThemePatch
    public static volatile int DARK_080809 = 0xFF080809;
    public static volatile int DARK_1C1C1D = 0xFF1C1C1D;
    public static volatile int DARK_252728 = 0xFF252728;
    public static volatile int DARK_333334 = 0xFF333334;
    public static volatile int DARK_323339 = 0xFF323339;

    private MessengerAppearanceWave3Helpers() {}

    public static void resetCaches() {
        monetLoaded = false;
        reloadCustomFontCache();
        refreshMonetPalette(MessengerSettings.getAppContext());
    }

    // ── Material You Dynamic Dark Theme (API 31+ Monet / API 26+ fallback) ──

    public static void refreshMonetPalette(Context ctx) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.MATERIAL_YOU_THEME)) {
            monetLoaded = false;
            DARK_080809 = 0xFF080809;
            DARK_1C1C1D = 0xFF1C1C1D;
            DARK_252728 = 0xFF252728;
            DARK_333334 = 0xFF333334;
            DARK_323339 = 0xFF323339;
            return;
        }
        try {
            int accent = 0xFF3B82F6;
            int surface = 0xFF0E131F;
            int card = 0xFF182032;
            String style = MessengerSettings.getMaterialYouStyle();
            if (Build.VERSION.SDK_INT >= 31 && ctx != null) {
                int[] sys = Api31MonetHelper.readSystemPalette(ctx);
                accent = sys[0];
                surface = sys[1];
                card = sys[2];
                if ("vibrant".equals(style)) {
                    accent = blendColors(accent, 0xFF8B5CF6, 0.25f);
                } else if ("expressive".equals(style)) {
                    accent = blendColors(accent, 0xFF06B6D4, 0.25f);
                } else if ("neutral".equals(style)) {
                    accent = blendColors(accent, 0xFF64748B, 0.45f);
                }
            } else {
                if ("vibrant".equals(style)) {
                    accent = 0xFF8B5CF6;
                    surface = 0xFF110D1F;
                    card = 0xFF1D1633;
                } else if ("expressive".equals(style)) {
                    accent = 0xFF06B6D4;
                    surface = 0xFF09161D;
                    card = 0xFF112631;
                } else if ("neutral".equals(style)) {
                    accent = 0xFF64748B;
                    surface = 0xFF101318;
                    card = 0xFF1B2028;
                }
            }
            if (MessengerSettings.isMaterialYouPureBlack()) {
                surface = 0xFF000000;
                card = 0xFF0E1117;
            }
            cachedAccent = accent;
            cachedSurface = surface;
            cachedSurfaceCard = card;
            DARK_080809 = surface;
            DARK_1C1C1D = card;
            DARK_252728 = blendColors(card, accent, 0.08f);
            DARK_333334 = blendColors(card, accent, 0.14f);
            DARK_323339 = blendColors(card, accent, 0.16f);
            monetLoaded = true;
        } catch (Throwable ignored) {}
    }

    public static int remapMaterialYouDarkColor(int argb) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.MATERIAL_YOU_THEME)) return argb;
        if (!monetLoaded) refreshMonetPalette(MessengerSettings.getAppContext());
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha == 0) return argb;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        // Remap Messenger signature blues to Monet accent preserving brightness
        if (b > 170 && b > r + 55 && g < 180) {
            return (alpha << 24) | (cachedAccent & 0x00FFFFFF);
        }
        // Remap near-neutral dark greys to Monet tinted dark surfaces
        int spread = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
        int lum = (r * 299 + g * 587 + b * 114) / 1000;
        if (spread <= 18 && lum <= 58) {
            int base = lum <= 18 ? cachedSurface : cachedSurfaceCard;
            float t = Math.min(1f, lum / 58f) * 0.18f;
            int tinted = blendColors(base, cachedAccent, t);
            return (alpha << 24) | (tinted & 0x00FFFFFF);
        }
        return argb;
    }

    public static int parseMaterialYouColor(String colorStr) {
        int c = Color.parseColor(colorStr);
        return remapMaterialYouDarkColor(c);
    }

    public static int getMaterialYouColor(Context ctx, int resId) {
        int c = ctx.getColor(resId);
        return remapMaterialYouDarkColor(c);
    }

    private static int blendColors(int base, int tint, float ratio) {
        int br = (base >>> 16) & 0xFF, bg = (base >>> 8) & 0xFF, bb = base & 0xFF;
        int tr = (tint >>> 16) & 0xFF, tg = (tint >>> 8) & 0xFF, tb = tint & 0xFF;
        int r = Math.round(br + (tr - br) * ratio);
        int g = Math.round(bg + (tg - bg) * ratio);
        int b = Math.round(bb + (tb - bb) * ratio);
        return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    @TargetApi(31)
    private static final class Api31MonetHelper {
        static int[] readSystemPalette(Context ctx) {
            int accent = ctx.getColor(android.R.color.system_accent1_400);
            int surf = ctx.getColor(android.R.color.system_neutral1_900);
            int card = ctx.getColor(android.R.color.system_neutral1_800);
            return new int[]{accent, surf, card};
        }
    }

    // ── Floating Tab Bar, Scroll-Away Bar & See-Through Tab Bar ─────────────

    public static boolean floatingTabBarFlag(boolean stock) {
        if (stock) return true;
        return MessengerSettings.isActive(MessengerPatchFeature.FLOATING_TAB_BAR)
                || MessengerSettings.isActive(MessengerPatchFeature.SEE_THROUGH_TAB_BAR);
    }

    public static boolean floatingTabBarBypassHatchKit(boolean stock) {
        if (MessengerSettings.isActive(MessengerPatchFeature.FLOATING_TAB_BAR)
                || MessengerSettings.isActive(MessengerPatchFeature.SEE_THROUGH_TAB_BAR)) {
            return false;
        }
        return stock;
    }

    public static boolean tabBarScrollAwayFlag(boolean stock) {
        if (stock) return true;
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_TAB_BAR_SCROLLING);
    }

    public static int seeThroughTabBarColor(int color) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.SEE_THROUGH_TAB_BAR)) return color;
        int alpha = (color >>> 24) & 0xFF;
        int pct = MessengerSettings.getTabBarOpacityPct();
        int scaled = Math.max(0, Math.min(255, Math.round(alpha * (pct / 100f))));
        return (scaled << 24) | (color & 0x00FFFFFF);
    }

    // ── Swipe Between Tabs ──────────────────────────────────────────────────

    public static void setTabSwipeRoute(String route) {
        if (route != null) tabSwipeRouteStr = route;
    }

    public static View wrapTabRootForSwipe(View root, final Object tabFragment) {
        if (root == null || tabFragment == null || root.getParent() != null
                || !MessengerSettings.isActive(MessengerPatchFeature.SWIPE_BETWEEN_TABS)) {
            return root;
        }
        try {
            final Context ctx = root.getContext();
            final int slop = ViewConfiguration.get(ctx).getScaledTouchSlop();
            final float minSwipePx = slop * 3.2f;
            FrameLayout wrapper = new FrameLayout(ctx) {
                private float downX, downY;
                private boolean tracking;

                private boolean childCanScrollHorizontally(View v, float x, float y, int dir) {
                    if (v == null || v.getVisibility() != View.VISIBLE) return false;
                    if (v instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) v;
                        for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                            View c = vg.getChildAt(i);
                            if (c == null || c.getVisibility() != View.VISIBLE) continue;
                            float cx = x - c.getLeft() + vg.getScrollX();
                            float cy = y - c.getTop() + vg.getScrollY();
                            if (cx >= 0 && cx < c.getWidth() && cy >= 0 && cy < c.getHeight()) {
                                if (childCanScrollHorizontally(c, cx, cy, dir)) return true;
                            }
                        }
                    }
                    return v != this && v.canScrollHorizontally(dir);
                }

                @Override
                public boolean onInterceptTouchEvent(MotionEvent ev) {
                    if (ev == null) return false;
                    switch (ev.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downX = ev.getX();
                            downY = ev.getY();
                            tracking = true;
                            return false;
                        case MotionEvent.ACTION_MOVE:
                            if (!tracking) return false;
                            float dx = ev.getX() - downX;
                            float dy = ev.getY() - downY;
                            if (Math.abs(dy) > Math.abs(dx) * 0.85f && Math.abs(dy) > slop) {
                                tracking = false;
                                return false;
                            }
                            if (Math.abs(dx) > slop && childCanScrollHorizontally(this, downX, downY, dx > 0 ? -1 : 1)) {
                                tracking = false;
                                return false;
                            }
                            if (Math.abs(dx) > minSwipePx && Math.abs(dx) > Math.abs(dy) * 1.6f) {
                                tracking = false;
                                stepTab(tabFragment, dx < 0 ? 1 : -1);
                                return true;
                            }
                            return false;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            tracking = false;
                            return false;
                        default:
                            return false;
                    }
                }
            };
            wrapper.addView(root, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return wrapper;
        } catch (Throwable t) {
            MessengerLogger.w("wrapTabRootForSwipe failed: " + t.getMessage());
            return root;
        }
    }

    private static void stepTab(Object fragment, int delta) {
        String route = tabSwipeRouteStr;
        if (route == null || route.isEmpty()) return;
        String[] parts = route.split("\\|");
        if (parts.length < 4) return;
        try {
            Class<?> cls = fragment.getClass();
            Field idxF = cls.getDeclaredField(parts[0]);
            Field cfgF = cls.getDeclaredField(parts[1]);
            idxF.setAccessible(true);
            cfgF.setAccessible(true);
            int cur = idxF.getInt(fragment);
            Object cfg = cfgF.get(fragment);
            if (cfg == null) return;
            Field tabsF = cfg.getClass().getDeclaredField(parts[2]);
            tabsF.setAccessible(true);
            Object tabsObj = tabsF.get(cfg);
            if (!(tabsObj instanceof List)) return;
            List<?> tabs = (List<?>) tabsObj;
            int next = cur + delta;
            if (next < 0 || next >= tabs.size()) return;
            Object targetTab = tabs.get(next);
            for (Method m : cls.getDeclaredMethods()) {
                if (m.getName().equals(parts[3]) && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0].isInstance(targetTab)) {
                    m.setAccessible(true);
                    m.invoke(fragment, targetTab);
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    // ── Custom Tab Icons ────────────────────────────────────────────────────

    public static Drawable customizeTabIcon(Drawable stock, String tabKey) {
        if (stock == null || tabKey == null || !MessengerSettings.isActive(MessengerPatchFeature.CUSTOM_TAB_ICONS)) {
            return stock;
        }
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx != null) {
                File custom = new File(ctx.getFilesDir(), "zaxor-tab-" + tabKey.toLowerCase(Locale.ROOT) + ".png");
                if (custom.isFile() && custom.length() > 0 && custom.length() <= 512 * 1024) {
                    Bitmap bmp = BitmapFactory.decodeFile(custom.getAbsolutePath());
                    if (bmp != null) {
                        BitmapDrawable bd = new BitmapDrawable(ctx.getResources(), bmp);
                        bd.setBounds(stock.getBounds());
                        return bd;
                    }
                }
            }
            // Subtle crisp translucent style adjustment when enabled without custom PNG
            stock.mutate().setAlpha(235);
            return stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    // ── Translucent Chat Bars (iOS Frosted Top/Bottom Bars) ─────────────────

    public static void onChatViewCreatedForTranslucentBars(Object fragment, View root) {
        if (!(root instanceof ViewGroup)) return;
        boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.TRANSLUCENT_CHAT_BARS);
        if (!enabled && SAVED_BAR_BGS.isEmpty()) return;
        try {
            boolean night = (root.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            int barColor = night ? 0xB80B1120 : 0xDCF8FAFC;
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child == null) continue;
                String cn = child.getClass().getName();
                if (cn.contains("TitleBar") || cn.contains("Composer")) {
                    if (enabled) {
                        if (!SAVED_BAR_BGS.containsKey(child)) {
                            SAVED_BAR_BGS.put(child, child.getBackground());
                        }
                        child.setBackground(new ColorDrawable(barColor));
                    } else if (SAVED_BAR_BGS.containsKey(child)) {
                        child.setBackground(SAVED_BAR_BGS.remove(child));
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    @TargetApi(31)
    private static final class Api31BlurHelper {
        static void applySubtleBlur(View v) {
            try {
                // Keep bar text crisp; only blur background-only containers without child text
                if (!(v instanceof ViewGroup) || ((ViewGroup) v).getChildCount() == 0) {
                    v.setRenderEffect(RenderEffect.createBlurEffect(18f, 18f, Shader.TileMode.CLAMP));
                }
            } catch (Throwable ignored) {}
        }
    }

    // ── Square / Rounded-Square Profile Pictures ────────────────────────────

    public static boolean avatarIsCircular(boolean stockCircular) {
        if (!stockCircular) return false;
        return !MessengerSettings.isActive(MessengerPatchFeature.SQUARE_PROFILE_PICTURES);
    }

    public static float avatarCornerRadius(boolean wasCircular, float stockRadius) {
        if (!wasCircular || !MessengerSettings.isActive(MessengerPatchFeature.SQUARE_PROFILE_PICTURES)) {
            return stockRadius;
        }
        if (!MessengerSettings.isAvatarRoundedSquare()) return 0f;
        Context ctx = MessengerSettings.getAppContext();
        float d = ctx != null ? ctx.getResources().getDisplayMetrics().density : 2.5f;
        return 8f * d;
    }

    public static float[] avatarCornerRadii(boolean wasCircular, float[] stockRadii) {
        if (!wasCircular || !MessengerSettings.isActive(MessengerPatchFeature.SQUARE_PROFILE_PICTURES)) {
            return stockRadii;
        }
        float r = avatarCornerRadius(true, 0f);
        float[] out = new float[8];
        Arrays.fill(out, r);
        return out;
    }

    public static void setAvatarTileShape(ShapeDrawable drawable, Shape shape) {
        if (drawable == null) return;
        if (shape instanceof OvalShape && MessengerSettings.isActive(MessengerPatchFeature.SQUARE_PROFILE_PICTURES)) {
            if (MessengerSettings.isAvatarRoundedSquare()) {
                float[] radii = avatarCornerRadii(true, null);
                drawable.setShape(new RoundRectShape(radii, null, null));
            } else {
                drawable.setShape(new RectShape());
            }
            return;
        }
        drawable.setShape(shape);
    }

    public static void drawAvatarOval(Canvas canvas, RectF bounds, Paint paint) {
        if (canvas == null || bounds == null || paint == null) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.SQUARE_PROFILE_PICTURES)) {
            float r = MessengerSettings.isAvatarRoundedSquare()
                    ? Math.min(bounds.width(), bounds.height()) * 0.22f
                    : 0f;
            canvas.drawRoundRect(bounds, r, r, paint);
            return;
        }
        canvas.drawOval(bounds, paint);
    }

    // ── Smaller Stories & Notes Row (API 26 clean with API 28 resetPivot guard) ─

    public static void applySmallerStoriesRowOnActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!"com.facebook.messenger.neue.MainActivity".equals(activity.getClass().getName())) return;
        boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.SMALLER_STORIES_ROW);
        if (!enabled && SAVED_STORY_SCALES.isEmpty()) return;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (!(decor instanceof ViewGroup)) return;
            float density = activity.getResources().getDisplayMetrics().density;
            int minH = Math.round(64f * density);
            int maxH = Math.round(190f * density);
            View horizontal = findFirstHorizontalList((ViewGroup) decor, 0, minH, maxH);
            if (horizontal == null) return;
            if (!enabled) {
                if (SAVED_STORY_SCALES.remove(horizontal) != null) {
                    horizontal.setScaleX(1f);
                    horizontal.setScaleY(1f);
                    if (Build.VERSION.SDK_INT >= 28) {
                        Api28ViewHelper.resetPivot(horizontal);
                    } else {
                        horizontal.setPivotX(horizontal.getWidth() * 0.5f);
                        horizontal.setPivotY(horizontal.getHeight() * 0.5f);
                    }
                }
                return;
            }
            float scale = MessengerSettings.getStoryRowScalePct() / 100f;
            SAVED_STORY_SCALES.put(horizontal, scale);
            horizontal.setPivotX(horizontal.getWidth() * 0.5f);
            horizontal.setPivotY(horizontal.getHeight() * 0.5f);
            horizontal.setScaleY(scale);
            horizontal.setScaleX(1f);
        } catch (Throwable ignored) {}
    }

    private static View findFirstHorizontalList(ViewGroup vg, int depth, int minH, int maxH) {
        if (depth > 8) return null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null) continue;
            if (child.getClass().getName().contains("RecyclerView")
                    && (child.canScrollHorizontally(1) || child.canScrollHorizontally(-1))
                    && child.getHeight() >= minH && child.getHeight() <= maxH) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View nested = findFirstHorizontalList((ViewGroup) child, depth + 1, minH, maxH);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    @TargetApi(28)
    private static final class Api28ViewHelper {
        static void resetPivot(View v) {
            v.resetPivot();
        }
        static Typeface createWeighted(Typeface base, Typeface stock) {
            int weight = stock != null ? stock.getWeight() : 400;
            boolean italic = stock != null && stock.isItalic();
            return Typeface.create(base, weight, italic);
        }
    }

    // ── Use Your Own Font (System or Custom .ttf/.otf, API 26 clean) ────────

    public static Typeface resolveCustomFont(Typeface stock) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.USE_OWN_FONT)) return stock;
        if (stock == Typeface.MONOSPACE) return stock;
        try {
            Typeface base = loadCustomFontBase();
            if (base == null) base = Typeface.SANS_SERIF;
            if (Build.VERSION.SDK_INT >= 28) {
                return Api28ViewHelper.createWeighted(base, stock);
            }
            int style = stock != null ? stock.getStyle() : Typeface.NORMAL;
            return Typeface.create(base, style);
        } catch (Throwable ignored) {
            return stock;
        }
    }

    public static void applyCustomFontToTextView(TextView tv, Typeface tf, int style) {
        if (tv == null) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.USE_OWN_FONT)) {
            Typeface custom = resolveCustomFont(tf);
            tv.setTypeface(custom, style);
            return;
        }
        tv.setTypeface(tf, style);
    }

    private static Typeface loadCustomFontBase() {
        if (customFontLoaded) return cachedCustomFont;
        synchronized (MessengerAppearanceWave3Helpers.class) {
            if (customFontLoaded) return cachedCustomFont;
            try {
                Context ctx = MessengerSettings.getAppContext();
                if (ctx != null) {
                    File custom = new File(ctx.getFilesDir(), "zaxor-custom-font.ttf");
                    if (!custom.isFile()) custom = new File(ctx.getFilesDir(), "zaxor-custom-font.otf");
                    if (custom.isFile() && custom.length() > 0 && custom.length() <= 20 * 1024 * 1024) {
                        cachedCustomFont = Typeface.createFromFile(custom);
                    }
                }
            } catch (Throwable ignored) {}
            customFontLoaded = true;
            return cachedCustomFont;
        }
    }

    public static synchronized void reloadCustomFontCache() {
        customFontLoaded = false;
        cachedCustomFont = null;
    }

    // ── Invisible / Translucent Buttons ─────────────────────────────────────

    public static void onChatViewCreatedForInvisibleButtons(Object fragment, View root) {
        applyInvisibleButtonsToViewTree(root);
    }

    public static void applyInvisibleButtonsOnActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof MessengerSettingsActivity) return;
        boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.INVISIBLE_BUTTONS);
        if (!enabled && SAVED_BUTTON_ALPHAS.isEmpty()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        applyInvisibleButtonsToViewTree(decor);
    }

    private static void applyInvisibleButtonsToViewTree(View root) {
        if (!(root instanceof ViewGroup)) return;
        boolean enabled = MessengerSettings.isActive(MessengerPatchFeature.INVISIBLE_BUTTONS);
        float alpha = MessengerSettings.getInvisibleButtonsAlphaPct() / 100f;
        try {
            walkButtons((ViewGroup) root, enabled, alpha, 0);
        } catch (Throwable ignored) {}
    }

    private static void walkButtons(ViewGroup vg, boolean enabled, float alpha, int depth) {
        if (depth > 8) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child == null) continue;
            String cn = child.getClass().getName();
            if (cn.contains("ComposerActionButton")) {
                if (enabled) {
                    if (!SAVED_BUTTON_ALPHAS.containsKey(child)) {
                        SAVED_BUTTON_ALPHAS.put(child, child.getAlpha());
                    }
                    child.setAlpha(alpha);
                } else {
                    Float orig = SAVED_BUTTON_ALPHAS.remove(child);
                    if (orig != null) child.setAlpha(orig);
                }
            }
            if (child instanceof ViewGroup && !cn.contains("RecyclerView")) {
                walkButtons((ViewGroup) child, enabled, alpha, depth + 1);
            }
        }
    }

    static void clearTestState() {
        tabSwipeRouteStr = "";
        monetLoaded = false;
        customFontLoaded = false;
        cachedCustomFont = null;
        SAVED_BUTTON_ALPHAS.clear();
        SAVED_STORY_SCALES.clear();
    }
}
