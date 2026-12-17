/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * Messenger X0R Studio v5 Design System ("Obsidian Velvet" Dark & "Porcelain Silk" Light).
 *
 * <p>Signature original visual language inspired by modern flagship mobile OS design:
 * tonal sculpted surfaces (22-26dp squircle cards, whisper-thin 1px specular glass rims,
 * inset dividers past icon medallions), jewel-tinted squircle icon tiles, stadium pill switches
 * with floating circular white knobs, and floating frosted bottom pill navigation.
 * Zero external XML resources, API 26+ compliant.
 */
final class MessengerSettingsUi {
    static final int CARD_RADIUS = 22;
    static final int BENTO_RADIUS = 24;

    final Context context;
    final boolean light;
    final AuroraConfig auroraConfig;
    final AuroraTokens.AuroraPalette aurora;

    // Core Tonal Surface Palette
    final int background;
    final int surface;
    final int surfaceElevated;
    final int dockSurface;
    final int dialog;
    final int rimBorder;
    final int divider;

    // Typography Palette
    final int text;
    final int muted;
    final int subtle;
    final int hint;

    // Signature Electric Cobalt-Indigo Accents
    final int accent;
    final int accentFill;
    final int accentDeep;
    final int onAccent;
    final int accentTintSurface;

    // Switch & Interactive States
    final int switchOff;
    final int switchDisabled;
    final int ripple;
    final int selection;

    // Semantic Status Colors
    final int success;
    final int successSurface;
    final int warning;
    final int warningSurface;
    final int warningBorder;
    final int error;
    final int errorSurface;

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = !"en".equals(MessengerSettings.getLanguage())
                && ("vi".equals(MessengerSettings.getLanguage())
                || java.util.Locale.getDefault().getLanguage().startsWith("vi"));
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Hệ giao diện tương lai Aurora: 14 chủ đề, 0.25× AGSL Aurora, Vòng Bento & 5 chế độ hiệu năng",
                        "Bộ lọc thông minh Đang tắt / ★ Yêu thích / ◷ Gần đây ngay trong tab Tính năng",
                        "Tối ưu màn hình 120Hz/144Hz, tương phản WCAG 2.1 AA tự động & kính mờ Glassmorphism",
                        "Hệ sinh thái Messenger Aurora toàn diện: Ẩn đã xem, Lưu tin thu hồi, Khóa sinh trắc học & Quicksnap"
                }
                : new String[]{
                        "Aurora futuristic UI: 14 themes, 0.25× AGSL Aurora, Bento Ring Gauge & 5 Adaptive Perf Modes",
                        "Smart Filters: Inactive / ★ Favorites / ◷ Recent with 1-tap starring on every feature row",
                        "120Hz/144Hz refresh tuning, automatic WCAG 2.1 AA contrast guard & frosted Glassmorphism",
                        "Full Messenger Aurora suite: Stealth Privacy, Unsent Message Log, Biometric Lock & Quicksnap"
                };
        return new AuroraTokens.BrandSpec(
                "Messenger Aurora",
                vi ? "Aurora Studio • 100% không cần Root" : "Aurora Studio • 100% Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF2563EB,
                0xFF7C3AED,
                0xFF22D3EE,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    MessengerSettingsUi(Context context, boolean requestedLight) {
        this.context = context;
        this.auroraConfig = AuroraConfig.load(context);
        this.aurora = AuroraTokens.resolve(context, !requestedLight, auroraConfig, brandSpec(context));
        this.light = !aurora.dark;

        background = light ? 0xFFF2F4F8 : aurora.bgMid;
        surface = light ? 0xFFFFFFFF : aurora.cardBase;
        surfaceElevated = light ? 0xFFFFFFFF : aurora.cardElevated;
        dockSurface = light ? 0xFAFFFFFF : aurora.dockBg;
        dialog = light ? 0xFFFFFFFF : aurora.cardBase;
        rimBorder = light ? 0xFFE2E8F0 : aurora.cardBorder;
        divider = light ? 0xFFEDF1F7 : aurora.divider;

        text = light ? 0xFF0F172A : aurora.textPrimary;
        muted = light ? 0xFF475569 : aurora.textSecondary;
        subtle = light ? 0xFF64748B : aurora.textMuted;
        hint = light ? 0xFF94A3B8 : aurora.textMuted;

        accent = light ? 0xFF0066FF : aurora.accent;
        accentFill = light ? 0xFF0066FF : aurora.accent;
        accentDeep = light ? 0xFF2563EB : aurora.accentSecondary;
        onAccent = light ? 0xFFFFFFFF : aurora.onAccent;
        accentTintSurface = withAlpha(accent, light ? 0x14 : 0x28);

        switchOff = light ? 0xFFD5DCE6 : 0xFF2D3344;
        switchDisabled = light ? 0xFFE2E8F0 : 0xFF1E222F;
        ripple = withAlpha(accentFill, 0x28);
        selection = withAlpha(accentFill, 0x3D);

        success = aurora.success;
        successSurface = withAlpha(aurora.success, light ? 0x1A : 0x24);
        warning = aurora.warning;
        warningSurface = withAlpha(aurora.warning, light ? 0x1F : 0x28);
        warningBorder = withAlpha(aurora.warning, 0x48);
        error = aurora.danger;
        errorSurface = withAlpha(aurora.danger, light ? 0x18 : 0x26);
    }

    int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    static ColorStateList dimmedWhenDisabled(int color) {
        return new ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{withAlpha(color, 0x61), color});
    }

    /** Distinctive jewel-tone accent color per feature category (for squircle icon medallions). */
    int sectionJewelColor(MessengerPatchFeature.Section section) {
        if (section == null) return accent;
        switch (section) {
            case PRIVACY: return light ? 0xFF2563EB : 0xFF60A5FA;       // Cobalt Sapphire
            case ADS_AI: return light ? 0xFF7C3AED : 0xFFA78BFA;        // Amethyst Violet
            case DECLUTTER: return light ? 0xFF059669 : 0xFF34D399;     // Emerald Jade
            case MEDIA: return light ? 0xFFE11D48 : 0xFFFB7185;         // Rose Coral
            case CONVERSATIONS: return light ? 0xFF0891B2 : 0xFF22D3EE; // Electric Cyan
            case APPEARANCE: return light ? 0xFF9333EA : 0xFFC084FC;    // Orchid Purple
            case TRACKING: return light ? 0xFFD97706 : 0xFFFBBF24;      // Warm Amber
            case SETUP: return light ? 0xFF475569 : 0xFF94A3B8;         // Titanium Slate
            default: return accent;
        }
    }

    LinearLayout column() {
        LinearLayout ll = new LinearLayout(context);
        ll.setOrientation(LinearLayout.VERTICAL);
        return ll;
    }

    LinearLayout row() {
        LinearLayout ll = new LinearLayout(context);
        ll.setOrientation(LinearLayout.HORIZONTAL);
        ll.setGravity(Gravity.CENTER_VERTICAL);
        return ll;
    }

    TextView text(String value, float sizeSp, int color, boolean mediumOrBold) {
        TextView tv = new TextView(context);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setFontFeatureSettings("kern");
        tv.setTypeface(Typeface.create(
                mediumOrBold && sizeSp < 20f ? "sans-serif-medium" : "sans-serif",
                mediumOrBold && sizeSp >= 20f ? Typeface.BOLD : Typeface.NORMAL));
        tv.setIncludeFontPadding(false);
        tv.setLineSpacing(dp(2), 1f);
        return tv;
    }

    TextView shimmerTitle(String value, float sizeSp) {
        TextView tv = text(value, sizeSp, text, true);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        MessengerShimmerTitle.apply(tv, light);
        return tv;
    }

    /** Refined sentence-case section label (never cliché ALL-CAPS eyebrows). */
    TextView sectionLabel(String value) {
        TextView tv = text(value, 13.5f, muted, true);
        tv.setPadding(dp(6), dp(18), dp(6), dp(8));
        if (Build.VERSION.SDK_INT >= 28) {
            tv.setAccessibilityHeading(true);
        }
        return tv;
    }

    GradientDrawable shape(int fill, int border, int radiusDp) {
        return shape(fill, border, radiusDp, border == 0 ? 0 : 1);
    }

    GradientDrawable shape(int fill, int border, int radiusDp, int strokePxOrDp, boolean pxStroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (border != 0 && strokePxOrDp > 0) {
            d.setStroke(pxStroke ? strokePxOrDp : dp(strokePxOrDp), border);
        }
        return d;
    }

    GradientDrawable shape(int fill, int border, int radiusDp, int strokeDp) {
        return shape(fill, border, radiusDp, strokeDp, false);
    }

    /** Full-screen canvas background (crisp Porcelain Silk in Light Mode, Aurora canvas in Dark Mode). */
    Drawable canvasBg() {
        if (light) {
            return new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xFFF7F9FC, 0xFFF2F4F8, 0xFFEEF2F7});
        }
        return AuroraGraphics.makeCanvasBackground(aurora);
    }

    /** Sculpted Aurora X0R card background (100% opaque crisp white in Light Mode to avoid muddy elevation artifacts). */
    Drawable sculptedCardBg(int radiusDp) {
        if (light) {
            int strokePx = Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * 0.85f));
            return shape(0xFFFFFFFF, 0xFFE2E8F0, radiusDp, strokePx, true);
        }
        return AuroraGraphics.makeGlassCard(context, aurora, false, false, 0);
    }

    /** Centerpiece ambient Hero Bento card gradient (crisp porcelain-azure silk in Light Mode). */
    GradientDrawable heroBentoBg() {
        int strokePx = Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * 0.9f));
        if (light) {
            GradientDrawable d = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFFFFFFFF, 0xFFF5F9FF, 0xFFEAF2FF});
            d.setCornerRadius(dp(BENTO_RADIUS));
            d.setStroke(strokePx, 0xFFCFE0FF);
            return d;
        }
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{aurora.heroStart, aurora.heroMid, aurora.heroEnd});
        d.setCornerRadius(dp(Math.max(12, aurora.cornerRadiusDp + 2)));
        d.setStroke(strokePx, aurora.cardBorder);
        return d;
    }

    /** Floating frosted bottom pill navigation dock background. */
    Drawable dockBg() {
        if (light) {
            int strokePx = Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * 0.9f));
            return shape(0xFAFFFFFF, 0xFFDCE4F0, 28, strokePx, true);
        }
        return AuroraGraphics.makeGlassCard(context, aurora, true, false, 0);
    }

    /** Non-clickable bottom dissolve scrim so scrolling cards melt cleanly behind the floating dock. */
    GradientDrawable bottomDockScrim() {
        int bg = background & 0x00FFFFFF;
        return new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{bg, (0xDC << 24) | bg, (0xFF << 24) | bg});
    }

    /** Electric Cobalt -> Indigo smooth gradient pill/card fill. */
    GradientDrawable cobaltGradientBg(int radiusDp) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{accentFill, accentDeep});
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    Drawable interactive(int fill, int border, int radiusDp) {
        return interactive(fill, border, radiusDp, accent, border == 0 ? 0 : 1);
    }

    Drawable interactive(int fill, int border, int radiusDp, int focusColor, int strokeDp) {
        StateListDrawable states = new StateListDrawable();
        int strokePx = strokeDp <= 0 ? 0 : Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * (strokeDp == 1 ? 0.85f : strokeDp)));
        states.addState(new int[]{-android.R.attr.state_enabled},
                shape(withAlpha(fill, (fill >>> 24) / 2), border == 0 ? 0 : withAlpha(border, 0x40), radiusDp, strokePx, true));
        states.addState(new int[]{android.R.attr.state_focused},
                shape(fill, focusColor, radiusDp, dp(2), true));
        states.addState(new int[]{},
                shape(fill, border, radiusDp, strokePx, true));
        return new RippleDrawable(ColorStateList.valueOf(ripple), states, shape(0xFFFFFFFF, 0, radiusDp, 0));
    }

    Drawable interactiveGradient(int radiusDp) {
        Drawable base = cobaltGradientBg(radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(0x38FFFFFF), base, shape(0xFFFFFFFF, 0, radiusDp, 0));
    }

    /** Creates a sculpted 22dp tonal container card (with subtle shadow in Light mode). */
    LinearLayout card() {
        LinearLayout ll = column();
        ll.setBackground(sculptedCardBg(CARD_RADIUS));
        if (light) {
            ll.setElevation(dp(2));
        }
        return ll;
    }

    /** Signature jewel-tinted squircle icon medallion (36x36dp, 11dp radius). */
    FrameLayout iconMedallion(int iconKind, int jewelColor, int boxDp, int glyphDp) {
        FrameLayout box = new FrameLayout(context);
        int tintBg = withAlpha(jewelColor, light ? 0x1C : 0x26);
        box.setBackground(shape(tintBg, withAlpha(jewelColor, light ? 0x24 : 0x33), Math.max(8, boxDp / 3), 1, true));
        ImageView iv = new ImageView(context);
        iv.setImageDrawable(MessengerVectorIcons.icon(context, iconKind, jewelColor));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(glyphDp), dp(glyphDp), Gravity.CENTER);
        box.addView(iv, lp);
        box.setLayoutParams(new LinearLayout.LayoutParams(dp(boxDp), dp(boxDp)));
        return box;
    }

    /** Circular tonal icon button for top editorial bar (40x40dp hardware key feel). */
    FrameLayout circleIconButton(int iconKind, int iconColor, String contentDesc, final View.OnClickListener onClick) {
        FrameLayout btn = new FrameLayout(context);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription(contentDesc);
        int keyRim = light ? 0x180F172A : 0x22FFFFFF;
        btn.setBackground(interactive(surfaceElevated, keyRim, 20, accent, 1));
        ImageView iv = new ImageView(context);
        iv.setImageDrawable(MessengerVectorIcons.icon(context, iconKind, iconColor));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        btn.addView(iv, new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER));
        btn.setOnClickListener(onClick);
        attachPressSpring(btn);
        return btn;
    }

    /** Soft inset hairline divider (aligned past leading icon medallions like iOS / One UI 7). */
    void insetRule(LinearLayout parent, int insetStartDp) {
        View v = new View(context);
        v.setBackgroundColor(divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * 0.75f)));
        lp.setMarginStart(dp(insetStartDp));
        lp.setMarginEnd(dp(16));
        parent.addView(v, lp);
    }

    void fullRule(LinearLayout parent, int topDp) {
        View v = new View(context);
        v.setBackgroundColor(divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(context.getResources().getDisplayMetrics().density * 0.75f)));
        lp.topMargin = dp(topDp);
        parent.addView(v, lp);
    }

    TextView notice(String value, boolean caution) {
        TextView tv = text(value, 13f, caution ? warning : muted, false);
        tv.setPadding(dp(14), dp(11), dp(14), dp(11));
        tv.setBackground(caution
                ? shape(warningSurface, warningBorder, 14)
                : shape(accentTintSurface, withAlpha(accent, 0x33), 14));
        return tv;
    }

    /** Soft tonal secondary button (no harsh 2dp wireframe border). */
    Button tonalButton(String label) {
        Button b = new Button(context);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        b.setAllCaps(false);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(new ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{subtle, text}));
        b.setMinHeight(dp(44));
        b.setMinimumHeight(dp(44));
        b.setMinWidth(dp(64));
        b.setMinimumWidth(dp(64));
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        b.setBackground(interactive(surfaceElevated, rimBorder, 14, accent, 1));
        b.setStateListAnimator(null);
        attachPressSpring(b);
        return b;
    }

    /** Signature Electric Cobalt -> Indigo primary CTA button. */
    Button primaryButton(String label) {
        Button b = tonalButton(label);
        b.setTextColor(onAccent);
        b.setBackground(interactiveGradient(14));
        return b;
    }

    /** Soft rose-tinted destructive button (refined, never harsh neon crimson). */
    Button destructiveButton(String label) {
        Button b = tonalButton(label);
        b.setTextColor(error);
        b.setBackground(interactive(errorSurface, withAlpha(error, 0x38), 14, error, 1));
        return b;
    }

    /** Sleek pill chip for inline selectors and category filters. */
    Button pillChip(String label, boolean selected) {
        Button b = new Button(context);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        b.setAllCaps(false);
        b.setTypeface(Typeface.create(selected ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        b.setTextColor(selected ? onAccent : muted);
        b.setMinHeight(dp(34));
        b.setMinimumHeight(dp(34));
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        b.setBackground(selected
                ? interactiveGradient(18)
                : interactive(surfaceElevated, rimBorder, 18, accent, 1));
        b.setStateListAnimator(null);
        attachPressSpring(b);
        return b;
    }

    /** Soft filled rounded input / search field (zero harsh wireframe box). */
    EditText pillField(String placeholder, int maxLength, boolean singleLine) {
        EditText et = new EditText(context);
        et.setId(View.generateViewId());
        et.setHint(placeholder);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        et.setSingleLine(singleLine);
        et.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        if (maxLength > 0) {
            et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        }
        et.setTextColor(text);
        et.setHintTextColor(hint);
        et.setHighlightColor(selection);
        et.setMinHeight(dp(46));
        et.setPadding(dp(16), dp(10), dp(16), dp(10));
        et.setBackground(interactive(surfaceElevated, rimBorder, 16, accent, 1));
        if (Build.VERSION.SDK_INT >= 29) {
            tintDrawable(et.getTextCursorDrawable());
            tintDrawable(et.getTextSelectHandle());
            tintDrawable(et.getTextSelectHandleLeft());
            tintDrawable(et.getTextSelectHandleRight());
        }
        return et;
    }

    private void tintDrawable(Drawable d) {
        if (d != null) {
            try { d.mutate().setTint(accent); } catch (Throwable ignored) {}
        }
    }

    void add(LinearLayout parent, View child, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        parent.addView(child, lp);
    }

    private GradientDrawable paddedPill(int fill, int radiusDp, final int sidesPx, final int endsPx, int strokePx, int strokeColor) {
        GradientDrawable d = new GradientDrawable() {
            @Override
            public boolean getPadding(Rect padding) {
                padding.set(sidesPx, endsPx, sidesPx, endsPx);
                return true;
            }
        };
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        if (strokePx > 0 && strokeColor != 0) {
            d.setStroke(strokePx, strokeColor);
        }
        return d;
    }

    /**
     * Signature Apple iOS 26 / Samsung One UI 7 Stadium Pill Switch (52x26dp):
     * Mathematically exact 3dp inset on ALL 4 sides (left, right, top, bottom) in both OFF and ON
     * states using a zero-padding LayerDrawable thumb (26x26dp with 3dp layer insets -> 20x20dp knob)
     * over a zero-padding 52x26dp track (exact 26dp scroll travel across all Android API 26-36).
     */
    @SuppressWarnings("deprecation")
    Switch stadiumToggle(String title, String description, boolean checked) {
        Switch sw = new Switch(context);
        sw.setContentDescription(title + (description == null || description.isEmpty() ? "" : ". " + description));
        sw.setShowText(false);
        sw.setSplitTrack(false);
        sw.setSwitchMinWidth(dp(52));
        sw.setMinWidth(dp(52));
        sw.setMinHeight(dp(44));
        sw.setMinimumWidth(dp(52));
        sw.setMinimumHeight(dp(44));
        sw.setGravity(Gravity.CENTER);
        sw.setThumbTintList(null);
        sw.setTrackTintList(null);

        int[][] states = {
                {-android.R.attr.state_enabled, android.R.attr.state_checked},
                {-android.R.attr.state_enabled},
                {android.R.attr.state_checked},
                {}
        };
        int offKnob = light ? 0xFFFFFFFF : 0xFFD6DCE8;
        int[] thumbs = {0x99FFFFFF, 0x80D6DCE8, 0xFFFFFFFF, offKnob};
        int[] thumbRims = {0, 0, 0x1C000000, light ? 0x240F172A : 0x24000000};
        int[] tracks = {withAlpha(accentFill, 0x66), switchDisabled, accentFill, switchOff};

        final int thumbBox = dp(26);
        final int pad3 = dp(3);
        StateListDrawable handles = new StateListDrawable();
        StateListDrawable rails = new StateListDrawable();
        for (int i = 0; i < states.length; i++) {
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(thumbs[i]);
            if (thumbRims[i] != 0) {
                circle.setStroke(1, thumbRims[i]);
            }
            LayerDrawable thumbLayer = new LayerDrawable(new Drawable[]{circle}) {
                @Override
                public int getIntrinsicWidth() {
                    return thumbBox;
                }

                @Override
                public int getIntrinsicHeight() {
                    return thumbBox;
                }

                @Override
                public boolean getPadding(Rect padding) {
                    padding.set(0, 0, 0, 0);
                    return false;
                }
            };
            thumbLayer.setLayerInset(0, pad3, pad3, pad3, pad3);
            handles.addState(states[i], thumbLayer);

            GradientDrawable rail = new GradientDrawable() {
                @Override
                public boolean getPadding(Rect padding) {
                    padding.set(0, 0, 0, 0);
                    return false;
                }
            };
            rail.setColor(tracks[i]);
            rail.setCornerRadius(dp(13));
            rail.setSize(dp(52), dp(26));
            rails.addState(states[i], rail);
        }
        sw.setThumbDrawable(handles);
        sw.setTrackDrawable(rails);
        sw.setBackground(null);
        sw.setChecked(checked);
        sw.refreshDrawableState();
        return sw;
    }

    /** Tactile subtle press-scale micro-interaction respecting system & Aurora Reduced Motion. */
    static void attachPressSpring(final View v) {
        v.setOnTouchListener((view, ev) -> {
            AuroraConfig cfg = AuroraConfig.load(view.getContext());
            if (cfg.effectiveMotionSpeedPct() == 0 || cfg.effectiveMotionIntensity() == AuroraConfig.MOTION_OFF
                    || AuroraMotion.isReducedMotion(view.getContext(), null)) return false;
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80L).start();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(150L)
                        .setInterpolator(AuroraMotion.SPRING_FAST).start();
            }
            return false;
        });
    }

    TitleLine titleLine() {
        TitleLine tl = new TitleLine(context, dp(8));
        tl.setGravity(Gravity.CENTER_VERTICAL);
        return tl;
    }

    /** Places a title and an optional badge inline when both fit, or stacks cleanly below on overflow. */
    static final class TitleLine extends LinearLayout {
        private final int gap;
        private TextView badge;

        TitleLine(Context context, int gap) {
            super(context);
            this.gap = gap;
            setOrientation(HORIZONTAL);
        }

        void badge(TextView view) {
            this.badge = view;
            view.setSingleLine(true);
            addView(view, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            if (badge != null && getChildCount() == 2) {
                boolean fits = true;
                if (MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) {
                    int unspec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                    View title = getChildAt(0);
                    title.measure(unspec, unspec);
                    badge.measure(unspec, unspec);
                    int room = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
                    fits = title.getMeasuredWidth() + gap + badge.getMeasuredWidth() <= room;
                }
                setOrientation(fits ? HORIZONTAL : VERTICAL);
                LayoutParams params = (LayoutParams) badge.getLayoutParams();
                params.setMarginStart(fits ? gap : 0);
                params.topMargin = fits ? 0 : gap / 2;
                params.resolveLayoutDirection(getLayoutDirection());
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }

    /** Sculpted 24dp Studio sheet modal dialog with whisper-thin glass rim and responsive height. */
    Dialog createStyledDialog(Activity activity, String title, View bodyView, View actionsView) {
        Dialog dlg = new Dialog(activity,
                light ? android.R.style.Theme_Material_Light_Dialog : android.R.style.Theme_Material_Dialog);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout shell = column();
        shell.setBackground(sculptedCardBg(24));
        shell.setPadding(dp(20), dp(20), dp(20), dp(16));

        TextView titleTv = text(title, 19f, text, true);
        add(shell, titleTv, 0);

        if (bodyView != null) {
            add(shell, bodyView, 14);
        }
        if (actionsView != null) {
            fullRule(shell, 16);
            add(shell, actionsView, 12);
        }

        dlg.setContentView(shell);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(light ? 0.56f : 0.74f);
            int width = Math.min(
                    Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.92f),
                    dp(460));
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            if (MessengerSettings.isActive(MessengerPatchFeature.SECURE_CHAT)
                    || MessengerAppLock.isLockEnabled()) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }
        return dlg;
    }

    int modalScrollMaxHeight(Activity activity) {
        int h = activity.getResources().getDisplayMetrics().heightPixels;
        return Math.max(dp(150), Math.min(dp(280), Math.round(h * 0.36f)));
    }

    /** Overflow-safe horizontal wrapping container for choice pills & right-aligned modal actions. */
    static final class WrapFlowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;
        private final boolean alignEnd;

        WrapFlowLayout(Context ctx, int hGapPx, int vGapPx) {
            this(ctx, hGapPx, vGapPx, false);
        }

        WrapFlowLayout(Context ctx, int hGapPx, int vGapPx, boolean alignEnd) {
            super(ctx);
            this.hGap = hGapPx;
            this.vGap = vGapPx;
            this.alignEnd = alignEnd;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxW = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? Integer.MAX_VALUE
                    : Math.max(0, MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight());
            int x = 0;
            int y = 0;
            int rowH = 0;
            int usedW = 0;
            int childWSpec = maxW == Integer.MAX_VALUE
                    ? MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                    : MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST);
            int childHSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);

            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                c.measure(childWSpec, childHSpec);
                int cw = c.getMeasuredWidth();
                int ch = c.getMeasuredHeight();
                if (x > 0 && x + hGap + cw > maxW) {
                    usedW = Math.max(usedW, x);
                    x = cw;
                    y += rowH + vGap;
                    rowH = ch;
                } else {
                    x = (x == 0) ? cw : (x + hGap + cw);
                    rowH = Math.max(rowH, ch);
                }
            }
            usedW = Math.max(usedW, x);
            int totalH = y + rowH + getPaddingTop() + getPaddingBottom();
            int totalW = (alignEnd && maxW != Integer.MAX_VALUE) ? (maxW + getPaddingLeft() + getPaddingRight())
                    : (usedW + getPaddingLeft() + getPaddingRight());
            setMeasuredDimension(
                    resolveSize(totalW, widthMeasureSpec),
                    resolveSize(totalH, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int maxW = Math.max(0, (r - l) - getPaddingLeft() - getPaddingRight());
            int count = getChildCount();
            int idx = 0;
            int y = getPaddingTop();
            while (idx < count) {
                int rowStart = idx;
                int rowW = 0;
                int rowH = 0;
                while (idx < count) {
                    View c = getChildAt(idx);
                    if (c.getVisibility() == GONE) { idx++; continue; }
                    int cw = c.getMeasuredWidth();
                    int ch = c.getMeasuredHeight();
                    if (rowW > 0 && rowW + hGap + cw > maxW) break;
                    rowW = (rowW == 0) ? cw : (rowW + hGap + cw);
                    rowH = Math.max(rowH, ch);
                    idx++;
                }
                int x = getPaddingLeft() + (alignEnd ? Math.max(0, maxW - rowW) : 0);
                for (int i = rowStart; i < idx; i++) {
                    View c = getChildAt(i);
                    if (c.getVisibility() == GONE) continue;
                    int cw = c.getMeasuredWidth();
                    int ch = c.getMeasuredHeight();
                    c.layout(x, y, x + cw, y + ch);
                    x += cw + hGap;
                }
                y += rowH + vGap;
            }
        }
    }
}
