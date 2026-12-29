package com.crunchyroll.player.presentation.controls;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Liquid Glass redesign helper for the Account / Profile screen (SettingsBottomBarActivity & SettingsListFragment).
 * Activates ONLY when LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx) is true.
 */
public class LiquidGlassProfileHelper {
    private static final String TAG_BG = "LG_PROFILE_ATMOSPHERE_BG";
    private static final int TAG_SWITCH_WIRED = 0x7f0b7732;
    private static final int TAG_RV_WIRED = 0x7f0b7733;
    private static final int BRAND_ORANGE = LiquidGlassNavBarHelper.BRAND_ORANGE;

    private static volatile Bitmap sCachedAtmosphereBmp = null;

    public static ImageView createSparkleImageView(Context ctx) {
        ImageView iv = new ImageView(ctx);
        int px = LiquidGlassNavBarHelper.dp(ctx, 22f);
        iv.setLayoutParams(new ViewGroup.LayoutParams(px, px));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImageDrawable(LiquidGlassNavBarHelper.createSparkleIconDrawable(ctx, 22, BRAND_ORANGE));
        return iv;
    }

    public static void attachToSettingsActivity(final Activity activity) {
        if (!LiquidGlassFeatures.isAccountProfileGlass()) return;
        if (activity == null) return;
        if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            final ViewGroup contentGroup = (ViewGroup) content;

            if (activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(0xFF080808));
                if (Build.VERSION.SDK_INT >= 21) {
                    activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
                    activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
                }
            }

            if (contentGroup.findViewWithTag(TAG_BG) == null) {
                ProfileAtmosphereView bgView = new ProfileAtmosphereView(activity);
                bgView.setTag(TAG_BG);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                contentGroup.addView(bgView, 0, lp);
            }

            contentGroup.post(new Runnable() {
                @Override
                public void run() {
                    if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(activity)) return;
                    clearOpaqueTreeBackgrounds(contentGroup);
                }
            });
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassProfile", "attachToSettingsActivity failed", t);
        }
    }

    public static void attachToSettingsRecyclerView(final Object fragmentObj, final View rvObj) {
        if (!LiquidGlassFeatures.isAccountProfileGlass()) return;
        if (rvObj == null) return;
        final Context ctx = rvObj.getContext();
        if (ctx == null || !LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) return;
        if (!(rvObj instanceof ViewGroup)) return;
        wireRecyclerView((ViewGroup) rvObj);
    }

    /**
     * Hooked at end of SettingsListFragment (ew0/a0).onViewCreated(View, Bundle) once views are attached & populated.
     */
    public static void onSettingsFragmentViewCreated(final Object fragmentObj, final View rootView) {
        if (!LiquidGlassFeatures.isAccountProfileGlass()) return;
        if (fragmentObj == null) return;
        try {
            Object ctxObj = LiquidGlassNavBarHelper.invokeZeroArg(fragmentObj, "getContext");
            Context ctx = (rootView != null) ? rootView.getContext() : (ctxObj instanceof Context ? (Context) ctxObj : null);
            if (ctx == null || !LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) return;

            Activity act = LiquidGlassNavBarHelper.findActivity(ctx);
            if (act != null) {
                attachToSettingsActivity(act);
            }

            if (rootView instanceof ViewGroup) {
                clearOpaqueTreeBackgrounds((ViewGroup) rootView);
                clearAncestorsToContent(rootView);
                ViewGroup rv = findRecyclerView((ViewGroup) rootView);
                if (rv != null) {
                    wireRecyclerView(rv);
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassProfile", "onSettingsFragmentViewCreated failed", t);
        }
    }

    private static void wireRecyclerView(final ViewGroup rv) {
        final Context ctx = rv.getContext();
        if (ctx == null) return;

        rv.setBackgroundColor(Color.TRANSPARENT);
        rv.setClipToPadding(false);
        rv.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        clearAncestorsToContent(rv);

        final int baseBottom = LiquidGlassNavBarHelper.dp(ctx, 108f);
        final int baseTop = LiquidGlassNavBarHelper.dp(ctx, 8f);
        if (rv.getPaddingBottom() < baseBottom) {
            rv.setPadding(0, Math.max(rv.getPaddingTop(), baseTop), 0, baseBottom);
        }

        if (Build.VERSION.SDK_INT >= 20) {
            rv.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    int topInset = Build.VERSION.SDK_INT >= 30
                            ? insets.getInsets(WindowInsets.Type.statusBars()).top
                            : insets.getSystemWindowInsetTop();
                    int navBottom = LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()
                            ? (Build.VERSION.SDK_INT >= 30
                                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                                    : insets.getSystemWindowInsetBottom())
                            : 0;
                    v.setPadding(0, Math.max(baseTop, topInset + baseTop), 0, navBottom + baseBottom);
                    return insets;
                }
            });
            rv.requestApplyInsets();
        }

        if (!Integer.valueOf(1).equals(rv.getTag(TAG_RV_WIRED))) {
            rv.setTag(TAG_RV_WIRED, 1);

            rv.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) {
                        stylePreferenceItemView(child);
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {}
            });

            // Guard against PreferenceGroupAdapter.onBindViewHolder resetting item backgrounds on bind/scroll
            rv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!LiquidGlassNavBarHelper.isLiquidGlassEnabledCached()) return true;
                    rv.setBackgroundColor(Color.TRANSPARENT);
                    clearAncestorsToContent(rv);
                    for (int i = 0; i < rv.getChildCount(); i++) {
                        View child = rv.getChildAt(i);
                        Drawable bg = child.getBackground();
                        if (!(bg instanceof GlassMarkerRipple) && !(bg instanceof GlassMarkerDrawable)) {
                            stylePreferenceItemView(child);
                        }
                    }
                    return true;
                }
            });
        }

        rv.post(new Runnable() {
            @Override
            public void run() {
                if (!LiquidGlassNavBarHelper.isLiquidGlassEnabled(ctx)) return;
                clearAncestorsToContent(rv);
                for (int i = 0; i < rv.getChildCount(); i++) {
                    stylePreferenceItemView(rv.getChildAt(i));
                }
            }
        });
    }

    private static ViewGroup findRecyclerView(ViewGroup root) {
        if (root.getClass().getName().contains("RecyclerView")) return root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c instanceof ViewGroup) {
                ViewGroup found = findRecyclerView((ViewGroup) c);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void clearAncestorsToContent(View view) {
        View cur = view;
        int depth = 0;
        while (cur != null && depth < 10) {
            if (cur.getId() == android.R.id.content) break;
            String cls = cur.getClass().getName();
            if (!cls.contains("LiquidGlassDock") && !(cur instanceof ProfileAtmosphereView)) {
                cur.setBackgroundColor(Color.TRANSPARENT);
            }
            if (!(cur.getParent() instanceof View)) break;
            cur = (View) cur.getParent();
            depth++;
        }
    }

    private static void clearOpaqueTreeBackgrounds(ViewGroup root) {
        String rootCls = root.getClass().getName();
        if (root.getId() != android.R.id.content
                && !rootCls.contains("LiquidGlassDock")
                && !rootCls.contains("Toolbar")) {
            Drawable d = root.getBackground();
            if (d instanceof ColorDrawable) {
                root.setBackgroundColor(Color.TRANSPARENT);
            }
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View c = root.getChildAt(i);
            if (c instanceof ProfileAtmosphereView) continue;
            String cls = c.getClass().getName();
            if (cls.contains("LiquidGlassDock") || cls.contains("Toolbar")) continue;
            if (c instanceof ViewGroup && !cls.contains("RecyclerView")) {
                clearOpaqueTreeBackgrounds((ViewGroup) c);
            } else if (cls.contains("RecyclerView")) {
                c.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    private static void stylePreferenceItemView(final View item) {
        if (item == null) return;
        Context ctx = item.getContext();
        if (ctx == null) return;

        List<ImageView> images = new ArrayList<ImageView>();
        List<TextView> texts = new ArrayList<TextView>();
        List<CompoundButton> switches = new ArrayList<CompoundButton>();
        collectViews(item, images, texts, switches);

        // Identify Profile Header (large avatar >= 44dp, centered profile name, no switch)
        ImageView largeAvatar = null;
        for (ImageView iv : images) {
            int w = Math.max(iv.getWidth(), iv.getMeasuredWidth());
            int lw = iv.getLayoutParams() != null ? iv.getLayoutParams().width : 0;
            if (iv.getVisibility() == View.VISIBLE && Math.max(w, lw) >= LiquidGlassNavBarHelper.dp(ctx, 44f)) {
                largeAvatar = iv;
                break;
            }
        }

        if (largeAvatar != null && switches.isEmpty()) {
            item.setBackground(new GlassMarkerDrawable(Color.TRANSPARENT));
            styleProfileHeader(item, largeAvatar, texts);
            return;
        }

        // Check for Category Header ("MOD Settings", "Vaibhav", "Membership", etc.) or Footer (Version / Terms / Privacy)
        boolean hasArrowOrSwitch = !switches.isEmpty();
        boolean isModLiquidGlassRow = false;
        String firstText = texts.isEmpty() || texts.get(0).getText() == null ? "" : texts.get(0).getText().toString();
        if ("Liquid Glass Style".equals(firstText)) {
            isModLiquidGlassRow = true;
        }

        // Look at Preference height/structure: category headers have no icon frame visible, 1 short text, and height <= 46dp or LinearLayout without icon container visible
        boolean hasVisibleIcon = false;
        ImageView iconView = null;
        for (ImageView iv : images) {
            if (iv.getVisibility() == View.VISIBLE) {
                hasVisibleIcon = true;
                if (iconView == null) iconView = iv;
            }
        }

        boolean looksLikeFooter = firstText.startsWith("Version ") || firstText.contains("Terms") || firstText.contains("Privacy") || "Log Out".equals(firstText);
        if (looksLikeFooter && !"Log Out".equals(firstText)) {
            item.setBackground(new GlassMarkerDrawable(Color.TRANSPARENT));
            return;
        }

        boolean looksLikeCategory = !isModLiquidGlassRow && !hasArrowOrSwitch && !hasVisibleIcon && texts.size() == 1 && !"Log Out".equals(firstText);
        if (looksLikeCategory) {
            item.setBackground(new GlassMarkerDrawable(Color.TRANSPARENT));
            setCardMargins(item, LiquidGlassNavBarHelper.dp(ctx, 6f), LiquidGlassNavBarHelper.dp(ctx, 10f), LiquidGlassNavBarHelper.dp(ctx, 2f));
            TextView tv = texts.get(0);
            tv.setTextColor(0xFFA8AEB8);
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            return;
        }

        // Regular Preference Row -> Rounded Frosted Liquid Glass Capsule Card (Reference 2!)
        item.setBackground(createGlassCardBackground(ctx));
        if (Build.VERSION.SDK_INT >= 21) {
            item.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    if (view.getWidth() > 0 && view.getHeight() > 0) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                LiquidGlassNavBarHelper.dpf(view.getContext(), 20f));
                    }
                }
            });
            item.setClipToOutline(true);
        }

        int hMargin = LiquidGlassNavBarHelper.dp(ctx, 14f);
        int vMargin = LiquidGlassNavBarHelper.dp(ctx, 4.5f);
        setCardMargins(item, hMargin, vMargin, vMargin);

        int hPad = LiquidGlassNavBarHelper.dp(ctx, 16f);
        int vPad = LiquidGlassNavBarHelper.dp(ctx, 12f);
        item.setPadding(hPad, vPad, hPad, vPad);
        item.setMinimumHeight(LiquidGlassNavBarHelper.dp(ctx, 54f));

        for (int i = 0; i < texts.size(); i++) {
            TextView tv = texts.get(i);
            if (i == 0) {
                tv.setTextColor(0xFFF6F7FA);
                tv.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            } else {
                tv.setTextColor(0xFFA4AAB6);
            }
        }

        // Force orange sparkle icon on Liquid Glass Style row; crisp white outline on other preference icons
        if (isModLiquidGlassRow && !images.isEmpty()) {
            ImageView firstIv = images.get(0);
            firstIv.setVisibility(View.VISIBLE);
            if (firstIv.getParent() instanceof View) {
                ((View) firstIv.getParent()).setVisibility(View.VISIBLE);
            }
            firstIv.clearColorFilter();
            firstIv.setImageTintList(null);
            firstIv.setImageDrawable(LiquidGlassNavBarHelper.createSparkleIconDrawable(ctx, 24, BRAND_ORANGE));
        } else {
            for (ImageView iv : images) {
                if (iv.getVisibility() != View.VISIBLE) continue;
                iv.clearColorFilter();
                iv.setImageTintList(ColorStateList.valueOf(0xFFE6EAF2));
            }
        }

        for (CompoundButton sw : switches) {
            styleCrunchyrollOrangeSwitch(ctx, sw);
        }
    }

    private static void styleProfileHeader(View root, ImageView avatar, List<TextView> texts) {
        Context ctx = root.getContext();
        int pad = LiquidGlassNavBarHelper.dp(ctx, 2f);
        avatar.setPadding(pad, pad, pad, pad);
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(0x28000000);
        ring.setStroke(LiquidGlassNavBarHelper.dp(ctx, 1.5f), 0x66FFFFFF);
        avatar.setBackground(ring);
        for (TextView tv : texts) {
            tv.setTextColor(0xFFFFFFFF);
            tv.setShadowLayer(4f, 0f, 1.5f, 0x80000000);
        }
    }

    private static void styleCrunchyrollOrangeSwitch(final Context ctx, final CompoundButton sw) {
        applySwitchColors(ctx, sw, sw.isChecked());
        if (!Integer.valueOf(1).equals(sw.getTag(TAG_SWITCH_WIRED))) {
            sw.setTag(TAG_SWITCH_WIRED, 1);
            sw.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                private boolean lastChecked = !sw.isChecked();
                @Override
                public boolean onPreDraw() {
                    boolean now = sw.isChecked();
                    if (now != lastChecked) {
                        lastChecked = now;
                        applySwitchColors(ctx, sw, now);
                    }
                    return true;
                }
            });
        }
    }

    private static void applySwitchColors(Context ctx, CompoundButton sw, boolean checked) {
        try {
            int thumbPx = LiquidGlassNavBarHelper.dp(ctx, 20f);
            GradientDrawable thumb = new GradientDrawable();
            thumb.setShape(GradientDrawable.OVAL);
            thumb.setSize(thumbPx, thumbPx);
            thumb.setColor(checked ? BRAND_ORANGE : 0xFFEAECEF);
            thumb.setStroke(LiquidGlassNavBarHelper.dp(ctx, 2.5f), Color.TRANSPARENT);

            int trackW = LiquidGlassNavBarHelper.dp(ctx, 48f);
            int trackH = LiquidGlassNavBarHelper.dp(ctx, 26f);
            GradientDrawable track = new GradientDrawable();
            track.setShape(GradientDrawable.RECTANGLE);
            track.setSize(trackW, trackH);
            track.setCornerRadius(trackH * 0.5f);
            track.setColor(checked ? 0x2AF47521 : 0x5512141A);
            track.setStroke(LiquidGlassNavBarHelper.dp(ctx, 1.6f), checked ? BRAND_ORANGE : 0xAAFFFFFF);

            invokeSwitchDrawable(sw, "setThumbDrawable", thumb);
            invokeSwitchDrawable(sw, "setTrackDrawable", track);
            invokeSwitchTint(sw, "setThumbTintList", null);
            invokeSwitchTint(sw, "setTrackTintList", null);
        } catch (Throwable ignored) {}
    }

    private static void invokeSwitchDrawable(Object target, String method, Drawable d) {
        Class<?> c = target.getClass();
        while (c != null && c != Object.class) {
            try {
                Method m = c.getDeclaredMethod(method, Drawable.class);
                m.setAccessible(true);
                m.invoke(target, d);
                return;
            } catch (NoSuchMethodException ignored) {
                c = c.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    private static void invokeSwitchTint(Object target, String method, ColorStateList csl) {
        Class<?> c = target.getClass();
        while (c != null && c != Object.class) {
            try {
                Method m = c.getDeclaredMethod(method, ColorStateList.class);
                m.setAccessible(true);
                m.invoke(target, csl);
                return;
            } catch (NoSuchMethodException ignored) {
                c = c.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }

    public static Drawable createGlassCardBackground(Context ctx) {
        float r = LiquidGlassNavBarHelper.dpf(ctx, 20f);
        GradientDrawable body = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] { 0x9C1D1F26, 0xA614161B, 0xB0101116 }
        );
        body.setShape(GradientDrawable.RECTANGLE);
        body.setCornerRadius(r);
        body.setStroke(LiquidGlassNavBarHelper.dp(ctx, 1f), 0x2CFFFFFF);

        if (Build.VERSION.SDK_INT >= 21) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(r);
            mask.setColor(Color.WHITE);
            return new GlassMarkerRipple(ColorStateList.valueOf(0x28FFFFFF), body, mask);
        }
        return new GlassMarkerDrawable(body);
    }

    private static class GlassMarkerRipple extends RippleDrawable {
        GlassMarkerRipple(ColorStateList color, Drawable content, Drawable mask) {
            super(color, content, mask);
        }
    }

    private static class GlassMarkerDrawable extends ColorDrawable {
        private final Drawable delegate;
        GlassMarkerDrawable(int color) {
            super(color);
            this.delegate = null;
        }
        GlassMarkerDrawable(Drawable d) {
            super(Color.TRANSPARENT);
            this.delegate = d;
        }
        @Override
        public void draw(Canvas canvas) {
            if (delegate != null) {
                delegate.setBounds(getBounds());
                delegate.draw(canvas);
            } else {
                super.draw(canvas);
            }
        }
    }

    private static void setCardMargins(View v, int lr, int top, int bottom) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            if (lp.leftMargin != lr || lp.rightMargin != lr || lp.topMargin != top || lp.bottomMargin != bottom) {
                lp.leftMargin = lr;
                lp.rightMargin = lr;
                lp.topMargin = top;
                lp.bottomMargin = bottom;
                v.setLayoutParams(lp);
            }
        }
    }

    private static void collectViews(View v, List<ImageView> imgs, List<TextView> tvs, List<CompoundButton> sws) {
        if (v instanceof CompoundButton) {
            sws.add((CompoundButton) v);
        } else if (v instanceof ImageView) {
            imgs.add((ImageView) v);
        } else if (v instanceof TextView) {
            tvs.add((TextView) v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectViews(vg.getChildAt(i), imgs, tvs, sws);
            }
        }
    }

    private static class ProfileAtmosphereView extends View {
        private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dstRect = new RectF();

        ProfileAtmosphereView(Context ctx) {
            super(ctx);
            ensureBackdropBitmap();
        }

        private void ensureBackdropBitmap() {
            if (sCachedAtmosphereBmp != null && !sCachedAtmosphereBmp.isRecycled()) return;
            final int w = 270;
            final int h = 540;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);

            Paint sky = new Paint(Paint.ANTI_ALIAS_FLAG);
            sky.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[] { 0xFF142134, 0xFF1E2F44, 0xFF342224, 0xFF141115, 0xFF080808 },
                    new float[] { 0f, 0.24f, 0.48f, 0.76f, 1f },
                    Shader.TileMode.CLAMP
            ));
            c.drawRect(0f, 0f, w, h, sky);

            Paint moonGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
            moonGlow.setShader(new RadialGradient(
                    w * 0.50f, h * 0.16f, w * 0.56f,
                    new int[] { 0x6AA6BACC, 0x2C546C88, 0x00080808 },
                    new float[] { 0f, 0.55f, 1f },
                    Shader.TileMode.CLAMP
            ));
            c.drawCircle(w * 0.50f, h * 0.16f, w * 0.56f, moonGlow);

            Paint warmHorizon = new Paint(Paint.ANTI_ALIAS_FLAG);
            warmHorizon.setShader(new RadialGradient(
                    w * 0.74f, h * 0.36f, w * 0.62f,
                    new int[] { 0x5AF47521, 0x28A8431C, 0x00080808 },
                    new float[] { 0f, 0.52f, 1f },
                    Shader.TileMode.CLAMP
            ));
            c.drawCircle(w * 0.74f, h * 0.36f, w * 0.62f, warmHorizon);

            LiquidGlassNavBarHelper.fastStackBlur(bmp, 18);
            sCachedAtmosphereBmp = bmp;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            dstRect.set(0f, 0f, w, h);
            scrimPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, Math.max(1, h),
                    new int[] { 0x18080808, 0x58080808, 0xA2080808, 0xD8080808 },
                    new float[] { 0f, 0.32f, 0.65f, 1f },
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(0xFF080808);
            if (sCachedAtmosphereBmp != null && !sCachedAtmosphereBmp.isRecycled()) {
                canvas.drawBitmap(sCachedAtmosphereBmp, null, dstRect, bmpPaint);
            }
            canvas.drawRect(dstRect, scrimPaint);
        }
    }
}
