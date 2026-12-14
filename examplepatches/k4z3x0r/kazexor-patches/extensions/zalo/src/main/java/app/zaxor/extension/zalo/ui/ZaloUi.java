/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.appearance.AccentColor;
import app.zaxor.extension.zalo.appearance.CustomFont;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.SettingsSearch;
import app.zaxor.extension.zalo.settings.ZaxorBuildInfo;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Zalo-styled view builders shared by Zaxor screens: rows, switches, icons, groups, pages. */
public final class ZaloUi {
    private ZaloUi() { }

    // Stock blues. Zaxor screens read them through accentColor()/groupColor()/brand(), which move
    // them onto the Custom accent color exactly like Zalo's overridden color resources.
    private static final int BLUE = 0xFF0068FF;

    private static final int BLUE_DARK = 0xFF3D8BFF;

    private static final int GROUP_BLUE = 0xFF1255B8;

    private static final int ROW_TITLE_KEY = 0x7E4E5A01;

    private static final int ROW_DIVIDER_KEY = 0x7E4E5A02;

    private static final int ROW_ANIMATOR_KEY = 0x7E4E5A03;

    private static final int ROW_ICON_KEY = 0x7E4E5A04;

    private static final int ROW_BEHAVIOR_KEY = 0x7E4E5A05;

    /** Drawables made by {@link #zdsIcon}: child rows re-tint only these, not swatches or avatars. */
    private static final Set<Drawable> ZDS_ICONS = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>()));

    /** Lock-free caches eliminating hundreds of Binder IPC, reflection, and resources.arsc scans on Settings open. */
    private static final ConcurrentHashMap<String, Integer> ZDS_ICON_ID_CACHE = new ConcurrentHashMap<>(128);
    private static final ConcurrentHashMap<String, Integer> COLOR_RES_ID_CACHE = new ConcurrentHashMap<>(32);
    private static volatile String cachedHostVersion;
    private static volatile Constructor<?> cachedRobotoCtor;
    private static volatile boolean robotoCtorResolved;
    private static volatile AuroraTokens.AuroraPalette cachedPalette;
    private static volatile boolean cachedPaletteDark;
    private static volatile long cachedPaletteTimestampMs;
    private static final long PALETTE_CACHE_TTL_MS = 250L;

    /** Clears the short-lived Aurora palette cache immediately after a theme/language change. */
    public static void invalidatePaletteCache() {
        cachedPalette = null;
        cachedPaletteTimestampMs = 0L;
    }

    private static final int CHILD_SLIDE_DP = 12;

    private static final long CHILD_ANIMATION_MS = 200;

    private static final int HEADER_BLUE = 0xFF008DFA;

    private static final int DIVIDER = 0xFFE9EAEC;

    private static final int SECTION = 0xFFF2F3F5;

    private static final String GEAR_ICON = "iVBORw0KGgoAAAANSUhEUgAAADAAAAAwCAQAAAD9CzEMAAADgklEQVR42u1Yv09UQRD+7viRozjACCZiYsRSQE2MgEQtjI2ggCgkiv+AdmDhj4LYKWo8FK7wB7HSKFFjY+dJCAhaaRQUC0iMCQGRAiGBxJPPgmFu99493oNgbNwt9u3szJuX2W++2X0B4u+2IP47WDMHQTSgB1OYQg/qV2BHfz2dT2i2Lqb5s/Tr4BqTW+taOsjlT4eDn8zxY5vuErn9aMAGxPECTzGPMwgDAEZwAEHEsBVAGKdxBSEcQxUyMI7H6PO7B1m8b3zpFAe4IM9NBMFmmS1wgD8MzU5m+QvRfaZuk1xPEMyzXkvLhQ8He12M53hIdao476JV4e2gXVQ/8AhbOC7B6OVuS6uUfaI3zhZWc1BmN70dPBfVKsF/EfdwY0qEFLCMJUwnCFaL1TNvFM3JuAsvAMQx5JqjYxjT551J1sugqFG+ZUK+zU/P4IRYnfQOUUgxUmLJi9nGIc5ylkOMsNha2644C/mB6RtR36OSTEYZt9ASZwczdb1CpAPeMM3hRUmrBd3aTMZSQjKmLgrU5kIygdiMeZ0zat6n8ijdWofq9BocddVk2sTrgxYhzynuizU4w6xlmGHWclgDVaR5MWeRecDpoMEihUTWtonsM3NVto5fRHpDZZUWgRx3OuiRpRE2Cecs9iGR11qxPSrSQUOWxyaOiLzb6WBKljYnbfvSroQtabZG3NYu1BiIJGhk3GILODJxJS3gXvQHZexGM/IMjW8yHrTslmZfDVk+mvFSnj86qaLe2KIfQnXmJg9z3bKbfFiDTJJ1qWDaZSjMszQFTI8ym9ms09cnYFpuVYhHqWAKprHVKO69PhKtXXVeq2yal1Mn2hI6zvumipdKFZvU5hyzvcnubQqy63CQ3S2D7JbKbL+fmpyga5uSixjhIGc4w4+8obFf7DtWQtentNaupOB8dys4zkNslYxRxH2n1y9E5akyeclZk7NkfAcAyMA2hDFqVN9EK8AWzOIT4gDeJ1kvU5PblcZqeImTWh1KLa0yrQATbGGNUmLEew/2uWB+npVG1rodvMr91OROj6NjvuvR8Y6/s2kW71mvfZ10+D0rs9/st1zddYLU/X5QwQi7+IAnGCJ4XotRIbdyVGbnCIbYyIfsYsRIy1VcQMKcXu0FxN9lbga3HbIoptfyEphmkTn5aK0vgWCAx/iKk5xkjHUJvvfqgf//Kv65gz/gmFMG8oKg/wAAAABJRU5ErkJggg==";

    static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics());
    }

    /**
     * Zalo's own Light/Dark/System choice, exposed as the {@code themeId} attr (1 = dark, 0 = light).
     * Resolves {@code themeId} authoritatively (including cloned packages whose resources stay under
     * {@code com.zing.zalo}), then theme surface/text attributes, and finally system night mode.
     */
    public static boolean isDarkMode(Context context) {
        Boolean explicit = resolveAuthoritativeDarkMode(context);
        if (explicit != null) return explicit;
        if (context == null) return false;
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Resolves Zalo's Light/Dark state using the view's own themed context first, then {@code context}.
     * Never infers dark mode from arbitrary child {@link TextView} colors (e.g. white-on-blue
     * ActionBar titles or active blue filter pills), which previously caused Light Mode headers,
     * status bars, focus-reader pills, and the inbox dock to flip into Dark Mode.
     */
    public static boolean isDarkMode(Context context, View reference) {
        if (reference != null) {
            Boolean refDark = resolveAuthoritativeDarkMode(reference.getContext());
            if (refDark != null) return refDark;
        }
        return isDarkMode(context);
    }

    static Boolean resolveAuthoritativeDarkMode(Context context) {
        if (context == null || context.getResources() == null) return null;
        int themeAttr = resolveAttrId(context, "themeId");
        if (themeAttr != 0 && context.getTheme() != null) {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(themeAttr, value, true)
                    && value.type >= TypedValue.TYPE_FIRST_INT
                    && value.type <= TypedValue.TYPE_LAST_INT) {
                return value.data == 1;
            }
        }
        int bgColor = resolveOpaqueThemeColor(context, "layer_background");
        if (bgColor == 0) bgColor = resolveOpaqueThemeColor(context, "ui_background");
        if (bgColor != 0) {
            return colorLuminance(bgColor) < 128;
        }
        int textColor = resolveOpaqueThemeColor(context, "text_01");
        if (textColor != 0) {
            return colorLuminance(textColor) > 180;
        }
        return null;
    }

    static int colorLuminance(int argb) {
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        return (red * 299 + green * 587 + blue * 114) / 1000;
    }

    private static int resolveAttrId(Context context, String attrName) {
        String pkg = context.getPackageName();
        int id = context.getResources().getIdentifier(attrName, "attr", pkg);
        if (id == 0 && !"com.zing.zalo".equals(pkg)) {
            id = context.getResources().getIdentifier(attrName, "attr", "com.zing.zalo");
        }
        return id;
    }

    private static int resolveOpaqueThemeColor(Context context, String attrName) {
        if (context.getTheme() == null) return 0;
        int attr = resolveAttrId(context, attrName);
        if (attr == 0) return 0;
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attr, value, true)) return 0;
        try {
            int color;
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                color = value.data;
            } else if (value.resourceId != 0) {
                color = context.getColorStateList(value.resourceId).getDefaultColor();
            } else {
                return 0;
            }
            return ((color >>> 24) & 0xFF) >= 0xD0 ? color : 0;
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    private static TextView findTextView(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            TextView text = findTextView(group.getChildAt(index));
            if (text != null) return text;
        }
        return null;
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        TypedValue color = new TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, color, true)) return fallback;
        try {
            return color.resourceId != 0
                    ? context.getColorStateList(color.resourceId).getDefaultColor() : color.data;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "theme color unavailable, using fallback", failure);
            return fallback;
        }
    }

    private static int resourceColor(Context context, String name, int fallback) {
        String key = context.getPackageName() + ':' + name;
        Integer cached = COLOR_RES_ID_CACHE.get(key);
        int resourceId;
        if (cached != null) {
            resourceId = cached;
        } else {
            resourceId = context.getResources().getIdentifier(name, "color", context.getPackageName());
            COLOR_RES_ID_CACHE.putIfAbsent(key, resourceId);
        }
        if (resourceId == 0) return fallback;
        try {
            return context.getColorStateList(resourceId).getDefaultColor();
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "color " + name + " unavailable, using fallback", failure);
            return fallback;
        }
    }

    /** Authentic Zalo X0R identity spec for the Aurora X0R Design System. */
    public static AuroraTokens.BrandSpec brandSpec(Context context) {
        String hostVer = cachedHostVersion;
        if (hostVer == null) {
            hostVer = AuroraHubChrome.resolveHostVersion(context);
            cachedHostVersion = hostVer != null ? hostVer : "";
        }
        boolean vi = ZaloEnv.isVietnamese(Patch.CORE, context);
        boolean tr = !vi && ZaloEnv.isTurkish(context);
        String[] changelog = vi
            ? new String[] {
                "Aurora v5.0 Spatial Glass: 20 Bản Vá Tinh Hoa (gọt từ 141 bản, mất 0 tính năng), Kính 120Hz & API 31+ Blur",
                "Độc quyền VN: Quét/Tạo VietQR 45+ Ngân hàng, Che mờ & Đóng dấu CCCD, Két AES-256 (.kxv) & Lịch Im Lặng VIP",
                "Thẻ giải thích kép Khi BẬT / Khi TẮT trực tiếp trên từng công tắc, hỗ trợ 222+ ngôn ngữ chuẩn RTL",
                "PrismGlass AGSL tự viết, Ghi âm cuộc gọi thuần Java, Chống lừa đảo Punycode & Chống trễ thông báo"
            }
            : tr
            ? new String[] {
                "Aurora v5.0 Spatial Glass: 20 Amiral Gemisi Paket, 120Hz yaylı hareket ve API 31+ Bulanıklık",
                "Özel Stüdyolar: VietQR, Gizlilik Mozaik, Yerel AES-256 Kasa (.kxv) ve VIP Sessiz Saatler",
                "Her anahtarda Açık / Kapalı davranış kartları ve 222+ dil RTL desteği",
                "PrismGlass AGSL, Saf Java Arama Kaydı, Kimlik Avı Koruması ve Hızlı Bildirimler"
            }
            : new String[] {
                "Aurora v5.0 Spatial Glass: 20 Curated Flagship Suites (consolidated from 141, zero feature loss) & API 31+ Blur",
                "Exclusive Studios: Offline VietQR (45+ Banks), Privacy Mosaic & ID Stamp, AES-256 (.kxv) Vault & Quiet VIP Schedule",
                "Inline expandable When ON / When OFF dual behavior cards on every toggle across 222+ languages & RTL",
                "Clean-room PrismGlass AGSL, Pure-Java Call Recorder, Anti-Phishing Shield & Fast Push Accelerator"
            };
        String subtitle = vi
            ? "Aurora v5.0 • 20 Bản Vá Tinh Hoa • Không cần Root"
            : (tr ? "Aurora v5.0 • 20 Paket • %100 Root Gerektirmez" : "Aurora v5.0 • 20 Flagship Suites • Non-Root");
        return new AuroraTokens.BrandSpec(
            "Zalo Aurora",
            subtitle,
            ZaxorBuildInfo.version(),
            hostVer,
            0xFF008DFA,
            0xFF6366F1,
            0xFF22D3EE,
            "https://github.com/K4Z3X0R/kazexor-patches",
            changelog
        );
    }

    /** Resolves the active Aurora palette while respecting Zalo's internal dark toggle in Auto mode. */
    public static AuroraTokens.AuroraPalette auroraPalette(Context context, boolean darkMode) {
        long now = android.os.SystemClock.uptimeMillis();
        AuroraTokens.AuroraPalette existing = cachedPalette;
        if (existing != null && cachedPaletteDark == darkMode && (now - cachedPaletteTimestampMs) < PALETTE_CACHE_TTL_MS) {
            return existing;
        }
        AuroraConfig cfg = AuroraConfig.load(context);
        AuroraTokens.AuroraPalette resolved = AuroraTokens.resolve(context, darkMode, cfg, brandSpec(context));
        cachedPaletteDark = darkMode;
        cachedPaletteTimestampMs = now;
        cachedPalette = resolved;
        return resolved;
    }

    private static int surfaceColor(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).cardBase;
    }

    private static int nativeEntrySurface(Context context, boolean darkMode) {
        if (darkMode) return attrColor(context, "layer_background", 0xFF121212);
        return resourceColor(context, "ui_background", themeColor(context, android.R.attr.colorBackground,
            0xFFFFFFFF));
    }

    private static int sectionColor(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).bgMid;
    }

    private static int dividerColor(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).divider;
    }

    private static int headerColor(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).heroStart;
    }

    private static int textColor(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).textPrimary;
    }

    private static TextView label(Context context, String value, boolean darkMode) {
        TextView text = null;
        if (!robotoCtorResolved) {
            robotoCtorResolved = true;
            try {
                cachedRobotoCtor = Class.forName("com.zing.zalo.ui.widget.RobotoTextView")
                        .getConstructor(Context.class);
            } catch (ReflectiveOperationException | ClassCastException | SecurityException failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "RobotoTextView unavailable, using TextView", failure);
                cachedRobotoCtor = null;
            }
        }
        Constructor<?> ctor = cachedRobotoCtor;
        if (ctor != null) {
            try {
                text = (TextView) ctor.newInstance(context);
            } catch (ReflectiveOperationException | ClassCastException | SecurityException failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "RobotoTextView instantiation failed, using TextView", failure);
            }
        }
        if (text == null) {
            text = new TextView(context);
        }
        text.setText(ZaloEnv.localizeIfTurkish(context, value));
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setTextColor(textColor(context, darkMode));
        text.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.Typeface font = CustomFont.forMessageModule(context, text.getTypeface());
        if (font != text.getTypeface()) text.setTypeface(font);
        return text;
    }

    public static View row(Context context, String title, Drawable icon, boolean chevron,
                            boolean darkMode, TextView nativeTitle) {
        return row(context, title, icon, chevron, darkMode, nativeTitle, 56);
    }

    public static View row(Context context, String title, Drawable icon, boolean chevron,
                            boolean darkMode, TextView nativeTitle, int heightDp) {
        boolean isNativeEntry = heightDp < 56 || nativeTitle != null;
        AuroraTokens.AuroraPalette p = isNativeEntry ? null : auroraPalette(context, darkMode);
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        if (isNativeEntry) {
            wrapper.setBackgroundColor(nativeEntrySurface(context, darkMode));
        } else {
            wrapper.setBackgroundColor(p.cardFill);
        }
        LinearLayout content = new LinearLayout(context);
        content.setGravity(Gravity.CENTER_VERTICAL);
        int padH = isNativeEntry ? dp(context, 16) : dp(context, p.rowPadHDp);
        content.setPadding(padH, 0, padH, 0);
        if (isNativeEntry) {
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                content.setBackgroundResource(ripple.resourceId);
            }
        } else {
            ColorDrawable mask = new ColorDrawable(0xFFFFFFFF);
            content.setBackground(new RippleDrawable(
                ColorStateList.valueOf(AuroraTokens.withAlpha(p.accent, p.dark ? 44 : 28)), null, mask));
        }
        if (icon != null) {
            View leading = new View(context);
            leading.setBackground(icon);
            if (!isNativeEntry && ZDS_ICONS.contains(icon)) {
                icon.setTint(p.accent);
            }
            LinearLayout.LayoutParams leadingParams = new LinearLayout.LayoutParams(dp(context, 24), dp(context, 24));
            leadingParams.setMarginEnd(dp(context, 16));
            content.addView(leading, leadingParams);
            wrapper.setTag(ROW_ICON_KEY, leading);
        }
        TextView text = nativeTitle == null ? label(context, title, darkMode) : new TextView(context);
        if (nativeTitle != null) {
            text.setText(title);
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, nativeTitle.getTextSize());
            text.setTypeface(nativeTitle.getTypeface());
            text.setTextColor(nativeTitle.getTextColors());
            text.setGravity(Gravity.CENTER_VERTICAL);
        } else if (p != null) {
            text.setTextColor(p.textPrimary);
        }
        text.setSingleLine(true);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        content.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        wrapper.setTag(ROW_TITLE_KEY, text);
        if (chevron) {
            ImageView trailing = new ImageView(context);
            int chevronId = context.getResources().getIdentifier(
                    "zds_ic_chevron_right_line_16", "drawable", context.getPackageName());
            if (chevronId != 0) {
                trailing.setImageResource(chevronId);
                if (p != null) {
                    trailing.setImageTintList(ColorStateList.valueOf(p.textMuted));
                } else {
                    int colorAttribute = context.getResources().getIdentifier("icon_02", "attr", context.getPackageName());
                    TypedValue color = new TypedValue();
                    if (colorAttribute != 0 && context.getTheme().resolveAttribute(colorAttribute, color, true)) {
                        trailing.setImageTintList(ColorStateList.valueOf(color.resourceId != 0
                                ? context.getColorStateList(color.resourceId).getDefaultColor() : color.data));
                    }
                }
            } else {
                trailing.setImageDrawable(new LineIcon(p != null ? p.textMuted : 0xFF999999, 1));
            }
            content.addView(trailing, new LinearLayout.LayoutParams(dp(context, 16), dp(context, 16)));
        }
        int rowHeight = isNativeEntry ? dp(context, heightDp) : dp(context, Math.max(heightDp, 48 + p.rowPadVDp));
        wrapper.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, rowHeight));
        View divider = new View(context);
        divider.setBackgroundColor(isNativeEntry
            ? (darkMode ? attrColor(context, "divider_01", 0xFF303030) : DIVIDER)
            : p.divider);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1)));
        // The entry row (49dp) keeps the inset that lines up with Zalo's native list.
        dividerParams.setMarginStart(dp(context, icon == null ? 16 : heightDp < 56 ? 50 : 56));
        wrapper.addView(divider, dividerParams);
        wrapper.setTag(ROW_DIVIDER_KEY, divider);
        content.setOnClickListener(view -> wrapper.performClick());
        return wrapper;
    }

    public static Drawable gearIcon(Context context) {
        try {
            byte[] bytes = Base64.decode(GEAR_ICON, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bitmap == null) throw new IllegalStateException("Invalid icon image");
            Drawable icon = new BitmapDrawable(context.getResources(), bitmap);
            icon.setColorFilter(accentColor(false), PorterDuff.Mode.SRC_IN);
            return icon;
        } catch (Exception failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "gear icon unavailable, using line icon", failure);
            return new LineIcon(accentColor(false), 0);
        }
    }

    public static final String GROUP_SPACER_TAG = "zaxor-group-spacer";

    public static final String GROUP_HEADING_TAG = "zaxor-group-heading";

    public static void addGroup(LinearLayout list, Context context, String title, boolean darkMode) {
        AuroraTokens.AuroraPalette p = auroraPalette(context, darkMode);
        View spacer = new View(context);
        spacer.setTag(GROUP_SPACER_TAG);
        spacer.setBackgroundColor(0x00000000);
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 12)));

        LinearLayout heading = new LinearLayout(context);
        heading.setTag(GROUP_HEADING_TAG);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(context, p.rowPadHDp), dp(context, 12), dp(context, p.rowPadHDp), dp(context, 8));
        GradientDrawable topBg = new GradientDrawable();
        topBg.setColor(p.cardFill);
        float r = dp(context, Math.min(20, p.cornerRadiusDp));
        topBg.setCornerRadii(new float[] { r, r, r, r, 0f, 0f, 0f, 0f });
        topBg.setStroke(Math.max(1, px(context, 0.75f)), p.cardBorder);
        heading.setBackground(topBg);

        View accentBar = new View(context);
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(p.accent);
        barBg.setCornerRadius(dp(context, 2));
        accentBar.setBackground(barBg);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(dp(context, 3), dp(context, 14));
        abLp.setMarginEnd(dp(context, 9));
        heading.addView(accentBar, abLp);

        TextView text = label(context, title, darkMode);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        text.setTextColor(p.accentInk);
        text.setSingleLine(true);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        heading.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        list.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /**
     * {@link #addGroup} with a 40dp icon button at the right end of the heading, for example an
     * info button that explains the group. Falls back to the plain heading when the icon is missing.
     */
    public static void addGroup(LinearLayout list, Context context, String title, boolean darkMode, String icon,
            String description, Runnable onAction) {
        Drawable drawable = zdsIcon(context, icon, darkMode);
        if (drawable == null) {
            addGroup(list, context, title, darkMode);
            return;
        }
        AuroraTokens.AuroraPalette p = auroraPalette(context, darkMode);
        drawable.setTint(p.accent);
        View spacer = new View(context);
        spacer.setTag(GROUP_SPACER_TAG);
        spacer.setBackgroundColor(0x00000000);
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 12)));

        LinearLayout heading = new LinearLayout(context);
        heading.setTag(GROUP_HEADING_TAG);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(context, p.rowPadHDp), dp(context, 6), dp(context, 6), dp(context, 6));
        GradientDrawable topBg = new GradientDrawable();
        topBg.setColor(p.cardFill);
        float r = dp(context, Math.min(20, p.cornerRadiusDp));
        topBg.setCornerRadii(new float[] { r, r, r, r, 0f, 0f, 0f, 0f });
        topBg.setStroke(Math.max(1, px(context, 0.75f)), p.cardBorder);
        heading.setBackground(topBg);

        View accentBar = new View(context);
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(p.accent);
        barBg.setCornerRadius(dp(context, 2));
        accentBar.setBackground(barBg);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(dp(context, 3), dp(context, 14));
        abLp.setMarginEnd(dp(context, 9));
        heading.addView(accentBar, abLp);

        TextView text = label(context, title, darkMode);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        text.setTextColor(p.accentInk);
        text.setSingleLine(true);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        heading.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        android.widget.ImageView button = new android.widget.ImageView(context);
        button.setImageDrawable(drawable);
        button.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        int inset = dp(context, 9);
        button.setPadding(inset, inset, inset, inset);
        button.setContentDescription(description);
        GradientDrawable ripple = new GradientDrawable();
        ripple.setShape(GradientDrawable.OVAL);
        ripple.setColor(0x00000000);
        button.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(AuroraTokens.withAlpha(p.accent, 0x2E)), ripple, ripple));
        button.setOnClickListener(view -> onAction.run());
        heading.addView(button, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        list.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Settings row with a leading Zalo icon, a label and a trailing Zalo-style switch. */
    public static View toggleRow(LinearLayout list, Context context, String title, String icon, boolean checked,
            boolean darkMode, CompoundButton.OnCheckedChangeListener listener) {
        return switchRow(list, context, title, zdsIcon(context, icon, darkMode), checked, darkMode, listener);
    }

    /**
     * Adds a container to {@code list} that links a parent row with its dependent rows: add the rows
     * to it with {@link #toggleRow}. While more than one of its rows is visible, a blue bar runs down
     * the left edge and the dividers between the linked rows are hidden (see {@link #trimGroupDividers}).
     * Every row after the first is drawn as a child row (see {@link #styleChildRow}).
     */
    public static LinearLayout linkedRows(LinearLayout list, Context context, boolean darkMode) {
        LinkedRows group = new LinkedRows(context, accentColor(darkMode), darkMode);
        list.addView(group, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return group;
    }

    /** Draws the 3dp link bar over its rows' left edge, inset 10dp, rounded on the right. */
    private static final class LinkedRows extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bar = new Path();
        private final RectF bounds = new RectF();
        private final boolean darkMode;
        private boolean linked;

        LinkedRows(Context context, int color, boolean darkMode) {
            super(context);
            this.darkMode = darkMode;
            setOrientation(VERTICAL);
            paint.setColor(color);
        }

        @Override
        public void onViewAdded(View child) {
            super.onViewAdded(child);
            if (indexOfChild(child) >= 1) styleChildRow(child, darkMode);
        }

        void setLinked(boolean value) {
            if (linked == value) return;
            linked = value;
            invalidate();
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            int inset = dp(getContext(), 10);
            if (!linked || getHeight() <= inset * 2) return;
            float width = dp(getContext(), 3);
            bounds.set(0, inset, width, getHeight() - inset);
            bar.reset();
            bar.addRoundRect(bounds, new float[] { 0, 0, width, width, width, width, 0, 0 }, Path.Direction.CW);
            canvas.drawPath(bar, paint);
        }
    }

    /**
     * Restyles a {@link #row} as a dependent row under its parent: the content is indented 58dp so the
     * icon starts where the parent's title starts, the icon shrinks to 20dp with a 14dp gap, and Zalo
     * icons from {@link #zdsIcon} turn the muted secondary colour (other drawables keep their colours).
     * Views that are not rows are left alone.
     */
    private static void styleChildRow(View row, boolean darkMode) {
        Object title = row.getTag(ROW_TITLE_KEY);
        if (!(title instanceof View) || !(((View) title).getParent() instanceof ViewGroup)) return;
        Context context = row.getContext();
        ViewGroup content = (ViewGroup) ((View) title).getParent();
        content.setPadding(dp(context, 58), content.getPaddingTop(), content.getPaddingRight(),
            content.getPaddingBottom());
        Object icon = row.getTag(ROW_ICON_KEY);
        if (!(icon instanceof View)) return;
        View leading = (View) icon;
        ViewGroup.LayoutParams params = leading.getLayoutParams();
        if (params != null) {
            params.width = dp(context, 20);
            params.height = dp(context, 20);
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) params).rightMargin = dp(context, 14);
            }
            leading.setLayoutParams(params);
        }
        Drawable drawable = leading.getBackground();
        if (drawable != null && ZDS_ICONS.contains(drawable)) drawable.setTint(secondaryText(context, darkMode));
    }

    /**
     * Shows or hides a dependent row (inside {@link #linkedRows} or directly in {@code list}). When
     * animated, the row expands from zero height while fading in and its content slides down from
     * under the row above; collapsing reverses that and ends with GONE. A running animation is
     * cancelled and the new one starts from its current state. Dividers and the link bar are
     * re-trimmed when the row appears and after it is gone, so the bar spans the row while it animates.
     */
    public static void setChildRowVisible(LinearLayout list, View row, boolean visible, boolean animate) {
        SettingsSearch.clearSearchHidden(row);
        Object running = row.getTag(ROW_ANIMATOR_KEY);
        row.setTag(ROW_ANIMATOR_KEY, null);
        if (running instanceof ValueAnimator) ((ValueAnimator) running).cancel();
        boolean shown = row.getVisibility() == View.VISIBLE;
        ViewGroup host = row.getParent() instanceof ViewGroup ? (ViewGroup) row.getParent() : list;
        int width = host.getWidth() - host.getPaddingLeft() - host.getPaddingRight();
        if (!animate || width <= 0 || !row.isAttachedToWindow() || (running == null && shown == visible)) {
            settleChildRow(list, row, visible);
            return;
        }
        float slide = -dp(row.getContext(), CHILD_SLIDE_DP);
        ViewGroup.LayoutParams params = row.getLayoutParams();
        int startHeight = shown ? (params.height >= 0 ? params.height : row.getHeight()) : 0;
        float startAlpha = shown ? row.getAlpha() : 0f;
        float startShift = shown ? childShift(row) : slide;
        int endHeight = 0;
        if (visible) {
            row.setVisibility(View.VISIBLE);
            trimGroupDividers(list);
            row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            endHeight = row.getMeasuredHeight();
        }
        float endAlpha = visible ? 1f : 0f;
        float endShift = visible ? 0f : slide;
        params.height = startHeight;
        row.setLayoutParams(params);
        row.setAlpha(startAlpha);
        setChildShift(row, startShift);
        int targetHeight = endHeight;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(CHILD_ANIMATION_MS);
        animator.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
        animator.addUpdateListener(animation -> {
            float fraction = (float) animation.getAnimatedValue();
            ViewGroup.LayoutParams current = row.getLayoutParams();
            current.height = Math.round(startHeight + (targetHeight - startHeight) * fraction);
            row.setLayoutParams(current);
            row.setAlpha(startAlpha + (endAlpha - startAlpha) * fraction);
            setChildShift(row, startShift + (endShift - startShift) * fraction);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                row.setTag(ROW_ANIMATOR_KEY, null);
                settleChildRow(list, row, visible);
            }
        });
        row.setTag(ROW_ANIMATOR_KEY, animator);
        animator.start();
    }

    private static void settleChildRow(LinearLayout list, View row, boolean visible) {
        SettingsSearch.clearSearchHidden(row);
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params != null && params.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            row.setLayoutParams(params);
        }
        row.setAlpha(1f);
        setChildShift(row, 0f);
        row.setVisibility(visible ? View.VISIBLE : View.GONE);
        trimGroupDividers(list);
    }

    /** Slides the row's contents rather than the row, so the row's own bounds clip them under the row above. */
    private static void setChildShift(View row, float shift) {
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        for (int index = 0; index < group.getChildCount(); index++) group.getChildAt(index).setTranslationY(shift);
    }

    private static float childShift(View row) {
        return row instanceof ViewGroup && ((ViewGroup) row).getChildCount() > 0
            ? ((ViewGroup) row).getChildAt(0).getTranslationY() : 0f;
    }

    private static final class DualBehaviorBinding {
        final Context ctx;
        final AuroraTokens.AuroraPalette pal;
        final String uiLang;
        final LinearLayout wrapper;
        final LinearLayout dualHost;
        final TextView statePill;
        final TextView detailPill;
        final CompoundButton toggle;
        String cleanTitle;
        String whenOn;
        String whenOff;
        LinearLayout dualBlock;
        boolean expanded;

        DualBehaviorBinding(Context ctx, AuroraTokens.AuroraPalette pal, String uiLang,
                LinearLayout wrapper, LinearLayout dualHost, TextView statePill, TextView detailPill,
                CompoundButton toggle, String cleanTitle) {
            this.ctx = ctx;
            this.pal = pal;
            this.uiLang = uiLang;
            this.wrapper = wrapper;
            this.dualHost = dualHost;
            this.statePill = statePill;
            this.detailPill = detailPill;
            this.toggle = toggle;
            this.cleanTitle = cleanTitle;
            this.whenOn = cleanTitle;
            this.whenOff = app.zaxor.extension.zalo.settings.ZaloI18n.whenOffFor(uiLang, cleanTitle, cleanTitle);
        }

        void updateTexts(String label, String note) {
            if (label != null && !label.trim().isEmpty()) this.cleanTitle = label.trim();
            if (note != null && !note.trim().isEmpty()) this.whenOn = note.trim();
            this.whenOff = app.zaxor.extension.zalo.settings.ZaloI18n.whenOffFor(uiLang, this.cleanTitle, this.whenOn);
            if (expanded) rebuildDualBlock();
        }

        void rebuildDualBlock() {
            dualHost.removeAllViews();
            dualBlock = AuroraComponents.makeBehaviorDualBlock(ctx, pal, uiLang, toggle.isChecked(), whenOn, whenOff);
            dualHost.addView(dualBlock, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        void syncState(boolean isOn) {
            statePill.setText(isOn
                ? app.zaxor.aurora.AuroraI18n.labelStateOn(uiLang)
                : app.zaxor.aurora.AuroraI18n.labelStateOff(uiLang));
            int tint = isOn ? pal.success : pal.textSecondary;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(ctx, 9));
            if (isOn) {
                bg.setColor(tint);
                statePill.setTextColor(AuroraTokens.pickOnAccent(tint));
            } else {
                int comp = AuroraTokens.blend(pal.cardBase, tint, pal.dark ? 0.18f : 0.10f);
                bg.setColor(AuroraTokens.withAlpha(tint, pal.dark ? 42 : 24));
                bg.setStroke(Math.max(1, dp(ctx, 1)), AuroraTokens.withAlpha(tint, pal.dark ? 110 : 75));
                statePill.setTextColor(AuroraTokens.ensureReadableInk(tint, comp, 4.6));
            }
            statePill.setBackground(bg);
            if (dualBlock != null) {
                AuroraComponents.updateBehaviorDualBlockState(dualBlock, pal, uiLang, isOn);
            }
        }

        void toggleExpand() {
            expanded = !expanded;
            AuroraMotion.hapticTick(detailPill, pal);
            detailPill.setText(app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang)
                + (expanded ? "  \u25b4" : "  \u25be"));
            if (expanded && dualBlock == null) {
                rebuildDualBlock();
            }
            AuroraMotion.animateExpand(dualHost, expanded, pal);
        }
    }

    private static View switchRow(LinearLayout list, Context context, String title, Drawable icon, boolean checked,
            boolean darkMode, CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout wrapper = (LinearLayout) row(context, title, icon, false, darkMode, null);
        LinearLayout content = (LinearLayout) wrapper.getChildAt(0);
        AuroraTokens.AuroraPalette pal = auroraPalette(context, darkMode);
        String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(context, ZaloEnv.isVietnamese(Patch.CORE, context));

        CompoundButton toggle = zaloSwitch(context, darkMode);
        toggle.setContentDescription(title);
        toggle.setChecked(checked);

        // Micro-pill metadata strip: [ON/OFF] [When ON/OFF ▾]
        LinearLayout pillStrip = new LinearLayout(context);
        pillStrip.setOrientation(LinearLayout.HORIZONTAL);
        pillStrip.setGravity(Gravity.CENTER_VERTICAL);
        pillStrip.setPaddingRelative(dp(context, icon != null ? 56 : 16), 0, dp(context, 16), dp(context, 8));

        TextView statePill = AuroraComponents.makeMicroPill(
            context, pal,
            checked ? app.zaxor.aurora.AuroraI18n.labelStateOn(uiLang)
                : app.zaxor.aurora.AuroraI18n.labelStateOff(uiLang),
            checked ? pal.success : pal.textSecondary, checked);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.setMarginEnd(dp(context, 6));
        pillStrip.addView(statePill, spLp);

        TextView detailPill = AuroraComponents.makeMicroPill(
            context, pal,
            app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang) + "  \u25be",
            pal.accent, false);
        pillStrip.addView(detailPill);

        LinearLayout dualHost = new LinearLayout(context);
        dualHost.setOrientation(LinearLayout.VERTICAL);
        dualHost.setPaddingRelative(dp(context, 14), 0, dp(context, 14), dp(context, 10));
        dualHost.setVisibility(View.GONE);

        DualBehaviorBinding binding = new DualBehaviorBinding(
            context, pal, uiLang, wrapper, dualHost, statePill, detailPill, toggle, title);
        binding.syncState(checked);
        wrapper.setTag(ROW_BEHAVIOR_KEY, binding);
        TextView titleView = rowTitle(wrapper);
        if (titleView != null) titleView.setTag(ROW_BEHAVIOR_KEY, binding);

        detailPill.setClickable(true);
        detailPill.setFocusable(true);
        detailPill.setOnClickListener(v -> binding.toggleExpand());

        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            binding.syncState(isChecked);
            if (listener != null) listener.onCheckedChanged(buttonView, isChecked);
        });

        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.setMarginStart(dp(context, 10));
        content.addView(toggle, toggleParams);

        // Insert pillStrip and expandable dualHost right before the bottom divider
        int insertAt = Math.max(1, wrapper.getChildCount() - 1);
        wrapper.addView(pillStrip, insertAt);
        wrapper.addView(dualHost, insertAt + 1);
        wrapper.setOnClickListener(view -> toggle.setChecked(!toggle.isChecked()));
        list.addView(wrapper);
        return wrapper;
    }

    private static Activity unwrapActivity(Context ctx) {
        Context c = ctx;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return c instanceof Activity ? (Activity) c : null;
    }

    /** Returns the futuristic Aurora X0R luminous stadium toggle (CompoundButton-compatible). */
    private static CompoundButton zaloSwitch(Context context, boolean darkMode) {
        return new ZaloToggle(context, darkMode);
    }

    public static Drawable zdsIcon(Context context, String name, boolean darkMode) {
        if (context == null || name == null || name.isEmpty()) return null;
        String pkg = context.getPackageName();
        String cacheKey = pkg + ':' + name;
        Integer cachedId = ZDS_ICON_ID_CACHE.get(cacheKey);
        int id;
        if (cachedId != null) {
            id = cachedId;
        } else {
            id = context.getResources().getIdentifier("zds_ic_" + name + "_line_24", "drawable", pkg);
            ZDS_ICON_ID_CACHE.putIfAbsent(cacheKey, id);
        }
        if (id == 0) return null;
        try {
            Drawable icon = context.getDrawable(id);
            if (icon == null) return null;
            icon = icon.mutate();
            icon.setTint(accentColor(darkMode));
            ZDS_ICONS.add(icon);
            return icon;
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, "ZaloUi", "icon " + name + " unavailable", failure);
            return null;
        }
    }

    public static TextView rowTitle(View row) {
        Object title = row.getTag(ROW_TITLE_KEY);
        return title instanceof TextView ? (TextView) title : findTextView(row);
    }

    /** {@link #setRowNote(TextView, String, String, int)} in the secondary text colour. */
    public static void setRowNote(TextView title, String label, String note, boolean darkMode) {
        setRowNote(title, label, note, title != null ? secondaryText(title.getContext(), darkMode) : secondaryText(darkMode));
    }

    /**
     * Shows {@code note} as a smaller line under a {@link #row} title, drawn in {@code noteColor}. The note
     * wraps onto as many lines as it needs: the row keeps its own height as a minimum and grows to fit the
     * text (long notes, large system font sizes), with 10dp above and below so the text never touches its edges.
     */
    public static void setRowNote(TextView title, String label, String note, int noteColor) {
        if (title == null) return;
        Context ctx = title.getContext();
        String locLabel = ZaloEnv.localizeIfTurkish(ctx, label == null ? "" : label);
        String locNote = ZaloEnv.localizeIfTurkish(ctx, note == null ? "" : note);
        SpannableString text = new SpannableString(locLabel + "\n" + locNote);
        int start = locLabel.length() + 1;
        text.setSpan(new RelativeSizeSpan(0.8f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(noteColor), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setSingleLine(false);
        title.setMaxLines(Integer.MAX_VALUE);
        title.setEllipsize(null);
        title.setText(text);
        Object bindingObj = title.getTag(ROW_BEHAVIOR_KEY);
        if (bindingObj instanceof DualBehaviorBinding) {
            ((DualBehaviorBinding) bindingObj).updateTexts(locLabel, locNote);
        }
        ViewGroup.LayoutParams textParams = title.getLayoutParams();
        if (textParams != null && textParams.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            textParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            title.setLayoutParams(textParams);
        }
        if (!(title.getParent() instanceof LinearLayout)) return;
        LinearLayout content = (LinearLayout) title.getParent();
        ViewGroup.LayoutParams rowParams = content.getLayoutParams();
        if (rowParams == null || rowParams.height <= 0) return;
        content.setMinimumHeight(rowParams.height);
        rowParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        content.setLayoutParams(rowParams);
        int vertical = dp(title.getContext(), 10);
        content.setPadding(content.getPaddingLeft(), vertical, content.getPaddingRight(), vertical);
    }

    /**
     * Hide the separator under the last visible row of each group, like Zalo's own lists. Rows inside
     * {@link #linkedRows} count as rows of the list; while linked, the separators between them are hidden.
     */
    public static void trimGroupDividers(LinearLayout list) {
        List<View> children = new ArrayList<>();
        List<LinkedRows> linkedGroups = new ArrayList<>();
        for (int index = 0; index < list.getChildCount(); index++) {
            View child = list.getChildAt(index);
            if (!(child instanceof LinkedRows)) {
                children.add(child);
                continue;
            }
            LinkedRows group = (LinkedRows) child;
            linkedGroups.add(group);
            if (group.getVisibility() == View.GONE) continue;
            for (int inner = 0; inner < group.getChildCount(); inner++) children.add(group.getChildAt(inner));
        }
        View lastRow = null;
        for (int index = 0; index <= children.size(); index++) {
            View child = index < children.size() ? children.get(index) : null;
            if (child != null && child.getVisibility() == View.GONE) continue;
            Object divider = child == null ? null : child.getTag(ROW_DIVIDER_KEY);
            if (child != null && divider instanceof View) {
                if (lastRow != null) ((View) lastRow.getTag(ROW_DIVIDER_KEY)).setVisibility(View.VISIBLE);
                lastRow = child;
                continue;
            }
            if (lastRow != null) ((View) lastRow.getTag(ROW_DIVIDER_KEY)).setVisibility(View.GONE);
            lastRow = null;
        }
        for (LinkedRows group : linkedGroups) {
            View previous = null;
            int visibleRows = 0;
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                if (child.getVisibility() == View.GONE) continue;
                visibleRows++;
                Object divider = previous == null ? null : previous.getTag(ROW_DIVIDER_KEY);
                if (divider instanceof View) ((View) divider).setVisibility(View.GONE);
                previous = child;
            }
            group.setLinked(group.getVisibility() != View.GONE && visibleRows > 1);
        }
    }

    /** View tag of the title in {@link #page}'s top bar, for pages that change their title while open. */
    public static final String PAGE_TITLE_TAG = "zaxor-page-title";

    public static Dialog page(Context context, String title, boolean darkMode) {
        AuroraConfig cfg = AuroraConfig.load(context);
        AuroraTokens.AuroraPalette p = auroraPalette(context, darkMode);
        Dialog page = new Dialog(context);
        page.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout screen = new LinearLayout(context);
        screen.setOrientation(LinearLayout.VERTICAL);
        String effLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(context, ZaloEnv.isVietnamese(Patch.CORE, context));
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(screen, effLang);
        screen.setBackground(AuroraGraphics.makeCanvasBackground(p));
        screen.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(context, 8), dp(context, 4), dp(context, 12), dp(context, 4));
        bar.setBackgroundColor(AuroraTokens.withAlpha(p.dockBg, p.dark ? 220 : 235));

        View backBtn = AuroraComponents.makeIconButton(context, p, AuroraGraphics.Icon.BACK,
            p.textPrimary, app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_BACK),
            v -> page.dismiss());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48));
        backLp.setMarginEnd(dp(context, 10));
        bar.addView(backBtn, backLp);

        TextView pageTitle = label(context, title, darkMode);
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        pageTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pageTitle.setTextColor(p.textPrimary);
        pageTitle.setSingleLine(true);
        pageTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        pageTitle.setTag(PAGE_TITLE_TAG);
        bar.addView(pageTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView badge = new TextView(context);
        badge.setText("Aurora v5");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        badge.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        badge.setTextColor(p.accentInk);
        badge.setPadding(dp(context, 9), dp(context, 3), dp(context, 9), dp(context, 3));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(AuroraTokens.withAlpha(p.accent, p.dark ? 40 : 26));
        badgeBg.setCornerRadius(dp(context, 10));
        badgeBg.setStroke(Math.max(1, px(context, 0.8f)), AuroraTokens.withAlpha(p.accent, 115));
        badge.setBackground(badgeBg);
        bar.addView(badge);

        screen.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56)));

        View topHairline = new View(context);
        topHairline.setBackgroundColor(p.divider);
        screen.addView(topHairline, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, px(context, 0.75f))));

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(0x00000000);
        scroll.setClipToPadding(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(context, 18));
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout list = new LinearLayout(context);
        list.setTag("zaxor-list");
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 28));
        scroll.addView(list);
        screen.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        page.setContentView(screen);

        Window window = page.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(p.bgTop));
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(window, p, cfg);
        }
        return page;
    }

    /**
     * Aurora X0R glass two-button confirmation. Back, a tap outside and the negative button all run
     * {@code onNegative}; exactly one of the two callbacks runs.
     */
    public static Dialog confirm(Context context, boolean darkMode, String title, String message,
            String negative, String positive, Runnable onNegative, Runnable onPositive) {
        Activity act = unwrapActivity(context);
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            act = ZaloEnv.topActivity(context);
        }
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return null;
        }
        context = act;
        AuroraConfig cfg = AuroraConfig.load(context);
        AuroraTokens.AuroraPalette p = auroraPalette(context, darkMode);
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        boolean[] decided = { false };
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 20), dp(context, 22), dp(context, 20), dp(context, 18));
        box.setBackground(AuroraGraphics.makeGlassCard(context, p, true, false, 0));

        TextView heading = label(context, title, darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTextColor(p.textPrimary);
        heading.setTypeface(android.graphics.Typeface.create(heading.getTypeface(), android.graphics.Typeface.BOLD));
        box.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView body = label(context, message, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(p.textSecondary);
        body.setLineSpacing(0f, 1.25f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = dp(context, 8);
        bodyParams.bottomMargin = dp(context, 18);
        box.addView(body, bodyParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView later = AuroraComponents.makeButton(context, p, ZaloEnv.localizeIfTurkish(context, negative), 1, view -> dialog.cancel());
        TextView now = AuroraComponents.makeButton(context, p, ZaloEnv.localizeIfTurkish(context, positive), 0, view -> {
            if (decided[0]) return;
            decided[0] = true;
            dialog.dismiss();
            if (onPositive != null) onPositive.run();
        });
        actions.addView(later);
        LinearLayout.LayoutParams nowParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nowParams.leftMargin = dp(context, 10);
        actions.addView(now, nowParams);
        box.addView(actions);

        dialog.setOnCancelListener(view -> {
            if (decided[0]) return;
            decided[0] = true;
            if (onNegative != null) onNegative.run();
        });
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            window.setDimAmount(p.dark ? 0.65f : 0.42f);
            AuroraMotion.applyWindowBlurIfSupported(window, p, AuroraMotion.dp(context, 24));
            AuroraMotion.applyHighRefreshRate(window, cfg);
        }
        try {
            dialog.show();
        } catch (android.view.WindowManager.BadTokenException | IllegalStateException failure) {
            return null;
        }
        if (window != null) {
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(context, 36), dp(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        AuroraMotion.animateBottomSheetEnter(box, p);
        return dialog;
    }

    /** Integer index callback for Aurora Glass single-choice & action sheets. */
    public interface IntCallback {
        void onSelect(int index);
    }

    /** String submission callback for Aurora Glass text-input sheets. */
    public interface StringCallback {
        void onSubmit(String text);
    }

    /** Opens an Aurora X0R v5.0 Spatial Glass single-choice / action bottom sheet (replacing stock AlertDialogs). */
    public static void showGlassSingleChoice(Context context, String title, String subtitle,
            String[] items, int checkedIndex, IntCallback onPicked) {
        Activity act = unwrapActivity(context);
        if (act == null) act = ZaloEnv.topActivity(context);
        if (act == null || act.isFinishing() || act.isDestroyed() || items == null) return;
        List<AuroraComponents.SheetAction> actions = new ArrayList<>(items.length);
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            String raw = items[i] != null ? items[i] : "";
            String rowTitle = raw;
            String rowSub = null;
            int nl = raw.indexOf('\n');
            if (nl > 0) {
                rowTitle = raw.substring(0, nl).trim();
                rowSub = raw.substring(nl + 1).trim();
            }
            Runnable click = () -> {
                if (onPicked != null) onPicked.onSelect(idx);
            };
            if (checkedIndex >= 0) {
                actions.add(AuroraComponents.SheetAction.choice(rowTitle, rowSub, i == checkedIndex, click));
            } else {
                actions.add(AuroraComponents.SheetAction.of(rowTitle, rowSub, click));
            }
        }
        AuroraComponents.showGlassActionSheet(act, brandSpec(act), title, subtitle, actions, null, null);
    }

    /** Opens an Aurora X0R v5.0 Spatial Glass text input bottom sheet. */
    public static void showGlassInput(Context context, String title, String subtitle,
            String hint, String prefill, int inputType, int maxLen, String okText,
            StringCallback onSubmit) {
        Activity act = unwrapActivity(context);
        if (act == null) act = ZaloEnv.topActivity(context);
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        AuroraComponents.showGlassInputModal(act, brandSpec(act), title, subtitle, hint, prefill,
            inputType, maxLen, okText, raw -> {
                if (onSubmit != null) onSubmit.onSubmit(raw);
            });
    }

    /** A luminous Aurora glass banner with an info icon, a message and one action button. */
    public static View banner(Context context, String message, String action, boolean darkMode, Runnable onAction) {
        AuroraTokens.AuroraPalette p = auroraPalette(context, darkMode);
        LinearLayout strip = new LinearLayout(context);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        strip.setBackground(AuroraGraphics.makeGlassCard(context, p, true, false, p.warning));
        Drawable icon = zdsIcon(context, "info_circle", darkMode);
        if (icon != null) {
            icon.setTint(p.warning);
            View leading = new View(context);
            leading.setBackground(icon);
            LinearLayout.LayoutParams leadingParams = new LinearLayout.LayoutParams(dp(context, 22), dp(context, 22));
            leadingParams.rightMargin = dp(context, 12);
            strip.addView(leading, leadingParams);
        }
        TextView text = label(context, message, darkMode);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        text.setTextColor(p.textPrimary);
        strip.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView button = AuroraComponents.makeButton(context, p, ZaloEnv.localizeIfTurkish(context, action), 0, view -> onAction.run());
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.leftMargin = dp(context, 10);
        strip.addView(button, buttonParams);
        return strip;
    }

    private static TextView pill(Context context, String value, int fill, int textColor, boolean darkMode) {
        TextView pill = label(context, value, darkMode);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pill.setTextColor(textColor);
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setPadding(dp(context, 16), dp(context, 9), dp(context, 16), dp(context, 9));
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(dp(context, 18));
        pill.setBackground(background);
        pill.setClickable(true);
        return pill;
    }

    // ==================== building blocks for custom dialogs ====================

    /** A Zalo-font label (RobotoTextView + custom font), 16sp, theme text colour. */
    public static TextView text(Context context, String value, boolean darkMode) {
        return label(context, value, darkMode);
    }

    /** Zalo's design-system switch, or the look-alike fallback. */
    public static CompoundButton switchButton(Context context, boolean darkMode) {
        return zaloSwitch(context, darkMode);
    }

    /** The rounded buttons of {@link #confirm}: blue filled when {@code primary}, else grey. */
    public static TextView button(Context context, String value, boolean primary, boolean darkMode) {
        return primary ? pill(context, value, accentColor(darkMode), onAccentColor(darkMode), darkMode)
            : pill(context, value, darkMode ? 0xFF34363A : 0xFFEAEDF0, textColor(context, darkMode), darkMode);
    }

    /** Theme resource for platform {@link android.app.AlertDialog.Builder} matching Zalo's Light/Dark mode. */
    public static int dialogTheme(boolean darkMode) {
        return darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    /**
     * Styles a {@link CheckBox} placed inside a dark/light {@link android.app.AlertDialog} so its
     * label and checkbox outline remain high-contrast even when Zalo's Activity theme resolves light
     * text attributes onto a dark alert card (Issue #113).
     */
    public static void styleDialogCheckBox(CheckBox cb, Context context, boolean darkMode) {
        if (cb == null || context == null) return;
        cb.setTextColor(primaryText(context, darkMode));
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        int padV = px(context, 7);
        cb.setPaddingRelative(px(context, 6), padV, px(context, 4), padV);
        int unchecked = darkMode ? 0xFFB8C4D4 : 0xFF5A687A;
        int accent = accentColor(darkMode);
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },
            new int[] { }
        };
        cb.setButtonTintList(new ColorStateList(states, new int[] { accent, unchecked }));
    }

    /**
     * Styles an {@link EditText} placed inside a dark/light {@link android.app.AlertDialog} with
     * readable text, readable hint color, and a subtle rounded border box (Issue #113).
     */
    public static void styleDialogEditText(EditText edit, Context context, boolean darkMode) {
        if (edit == null || context == null) return;
        edit.setTextColor(primaryText(context, darkMode));
        edit.setHintTextColor(secondaryText(darkMode));
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(px(context, 10));
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF3F6FA);
        bg.setStroke(Math.max(1, px(context, 1)), darkMode ? 0xFF3A4352 : 0xFFD0D9E6);
        edit.setBackground(bg);
        int ph = px(context, 12);
        int pv = px(context, 10);
        edit.setPaddingRelative(ph, pv, ph, pv);
    }

    /** Background of {@link #confirm}'s box. */
    public static int dialogColor(Context context, boolean darkMode) {
        return darkMode ? sectionColor(context, true) : 0xFFFFFFFF;
    }

    public static int surface(Context context, boolean darkMode) {
        return surfaceColor(context, darkMode);
    }

    public static int section(Context context, boolean darkMode) {
        return sectionColor(context, darkMode);
    }

    public static int divider(Context context, boolean darkMode) {
        return dividerColor(context, darkMode);
    }

    public static int primaryText(Context context, boolean darkMode) {
        return textColor(context, darkMode);
    }

    /** Secondary text (notes, values) using Aurora palette when Context is available. */
    public static int secondaryText(Context context, boolean darkMode) {
        return auroraPalette(context, darkMode).textSecondary;
    }

    /** Secondary text (notes, values). */
    public static int secondaryText(boolean darkMode) {
        return darkMode ? 0xFFA3A9B1 : 0xFF6B7280;
    }

    /** Zalo blue, or the Custom accent color when one is in effect: icons, selection, the switch-on colour. */
    public static int accentColor(boolean darkMode) {
        return brand(darkMode ? BLUE_DARK : BLUE);
    }

    /** Text and icons on an {@link #accentColor} fill: white, or black on a light accent. */
    public static int onAccentColor(boolean darkMode) {
        return AccentColor.uiOnColor(accentColor(darkMode), 0xFFFFFFFF);
    }

    /** Group heading colour of {@link #addGroup}. */
    public static int groupColor(boolean darkMode) {
        return brand(darkMode ? BLUE_DARK : GROUP_BLUE);
    }

    /** Any stock blue of Zaxor's screens, moved onto the Custom accent color when one is in effect. */
    public static int brand(int stock) {
        try {
            return AccentColor.uiColor(stock);
        } catch (LinkageError failure) {
            return stock;
        }
    }

    /** {@code value} dp in pixels, rounded. */
    public static int px(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    static int attrColor(Context context, String name, int fallback) {
        int attribute = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        return attribute == 0 ? fallback : themeColor(context, attribute, fallback);
    }
}
