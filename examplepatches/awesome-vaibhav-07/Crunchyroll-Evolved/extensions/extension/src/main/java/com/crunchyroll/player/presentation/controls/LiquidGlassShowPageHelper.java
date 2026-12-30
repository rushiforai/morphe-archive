package com.crunchyroll.player.presentation.controls;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 * Liquid Glass redesign helper for Anime Details (ShowPageActivity), Dynamic Poster Backdrop,
 * Season Selector (qr0/s), Episode Cards (mr0/l0), Featured Music (FeaturedMusicLayout), and More Like This.
 * Activates ONLY when LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx) is true.
 */
public class LiquidGlassShowPageHelper {
    private static final String TAG = "LiquidGlassShow";
    private static final String TAG_BACKDROP = "LG_SHOW_POSTER_BACKDROP";
    private static final String TAG_SEASON_PILL = "LG_SEASON_PILL";
    private static final int TAG_EPISODE_STYLED = 0x7f0b7741;
    private static final int TAG_WIRED = 0x7f0b7742;
    private static final int TAG_EPISODE_KIND = 0x7f0b7743;
    private static final int TAG_GLASS_CIRCLE = 0x7f0b7744;
    private static final int TAG_TITLE_CAPSULE = 0x7f0b7745;
    private static final int TAG_BULK_STYLED = 0x7f0b7746;
    private static final int TAG_EPISODE_POS = 0x7f0b7747;
    private static final int TAG_EPISODE_BADGE = 0x7f0b7748;
    private static final int TAG_BADGE_LAYOUT_WIRED = 0x7f0b7749;
    private static final int TAG_EPISODE_ID = 0x7f0b774a;
    private static final int TAG_IS_FEATURED_MUSIC = 0x7f0b774b;
    private static final int BRAND_ORANGE = LiquidGlassNavBarHelper.BRAND_ORANGE;

    static final int AVAIL_UNKNOWN = -1;
    static final int AVAIL_NEITHER = 0;
    static final int AVAIL_DUB = 1;
    static final int AVAIL_SUB = 2;

    private static final Pattern DUB_WORD_PATTERN = Pattern.compile("\\bdub(bed|s)?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern SUB_WORD_PATTERN = Pattern.compile("\\bsub(titled|titles|s)?\\b", Pattern.CASE_INSENSITIVE);

    private static final int KIND_EMPTY = 0;
    private static final int KIND_TOOLBAR = 1;
    private static final int KIND_SEASON_NAV = 2;
    private static final int KIND_EPISODE = 3;

    // Pure AMOLED black base matching reference design
    private static final int AMBIENT_BASE_RGB = 0x000000;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();

    private static final Map<String, Bitmap> BLUR_CACHE = new LinkedHashMap<String, Bitmap>(8, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
            return size() > 6;
        }
    };

    // Bounded LRU cache of resolved per-episode Dub/Sub availability flags (keyed by episode ID only)
    private static final Map<String, Integer> AVAILABILITY_CACHE = new LinkedHashMap<String, Integer>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > 256;
        }
    };

    // Cached reflection lookups per class to keep scrolling allocation-free and fast
    private static final Map<Class<?>, Method> RV_POS_METHOD_CACHE = new HashMap<Class<?>, Method>();
    private static final Map<Class<?>, Method> RV_ADAPTER_METHOD_CACHE = new HashMap<Class<?>, Method>();
    private static final Map<Class<?>, Method> ADAPTER_GET_ITEM_CACHE = new HashMap<Class<?>, Method>();
    private static final Map<Class<?>, Method> ADAPTER_LIST_CACHE = new HashMap<Class<?>, Method>();
    private static final Map<Class<?>, List<Field>> MODEL_FIELDS_CACHE = new HashMap<Class<?>, List<Field>>();

    public static void attachToShowPageActivity(final Activity activity) {
        if (activity == null) return;
        synchronized (AVAILABILITY_CACHE) {
            AVAILABILITY_CACHE.clear();
        }
        if (!LiquidGlassFeatures.isShowAmbientBackdrop()
                && !LiquidGlassFeatures.isShowHeaderGlass()
                && !LiquidGlassFeatures.isShowSeasonPickerGlass()
                && !LiquidGlassFeatures.isShowEpisodeDubSubBadges()
                && !LiquidGlassFeatures.isShowFeaturedMusicGlass()) return;
        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
        LiquidGlassNavBarHelper.loadShowPageBorderConfig(activity);

        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            final ViewGroup contentGroup = (ViewGroup) content;

            ShowPageBackdropView activeBackdrop = null;
            if (LiquidGlassFeatures.isShowAmbientBackdrop()) {
                if (activity.getWindow() != null) {
                    activity.getWindow().setBackgroundDrawable(new ColorDrawable(0xFF000000 | AMBIENT_BASE_RGB));
                }

                ShowPageBackdropView backdrop = findBackdrop(contentGroup);
                if (backdrop == null) {
                    backdrop = new ShowPageBackdropView(activity);
                    backdrop.setTag(TAG_BACKDROP);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    );
                    contentGroup.addView(backdrop, 0, lp);
                }
                activeBackdrop = backdrop;
            }

            final ShowPageBackdropView finalBackdrop = activeBackdrop;
            contentGroup.post(new Runnable() {
                @Override
                public void run() {
                    if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
        LiquidGlassNavBarHelper.loadShowPageBorderConfig(activity);
                    applyShowPageTheme(activity, contentGroup, finalBackdrop);
                    if (finalBackdrop != null) {
                        tryResolvePosterFromViewModel(activity, finalBackdrop);
                    }
                }
            });
        } catch (Throwable t) {
            android.util.Log.w(TAG, "attachToShowPageActivity failed", t);
        }
    }

    public static void onShowContentLoaded(final Activity activity, final Object contentContainer) {
        if (activity == null || contentContainer == null) return;
        synchronized (AVAILABILITY_CACHE) {
            AVAILABILITY_CACHE.clear();
        }
        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
        LiquidGlassNavBarHelper.loadShowPageBorderConfig(activity);

        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            final ViewGroup contentGroup = (ViewGroup) content;
            ShowPageBackdropView backdrop = findBackdrop(contentGroup);
            if (backdrop == null) {
                attachToShowPageActivity(activity);
                backdrop = findBackdrop(contentGroup);
            }
            if (backdrop != null) {
                String url = extractPosterUrl(contentContainer);
                if (url != null) {
                    backdrop.loadPosterUrl(activity, url);
                }
            }
            final ShowPageBackdropView finalBackdrop = backdrop;
            contentGroup.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) {
                        applyShowPageTheme(activity, contentGroup, finalBackdrop);
                    }
                }
            }, 80L);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "onShowContentLoaded failed", t);
        }
    }

    /**
     * Hooked directly from qr0/s (ShowPageSeasonPicker) onViewCreated(View, Bundle).
     * Styles the Season selector dropdown as its own copper-glowing glass capsule and the
     * overflow (⋮) icon next to it as a SEPARATE circular copper-glowing glass button.
     */
    public static void styleSeasonPickerView(final View seasonView) {
        if (!LiquidGlassFeatures.isShowSeasonPickerGlass()) return;
        if (seasonView == null) return;
        final Context ctx = seasonView.getContext();
        if (ctx == null || !LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) return;

        try {
            seasonView.setTag(TAG_SEASON_PILL);
            if (Build.VERSION.SDK_INT >= 21) {
                seasonView.setClipToOutline(false);
            }
            if (seasonView instanceof ViewGroup) {
                ((ViewGroup) seasonView).setClipChildren(false);
                ((ViewGroup) seasonView).setClipToPadding(false);
            }
            clearInnerDarkBackgrounds(seasonView, true);

            // Check if seasonView actually contains a separate overflow button inside it;
            // on Crunchyroll ShowPageActivity, qr0/s is ONLY the "▾ Season 1" dropdown while
            // ShowPageActivity.getOverflowButton() is the separate sibling (⋮) icon!
            boolean splitInside = (seasonView instanceof ViewGroup) && hasSeparateOverflowInside(ctx, (ViewGroup) seasonView);
            if (splitInside) {
                seasonView.setBackgroundColor(Color.TRANSPARENT);
                styleSeasonRowChildren(ctx, (ViewGroup) seasonView);
            } else {
                float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
                seasonView.setBackground(wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r));
                seasonView.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 40f));
                seasonView.setPadding(
                        LiquidGlassNavBarHelper.dp(ctx, 14f),
                        LiquidGlassNavBarHelper.dp(ctx, 8f),
                        LiquidGlassNavBarHelper.dp(ctx, 16f),
                        LiquidGlassNavBarHelper.dp(ctx, 8f)
                );
                int hMargin = LiquidGlassNavBarHelper.dp(ctx, 12f);
                int vMargin = LiquidGlassNavBarHelper.dp(ctx, 6f);
                applyMargins(seasonView, hMargin, hMargin, vMargin, vMargin);
            }
        } catch (Throwable ignored) {}
    }

    private static Object invokeAnyZeroArg(Object target, String name) {
        if (target == null || name == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {}
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Method m = cls.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (Throwable ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    private static void styleSeasonRowChildren(Context ctx, ViewGroup root) {
        // Identify distinct overflow icon vs season selector dropdown container
        List<View> overflowCandidates = new ArrayList<View>();
        List<View> textHolders = new ArrayList<View>();
        int maxIconW = LiquidGlassNavBarHelper.dp(ctx, 64f);

        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            String cls = c.getClass().getName();
            boolean hasText = containsAnyText(c);
            int cw = Math.max(c.getWidth(), c.getLayoutParams() != null && c.getLayoutParams().width > 0 ? c.getLayoutParams().width : 0);

            if (cls.contains("Overflow")
                    || c instanceof ImageButton
                    || (!hasText && (c instanceof ImageView || (c instanceof ViewGroup && containsImageView(c) && (cw == 0 || cw <= maxIconW))))) {
                overflowCandidates.add(c);
            } else if (hasText) {
                textHolders.add(c);
            } else if (c instanceof ViewGroup && root.getChildCount() == 1) {
                c.setBackgroundColor(Color.TRANSPARENT);
                ((ViewGroup) c).setClipChildren(false);
                ((ViewGroup) c).setClipToPadding(false);
                styleSeasonRowChildren(ctx, (ViewGroup) c);
                return;
            }
        }

        // If the single textHolder wraps BOTH the season text AND an OverflowButton/icon on the right, descend inside it!
        if (textHolders.size() == 1 && overflowCandidates.isEmpty() && textHolders.get(0) instanceof ViewGroup) {
            ViewGroup inner = (ViewGroup) textHolders.get(0);
            if (hasSeparateOverflowInside(ctx, inner)) {
                inner.setBackgroundColor(Color.TRANSPARENT);
                inner.setClipChildren(false);
                inner.setClipToPadding(false);
                styleSeasonRowChildren(ctx, inner);
                return;
            }
        }

        // Style each overflow icon as its own separate circular copper-glow button (no outline clipping)
        for (View ov : overflowCandidates) {
            if (Build.VERSION.SDK_INT >= 21) ov.setClipToOutline(false);
            applyCompactGlassCircle(ctx, ov, 38f);
        }

        // Style the season dropdown capsule separately with a clean black gap before the overflow circle
        if (textHolders.size() == 1) {
            View pillTarget = textHolders.get(0);
            if (Build.VERSION.SDK_INT >= 21) pillTarget.setClipToOutline(false);
            float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
            pillTarget.setBackground(wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r));
            clearInnerDarkBackgrounds(pillTarget, true);
            pillTarget.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 40f));
            pillTarget.setPadding(
                    LiquidGlassNavBarHelper.dp(ctx, 14f),
                    LiquidGlassNavBarHelper.dp(ctx, 8f),
                    LiquidGlassNavBarHelper.dp(ctx, 14f),
                    LiquidGlassNavBarHelper.dp(ctx, 8f)
            );
            if (!overflowCandidates.isEmpty()) {
                ViewGroup.LayoutParams raw = pillTarget.getLayoutParams();
                if (raw instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                    int gap = LiquidGlassNavBarHelper.dp(ctx, 10f);
                    if (lp.rightMargin < gap) {
                        lp.rightMargin = gap;
                        pillTarget.setLayoutParams(lp);
                    }
                }
            }
        } else if (textHolders.size() > 1) {
            // Multiple siblings (e.g. caret + TextView): style primary TextView capsule
            for (View tv : textHolders) {
                if (tv instanceof TextView) {
                    if (Build.VERSION.SDK_INT >= 21) tv.setClipToOutline(false);
                    float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
                    tv.setBackground(wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r));
                    tv.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 40f));
                    tv.setPadding(
                            LiquidGlassNavBarHelper.dp(ctx, 16f),
                            LiquidGlassNavBarHelper.dp(ctx, 8f),
                            LiquidGlassNavBarHelper.dp(ctx, 16f),
                            LiquidGlassNavBarHelper.dp(ctx, 8f)
                    );
                    break;
                }
            }
        }
    }

    private static boolean containsImageView(View v) {
        if (v instanceof ImageView) return true;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsImageView(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean hasSeparateOverflowInside(Context ctx, ViewGroup vg) {
        int maxIconW = LiquidGlassNavBarHelper.dp(ctx, 64f);
        boolean foundText = false;
        boolean foundOverflow = false;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            String cls = c.getClass().getName();
            if (containsAnyText(c)) {
                foundText = true;
            } else if (cls.contains("Overflow") || c instanceof ImageButton
                    || ((c instanceof ImageView || (c instanceof ViewGroup && containsImageView(c)))
                    && (c.getWidth() == 0 || c.getWidth() <= maxIconW))) {
                foundOverflow = true;
            }
        }
        return foundText && foundOverflow;
    }

    private static boolean containsAnyText(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null && cs.toString().trim().length() > 0;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsAnyText(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    /**
     * Minimal transparent glass drawable with thin glowing orange/copper border
     * matching the reference episode screen design on pure AMOLED black.
     */
    private static class CopperGlowDrawable extends Drawable {
        private final float radius;
        private final float strokeW;
        private final float glowW;
        private final float inset;
        private final boolean isCircle;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF rimRect = new RectF();
        private int lastGlowIntensity = -1;
        private int lastGlowColor = 0;

        CopperGlowDrawable(Context ctx, float radiusPx, boolean isCircle) {
            this.radius = radiusPx;
            this.isCircle = isCircle;
            this.strokeW = LiquidGlassNavBarHelper.dpf(ctx, 1.05f);
            this.glowW = LiquidGlassNavBarHelper.dpf(ctx, 2.4f);
            // Reserve room inside bounds so outer copper glow & curves are NEVER clipped at any edge
            this.inset = this.glowW * 0.5f + LiquidGlassNavBarHelper.dpf(ctx, 0.35f);

            fillPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(strokeW);

            glowPaint.setStyle(Paint.Style.STROKE);
            glowPaint.setStrokeWidth(glowW);
        }

        private void ensureBorderShaders(int intensity, int color) {
            if (rect.width() <= 0f || rect.height() <= 0f) return;
            if (intensity == lastGlowIntensity && color == lastGlowColor) return;
            lastGlowIntensity = intensity;
            lastGlowColor = color;
            float f = Math.max(0f, Math.min(1f, intensity / 100f));
            int base = color & 0x00FFFFFF;
            int r = (base >> 16) & 0xFF, g = (base >> 8) & 0xFF, bl = base & 0xFF;
            int rTop = Math.min(255, r + Math.round((255 - r) * 0.14f));
            int gTop = Math.min(255, g + Math.round((255 - g) * 0.14f));
            int bTop = Math.min(255, bl + Math.round((255 - bl) * 0.14f));
            int rMid = Math.round(r * 0.80f), gMid = Math.round(g * 0.80f), bMid = Math.round(bl * 0.80f);
            int rBot = Math.round(r * 0.92f), gBot = Math.round(g * 0.92f), bBot = Math.round(bl * 0.92f);

            int rimTop = (Math.round(0xE8 * f) << 24) | (rTop << 16) | (gTop << 8) | bTop;
            int rimMid = (Math.round(0x9E * f) << 24) | (rMid << 16) | (gMid << 8) | bMid;
            int rimBot = (Math.round(0xDC * f) << 24) | (rBot << 16) | (gBot << 8) | bBot;
            rimPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { rimTop, rimMid, rimBot },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP
            ));

            int glowTop = (Math.round(0x42 * f) << 24) | base;
            int glowMid = (Math.round(0x16 * f) << 24) | base;
            int glowBot = (Math.round(0x38 * f) << 24) | base;
            glowPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { glowTop, glowMid, glowBot },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            if (b.width() <= 0 || b.height() <= 0) return;

            float pad = Math.min(inset, Math.min(b.width(), b.height()) * 0.12f);
            rect.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            rimRect.set(rect.left, rect.top, rect.right, rect.bottom);

            fillPaint.setShader(new LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    new int[] { 0xCC0A0B0E, 0xE0030304 },
                    new float[] { 0f, 1f },
                    Shader.TileMode.CLAMP
            ));
            lastGlowIntensity = -1;
            ensureBorderShaders(
                    LiquidGlassNavBarHelper.getShowPageBorderIntensityCached(),
                    LiquidGlassNavBarHelper.getShowPageBorderColorCached()
            );
        }

        @Override
        public void draw(Canvas canvas) {
            float w = rect.width();
            float h = rect.height();
            if (w <= 0f || h <= 0f) return;
            int intensity = LiquidGlassNavBarHelper.getShowPageBorderIntensityCached();
            int color = LiquidGlassNavBarHelper.getShowPageBorderColorCached();
            ensureBorderShaders(intensity, color);
            if (isCircle) {
                float cx = rect.centerX();
                float cy = rect.centerY();
                float r = Math.min(w, h) * 0.5f;
                canvas.drawCircle(cx, cy, r, fillPaint);
                if (intensity > 0) {
                    canvas.drawCircle(cx, cy, r, glowPaint);
                    canvas.drawCircle(cx, cy, r, rimPaint);
                }
            } else {
                // Clamp corner radius to true stadium pill half-height so ends are ALWAYS smooth semicircles
                float rPill = Math.min(radius, Math.min(w, h) * 0.5f);
                canvas.drawRoundRect(rect, rPill, rPill, fillPaint);
                if (intensity > 0) {
                    canvas.drawRoundRect(rimRect, rPill, rPill, glowPaint);
                    canvas.drawRoundRect(rimRect, rPill, rPill, rimPaint);
                }
            }
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            glowPaint.setAlpha(alpha);
            rimPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            rimPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static Drawable wrapWithRipple(Drawable shape, float radiusPx) {
        if (Build.VERSION.SDK_INT >= 21) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(radiusPx);
            mask.setColor(0xFFFFFFFF);
            return new RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), shape, mask);
        }
        return shape;
    }

    private static Drawable createShowGlassCard(Context ctx, float radiusDp, int topColor, int bottomColor, int strokeColor) {
        float r = LiquidGlassNavBarHelper.dpf(ctx, radiusDp);
        return wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r);
    }

    private static void setRoundedOutline(View v, final float radiusDp) {
        if (Build.VERSION.SDK_INT >= 21) {
            v.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                LiquidGlassNavBarHelper.dpf(view.getContext(), radiusDp));
                    }
                }
            });
            v.setClipToOutline(true);
        }
    }

    /**
     * Hooked from FeaturedMusicLayout.onAttachedToWindow() & ShowPage theme refresh.
     */
    public static void attachToFeaturedMusicRecycler(final View rvObj) {
        if (!LiquidGlassFeatures.isShowFeaturedMusicGlass()) return;
        if (!(rvObj instanceof ViewGroup)) return;
        final ViewGroup rv = (ViewGroup) rvObj;
        final Context ctx = rv.getContext();
        if (ctx == null || !LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) return;

        try {
            rv.setTag(TAG_IS_FEATURED_MUSIC, Boolean.TRUE);
            rv.setBackgroundColor(Color.TRANSPARENT);
            rv.setClipToPadding(false);
            int bottomPad = LiquidGlassNavBarHelper.dp(ctx, 92f);
            if (rv.getPaddingBottom() < bottomPad) {
                rv.setPadding(rv.getPaddingLeft(), rv.getPaddingTop(), rv.getPaddingRight(), bottomPad);
            }
            if (rv.getParent() instanceof ViewGroup) {
                ((ViewGroup) rv.getParent()).setBackgroundColor(Color.TRANSPARENT);
            }

            if (!Integer.valueOf(1).equals(rv.getTag(TAG_WIRED))) {
                rv.setTag(TAG_WIRED, 1);
                rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override
                    public void onChildViewAdded(View parent, View child) {
                        if (LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) {
                            styleEpisodeItemView(child);
                        }
                    }

                    @Override
                    public void onChildViewRemoved(View parent, View child) {}
                });
                rv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return true;
                        reconcileRecyclerChildren(rv);
                        return true;
                    }
                });
            }

            for (int i = 0; i < rv.getChildCount(); i++) {
                styleEpisodeItemView(rv.getChildAt(i));
            }
        } catch (Throwable ignored) {}
    }

    private static void reconcileRecyclerChildren(ViewGroup rv) {
        boolean isMusic = Boolean.TRUE.equals(rv.getTag(TAG_IS_FEATURED_MUSIC));
        for (int i = 0; i < rv.getChildCount(); i++) {
            View child = rv.getChildAt(i);
            Object cachedKind = child.getTag(TAG_EPISODE_KIND);
            int curKind = classifyEpisodeItem(child);
            if (!Integer.valueOf(1).equals(child.getTag(TAG_EPISODE_STYLED))
                    || !(cachedKind instanceof Integer)
                    || ((Integer) cachedKind).intValue() != curKind
                    || (curKind == KIND_TOOLBAR && !hasStyledBulkPill(child))) {
                styleEpisodeItemView(child);
            } else if (!isMusic && curKind == KIND_EPISODE) {
                int pos = resolveAdapterPosition(rv, child);
                Object prevPos = child.getTag(TAG_EPISODE_POS);
                if (pos >= 0 && (!(prevPos instanceof Integer) || ((Integer) prevPos).intValue() != pos)) {
                    updateEpisodeDubSubIndicator(rv, child, pos);
                }
            }
        }
    }

    private static int classifyEpisodeItem(View itemView) {
        if (itemView == null || itemView.getVisibility() != View.VISIBLE) return KIND_EMPTY;
        Context ctx = itemView.getContext();
        if (ctx == null) return KIND_EMPTY;

        int minThumbW = LiquidGlassNavBarHelper.dp(ctx, 48f);
        int minThumbH = LiquidGlassNavBarHelper.dp(ctx, 40f);
        boolean[] flags = new boolean[4]; // [hasText, hasLargeImage, hasDownloadAll, hasSeasonNav]
        inspectItemSignals(itemView, minThumbW, minThumbH, flags);

        boolean hasText = flags[0];
        boolean hasLargeImage = flags[1];
        boolean hasDownloadAll = flags[2];
        boolean hasSeasonNav = flags[3];

        if (!hasText && !hasLargeImage) return KIND_EMPTY;
        if (hasDownloadAll && !hasLargeImage) return KIND_TOOLBAR;
        if (hasSeasonNav && !hasLargeImage) return KIND_SEASON_NAV;

        String cls = itemView.getClass().getName();
        if (!hasLargeImage && (cls.contains("Space") || cls.contains("Divider") || cls.contains("Footer")
                || cls.contains("Loading") || cls.contains("Empty") || cls.contains("Placeholder"))) {
            return hasText ? KIND_SEASON_NAV : KIND_EMPTY;
        }
        return KIND_EPISODE;
    }

    private static void inspectItemSignals(View v, int minThumbW, int minThumbH, boolean[] flags) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String trimmed = cs.toString().trim();
                if (!trimmed.isEmpty()) {
                    flags[0] = true;
                    String lower = trimmed.toLowerCase();
                    if (lower.contains("download all") || lower.contains("download season")
                            || lower.contains("cancel download") || lower.contains("delete all")) {
                        flags[2] = true;
                    }
                    if (lower.contains("next season") || lower.contains("previous season")) {
                        flags[3] = true;
                    }
                }
            }
            return;
        }
        if (v instanceof ImageView) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            int w = Math.max(v.getWidth(), lp != null && lp.width > 0 ? lp.width : 0);
            int h = Math.max(v.getHeight(), lp != null && lp.height > 0 ? lp.height : 0);
            if (w >= minThumbW || h >= minThumbH) {
                flags[1] = true;
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                inspectItemSignals(vg.getChildAt(i), minThumbW, minThumbH, flags);
            }
        }
    }

    public static void styleEpisodeItemView(final View itemView) {
        if (itemView == null) return;
        Context ctx = itemView.getContext();
        if (ctx == null) return;

        boolean glassOn = LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx);
        try {
            if (!glassOn || !LiquidGlassFeatures.isShowSeasonPickerGlass()) {
                int kindOff = classifyEpisodeItem(itemView);
                if (kindOff == KIND_EPISODE && itemView.getParent() instanceof ViewGroup) {
                    ViewGroup parentRv = (ViewGroup) itemView.getParent();
                    if (!Boolean.TRUE.equals(parentRv.getTag(TAG_IS_FEATURED_MUSIC))) {
                        if (LiquidGlassFeatures.isShowEpisodeDubSubBadges()) {
                            updateEpisodeDubSubIndicator(parentRv, itemView, resolveAdapterPosition(parentRv, itemView));
                        } else {
                            clearEpisodeDubSubIndicator(itemView);
                        }
                    }
                }
                return;
            }
            if (itemView instanceof TextView) {
                itemView.setTag(TAG_EPISODE_STYLED, 1);
                itemView.setTag(TAG_EPISODE_KIND, KIND_EMPTY);
                itemView.setBackgroundColor(Color.TRANSPARENT);
                ((TextView) itemView).setTextColor(0xFFC2C8D4);
                return;
            }

            int kind = classifyEpisodeItem(itemView);
            itemView.setTag(TAG_EPISODE_STYLED, 1);
            itemView.setTag(TAG_EPISODE_KIND, kind);

            if (kind != KIND_EPISODE) {
                clearEpisodeDubSubIndicator(itemView);
            }

            if (kind == KIND_EMPTY) {
                itemView.setBackgroundColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= 21) {
                    itemView.setClipToOutline(false);
                }
                clearInnerDarkBackgrounds(itemView, true);
                return;
            }

            if (kind == KIND_TOOLBAR) {
                // Keep Download All / Filter row open on the blurred backdrop instead of wrapping in a giant card
                itemView.setBackgroundColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= 21) {
                    itemView.setClipToOutline(false);
                }
                clearInnerDarkBackgrounds(itemView, true);

                int hMargin = LiquidGlassNavBarHelper.dp(ctx, 12f);
                int vMargin = LiquidGlassNavBarHelper.dp(ctx, 2f);
                applyMargins(itemView, hMargin, hMargin, vMargin, vMargin);
                itemView.setPadding(LiquidGlassNavBarHelper.dp(ctx, 2f), LiquidGlassNavBarHelper.dp(ctx, 2f),
                        LiquidGlassNavBarHelper.dp(ctx, 2f), LiquidGlassNavBarHelper.dp(ctx, 2f));
                styleToolbarRowControls(ctx, itemView);
                return;
            }

            if (kind == KIND_SEASON_NAV) {
                // Minimal, compact frosted glass pill(s) for Next Season / Previous Season (not a giant full-width box)
                itemView.setBackgroundColor(Color.TRANSPARENT);
                if (Build.VERSION.SDK_INT >= 21) {
                    itemView.setClipToOutline(false);
                }
                itemView.setMinimumHeight(0);
                clearInnerDarkBackgrounds(itemView, true);

                int hMargin = LiquidGlassNavBarHelper.dp(ctx, 12f);
                int vMargin = LiquidGlassNavBarHelper.dp(ctx, 8f);
                applyMargins(itemView, hMargin, hMargin, vMargin, vMargin);
                itemView.setPadding(0, LiquidGlassNavBarHelper.dp(ctx, 4f), 0, LiquidGlassNavBarHelper.dp(ctx, 8f));
                styleSeasonNavPills(ctx, itemView);
                return;
            }

            // Keep episode list clean and UNCHANGED without adding borders/cards — preserve layout, spacing, thumbnails, icons!
            itemView.setBackgroundColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 21) {
                itemView.setClipToOutline(false);
            }
            clearInnerDarkBackgrounds(itemView, true);
            styleEpisodeChildren(ctx, itemView);

            ViewGroup parentRv = (itemView.getParent() instanceof ViewGroup) ? (ViewGroup) itemView.getParent() : null;
            if (parentRv != null && !Boolean.TRUE.equals(parentRv.getTag(TAG_IS_FEATURED_MUSIC))) {
                updateEpisodeDubSubIndicator(parentRv, itemView, resolveAdapterPosition(parentRv, itemView));
            } else {
                // Pending position until attached to RecyclerView (handled on next pre-draw)
                itemView.setTag(TAG_EPISODE_POS, Integer.valueOf(-1));
                clearEpisodeDubSubIndicator(itemView);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Public overload allowing direct adapter binding (itemView, PlayableAssetUiModel).
     */
    public static void styleEpisodeItemView(final View itemView, final Object uiModel) {
        styleEpisodeItemView(itemView);
        if (itemView != null && uiModel != null) {
            try {
                if (classifyEpisodeItem(itemView) == KIND_EPISODE) {
                    applyEpisodeDubSubIndicatorFromModel(itemView, uiModel);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void applyMargins(View v, int left, int right, int top, int bottom) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            if (lp.leftMargin != left || lp.rightMargin != right || lp.topMargin != top || lp.bottomMargin != bottom) {
                lp.leftMargin = left;
                lp.rightMargin = right;
                lp.topMargin = top;
                lp.bottomMargin = bottom;
                v.setLayoutParams(lp);
            }
        }
    }

    private static void clearInnerDarkBackgrounds(View root, boolean skipRoot) {
        if (root == null) return;
        if (!skipRoot && !TAG_SEASON_PILL.equals(root.getTag())) {
            String cls = root.getClass().getName();
            if (cls.contains("CardView")) {
                try {
                    root.getClass().getMethod("setCardBackgroundColor", int.class).invoke(root, Color.TRANSPARENT);
                    root.getClass().getMethod("setCardElevation", float.class).invoke(root, 0f);
                } catch (Throwable ignored) {}
            }
            if (!(root instanceof ImageView) && !(root instanceof ProgressBar) && !(root instanceof android.widget.Button)) {
                Drawable bg = root.getBackground();
                if (isDarkOpaqueDrawable(bg)) {
                    root.setBackgroundColor(Color.TRANSPARENT);
                } else if (root instanceof ViewGroup && bg != null && !(root instanceof TextView)) {
                    // For non-clickable inner containers, clear opaque StateList/Layer/Ripple dark fills
                    if (bg instanceof RippleDrawable) {
                        RippleDrawable rd = (RippleDrawable) bg;
                        if (rd.getNumberOfLayers() > 0 && isDarkOpaqueDrawable(rd.getDrawable(0))) {
                            root.setBackgroundColor(Color.TRANSPARENT);
                        }
                    } else if (bg instanceof LayerDrawable) {
                        LayerDrawable ld = (LayerDrawable) bg;
                        if (ld.getNumberOfLayers() > 0 && isDarkOpaqueDrawable(ld.getDrawable(0))) {
                            root.setBackgroundColor(Color.TRANSPARENT);
                        }
                    } else {
                        String bgCls = bg.getClass().getName();
                        if (bgCls.contains("StateListDrawable") || bgCls.contains("MaterialShapeDrawable")) {
                            root.setBackgroundColor(Color.TRANSPARENT);
                        }
                    }
                }
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearInnerDarkBackgrounds(vg.getChildAt(i), false);
            }
        }
    }

    private static boolean isDarkOpaqueDrawable(Drawable d) {
        if (d instanceof ColorDrawable) {
            int col = ((ColorDrawable) d).getColor();
            int alpha = (col >>> 24) & 0xFF;
            int r = (col >>> 16) & 0xFF;
            int g = (col >>> 8) & 0xFF;
            int b = col & 0xFF;
            return alpha > 0 && r < 0x38 && g < 0x38 && b < 0x3C;
        }
        return false;
    }

    private static void styleToolbarRowControls(Context ctx, View root) {
        if (!(root instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) root;
        vg.setClipChildren(false);
        vg.setClipToPadding(false);

        // Exact hooks for AssetsToolsLayout (lr0/d): private getSortButton() & getBulkDownloadButton()
        Object sortObj = invokeAnyZeroArg(vg, "getSortButton");
        Object bulkObj = invokeAnyZeroArg(vg, "getBulkDownloadButton");
        boolean gotSort = false;
        boolean gotBulk = false;
        if (sortObj instanceof View) {
            View sb = (View) sortObj;
            if (Build.VERSION.SDK_INT >= 21) sb.setClipToOutline(false);
            applyCompactGlassCircle(ctx, sb, 38f);
            gotSort = true;
        }
        if (bulkObj instanceof ViewGroup) {
            styleBulkDownloadButton(ctx, (ViewGroup) bulkObj);
            gotBulk = true;
        }
        if (gotSort && gotBulk) {
            vg.setTag(TAG_BULK_STYLED, 1);
            return;
        }

        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;

            if (c.getClass().getName().contains("BulkDownloadButton") && c instanceof ViewGroup) {
                styleBulkDownloadButton(ctx, (ViewGroup) c);
                gotBulk = true;
                continue;
            }
            // Filter (≡) or separate Download arrow (↓) -> separate circular copper-glow button
            if (!gotSort && (c instanceof ImageButton || (c instanceof ImageView && !containsAnyText(c)))) {
                if (Build.VERSION.SDK_INT >= 21) c.setClipToOutline(false);
                applyCompactGlassCircle(ctx, c, 38f);
                continue;
            }
            // "Download All" text -> separate stadium copper-glow pill capsule
            if (c instanceof TextView) {
                CharSequence txt = ((TextView) c).getText();
                if (txt != null && txt.toString().toLowerCase().contains("download")) {
                    if (Build.VERSION.SDK_INT >= 21) c.setClipToOutline(false);
                    float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
                    c.setBackground(wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r));
                    c.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 36f));
                    c.setPadding(LiquidGlassNavBarHelper.dp(ctx, 16f), LiquidGlassNavBarHelper.dp(ctx, 7f),
                            LiquidGlassNavBarHelper.dp(ctx, 16f), LiquidGlassNavBarHelper.dp(ctx, 7f));
                    gotBulk = true;
                    continue;
                }
            }
            if (c instanceof ViewGroup) {
                styleToolbarRowControls(ctx, c);
            }
        }
        if (gotBulk) {
            vg.setTag(TAG_BULK_STYLED, 1);
        }
    }

    private static boolean hasStyledBulkPill(View root) {
        if (root == null) return false;
        if (root.getClass().getName().contains("BulkDownloadButton")) {
            return Integer.valueOf(1).equals(root.getTag(TAG_BULK_STYLED))
                    && (root.getBackground() instanceof RippleDrawable || root.getBackground() instanceof CopperGlowDrawable);
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasStyledBulkPill(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static void styleBulkDownloadButton(Context ctx, ViewGroup bulk) {
        bulk.setClipChildren(false);
        bulk.setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) bulk.setClipToOutline(false);
        clearInnerDarkBackgrounds(bulk, true);

        // Style the entire BulkDownloadButton ("Download All" + download icon) as ONE cohesive
        // curved orange-rimmed Liquid Glass stadium pill matching the circular Sort button.
        float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
        if (!(bulk.getBackground() instanceof RippleDrawable) && !(bulk.getBackground() instanceof CopperGlowDrawable)) {
            bulk.setBackground(wrapWithRipple(new CopperGlowDrawable(ctx, r, false), r));
        }
        if (bulk instanceof android.widget.LinearLayout) {
            ((android.widget.LinearLayout) bulk).setGravity(android.view.Gravity.CENTER_VERTICAL);
        }
        bulk.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 38f));
        bulk.setPadding(
                LiquidGlassNavBarHelper.dp(ctx, 16f),
                LiquidGlassNavBarHelper.dp(ctx, 7f),
                LiquidGlassNavBarHelper.dp(ctx, 12f),
                LiquidGlassNavBarHelper.dp(ctx, 7f)
        );

        // Clear any leftover flat backgrounds on inner text/icon views so the curved glass pill shines cleanly
        TextView dlText = findFirstTextView(bulk);
        if (dlText != null) {
            dlText.setBackgroundColor(Color.TRANSPARENT);
            dlText.setTextColor(0xFFF5F7FA);
            dlText.setSingleLine(true);
            dlText.setGravity(android.view.Gravity.CENTER_VERTICAL);
            ViewGroup.LayoutParams tlp = dlText.getLayoutParams();
            if (tlp instanceof ViewGroup.MarginLayoutParams) {
                int gap = LiquidGlassNavBarHelper.dp(ctx, 6f);
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) tlp;
                if (mlp.rightMargin < gap) {
                    mlp.rightMargin = gap;
                    dlText.setLayoutParams(mlp);
                }
            }
        }
        Object dlBtnObj = invokeAnyZeroArg(bulk, "getDownloadButton");
        if (dlBtnObj instanceof View) {
            View dlBtn = (View) dlBtnObj;
            dlBtn.setBackgroundColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 21) dlBtn.setClipToOutline(false);
        }
        bulk.setTag(TAG_BULK_STYLED, 1);
    }

    private static TextView findFirstTextView(View root) {
        if (root instanceof TextView) return (TextView) root;
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findFirstTextView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void styleEpisodeChildren(final Context ctx, View root) {
        if (root instanceof ProgressBar) {
            ProgressBar pb = (ProgressBar) root;
            if (Build.VERSION.SDK_INT >= 21) {
                pb.setProgressTintList(ColorStateList.valueOf(BRAND_ORANGE));
                pb.setProgressBackgroundTintList(ColorStateList.valueOf(0x38FFFFFF));
            }
            return;
        }
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            CharSequence txt = tv.getText();
            if (txt != null) {
                String lower = txt.toString().trim().toLowerCase();
                if (lower.contains("next season") || lower.contains("previous season")) {
                    tv.setTextColor(0xFFF5F7FA);
                }
            }
            return;
        }
        if (root instanceof ImageView) {
            ImageView iv = (ImageView) root;
            int w = Math.max(iv.getWidth(), iv.getLayoutParams() != null ? iv.getLayoutParams().width : 0);
            int h = Math.max(iv.getHeight(), iv.getLayoutParams() != null ? iv.getLayoutParams().height : 0);
            if (w >= LiquidGlassNavBarHelper.dp(ctx, 52f) || h >= LiquidGlassNavBarHelper.dp(ctx, 42f)) {
                setRoundedOutline(iv, 12f);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleEpisodeChildren(ctx, vg.getChildAt(i));
            }
        }
    }

    private static void applyShowPageTheme(final Activity activity, ViewGroup contentGroup, final ShowPageBackdropView backdrop) {
        // 1. Clear ALL opaque dark backgrounds on layout containers so ambient blurred poster renders everywhere
        if (LiquidGlassFeatures.isShowAmbientBackdrop()) {
            clearShowOpaqueBackgrounds(contentGroup);
        }

        // 1b. Keep original HeroImage visible so ONLY ONE clean, properly framed hero poster renders at top
        Object heroObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "xg");
        if (heroObj instanceof View) {
            View hero = (View) heroObj;
            hero.setVisibility(View.VISIBLE);
            hero.setAlpha(1f);
        }

        // 2. Wire AppBarLayout scroll -> progressive blur + parallax + scrolled toolbar scrim (prevents status bar clash)
        if (backdrop != null && LiquidGlassFeatures.isShowAmbientBackdrop()) {
            Object appBarObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "sg");
            if (appBarObj instanceof ViewGroup) {
                ViewGroup appBar = (ViewGroup) appBarObj;
                wireAppBarScroll(activity, appBar, contentGroup, backdrop);
                appBar.setBackgroundColor(Color.TRANSPARENT);
            }
        }

        // 3. Soften ShowSummaryLayout gradient + add frosted glass circles under My List / Share / Manga
        if (LiquidGlassFeatures.isShowHeaderGlass()) {
            Object summaryObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "Cg");
            if (summaryObj instanceof ViewGroup) {
                styleShowSummary(activity, (ViewGroup) summaryObj);
            }
        }

        // 4. Season Picker Fragment ("Season 1 Part 1") -> extract Fragment.getView() & style as separate capsule + overflow (⋮) circle!
        Object seasonObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "Bg");
        if (LiquidGlassFeatures.isShowSeasonPickerGlass()) {
            if (seasonObj instanceof View) {
                styleSeasonPickerView((View) seasonObj);
            } else if (seasonObj != null) {
                Object fragView = LiquidGlassNavBarHelper.invokeZeroArg(seasonObj, "getView");
                if (fragView instanceof View) {
                    styleSeasonPickerView((View) fragView);
                }
            }
        }
        // Separate Season row OverflowButton (⋮) beside Season Picker (works even if R8 renamed getter)
        if (LiquidGlassFeatures.isShowHeaderGlass()) {
            View ovView = null;
            Object ovBtn = invokeAnyZeroArg(activity, "getOverflowButton");
            if (ovBtn instanceof View) {
                ovView = (View) ovBtn;
            }
            if (ovView == null && seasonObj != null) {
                View sv = (seasonObj instanceof View) ? (View) seasonObj : (View) LiquidGlassNavBarHelper.invokeZeroArg(seasonObj, "getView");
                if (sv != null && sv.getParent() instanceof ViewGroup) {
                    ViewGroup sp = (ViewGroup) sv.getParent();
                    for (int depth = 0; depth < 3 && sp != null && ovView == null; depth++) {
                        if (sp.getClass().getName().contains("CoordinatorLayout")) break;
                        List<View> ovs = new ArrayList<View>();
                        collectByClassName(sp, "OverflowButton", ovs);
                        if (!ovs.isEmpty()) {
                            ovView = ovs.get(0);
                        } else if (sp.getParent() instanceof ViewGroup) {
                            sp = (ViewGroup) sp.getParent();
                        } else {
                            break;
                        }
                    }
                }
            }
            if (ovView != null) {
                if (Build.VERSION.SDK_INT >= 21) ovView.setClipToOutline(false);
                applyCompactGlassCircle(activity, ovView, 38f);
            }

            // 5. Episodes & Featured Music & More Like This Tabs
            Object tabsObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "getContentTabs");
            if (tabsObj instanceof ViewGroup) {
                styleContentTabs(activity, (ViewGroup) tabsObj);
            }
            Object tabsContainerObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "getContentTabsContainer");
            if (tabsContainerObj instanceof View) {
                ((View) tabsContainerObj).setBackgroundColor(Color.TRANSPARENT);
            }
        }

        // 6. SyncedToolbarLayout (Download All / Filter toolbar)
        if (LiquidGlassFeatures.isShowSeasonPickerGlass()) {
            Object syncedObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "getSyncedToolbar");
            if (syncedObj instanceof ViewGroup) {
                styleSyncedToolbar(activity, (ViewGroup) syncedObj);
            }
        }

        // 7. AssetsRecyclerView (Episodes list)
        if (LiquidGlassFeatures.isShowSeasonPickerGlass() || LiquidGlassFeatures.isShowEpisodeDubSubBadges()) {
            Object rvObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "tg");
            if (rvObj instanceof ViewGroup) {
                wireEpisodesRecyclerView(activity, (ViewGroup) rvObj, backdrop);
            }
        }

        // 8. FeaturedMusicLayout (RecyclerView) & SimilarShowsLayout (More Like This)
        if (LiquidGlassFeatures.isShowFeaturedMusicGlass()) {
            Object musicObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "wg");
            if (musicObj instanceof ViewGroup) {
                ((ViewGroup) musicObj).setBackgroundColor(Color.TRANSPARENT);
                List<View> musicRvs = new ArrayList<View>();
                collectByClassName((ViewGroup) musicObj, "RecyclerView", musicRvs);
                for (View mrv : musicRvs) {
                    attachToFeaturedMusicRecycler(mrv);
                }
            }
        }
        if (LiquidGlassFeatures.isShowAmbientBackdrop()) {
            Object similarObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "Dg");
            if (similarObj instanceof ViewGroup) {
                ((ViewGroup) similarObj).setBackgroundColor(Color.TRANSPARENT);
            }
        }

        // 9. Sticky Bottom Playback CTA (Rewatch / Start Watching + My List bookmark circle) & 10. Top Navigation Buttons
        if (LiquidGlassFeatures.isShowHeaderGlass()) {
            Object ctaObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "vg");
            if (ctaObj instanceof ViewGroup) {
                styleStickyBottomCta(activity, (ViewGroup) ctaObj);
            }
            styleTopBarGlassButtons(activity, contentGroup, 0f);
        }
    }

    private static void clearShowOpaqueBackgrounds(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c instanceof ShowPageBackdropView) continue;
            if (TAG_SEASON_PILL.equals(c.getTag())) continue;
            if (Integer.valueOf(1).equals(c.getTag(TAG_EPISODE_STYLED))) continue;

            String cls = c.getClass().getName();
            if (cls.contains("ShowPageCtaLayout") || cls.contains("PlayableAssetItemView")) continue;

            // Clear opaque ColorDrawable backgrounds on generic containers & summary backdrop Views
            Drawable bg = c.getBackground();
            if (c instanceof ViewGroup && !cls.contains("Toolbar") && !cls.contains("Button")) {
                if (bg instanceof ColorDrawable || cls.contains("CoordinatorLayout")
                        || cls.contains("AppBarLayout") || cls.contains("CollapsingToolbarLayout")
                        || cls.contains("AssetsRecyclerView") || cls.contains("ShowSummaryLayout")) {
                    c.setBackgroundColor(Color.TRANSPARENT);
                }
                clearShowOpaqueBackgrounds((ViewGroup) c);
            } else if (!(c instanceof ImageView) && !(c instanceof android.widget.Button) && bg instanceof ColorDrawable) {
                int col = ((ColorDrawable) bg).getColor();
                if ((col & 0xFF000000) != 0 && (col & 0x00FFFFFF) < 0x00242424) {
                    c.setBackgroundColor(Color.TRANSPARENT);
                }
            }
        }
    }

    private static void wireAppBarScroll(final Activity activity, final ViewGroup appBar, final ViewGroup contentGroup, final ShowPageBackdropView backdrop) {
        if (Integer.valueOf(1).equals(appBar.getTag(TAG_WIRED))) return;
        appBar.setTag(TAG_WIRED, 1);

        try {
            Class<?> listenerCls = Class.forName("com.google.android.material.appbar.AppBarLayout$OnOffsetChangedListener");
            Object proxy = Proxy.newProxyInstance(
                    listenerCls.getClassLoader(),
                    new Class<?>[] { listenerCls },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args) {
                            if ("onOffsetChanged".equals(method.getName()) && args != null && args.length >= 2) {
                                int offset = ((Integer) args[1]).intValue();
                                int totalRange = Math.max(1, getTotalScrollRange(appBar));
                                float progress = Math.min(1f, Math.max(0f, Math.abs(offset) / (float) totalRange));
                                backdrop.setAppBarScroll(progress);
                                updateHeroBlurOnScroll(activity, backdrop);
                                styleTopBarGlassButtons(activity, contentGroup, progress);
                            }
                            return null;
                        }
                    }
            );
            Method addMethod = appBar.getClass().getMethod("addOnOffsetChangedListener", listenerCls);
            addMethod.invoke(appBar, proxy);
        } catch (Throwable ignored) {}
    }

    private static int getTotalScrollRange(View appBar) {
        Object res = LiquidGlassNavBarHelper.invokeZeroArg(appBar, "getTotalScrollRange");
        if (res instanceof Integer && ((Integer) res).intValue() > 0) {
            return ((Integer) res).intValue();
        }
        return Math.max(400, appBar.getHeight());
    }

    private static void wireEpisodesRecyclerView(final Activity activity, final ViewGroup rv, final ShowPageBackdropView backdrop) {
        if (LiquidGlassFeatures.isShowAmbientBackdrop() || LiquidGlassFeatures.isShowSeasonPickerGlass()) {
            rv.setBackgroundColor(Color.TRANSPARENT);
            rv.setClipToPadding(false);

            int bottomPad = LiquidGlassNavBarHelper.dp(activity, 92f);
            if (rv.getPaddingBottom() < bottomPad) {
                rv.setPadding(rv.getPaddingLeft(), rv.getPaddingTop(), rv.getPaddingRight(), bottomPad);
            }
        }

        if (!Integer.valueOf(1).equals(rv.getTag(TAG_WIRED))) {
            rv.setTag(TAG_WIRED, 1);
            rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)
                            || LiquidGlassFeatures.isShowEpisodeDubSubBadges()) {
                        styleEpisodeItemView(child);
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {}
            });

            if (backdrop != null) {
                rv.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
                    @Override
                    public void onScrollChanged() {
                        int scrollY = rv.getChildCount() == 0 ? 0 : Math.max(0, -rv.getChildAt(0).getTop());
                        backdrop.setListScrollPx(scrollY);
                        updateHeroBlurOnScroll(activity, backdrop);
                    }
                });
            }

            rv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return true;
                    reconcileRecyclerChildren(rv);
                    return true;
                }
            });
        }

        for (int i = 0; i < rv.getChildCount(); i++) {
            styleEpisodeItemView(rv.getChildAt(i));
        }
    }

    private static void styleShowSummary(Context ctx, final ViewGroup summary) {
        summary.setBackgroundColor(Color.TRANSPARENT);
        Object summaryContentObj = LiquidGlassNavBarHelper.invokeZeroArg(summary, "getShowSummaryContent");
        if (summaryContentObj instanceof View) {
            View sc = (View) summaryContentObj;
            sc.setBackgroundColor(Color.TRANSPARENT);
            if (sc instanceof ViewGroup) {
                clearShowOpaqueBackgrounds((ViewGroup) sc);
            }
        }
        clearShowOpaqueBackgrounds(summary);

        Object gradObj = LiquidGlassNavBarHelper.invokeZeroArg(summary, "getGradient");
        if (gradObj instanceof View) {
            GradientDrawable softFade = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[] { 0x00000000, 0x55000000, 0xCC000000 }
            );
            ((View) gradObj).setBackground(softFade);
        }

        Object moreBtnObj = LiquidGlassNavBarHelper.invokeZeroArg(summary, "getCtaButton");
        if (moreBtnObj instanceof TextView) {
            ((TextView) moreBtnObj).setTextColor(BRAND_ORANGE);
        }

        Object descObj = LiquidGlassNavBarHelper.invokeZeroArg(summary, "getDescription");
        if (descObj instanceof TextView) {
            TextView tv = (TextView) descObj;
            tv.setBackgroundColor(Color.TRANSPARENT);
            tv.setTextColor(0xFFEAECEF);
            tv.setLineSpacing(LiquidGlassNavBarHelper.dpf(ctx, 2f), 1.08f);
        }

        // Frosted glass circles around My List / Share / Manga are rendered directly in ShowCtaKt Compose
        // so count & alignment match exact visible buttons on every show.
        Object ctaContainerObj = LiquidGlassNavBarHelper.invokeZeroArg(summary, "getCtaContainer");
        if (ctaContainerObj instanceof View) {
            ((View) ctaContainerObj).setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private static void styleContentTabs(Context ctx, ViewGroup tabs) {
        tabs.setBackgroundColor(Color.TRANSPARENT);
        try {
            Method setIndicatorColor = tabs.getClass().getMethod("setSelectedTabIndicatorColor", int.class);
            setIndicatorColor.invoke(tabs, BRAND_ORANGE);
        } catch (Throwable ignored) {}
    }

    private static void styleSyncedToolbar(Context ctx, ViewGroup toolbar) {
        toolbar.setBackgroundColor(Color.TRANSPARENT);
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View c = toolbar.getChildAt(i);
            if (c instanceof ViewGroup || c instanceof TextView) {
                CharSequence txt = (c instanceof TextView) ? ((TextView) c).getText() : null;
                if (txt != null && txt.toString().toLowerCase().contains("download")) {
                    GradientDrawable pill = new GradientDrawable();
                    pill.setShape(GradientDrawable.RECTANGLE);
                    pill.setCornerRadius(LiquidGlassNavBarHelper.dpf(ctx, 20f));
                    pill.setColor(0x7814161C);
                    pill.setStroke(LiquidGlassNavBarHelper.dp(ctx, 1f), 0x38FFFFFF);
                    c.setBackground(pill);
                }
            }
        }
    }

    private static void styleStickyBottomCta(final Context ctx, ViewGroup ctaLayout) {
        ctaLayout.setBackgroundColor(Color.TRANSPARENT);
        ctaLayout.setClipChildren(false);
        ctaLayout.setClipToPadding(false);

        Object ctaBtnObj = LiquidGlassNavBarHelper.invokeZeroArg(ctaLayout, "getCtaText");
        if (ctaBtnObj instanceof View) {
            View btn = (View) ctaBtnObj;
            float pillR = LiquidGlassNavBarHelper.dpf(ctx, 26f);
            GradientDrawable orangePill = new GradientDrawable();
            orangePill.setShape(GradientDrawable.RECTANGLE);
            orangePill.setCornerRadius(pillR);
            orangePill.setColor(BRAND_ORANGE);
            btn.setBackground(orangePill);
            if (Build.VERSION.SDK_INT >= 21) {
                btn.setBackgroundTintList(ColorStateList.valueOf(BRAND_ORANGE));
            }
            if (btn instanceof TextView) {
                ((TextView) btn).setTextColor(0xFF080808);
            }
        }

        // Style bookmark icon button next to primary CTA as separate copper-glow circular glass button
        for (int i = 0; i < ctaLayout.getChildCount(); i++) {
            View child = ctaLayout.getChildAt(i);
            if (child instanceof ImageButton || (child instanceof ImageView && child != ctaBtnObj)) {
                if (Build.VERSION.SDK_INT >= 21) child.setClipToOutline(false);
                applyCompactGlassCircle(ctx, child, 42f);
            }
        }
    }

    private static void styleSeasonNavPills(Context ctx, View root) {
        List<TextView> visibleBtns = new ArrayList<TextView>();
        collectVisibleSeasonTextViews(root, visibleBtns);
        if (visibleBtns.isEmpty()) return;

        boolean single = (visibleBtns.size() == 1);
        for (TextView tv : visibleBtns) {
            tv.setSingleLine(true);
            tv.setMaxLines(1);
            tv.setEllipsize(null);
            tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setTextColor(0xFFF2F4F8);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setCompoundDrawablePadding(LiquidGlassNavBarHelper.dp(ctx, 6f));
            tv.setMinHeight(0);
            tv.setMinimumHeight(0);
            tv.setMinWidth(0);
            tv.setMinimumWidth(0);
            tv.setPadding(
                    LiquidGlassNavBarHelper.dp(ctx, 18f),
                    LiquidGlassNavBarHelper.dp(ctx, 9f),
                    LiquidGlassNavBarHelper.dp(ctx, 14f),
                    LiquidGlassNavBarHelper.dp(ctx, 9f)
            );
            tv.setBackground(createShowGlassCard(ctx, 24f, 0x5C1A1F2B, 0x6C121620, 0x30FFFFFF));
            if (Build.VERSION.SDK_INT >= 21) tv.setClipToOutline(false);

            ViewGroup.LayoutParams raw = tv.getLayoutParams();
            if (raw != null) {
                boolean changed = false;
                if (raw.width != ViewGroup.LayoutParams.WRAP_CONTENT) {
                    raw.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    changed = true;
                }
                if (raw.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                    raw.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    changed = true;
                }
                if (single && raw instanceof FrameLayout.LayoutParams) {
                    ((FrameLayout.LayoutParams) raw).gravity = android.view.Gravity.CENTER;
                    changed = true;
                } else if (single && raw instanceof android.widget.LinearLayout.LayoutParams) {
                    ((android.widget.LinearLayout.LayoutParams) raw).gravity = android.view.Gravity.CENTER;
                    changed = true;
                } else if (single && raw instanceof android.widget.RelativeLayout.LayoutParams) {
                    ((android.widget.RelativeLayout.LayoutParams) raw).addRule(android.widget.RelativeLayout.CENTER_IN_PARENT);
                    changed = true;
                }
                if (changed) {
                    tv.setLayoutParams(raw);
                }
            }
            // If parent inside rr0/d is a LinearLayout or FrameLayout with fixed height, relax it
            if (tv.getParent() instanceof ViewGroup) {
                ViewGroup p = (ViewGroup) tv.getParent();
                p.setBackgroundColor(Color.TRANSPARENT);
                p.setMinimumHeight(0);
                if (single && p instanceof android.widget.LinearLayout) {
                    ((android.widget.LinearLayout) p).setGravity(android.view.Gravity.CENTER);
                }
                ViewGroup.LayoutParams plp = p.getLayoutParams();
                if (plp != null && plp.height > 0) {
                    plp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    p.setLayoutParams(plp);
                }
            }
        }
        // Collapse outer height to WRAP_CONTENT so no empty space remains around the pill
        ViewGroup.LayoutParams rlp = root.getLayoutParams();
        if (rlp != null && rlp.height > 0) {
            rlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            root.setLayoutParams(rlp);
        }
    }

    private static void collectVisibleSeasonTextViews(View root, List<TextView> out) {
        if (root == null || root.getVisibility() != View.VISIBLE) return;
        if (root instanceof TextView) {
            CharSequence cs = ((TextView) root).getText();
            if (cs != null && cs.toString().trim().length() > 0) {
                out.add((TextView) root);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleSeasonTextViews(vg.getChildAt(i), out);
            }
        }
    }

    private static void styleTopBarGlassButtons(Context ctx, ViewGroup root, float collapseProgress) {
        List<View> toolbars = new ArrayList<View>();
        collectByClassName(root, "Toolbar", toolbars);
        // Solid pure AMOLED black behind toolbar once scrolled so episode rows stay clean underneath
        int scrimAlpha = Math.round(Math.max(0f, Math.min(1f, (collapseProgress - 0.14f) / 0.48f)) * 255f);
        int tbColor = Color.argb(scrimAlpha, 0, 0, 0);
        for (View tb : toolbars) {
            tb.setBackgroundColor(tbColor);
            if (tb instanceof ViewGroup) {
                ViewGroup tbVg = (ViewGroup) tb;
                tbVg.setClipChildren(false);
                tbVg.setClipToPadding(false);
                styleToolbarIconsRecursive(ctx, tbVg);
                styleToolbarTitleCapsule(ctx, tbVg, collapseProgress);
            }
        }
    }

    private static void styleToolbarTitleCapsule(Context ctx, ViewGroup toolbar, float collapseProgress) {
        float capsuleAlpha = Math.max(0f, Math.min(1f, (collapseProgress - 0.30f) / 0.30f));
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View c = toolbar.getChildAt(i);
            if (!(c instanceof TextView)) continue;
            TextView tv = (TextView) c;
            CharSequence txt = tv.getText();
            boolean hasTitle = txt != null && txt.toString().trim().length() > 0;
            if (!hasTitle || capsuleAlpha <= 0.02f) {
                if (Integer.valueOf(1).equals(tv.getTag(TAG_TITLE_CAPSULE))) {
                    tv.setBackgroundColor(Color.TRANSPARENT);
                    tv.setTag(TAG_TITLE_CAPSULE, 0);
                }
                continue;
            }
            if (!Integer.valueOf(1).equals(tv.getTag(TAG_TITLE_CAPSULE))) {
                tv.setTag(TAG_TITLE_CAPSULE, 1);
                if (Build.VERSION.SDK_INT >= 21) tv.setClipToOutline(false);
                float r = LiquidGlassNavBarHelper.dpf(ctx, 24f);
                tv.setBackground(new CopperGlowDrawable(ctx, r, false));
                tv.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 36f));
                tv.setGravity(android.view.Gravity.CENTER_VERTICAL);
                tv.setPadding(
                        LiquidGlassNavBarHelper.dp(ctx, 16f),
                        LiquidGlassNavBarHelper.dp(ctx, 6f),
                        LiquidGlassNavBarHelper.dp(ctx, 16f),
                        LiquidGlassNavBarHelper.dp(ctx, 6f)
                );
                tv.setTextColor(0xFFF5F7FA);
                tv.setSingleLine(true);
                tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                ViewGroup.LayoutParams raw = tv.getLayoutParams();
                if (raw instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                    lp.leftMargin = LiquidGlassNavBarHelper.dp(ctx, 6f);
                    lp.rightMargin = LiquidGlassNavBarHelper.dp(ctx, 8f);
                    tv.setLayoutParams(lp);
                }
            }
            Drawable bg = tv.getBackground();
            if (bg instanceof CopperGlowDrawable) {
                bg.setAlpha(Math.round(capsuleAlpha * 255f));
            }
        }
    }

    private static void styleToolbarIconsRecursive(Context ctx, ViewGroup vg) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;

            String cls = c.getClass().getName();
            if (cls.contains("ActionMenuView")) {
                ((ViewGroup) c).setClipChildren(false);
                ((ViewGroup) c).setClipToPadding(false);
                styleToolbarIconsRecursive(ctx, (ViewGroup) c);
                continue;
            }
            boolean isActionIcon = (c instanceof ImageButton)
                    || cls.contains("MediaRouteButton")
                    || cls.contains("OverflowMenuButton")
                    || cls.contains("ActionMenuItemView")
                    || (c instanceof ImageView && c.isClickable());

            if (isActionIcon) {
                applyCompactGlassCircle(ctx, c, 36f);
                continue;
            }
            if (c instanceof ViewGroup && !cls.contains("Toolbar")) {
                // Handle menu wrapper views containing a MediaRouteButton / ImageView (e.g., Cast action view)
                ViewGroup sub = (ViewGroup) c;
                boolean hasMediaRoute = false;
                for (int j = 0; j < sub.getChildCount(); j++) {
                    String sCls = sub.getChildAt(j).getClass().getName();
                    if (sCls.contains("MediaRouteButton")) {
                        hasMediaRoute = true;
                        break;
                    }
                }
                if (hasMediaRoute) {
                    applyCompactGlassCircle(ctx, sub, 36f);
                } else {
                    styleToolbarIconsRecursive(ctx, sub);
                }
            }
        }
    }

    private static void updateHeroBlurOnScroll(Activity activity, ShowPageBackdropView backdrop) {
        if (activity == null || backdrop == null) return;
        try {
            Object heroObj = LiquidGlassNavBarHelper.invokeZeroArg(activity, "xg");
            if (!(heroObj instanceof View)) return;
            View hero = (View) heroObj;

            // Fade hero smoothly into pure AMOLED black (#000000) as the AppBar collapses into the episode screen
            float p = backdrop.getAppBarProgress();
            float fadeAlpha = Math.max(0f, 1f - p * 1.25f);
            hero.setAlpha(fadeAlpha);
            if (Build.VERSION.SDK_INT >= 31) {
                float blurRadius = Math.max(0f, p) * 18f;
                if (blurRadius < 0.6f || fadeAlpha <= 0.01f) {
                    hero.setRenderEffect(null);
                } else {
                    hero.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void applyCompactGlassCircle(final Context ctx, final View v, final float targetSizeDp) {
        final int targetPx = LiquidGlassNavBarHelper.dp(ctx, targetSizeDp);
        int w = v.getWidth();
        int h = v.getHeight();
        if (w <= 0 && v.getLayoutParams() != null && v.getLayoutParams().width > 0) {
            w = v.getLayoutParams().width;
        }
        if (h <= 0 && v.getLayoutParams() != null && v.getLayoutParams().height > 0) {
            h = v.getLayoutParams().height;
        }

        // Compute true visual center from asymmetric Toolbar / ActionMenuView padding so X, Cast & overflow dots stay dead-center
        int padL = v.getPaddingLeft();
        int padR = v.getPaddingRight();
        int padT = v.getPaddingTop();
        int padB = v.getPaddingBottom();

        int edgePad = LiquidGlassNavBarHelper.dp(ctx, 2.5f);
        int maxR = (w > 0 && h > 0)
                ? Math.max(LiquidGlassNavBarHelper.dp(ctx, 12f), Math.min(targetPx, Math.min(w, h) - edgePad * 2) / 2)
                : targetPx / 2;
        int circleSize = maxR * 2;

        int inL, inR, inT, inB;
        if (w > 0 && h > 0) {
            int cx = padL + Math.max(0, w - padL - padR) / 2;
            int cy = padT + Math.max(0, h - padT - padB) / 2;
            cx = Math.max(maxR + edgePad, Math.min(w - maxR - edgePad, cx));
            cy = Math.max(maxR + edgePad, Math.min(h - maxR - edgePad, cy));
            inL = Math.max(edgePad, cx - maxR);
            inR = Math.max(edgePad, w - (cx + maxR));
            inT = Math.max(edgePad, cy - maxR);
            inB = Math.max(edgePad, h - (cy + maxR));
        } else {
            inL = inR = inT = inB = LiquidGlassNavBarHelper.dp(ctx, 4f);
        }

        String sig = inL + "," + inT + "," + inR + "," + inB + ":" + circleSize;
        if (sig.equals(v.getTag(TAG_GLASS_CIRCLE)) && v.getBackground() instanceof InsetDrawable) return;
        v.setTag(TAG_GLASS_CIRCLE, sig);
        if (Build.VERSION.SDK_INT >= 21) v.setClipToOutline(false);

        CopperGlowDrawable circle = new CopperGlowDrawable(ctx, circleSize * 0.5f, true);
        InsetDrawable centered = new InsetDrawable(circle, inL, inT, inR, inB);
        v.setBackground(centered);

        // Recompute exact padding-centered insets once laid out so every toolbar circle stays perfectly round & centered
        if (v.getWidth() <= 0 || v.getHeight() <= 0) {
            v.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View view, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    int nw = r - l;
                    int nh = b - t;
                    if (nw > 0 && nh > 0) {
                        view.removeOnLayoutChangeListener(this);
                        applyCompactGlassCircle(ctx, view, targetSizeDp);
                    }
                }
            });
        }
    }

    private static void collectByClassName(ViewGroup root, String token, List<View> out) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c.getClass().getName().contains(token)) {
                out.add(c);
            }
            if (c instanceof ViewGroup) {
                collectByClassName((ViewGroup) c, token, out);
            }
        }
    }

    private static ShowPageBackdropView findBackdrop(ViewGroup contentGroup) {
        View v = contentGroup.findViewWithTag(TAG_BACKDROP);
        return (v instanceof ShowPageBackdropView) ? (ShowPageBackdropView) v : null;
    }

    private static void tryResolvePosterFromViewModel(final Activity activity, final ShowPageBackdropView backdrop) {
        try {
            Object presenter = LiquidGlassNavBarHelper.invokeZeroArg(activity, "zg");
            if (presenter == null) return;
            Object showVm = LiquidGlassNavBarHelper.invokeZeroArg(presenter, "e");
            if (showVm == null) return;
            Object liveData = LiquidGlassNavBarHelper.invokeZeroArg(showVm, "j");
            if (liveData == null) return;
            Object stateObj = LiquidGlassNavBarHelper.invokeZeroArg(liveData, "d");
            if (stateObj == null) return;
            Object loadedState = LiquidGlassNavBarHelper.invokeZeroArg(stateObj, "b");
            if (loadedState == null) return;
            Object container = LiquidGlassNavBarHelper.getFieldValue(loadedState, "a");
            String url = extractPosterUrl(container);
            if (url != null) {
                backdrop.loadPosterUrl(activity, url);
            }
        } catch (Throwable ignored) {}
    }

    private static String extractPosterUrl(Object contentContainer) {
        if (contentContainer == null) return null;
        try {
            Object images = LiquidGlassNavBarHelper.invokeZeroArg(contentContainer, "getImages");
            if (images == null) return null;

            String wide = pickBestImageUrl(LiquidGlassNavBarHelper.invokeZeroArg(images, "getPostersWide"));
            if (wide != null) return wide;
            String thumb = pickBestImageUrl(LiquidGlassNavBarHelper.invokeZeroArg(images, "getThumbnails"));
            if (thumb != null) return thumb;
            return pickBestImageUrl(LiquidGlassNavBarHelper.invokeZeroArg(images, "getPostersTall"));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String pickBestImageUrl(Object listObj) {
        if (!(listObj instanceof List)) return null;
        List<?> list = (List<?>) listObj;
        String bestUrl = null;
        int bestWidth = -1;
        for (Object item : list) {
            if (item == null) continue;
            // com.ellation.crunchyroll.api.etp.model.Image exposes getUrl()
            Object urlObj = LiquidGlassNavBarHelper.invokeZeroArg(item, "getUrl");
            if (!(urlObj instanceof String) || ((String) urlObj).isEmpty()) {
                urlObj = LiquidGlassNavBarHelper.invokeZeroArg(item, "getSource");
            }
            if (!(urlObj instanceof String) || ((String) urlObj).isEmpty()) continue;

            Object widthObj = LiquidGlassNavBarHelper.invokeZeroArg(item, "getWidth");
            int w = (widthObj instanceof Integer) ? ((Integer) widthObj).intValue() : 0;
            if (bestUrl == null || (w >= bestWidth && w <= 1200) || (bestWidth > 1200 && w < bestWidth)) {
                bestUrl = (String) urlObj;
                bestWidth = w;
            }
        }
        return bestUrl;
    }



    /**
     * Full-screen Ambient Blurred Backdrop behind ShowPageActivity.
     * Renders ONLY a velvety 3-pass blurred color-matched atmosphere so Crunchyroll's single hero
     * poster stands cleanly at the top and fades seamlessly behind glass cards (no duplicate art,
     * no giant printed title banners, no harsh flat black void).
     */
    private static class ShowPageBackdropView extends View {
        private Bitmap blurredPoster;
        private String loadedUrl;

        private float appBarProgress = 0f;
        private int listScrollPx = 0;

        private final Paint blurPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint darkOverlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint gradientScrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF drawRect = new RectF();
        private final RectF fullRect = new RectF();

        ShowPageBackdropView(Context ctx) {
            super(ctx);
        }

        void setAppBarScroll(float progress) {
            this.appBarProgress = progress;
            postInvalidateOnAnimation();
        }

        void setListScrollPx(int scrollPx) {
            this.listScrollPx = scrollPx;
            postInvalidateOnAnimation();
        }

        float getAppBarProgress() {
            return appBarProgress;
        }

        float getTotalScrollProgress() {
            int h = Math.max(1, getHeight());
            float extraListFactor = Math.min(0.45f, listScrollPx / (float) h);
            return Math.min(1f, Math.max(0f, appBarProgress * 0.90f + extraListFactor));
        }

        void loadPosterUrl(Context ctx, final String url) {
            if (url == null || url.equals(loadedUrl)) return;
            loadedUrl = url;

            synchronized (BLUR_CACHE) {
                Bitmap cached = BLUR_CACHE.get(url);
                if (cached != null && !cached.isRecycled()) {
                    blurredPoster = cached;
                    invalidate();
                    return;
                }
            }

            final Context appCtx = ctx.getApplicationContext();
            IO_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    Bitmap raw = fetchPosterBitmap(appCtx, url);
                    if (raw == null) return;

                    // Downsample & run 3-pass stack blur for silky ambient bokeh (zero readable text or faces)
                    int blurW = Math.min(136, Math.max(96, raw.getWidth() / 4));
                    int blurH = Math.max(96, Math.round(blurW * ((float) raw.getHeight() / Math.max(1, raw.getWidth()))));
                    Bitmap blurred = Bitmap.createScaledBitmap(raw, blurW, blurH, true);
                    LiquidGlassNavBarHelper.fastStackBlur(blurred, 24);
                    LiquidGlassNavBarHelper.fastStackBlur(blurred, 24);
                    LiquidGlassNavBarHelper.fastStackBlur(blurred, 24);

                    synchronized (BLUR_CACHE) {
                        BLUR_CACHE.put(url, blurred);
                    }
                    final Bitmap fBlurred = blurred;
                    MAIN_HANDLER.post(new Runnable() {
                        @Override
                        public void run() {
                            blurredPoster = fBlurred;
                            invalidate();
                        }
                    });
                }
            });
        }

        private Bitmap fetchPosterBitmap(Context appCtx, String urlStr) {
            try {
                Class<?> glideCls = Class.forName("com.bumptech.glide.Glide");
                Object reqMgr = glideCls.getMethod("with", Context.class).invoke(null, appCtx);
                Object reqBuilder = reqMgr.getClass().getMethod("asBitmap").invoke(reqMgr);
                Object loaded = reqBuilder.getClass().getMethod("load", String.class).invoke(reqBuilder, urlStr);
                Object futureTarget = loaded.getClass().getMethod("submit").invoke(loaded);
                Object res = futureTarget.getClass().getMethod("get").invoke(futureTarget);
                if (res instanceof Bitmap) return (Bitmap) res;
            } catch (Throwable ignored) {}

            HttpURLConnection conn = null;
            InputStream is = null;
            try {
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(8000);
                conn.connect();
                is = conn.getInputStream();
                return BitmapFactory.decodeStream(is);
            } catch (Throwable ignored) {
                return null;
            } finally {
                try { if (is != null) is.close(); } catch (Throwable ignored) {}
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            fullRect.set(0f, 0f, w, h);
            gradientScrimPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, Math.max(1, h),
                    new int[] { 0x00000000, 0x80000000, 0xFF000000 },
                    new float[] { 0f, 0.40f, 0.65f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            // Pure AMOLED black background behind the episode screen
            canvas.drawColor(0xFF000000);
        }
    }

    // =========================================================================
    // Episode Dub / Sub Availability Indicators (bottom-left thumbnail overlay)
    // =========================================================================

    private static void updateEpisodeDubSubIndicator(ViewGroup rv, View itemView, int pos) {
        if (itemView == null) return;
        if (rv == null || pos < 0) {
            itemView.setTag(TAG_EPISODE_POS, Integer.valueOf(-1));
            clearEpisodeDubSubIndicator(itemView);
            return;
        }
        try {
            Object model = resolveAdapterItem(rv, pos);
            if (model == null) {
                itemView.setTag(TAG_EPISODE_POS, Integer.valueOf(-1));
                clearEpisodeDubSubIndicator(itemView);
                return;
            }
            boolean applied = applyEpisodeDubSubIndicatorFromModel(itemView, model);
            itemView.setTag(TAG_EPISODE_POS, Integer.valueOf(applied ? pos : -1));
        } catch (Throwable ignored) {
            itemView.setTag(TAG_EPISODE_POS, Integer.valueOf(-1));
            clearEpisodeDubSubIndicator(itemView);
        }
    }

    private static boolean applyEpisodeDubSubIndicatorFromModel(View itemView, Object model) {
        if (!LiquidGlassFeatures.isShowEpisodeDubSubBadges()) {
            clearEpisodeDubSubIndicator(itemView);
            return false;
        }
        if (itemView == null || model == null) {
            clearEpisodeDubSubIndicator(itemView);
            return false;
        }

        // Skip non-episode adapter items (headers, season nav, tools row)
        String clsName = model.getClass().getName();
        if (clsName.contains("HeaderAsset") || clsName.contains("SeasonHeader")
                || clsName.contains("SeasonNavigator") || clsName.contains("AssetsToolsHeader")) {
            clearEpisodeDubSubIndicator(itemView);
            return true;
        }

        String episodeId = extractEpisodeId(model);
        int flags = AVAIL_UNKNOWN;
        if (episodeId != null && !episodeId.isEmpty()) {
            synchronized (AVAILABILITY_CACHE) {
                Integer cached = AVAILABILITY_CACHE.get(episodeId);
                if (cached != null) {
                    flags = cached.intValue();
                }
            }
        }

        if (flags == AVAIL_UNKNOWN) {
            flags = resolveAvailabilityFromModel(model);
            if (episodeId != null && !episodeId.isEmpty() && flags != AVAIL_UNKNOWN) {
                synchronized (AVAILABILITY_CACHE) {
                    AVAILABILITY_CACHE.put(episodeId, Integer.valueOf(flags));
                }
            }
        }

        itemView.setTag(TAG_EPISODE_ID, episodeId);
        return applyBadgeToThumbnail(itemView, flags);
    }

    private static void clearEpisodeDubSubIndicator(View itemView) {
        if (itemView == null) return;
        itemView.setTag(TAG_EPISODE_ID, null);
        ImageView thumb = findEpisodeThumbnail(itemView);
        if (thumb == null) return;
        Object existing = thumb.getTag(TAG_EPISODE_BADGE);
        if (existing instanceof DubSubBadgeDrawable) {
            try {
                thumb.getOverlay().remove((DubSubBadgeDrawable) existing);
            } catch (Throwable ignored) {}
            thumb.setTag(TAG_EPISODE_BADGE, null);
            thumb.invalidate();
        }
    }

    private static boolean applyBadgeToThumbnail(View itemView, int flags) {
        final ImageView thumb = findEpisodeThumbnail(itemView);
        if (thumb == null) return false;

        Object existingObj = thumb.getTag(TAG_EPISODE_BADGE);
        DubSubBadgeDrawable existing = (existingObj instanceof DubSubBadgeDrawable)
                ? (DubSubBadgeDrawable) existingObj
                : null;

        if (flags <= AVAIL_NEITHER) {
            if (existing != null) {
                try {
                    thumb.getOverlay().remove(existing);
                } catch (Throwable ignored) {}
                thumb.setTag(TAG_EPISODE_BADGE, null);
                thumb.invalidate();
            }
            return true;
        }

        Context ctx = thumb.getContext();
        if (ctx == null) return false;

        DubSubBadgeDrawable badge = existing;
        if (badge == null) {
            badge = new DubSubBadgeDrawable(ctx, flags);
            thumb.setTag(TAG_EPISODE_BADGE, badge);
            try {
                thumb.getOverlay().add(badge);
            } catch (Throwable ignored) {
                return false;
            }
        } else if (badge.getFlags() != flags) {
            badge.setFlags(flags);
        }

        positionBadgeOnThumbnail(thumb, badge);

        if (!Integer.valueOf(1).equals(thumb.getTag(TAG_BADGE_LAYOUT_WIRED))) {
            thumb.setTag(TAG_BADGE_LAYOUT_WIRED, Integer.valueOf(1));
            thumb.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                    Object cur = v.getTag(TAG_EPISODE_BADGE);
                    if (cur instanceof DubSubBadgeDrawable && v instanceof ImageView) {
                        positionBadgeOnThumbnail((ImageView) v, (DubSubBadgeDrawable) cur);
                    }
                }
            });
        }
        thumb.invalidate();
        return true;
    }

    private static void positionBadgeOnThumbnail(ImageView thumb, DubSubBadgeDrawable badge) {
        Context ctx = thumb.getContext();
        if (ctx == null) return;
        int w = thumb.getWidth();
        int h = thumb.getHeight();
        int minW = LiquidGlassNavBarHelper.dp(ctx, 72f);
        int minH = LiquidGlassNavBarHelper.dp(ctx, 40f);
        if (w < minW || h < minH) {
            badge.setBounds(0, 0, 0, 0);
            return;
        }
        int badgeW = badge.getIntrinsicWidth();
        int badgeH = badge.getIntrinsicHeight();
        int left = LiquidGlassNavBarHelper.dp(ctx, 6f);
        int bottomMargin = LiquidGlassNavBarHelper.dp(ctx, 6f);
        int top = h - bottomMargin - badgeH;
        if (top < 0 || left + badgeW > w) {
            badge.setBounds(0, 0, 0, 0);
            return;
        }
        badge.setBounds(left, top, left + badgeW, top + badgeH);
    }

    private static ImageView findEpisodeThumbnail(View root) {
        if (root == null) return null;
        Context ctx = root.getContext();
        if (ctx == null) return null;
        int minW = LiquidGlassNavBarHelper.dp(ctx, 52f);
        int minH = LiquidGlassNavBarHelper.dp(ctx, 40f);
        ImageView[] best = new ImageView[1];
        long[] bestScore = new long[] { -1L };
        findLargestThumbnail(root, minW, minH, best, bestScore);
        return best[0];
    }

    private static void findLargestThumbnail(View v, int minW, int minH, ImageView[] best, long[] bestScore) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (v instanceof ImageView) {
            ImageView iv = (ImageView) v;
            ViewGroup.LayoutParams lp = iv.getLayoutParams();
            int w = Math.max(iv.getWidth(), lp != null && lp.width > 0 ? lp.width : 0);
            int h = Math.max(iv.getHeight(), lp != null && lp.height > 0 ? lp.height : 0);
            if (w >= minW || h >= minH) {
                long area = Math.max(1L, (long) Math.max(w, minW)) * Math.max(1L, (long) Math.max(h, minH));
                // Prefer landscape episode thumbnails over square/portrait icons
                if (w > h) area += 100000L;
                if (area > bestScore[0]) {
                    bestScore[0] = area;
                    best[0] = iv;
                }
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                findLargestThumbnail(vg.getChildAt(i), minW, minH, best, bestScore);
            }
        }
    }

    // -------------------------------------------------------------------------
    // RecyclerView / Adapter reflection helpers (cached per class)
    // -------------------------------------------------------------------------

    static int resolveAdapterPosition(ViewGroup rv, View itemView) {
        if (rv == null || itemView == null) return -1;
        Class<?> rvCls = rv.getClass();
        Method posMethod;
        synchronized (RV_POS_METHOD_CACHE) {
            if (RV_POS_METHOD_CACHE.containsKey(rvCls)) {
                posMethod = RV_POS_METHOD_CACHE.get(rvCls);
            } else {
                posMethod = findMethod(rvCls, "getChildAdapterPosition", View.class);
                if (posMethod == null) {
                    posMethod = findMethod(rvCls, "getChildLayoutPosition", View.class);
                }
                RV_POS_METHOD_CACHE.put(rvCls, posMethod);
            }
        }
        if (posMethod == null) return -1;
        try {
            Object res = posMethod.invoke(rv, itemView);
            return (res instanceof Integer) ? ((Integer) res).intValue() : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    static Object resolveAdapterItem(ViewGroup rv, int position) {
        if (rv == null || position < 0) return null;
        Object adapter = getRecyclerAdapter(rv);
        if (adapter == null) return null;

        Class<?> adapterCls = adapter.getClass();
        Method getItem;
        synchronized (ADAPTER_GET_ITEM_CACHE) {
            if (ADAPTER_GET_ITEM_CACHE.containsKey(adapterCls)) {
                getItem = ADAPTER_GET_ITEM_CACHE.get(adapterCls);
            } else {
                // androidx.recyclerview.widget.x (ListAdapter) getItem(int) is obfuscated to c(int) in 3.132.1
                getItem = findMethod(adapterCls, "c", int.class);
                if (getItem == null) {
                    getItem = findMethod(adapterCls, "getItem", int.class);
                }
                ADAPTER_GET_ITEM_CACHE.put(adapterCls, getItem);
            }
        }
        if (getItem != null) {
            try {
                return getItem.invoke(adapter, Integer.valueOf(position));
            } catch (Throwable ignored) {}
        }

        Method getList;
        synchronized (ADAPTER_LIST_CACHE) {
            if (ADAPTER_LIST_CACHE.containsKey(adapterCls)) {
                getList = ADAPTER_LIST_CACHE.get(adapterCls);
            } else {
                getList = findMethod(adapterCls, "getCurrentList");
                if (getList == null) getList = findMethod(adapterCls, "a");
                if (getList == null) getList = findMethod(adapterCls, "b");
                if (getList != null && !List.class.isAssignableFrom(getList.getReturnType())) {
                    getList = null;
                }
                ADAPTER_LIST_CACHE.put(adapterCls, getList);
            }
        }
        if (getList != null) {
            try {
                Object listObj = getList.invoke(adapter);
                if (listObj instanceof List) {
                    List<?> list = (List<?>) listObj;
                    if (position >= 0 && position < list.size()) {
                        return list.get(position);
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object getRecyclerAdapter(ViewGroup rv) {
        Class<?> rvCls = rv.getClass();
        Method m;
        synchronized (RV_ADAPTER_METHOD_CACHE) {
            if (RV_ADAPTER_METHOD_CACHE.containsKey(rvCls)) {
                m = RV_ADAPTER_METHOD_CACHE.get(rvCls);
            } else {
                m = findMethod(rvCls, "getAdapter");
                RV_ADAPTER_METHOD_CACHE.put(rvCls, m);
            }
        }
        if (m == null) return null;
        try {
            return m.invoke(rv);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Dynamic per-episode Dub / Sub metadata analyzer (strict, no guessing)
    // -------------------------------------------------------------------------

    private static final class AvailState {
        boolean hasDub;
        boolean hasSub;
        boolean knownDub;
        boolean knownSub;

        void markDub(boolean value) {
            knownDub = true;
            if (value) hasDub = true;
        }

        void markSub(boolean value) {
            knownSub = true;
            if (value) hasSub = true;
        }

        int toFlags() {
            if (!knownDub && !knownSub) return AVAIL_UNKNOWN;
            int f = AVAIL_NEITHER;
            if (hasDub) f |= AVAIL_DUB;
            if (hasSub) f |= AVAIL_SUB;
            return f;
        }
    }

    static String extractEpisodeId(Object model) {
        if (model == null) return null;
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<Object, Boolean>();
        return extractEpisodeIdRecursive(model, visited, 0);
    }

    private static String extractEpisodeIdRecursive(Object obj, IdentityHashMap<Object, Boolean> visited, int depth) {
        if (obj == null || depth > 2 || isSkippableObject(obj)) return null;
        if (visited.put(obj, Boolean.TRUE) != null) return null;

        String[] idGetters = { "getId", "getGuid", "getEpisodeId", "getMediaId" };
        for (int i = 0; i < idGetters.length; i++) {
            Object val = invokeAnyZeroArg(obj, idGetters[i]);
            if (val instanceof String) {
                String s = ((String) val).trim();
                if (!s.isEmpty()) return s;
            }
        }
        if (depth < 2) {
            String[] nestedGetters = { "getAsset", "getPlayableAsset", "getEpisode", "getMedia", "getPanel" };
            for (int i = 0; i < nestedGetters.length; i++) {
                Object child = invokeAnyZeroArg(obj, nestedGetters[i]);
                if (child != null) {
                    String id = extractEpisodeIdRecursive(child, visited, depth + 1);
                    if (id != null) return id;
                }
            }
            List<Field> fields = getCachedModelFields(obj.getClass());
            for (int i = 0; i < fields.size(); i++) {
                try {
                    Object child = fields.get(i).get(obj);
                    if (child != null && isEpisodeModelCandidate(child)) {
                        String id = extractEpisodeIdRecursive(child, visited, depth + 1);
                        if (id != null) return id;
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    static int resolveAvailabilityCached(Object model) {
        if (model == null) return AVAIL_UNKNOWN;
        String episodeId = extractEpisodeId(model);
        if (episodeId != null && !episodeId.isEmpty()) {
            synchronized (AVAILABILITY_CACHE) {
                Integer cached = AVAILABILITY_CACHE.get(episodeId);
                if (cached != null) {
                    return cached.intValue();
                }
            }
        }
        int flags = resolveAvailabilityFromModel(model);
        if (episodeId != null && !episodeId.isEmpty() && flags != AVAIL_UNKNOWN) {
            synchronized (AVAILABILITY_CACHE) {
                AVAILABILITY_CACHE.put(episodeId, Integer.valueOf(flags));
            }
        }
        return flags;
    }

    static int resolveAvailabilityFromModel(Object model) {
        if (model == null) return AVAIL_UNKNOWN;
        AvailState state = new AvailState();
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<Object, Boolean>();
        inspectEpisodeAvailability(model, state, visited, 0);
        return state.toFlags();
    }

    private static void inspectEpisodeAvailability(Object obj, AvailState state, IdentityHashMap<Object, Boolean> visited, int depth) {
        if (obj == null || depth > 3 || isSkippableObject(obj)) return;
        String clsName = obj.getClass().getName();
        if (isDisallowedParentType(clsName)) return;
        if (visited.put(obj, Boolean.TRUE) != null) return;

        // 1. Direct MediaLanguageModel display text (e.g. "Sub | Dub", "Subtitled", "Dubbed")
        if (clsName.contains("MediaLanguageModel")) {
            Object txt = invokeAnyZeroArg(obj, "getDisplayText");
            if (txt instanceof CharSequence) {
                parseLanguageDisplayText(txt.toString(), state);
            }
            return;
        }

        // 2. Explicit boolean dub/sub getters on episode/asset/metadata models
        String[] dubGetters = { "isDubbed", "getIsDubbed", "isDub", "hasDub", "hasDubbedAudio", "getHasDub", "isDubAvailable" };
        for (int i = 0; i < dubGetters.length; i++) {
            Boolean b = asBoolean(invokeAnyZeroArg(obj, dubGetters[i]));
            if (b != null) state.markDub(b.booleanValue());
        }
        String[] subGetters = { "isSubbed", "getIsSubbed", "isSub", "hasSub", "hasSubtitles", "getHasSub", "isSubAvailable", "hasClosedCaptions" };
        for (int i = 0; i < subGetters.length; i++) {
            Boolean b = asBoolean(invokeAnyZeroArg(obj, subGetters[i]));
            if (b != null) state.markSub(b.booleanValue());
        }

        // 3. Subtitle track / locale collections
        String[] subListGetters = {
                "getSubtitleLocales", "getAvailableSubtitleLocales", "getSubtitles",
                "getSubtitleTracks", "getClosedCaptionLocales", "getCcLocales"
        };
        for (int i = 0; i < subListGetters.length; i++) {
            Object listObj = invokeAnyZeroArg(obj, subListGetters[i]);
            if (listObj instanceof Collection) {
                int count = countValidLocales((Collection<?>) listObj);
                if (count > 0) {
                    state.markSub(true);
                } else {
                    state.markSub(false);
                }
            }
        }

        // 4. Audio track / locale collections (multiple distinct locales => dub exists)
        String[] audioListGetters = {
                "getAudioLocales", "getAvailableAudioLocales", "getAudioTracks", "getDubLocales"
        };
        for (int i = 0; i < audioListGetters.length; i++) {
            Object listObj = invokeAnyZeroArg(obj, audioListGetters[i]);
            if (listObj instanceof Collection) {
                int distinct = countValidLocales((Collection<?>) listObj);
                if (distinct > 1) {
                    state.markDub(true);
                }
            }
        }

        // 5. Crunchyroll episode versions list (each version represents an audio track variant)
        Object versionsObj = invokeAnyZeroArg(obj, "getVersions");
        if (versionsObj instanceof Collection) {
            inspectVersionsCollection((Collection<?>) versionsObj, state);
        }

        // 6. Named MediaLanguageModel getter on episode/ui model
        Object mlm = invokeAnyZeroArg(obj, "getMediaLanguageModel");
        if (mlm != null) {
            inspectEpisodeAvailability(mlm, state, visited, depth + 1);
        }

        // 7. Named fields fallback on episode model classes (covers @SerializedName / Kotlin backing fields)
        inspectNamedFields(obj, state);

        // 8. Descend into nested episode-specific objects ONLY (never series/show/season/parent)
        if (depth < 3) {
            String[] nestedGetters = {
                    "getAsset", "getPlayableAsset", "getEpisode", "getEpisodeMetadata",
                    "getMetadata", "getMedia", "getPanel", "getLabelUiModel"
            };
            for (int i = 0; i < nestedGetters.length; i++) {
                Object child = invokeAnyZeroArg(obj, nestedGetters[i]);
                if (child != null && !isSkippableObject(child)) {
                    inspectEpisodeAvailability(child, state, visited, depth + 1);
                }
            }
            List<Field> fields = getCachedModelFields(obj.getClass());
            for (int i = 0; i < fields.size(); i++) {
                try {
                    Object child = fields.get(i).get(obj);
                    if (child != null && isEpisodeModelCandidate(child)) {
                        inspectEpisodeAvailability(child, state, visited, depth + 1);
                    }
                } catch (Throwable ignored) {}
            }
        }
    }

    private static void inspectVersionsCollection(Collection<?> versions, AvailState state) {
        if (versions == null || versions.isEmpty()) return;
        Set<String> distinctLocales = new HashSet<String>();
        boolean foundNonOriginal = false;
        boolean sawOriginalFlag = false;
        for (Object v : versions) {
            if (v == null) continue;
            Boolean isOrig = asBoolean(invokeAnyZeroArg(v, "isOriginal"));
            if (isOrig == null) isOrig = asBoolean(invokeAnyZeroArg(v, "getOriginal"));
            if (isOrig == null) isOrig = readBooleanField(v, "original", "isOriginal");
            if (isOrig != null) {
                sawOriginalFlag = true;
                if (!isOrig.booleanValue()) {
                    foundNonOriginal = true;
                }
            }

            Boolean vDub = asBoolean(invokeAnyZeroArg(v, "isDubbed"));
            if (vDub == null) vDub = asBoolean(invokeAnyZeroArg(v, "getIsDubbed"));
            if (vDub != null && vDub.booleanValue()) state.markDub(true);

            Boolean vSub = asBoolean(invokeAnyZeroArg(v, "isSubbed"));
            if (vSub == null) vSub = asBoolean(invokeAnyZeroArg(v, "getIsSubbed"));
            if (vSub != null && vSub.booleanValue()) state.markSub(true);

            Object vSubList = invokeAnyZeroArg(v, "getSubtitleLocales");
            if (vSubList instanceof Collection && countValidLocales((Collection<?>) vSubList) > 0) {
                state.markSub(true);
            }

            Object loc = invokeAnyZeroArg(v, "getAudioLocale");
            if (loc == null) loc = invokeAnyZeroArg(v, "getAudio_locale");
            if (loc != null) {
                String ls = normalizeLocaleToken(loc);
                if (ls != null) distinctLocales.add(ls);
            }
        }
        if (foundNonOriginal || distinctLocales.size() > 1) {
            state.markDub(true);
        } else if (sawOriginalFlag && !distinctLocales.isEmpty()) {
            state.markDub(false);
        }
    }

    private static void inspectNamedFields(Object obj, AvailState state) {
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            String cn = cls.getName();
            if (cn.startsWith("android.") || cn.startsWith("java.") || cn.startsWith("kotlin.")) break;
            try {
                Field[] fields = cls.getDeclaredFields();
                for (int i = 0; i < fields.length; i++) {
                    Field f = fields[i];
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    String fn = f.getName().toLowerCase(Locale.US);
                    if (fn.equals("isdubbed") || fn.equals("is_dubbed") || fn.equals("dubbed")
                            || fn.equals("hasdub") || fn.equals("has_dub")) {
                        f.setAccessible(true);
                        Boolean b = asBoolean(f.get(obj));
                        if (b != null) state.markDub(b.booleanValue());
                    } else if (fn.equals("issubbed") || fn.equals("is_subbed") || fn.equals("subbed")
                            || fn.equals("hassub") || fn.equals("has_sub") || fn.equals("hasclosedcaptions")) {
                        f.setAccessible(true);
                        Boolean b = asBoolean(f.get(obj));
                        if (b != null) state.markSub(b.booleanValue());
                    } else if (fn.equals("subtitlelocales") || fn.equals("subtitle_locales")
                            || fn.equals("availablesubtitlelocales") || fn.equals("subtitles")) {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Collection) {
                            state.markSub(countValidLocales((Collection<?>) v) > 0);
                        }
                    } else if (fn.equals("audiolocales") || fn.equals("audio_locales")
                            || fn.equals("availableaudiolocales") || fn.equals("dublocales")) {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Collection && countValidLocales((Collection<?>) v) > 1) {
                            state.markDub(true);
                        }
                    } else if (fn.equals("versions")) {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Collection) {
                            inspectVersionsCollection((Collection<?>) v, state);
                        }
                    }
                }
            } catch (Throwable ignored) {}
            cls = cls.getSuperclass();
        }
    }

    private static Boolean readBooleanField(Object obj, String name1, String name2) {
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(name1);
                f.setAccessible(true);
                Boolean b = asBoolean(f.get(obj));
                if (b != null) return b;
            } catch (Throwable ignored) {}
            try {
                Field f = cls.getDeclaredField(name2);
                f.setAccessible(true);
                Boolean b = asBoolean(f.get(obj));
                if (b != null) return b;
            } catch (Throwable ignored) {}
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static void parseLanguageDisplayText(String raw, AvailState state) {
        if (raw == null) return;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return;
        if (DUB_WORD_PATTERN.matcher(trimmed).find()) {
            state.markDub(true);
        }
        if (SUB_WORD_PATTERN.matcher(trimmed).find()) {
            state.markSub(true);
        }
    }

    private static int countValidLocales(Collection<?> items) {
        if (items == null || items.isEmpty()) return 0;
        Set<String> unique = new HashSet<String>();
        for (Object item : items) {
            String tok = normalizeLocaleToken(item);
            if (tok != null) {
                unique.add(tok);
            }
        }
        return unique.size();
    }

    private static String normalizeLocaleToken(Object item) {
        if (item == null) return null;
        String s = item.toString();
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        String lower = s.toLowerCase(Locale.US);
        if (lower.equals("null") || lower.equals("none") || lower.equals("unknown") || lower.equals("und")) {
            return null;
        }
        return lower;
    }

    private static Boolean asBoolean(Object obj) {
        return (obj instanceof Boolean) ? (Boolean) obj : null;
    }

    private static boolean isSkippableObject(Object obj) {
        if (obj == null) return true;
        if (obj instanceof CharSequence || obj instanceof Number || obj instanceof Boolean
                || obj instanceof Character || obj instanceof Enum || obj instanceof View
                || obj instanceof Context || obj instanceof Drawable || obj instanceof Bitmap
                || obj instanceof Class || obj instanceof Throwable || obj instanceof Thread
                || obj instanceof Collection || obj instanceof Map) {
            return true;
        }
        String cn = obj.getClass().getName();
        return cn.startsWith("java.") || cn.startsWith("javax.") || cn.startsWith("kotlin.")
                || cn.startsWith("android.") || cn.startsWith("androidx.") || obj.getClass().isArray();
    }

    private static boolean isDisallowedParentType(String clsName) {
        String lower = clsName.toLowerCase(Locale.US);
        return lower.endsWith(".series") || lower.endsWith(".show") || lower.endsWith(".season")
                || lower.contains("seriesmetadata") || lower.contains("seasonmetadata")
                || lower.contains("showsummary");
    }

    private static boolean isEpisodeModelCandidate(Object obj) {
        if (obj == null || isSkippableObject(obj)) return false;
        String cn = obj.getClass().getName();
        if (isDisallowedParentType(cn)) return false;
        return cn.startsWith("com.ellation.crunchyroll.model.")
                || cn.startsWith("com.ellation.crunchyroll.api.")
                || cn.startsWith("com.ellation.crunchyroll.ui.labels.")
                || cn.contains("PlayableAsset")
                || cn.contains("EpisodeMetadata")
                || cn.contains("MediaLanguageModel")
                || cn.contains("LabelUiModel");
    }

    private static List<Field> getCachedModelFields(Class<?> cls) {
        synchronized (MODEL_FIELDS_CACHE) {
            List<Field> cached = MODEL_FIELDS_CACHE.get(cls);
            if (cached != null) return cached;
        }
        List<Field> result = new ArrayList<Field>();
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            String cn = cur.getName();
            if (cn.startsWith("android.") || cn.startsWith("androidx.") || cn.startsWith("java.") || cn.startsWith("kotlin.")) {
                break;
            }
            try {
                Field[] declared = cur.getDeclaredFields();
                for (int i = 0; i < declared.length; i++) {
                    Field f = declared[i];
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    String fn = f.getName().toLowerCase(Locale.US);
                    if (fn.contains("series") || fn.contains("show") || fn.contains("season")
                            || fn.contains("parent") || fn.contains("next") || fn.contains("prev")
                            || fn.contains("similar") || fn.contains("related")
                            || fn.contains("listener") || fn.contains("callback") || fn.contains("handler")) {
                        continue;
                    }
                    if (f.getType().isPrimitive() || f.getType() == String.class) continue;
                    f.setAccessible(true);
                    result.add(f);
                }
            } catch (Throwable ignored) {}
            cur = cur.getSuperclass();
        }
        synchronized (MODEL_FIELDS_CACHE) {
            MODEL_FIELDS_CACHE.put(cls, result);
        }
        return result;
    }

    /**
     * Compact dark translucent liquid-glass indicator badge drawn directly onto
     * the episode thumbnail's ViewOverlay (bottom-left corner).
     * - Dub only:   [headphones]
     * - Sub only:   [CC]
     * - Dub + Sub:  [headphones  CC]
     */
    private static final class DubSubBadgeDrawable extends Drawable {
        private final float d;
        private int flags;

        private final float heightPx;
        private final float hPadPx;
        private final float gapPx;
        private final float cornerPx;
        private final float hpWidthPx;
        private final float ccWidthPx;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hpFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF containerRect = new RectF();
        private final RectF tmpRect = new RectF();

        DubSubBadgeDrawable(Context ctx, int flags) {
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.flags = flags;

            this.heightPx = 17.5f * d;
            this.hPadPx = 4.5f * d;
            this.gapPx = 4.0f * d;
            this.cornerPx = 4.8f * d;
            this.hpWidthPx = 11.2f * d;
            this.ccWidthPx = 13.0f * d;

            fillPaint.setStyle(Paint.Style.FILL);

            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(0.75f, 0.7f * d));
            rimPaint.setColor(0x42FFFFFF);

            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setColor(0xF5FFFFFF);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);

            hpFillPaint.setStyle(Paint.Style.FILL);
            hpFillPaint.setColor(0xF5FFFFFF);
        }

        int getFlags() {
            return flags;
        }

        void setFlags(int flags) {
            this.flags = flags;
            invalidateSelf();
        }

        @Override
        public int getIntrinsicWidth() {
            boolean dub = (flags & AVAIL_DUB) != 0;
            boolean sub = (flags & AVAIL_SUB) != 0;
            float contentW = 0f;
            if (dub && sub) {
                contentW = hpWidthPx + gapPx + ccWidthPx;
            } else if (dub) {
                contentW = hpWidthPx;
            } else if (sub) {
                contentW = ccWidthPx;
            }
            return contentW > 0f ? Math.round(hPadPx * 2f + contentW) : 0;
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(heightPx);
        }

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            float inset = Math.max(0.5f, 0.4f * d);
            containerRect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            if (containerRect.height() > 0f) {
                fillPaint.setShader(new LinearGradient(
                        0f, containerRect.top, 0f, containerRect.bottom,
                        new int[] { 0xD1171A21, 0xCC090A0D }, // ~80-82% dark translucent glass
                        new float[] { 0f, 1f },
                        Shader.TileMode.CLAMP
                ));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (flags <= AVAIL_NEITHER) return;
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;

            canvas.drawRoundRect(containerRect, cornerPx, cornerPx, fillPaint);
            canvas.drawRoundRect(containerRect, cornerPx, cornerPx, rimPaint);

            boolean dub = (flags & AVAIL_DUB) != 0;
            boolean sub = (flags & AVAIL_SUB) != 0;
            float cy = (b.top + b.bottom) * 0.5f;
            float x = b.left + hPadPx;

            if (dub) {
                drawHeadphonesIcon(canvas, x, cy);
                x += hpWidthPx + gapPx;
            }
            if (sub) {
                drawCcIcon(canvas, x, cy);
            }
        }

        private void drawHeadphonesIcon(Canvas canvas, float left, float cy) {
            float cx = left + hpWidthPx * 0.5f;
            float arcR = hpWidthPx * 0.40f;
            float arcCy = cy + 0.1f * d;

            iconPaint.setStrokeWidth(Math.max(1.1f, 1.25f * d));
            tmpRect.set(cx - arcR, arcCy - arcR - 0.5f * d, cx + arcR, arcCy + arcR - 0.5f * d);
            canvas.drawArc(tmpRect, 180f, 180f, false, iconPaint);

            // Side stems connecting headband into earcups
            float stemTop = arcCy - 0.5f * d;
            float stemBottom = arcCy + 1.4f * d;
            canvas.drawLine(cx - arcR, stemTop, cx - arcR, stemBottom, iconPaint);
            canvas.drawLine(cx + arcR, stemTop, cx + arcR, stemBottom, iconPaint);

            // Left & right rounded earcups matching the crisp reference silhouette
            float cupW = 2.6f * d;
            float cupH = 4.6f * d;
            float cupR = 1.15f * d;
            float cupTop = cy - 0.1f * d;
            tmpRect.set(cx - arcR - cupW * 0.32f, cupTop, cx - arcR + cupW * 0.68f, cupTop + cupH);
            canvas.drawRoundRect(tmpRect, cupR, cupR, hpFillPaint);

            tmpRect.set(cx + arcR - cupW * 0.68f, cupTop, cx + arcR + cupW * 0.32f, cupTop + cupH);
            canvas.drawRoundRect(tmpRect, cupR, cupR, hpFillPaint);
        }

        private void drawCcIcon(Canvas canvas, float left, float cy) {
            float boxH = 9.8f * d;
            float boxTop = cy - boxH * 0.5f;
            float boxBottom = cy + boxH * 0.5f;
            float boxRight = left + ccWidthPx;

            iconPaint.setStrokeWidth(Math.max(1.0f, 1.05f * d));
            tmpRect.set(left + 0.5f * d, boxTop + 0.3f * d, boxRight - 0.5f * d, boxBottom - 0.3f * d);
            canvas.drawRoundRect(tmpRect, 2.0f * d, 2.0f * d, iconPaint);

            // Two clean stroked 'C' letters centered inside the CC frame
            float cW = 3.2f * d;
            float cH = 4.4f * d;
            float cTop = cy - cH * 0.5f;
            float cBottom = cy + cH * 0.5f;
            float cGap = 1.3f * d;
            float totalCW = cW * 2f + cGap;
            float c1Left = left + (ccWidthPx - totalCW) * 0.5f + 0.25f * d;
            float c2Left = c1Left + cW + cGap;

            iconPaint.setStrokeWidth(Math.max(0.95f, 1.05f * d));
            tmpRect.set(c1Left, cTop, c1Left + cW, cBottom);
            canvas.drawArc(tmpRect, 45f, 270f, false, iconPaint);

            tmpRect.set(c2Left, cTop, c2Left + cW, cBottom);
            canvas.drawArc(tmpRect, 45f, 270f, false, iconPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            rimPaint.setAlpha(alpha);
            iconPaint.setAlpha(alpha);
            hpFillPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            rimPaint.setColorFilter(colorFilter);
            iconPaint.setColorFilter(colorFilter);
            hpFillPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
