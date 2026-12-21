package dev.filmcraft.extension.neofilm;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.drawable.GradientDrawable;

/**
 * Version-aware UI design tokens for FilmCraft's injected modals.
 *
 * Preserves the classic charcoal (#151518 / #1C1C1F) and orange-amber (#FF6D00 / #D4AF37)
 * styling on NeoFilm 1.6.5 (build 52) and 1.6.6 (build 53), while matching NeoFilm 1.7.1's
 * (build 55+) Stealth Magnesium (#141416 / #1F1F24), 0.8dp hairline borders (#1CFFFFFF),
 * 12dp/20dp radii, and warm amber (#FF9F1C) design system.
 */
final class NeoFilmUiTheme {
    static final int MODERN_UI_MIN_VERSION_CODE = 55;

    static final NeoFilmUiTheme LEGACY = new NeoFilmUiTheme(
        false,
        0xFF151518, // bgSheet
        0x00000000, // bgHeader (transparent over sheet)
        0xFF1C1C1F, // bgCard
        0xFF121215, // bgInput
        0xFF232329, // bgPill
        0xFF2C2C33, // border
        0xFF28282D, // divider
        0xFFFF6D00, // amber
        0xFFFF9E40, // amberLight
        0x26FF6D00, // amberBg
        0x80FF6D00, // amberBorder
        0xFFD4AF37, // gold
        0xFFF2F2F7, // textPrimary
        0xFF9898A0, // textSecondary
        0xFF72727A, // textDim
        0xFFB0B0B8, // switchThumbOff
        0x66FF6D00, // switchTrackOn
        0xFF34343C, // switchTrackOff
        0xFF141418, // infoDialogBg
        0xFF1D1D23, // infoCardBg
        0xFF33333C, // infoBorder
        0xFFD4AF37, // infoAccent
        0xFFE2DDD5, // infoBodyText
        0xFF9E9A92, // infoMutedText
        18f,        // sheetRadiusDp
        14f,        // cardRadiusDp
        8f,         // pillRadiusDp
        1.0f,       // strokeDp
        14,         // cardPadHDp
        10,         // cardPadVDp
        true,       // showHeaderEmblem
        32,         // closeBtnSizeDp
        "•"         // separator
    );

    static final NeoFilmUiTheme MODERN_171 = new NeoFilmUiTheme(
        true,
        0xFF141416, // bgSheet (y9/f0.c)
        0xFF1A1A1E, // bgHeader (Stealth Magnesium header band)
        0xFF1F1F24, // bgCard (s9/a.j(false))
        0xFF141418, // bgInput
        0x14FFFFFF, // bgPill (8% white subtle surface)
        0x1CFFFFFF, // border (11% white hairline, s9/a.a(false))
        0x1AFFFFFF, // divider (10% white, s9/a.k)
        0xFFFF9F1C, // amber (s9/a.c)
        0xFFFFB347, // amberLight
        0x2EFF9F1C, // amberBg (18% amber, s9/a.d)
        0x80FF9F1C, // amberBorder (50% amber, y9/f0.a AMBER)
        0xFFFF9F1C, // gold/pro accent
        0xFFEBEBF5, // textPrimary (y9/i.k)
        0xFF8E8E93, // textSecondary (y9/f0.d)
        0xFF5A5A62, // textDim (s9/a.j)
        0xFF8E8E93, // switchThumbOff
        0x59FF9F1C, // switchTrackOn
        0xFF2C2C32, // switchTrackOff
        0xFF141416, // infoDialogBg
        0xFF1F1F24, // infoCardBg
        0x1CFFFFFF, // infoBorder
        0xFFFF9F1C, // infoAccent
        0xFFDCDCE2, // infoBodyText (s9/a.i)
        0xFF8E8E93, // infoMutedText
        20f,        // sheetRadiusDp (y9/f0.c)
        12f,        // cardRadiusDp (s9/a.a)
        8f,         // pillRadiusDp (y9/f0.a)
        0.8f,       // strokeDp (s9/a.b)
        16,         // cardPadHDp (y9/f0.d)
        10,         // cardPadVDp (y9/f0.d)
        false,      // showHeaderEmblem (clean 1.7.1 y9/i.a header)
        28,         // closeBtnSizeDp (y9/i.a)
        "·"         // separator (y9/f0.e)
    );

    final boolean isModern;
    final int bgSheet;
    final int bgHeader;
    final int bgCard;
    final int bgInput;
    final int bgPill;
    final int border;
    final int divider;
    final int amber;
    final int amberLight;
    final int amberBg;
    final int amberBorder;
    final int gold;
    final int textPrimary;
    final int textSecondary;
    final int textDim;
    final int switchThumbOff;
    final int switchTrackOn;
    final int switchTrackOff;
    final int infoDialogBg;
    final int infoCardBg;
    final int infoBorder;
    final int infoAccent;
    final int infoBodyText;
    final int infoMutedText;
    final float sheetRadiusDp;
    final float cardRadiusDp;
    final float pillRadiusDp;
    final float strokeDp;
    final int cardPadHDp;
    final int cardPadVDp;
    final boolean showHeaderEmblem;
    final int closeBtnSizeDp;
    final String separator;

    private NeoFilmUiTheme(
        boolean isModern,
        int bgSheet,
        int bgHeader,
        int bgCard,
        int bgInput,
        int bgPill,
        int border,
        int divider,
        int amber,
        int amberLight,
        int amberBg,
        int amberBorder,
        int gold,
        int textPrimary,
        int textSecondary,
        int textDim,
        int switchThumbOff,
        int switchTrackOn,
        int switchTrackOff,
        int infoDialogBg,
        int infoCardBg,
        int infoBorder,
        int infoAccent,
        int infoBodyText,
        int infoMutedText,
        float sheetRadiusDp,
        float cardRadiusDp,
        float pillRadiusDp,
        float strokeDp,
        int cardPadHDp,
        int cardPadVDp,
        boolean showHeaderEmblem,
        int closeBtnSizeDp,
        String separator
    ) {
        this.isModern = isModern;
        this.bgSheet = bgSheet;
        this.bgHeader = bgHeader;
        this.bgCard = bgCard;
        this.bgInput = bgInput;
        this.bgPill = bgPill;
        this.border = border;
        this.divider = divider;
        this.amber = amber;
        this.amberLight = amberLight;
        this.amberBg = amberBg;
        this.amberBorder = amberBorder;
        this.gold = gold;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
        this.textDim = textDim;
        this.switchThumbOff = switchThumbOff;
        this.switchTrackOn = switchTrackOn;
        this.switchTrackOff = switchTrackOff;
        this.infoDialogBg = infoDialogBg;
        this.infoCardBg = infoCardBg;
        this.infoBorder = infoBorder;
        this.infoAccent = infoAccent;
        this.infoBodyText = infoBodyText;
        this.infoMutedText = infoMutedText;
        this.sheetRadiusDp = sheetRadiusDp;
        this.cardRadiusDp = cardRadiusDp;
        this.pillRadiusDp = pillRadiusDp;
        this.strokeDp = strokeDp;
        this.cardPadHDp = cardPadHDp;
        this.cardPadVDp = cardPadVDp;
        this.showHeaderEmblem = showHeaderEmblem;
        this.closeBtnSizeDp = closeBtnSizeDp;
        this.separator = separator;
    }

    static NeoFilmUiTheme forVersion(int versionCode, String versionName) {
        if (versionCode >= MODERN_UI_MIN_VERSION_CODE) {
            return MODERN_171;
        }
        if (versionName != null && (versionName.startsWith("1.7.") || versionName.startsWith("1.8.") || versionName.startsWith("2."))) {
            return MODERN_171;
        }
        return LEGACY;
    }

    @SuppressWarnings("deprecation")
    static NeoFilmUiTheme resolve(Context context) {
        if (context == null) {
            return LEGACY;
        }
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (info != null) {
                return forVersion(info.versionCode, info.versionName);
            }
        } catch (Exception ignored) {
        }
        return LEGACY;
    }

    int strokePx(float density) {
        return Math.max(1, Math.round(strokeDp * density));
    }

    GradientDrawable topRoundedHeader(float density) {
        float r = sheetRadiusDp * density;
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgHeader);
        gd.setCornerRadii(new float[] { r, r, r, r, 0f, 0f, 0f, 0f });
        return gd;
    }
}
