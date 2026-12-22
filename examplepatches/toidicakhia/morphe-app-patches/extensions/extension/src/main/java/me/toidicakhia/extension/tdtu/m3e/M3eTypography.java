package me.toidicakhia.extension.tdtu.m3e;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

/**
 * Pure-Android Material 3 Expressive typography scale supporting emphasized variable font
 * weights (400..900 on API 28+, graceful sans-serif fallbacks on API 23..27) and tabular
 * lining numerals for schedules, grades, and tuition tables.
 */
public final class M3eTypography {

    public enum Role {
        DISPLAY_MEDIUM(30f, 800, -0.025f, 1.15f),
        HEADLINE_LARGE(28f, 800, -0.025f, 1.18f),
        HEADLINE_MEDIUM(22f, 700, -0.02f, 1.22f),
        TITLE_LARGE(19f, 700, -0.01f, 1.26f),
        TITLE_MEDIUM(16f, 700, 0f, 1.30f),
        TITLE_SMALL(14.5f, 700, 0f, 1.32f),
        BODY_LARGE(15f, 400, 0.005f, 1.40f),
        BODY_MEDIUM(13.5f, 400, 0.01f, 1.38f),
        BODY_SMALL(12.5f, 400, 0.01f, 1.35f),
        LABEL_LARGE(13.5f, 700, 0.01f, 1.25f),
        LABEL_MEDIUM(12f, 700, 0.02f, 1.25f),
        LABEL_SMALL(11f, 700, 0.03f, 1.22f);

        public final float sizeSp;
        public final int weight;
        public final float letterSpacingEm;
        public final float lineHeightMultiplier;

        Role(float sizeSp, int weight, float letterSpacingEm, float lineHeightMultiplier) {
            this.sizeSp = sizeSp;
            this.weight = weight;
            this.letterSpacingEm = letterSpacingEm;
            this.lineHeightMultiplier = lineHeightMultiplier;
        }
    }

    private static final Map<Integer, Typeface> TYPEFACE_CACHE = new HashMap<>();

    private M3eTypography() {
    }

    public static Typeface typeface(int weight) {
        int clamped = Math.max(400, Math.min(900, Math.round(weight / 100f) * 100));
        synchronized (TYPEFACE_CACHE) {
            Typeface cached = TYPEFACE_CACHE.get(clamped);
            if (cached != null) {
                return cached;
            }
            Typeface resolved;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                resolved = Api28TypefaceHelper.create(clamped);
            } else if (clamped >= 800) {
                Typeface black = Typeface.create("sans-serif-black", Typeface.NORMAL);
                resolved = black != null ? black : Typeface.DEFAULT_BOLD;
            } else if (clamped >= 650) {
                resolved = Typeface.create("sans-serif", Typeface.BOLD);
            } else if (clamped >= 500) {
                resolved = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            } else {
                resolved = Typeface.create("sans-serif", Typeface.NORMAL);
            }
            if (resolved == null) {
                resolved = clamped >= 650 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
            }
            TYPEFACE_CACHE.put(clamped, resolved);
            return resolved;
        }
    }

    @TargetApi(Build.VERSION_CODES.P)
    private static final class Api28TypefaceHelper {
        static Typeface create(int weight) {
            return Typeface.create(Typeface.SANS_SERIF, weight, false);
        }
    }

    public static void apply(TextView tv, Role role, int color) {
        if (tv == null || role == null) {
            return;
        }
        apply(tv, role, color, role.weight);
    }

    public static void apply(TextView tv, Role role, int color, int weightOverride) {
        if (tv == null || role == null) {
            return;
        }
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, role.sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(typeface(weightOverride));
        tv.setLetterSpacing(role.letterSpacingEm);
        tv.setLineSpacing(0f, role.lineHeightMultiplier);
    }

    public static void applyTabular(TextView tv) {
        if (tv == null) {
            return;
        }
        tv.setFontFeatureSettings("tnum");
    }

    public static TextView text(Context ctx, String str, Role role, int color) {
        TextView tv = new TextView(ctx);
        if (str != null) {
            tv.setText(str);
        }
        apply(tv, role != null ? role : Role.BODY_MEDIUM, color);
        return tv;
    }

    public static TextView tabularText(Context ctx, String str, Role role, int color) {
        TextView tv = text(ctx, str, role, color);
        applyTabular(tv);
        return tv;
    }
}
