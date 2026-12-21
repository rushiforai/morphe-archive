package app.southstar21.extension.instagram.look;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;

import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.instagram.Health;

/**
 * Works out the corner radii Look puts in the table for Corners and Buttons, the radii of the text
 * buttons Instagram draws in code, and the radii the studio's previews draw.
 *
 * The patch gives every drawable and style corner radius its own look_radius_&lt;dp&gt; dimen
 * holding Instagram's value (look_radius_pill_&lt;dp&gt; for pills, which stay as they are), so
 * those change without touching other uses of the same size. Instagram's build merged dimens that
 * share a value, so a plain dimen is only changed when it is a radius everywhere, which leaves
 * the snackbar's.
 */
public final class Shapes {
    private Shapes() {
    }

    /** One of Instagram's dimen resources and its new value as TypedValue complex data. */
    public static final class Override {
        public final String name;
        public final int id;
        public final int complex;

        public Override(String name, int id, int complex) {
            this.name = name;
            this.id = id;
            this.complex = complex;
        }
    }

    /*
     * Left out because they are also sizes: the 22dp ai_agent_share_profile_sticker_padding (avatar
     * ring sizes, a card padding, text sizes), the 25dp composer radius (margins, a width), the
     * 27dp asset_search_icon_width (button sizes), the 21dp audio_bar_margin_bottom (a view size in
     * code), the 100dp ad_not_delivering_thumbnail_height (a padding, widths), the 75dp
     * carrera_shimmer_pill_width (a margin in code) and the 2.7dp highlight_cover_corner_radius (a
     * story ring width in code). igds_chip_radius is radius only but a pill, which stays as it is.
     */
    /** 0dp: the snackbar background, its only use. Square keeps it sharp; Soft and Round round it. */
    private static final String SNACKBAR = "design_snackbar_background_corner_radius";
    private static final float SNACKBAR_SOFT_DP = 8f;
    private static final float SNACKBAR_ROUND_DP = 16f;

    private static final String LOOK_PREFIX = "look_radius_";
    private static final String LOOK_PILL_PREFIX = "look_radius_pill_";
    /** Text button drawables get their own radius dimens, so Buttons can set them apart from Corners. */
    private static final String LOOK_BUTTON_PREFIX = "look_radius_btn_";
    private static final float SOFT = 1.5f;
    /** Round adds half of a corner's radius on top of Soft, counting at most this much of it. */
    private static final float ROUND_EXTRA_FROM_DP = 12f;
    private static final float MAX_DP = 60f;
    private static final float PILL_FROM_DP = 99f;
    static final float SQUARE_DP = 2f;
    static final float ROUNDER_DP = 12f;
    /** Far past half of any button's height, which is where a corner stops being a corner. */
    private static final float BUTTON_PILL_DP = 200f;

    /** Every dimen override for {@code values}, from Instagram's own ({@code dimens}, type "dimen"). Pure. */
    public static List<Override> compute(LookSettings.Values values, ResourceScan dimens) {
        List<Override> out = new ArrayList<>();
        if (values == null || dimens == null) return out;
        boolean cornersOn = values.corners != LookSettings.CORNERS_INSTAGRAM;
        if (!cornersOn && values.buttons == LookSettings.BUTTONS_INSTAGRAM) return out;
        for (int i = 0; i < dimens.names.length; i++) {
            String name = dimens.names[i];
            if (!name.startsWith(LOOK_PREFIX) || name.startsWith(LOOK_PILL_PREFIX)) continue;
            boolean button = name.startsWith(LOOK_BUTTON_PREFIX);
            if (!cornersOn && !button) continue;
            int now = dimens.day[i];
            if (!isDimension(now) || (now & 0xF) != TypedValue.COMPLEX_UNIT_DIP) continue;
            float v = complexToFloat(now);
            float to = button ? buttonRadius(values, v) : scaled(values.corners, v);
            if (Math.abs(to - v) < 0.01f) continue;
            out.add(new Override(name, dimens.ids[i], encode(to, TypedValue.COMPLEX_UNIT_DIP)));
        }
        int i = cornersOn ? dimens.indexOf(SNACKBAR) : -1;
        if (i >= 0 && isDimension(dimens.day[i]) && (dimens.day[i] & 0xF) == TypedValue.COMPLEX_UNIT_DIP) {
            float v = complexToFloat(dimens.day[i]);
            float to = v > 0f ? scaled(values.corners, v)
                    : values.corners == LookSettings.CORNERS_SOFT ? SNACKBAR_SOFT_DP
                    : values.corners == LookSettings.CORNERS_ROUND ? SNACKBAR_ROUND_DP : v;
            if (Math.abs(to - v) >= 0.01f) {
                out.add(new Override(SNACKBAR, dimens.ids[i], encode(to, TypedValue.COMPLEX_UNIT_DIP)));
            }
        }
        return out;
    }

    /** A real dimension: complex data with a known unit (a plain 0 is a reference or unset). */
    private static boolean isDimension(int data) {
        return data != 0 && (data & 0xF) <= TypedValue.COMPLEX_UNIT_MM;
    }

    // Same arithmetic as TypedValue.complexToFloat.
    private static final float[] RADIX_MULTS = {1f / (1 << 8), 1f / (1 << 15), 1f / (1 << 23),
            (float) (1.0 / (1L << 31))};

    static float complexToFloat(int data) {
        return (data & 0xFFFFFF00) * RADIX_MULTS[(data >> 4) & 3];
    }

    /** Float and unit to complex data: the radix with the most fraction bits that fits 24 bits. */
    static int encode(float value, int unit) {
        int[] frac = {23, 15, 7, 0};
        int[] radix = {3, 2, 1, 0};
        for (int r = 0; r < 4; r++) {
            long m = Math.round((double) value * (1L << frac[r]));
            if (m >= -0x800000L && m <= 0x7FFFFFL) {
                return (int) ((m & 0xFFFFFF) << 8) | (radix[r] << 4) | unit;
            }
        }
        return unit;
    }

    /**
     * New radius in dp for a drawable or style corner of {@code v} dp (not a pill). Soft is 1.5x.
     * Round is Soft plus half the radius up to 12dp: 2x for small corners, then 6dp more than
     * Soft. Both stop at 60dp and never make a corner less round. Square is 2dp at most and
     * never makes a sharp corner round.
     */
    static float scaled(int corners, float v) {
        if (v <= 0f) return v;
        switch (corners) {
            case LookSettings.CORNERS_SOFT:
                return Math.max(v, Math.min(v * SOFT, MAX_DP));
            case LookSettings.CORNERS_ROUND:
                return Math.max(v, Math.min(v * SOFT + Math.min(v, ROUND_EXTRA_FROM_DP) * 0.5f, MAX_DP));
            case LookSettings.CORNERS_SQUARE:
                return Math.min(v, SQUARE_DP);
            default:
                return v;
        }
    }

    /**
     * New radius in dp for a text button's drawable corner of {@code v} dp. Instagram's buttons
     * follow Corners like everything else; the others set them apart. A sharp corner stays sharp.
     */
    static float buttonRadius(LookSettings.Values values, float v) {
        if (v <= 0f) return v;
        switch (values.buttons) {
            case LookSettings.BUTTONS_ROUNDER:
                return Math.max(scaled(values.corners, v), ROUNDER_DP);
            case LookSettings.BUTTONS_PILL:
                return BUTTON_PILL_DP;
            case LookSettings.BUTTONS_SQUARE:
                return Math.min(v, SQUARE_DP);
            default:
                return scaled(values.corners, v);
        }
    }

    /**
     * The radius in dp a corner Instagram draws at {@code dp} gets with {@code values}, for the
     * studio's previews. Pills stay pills. Pure.
     */
    public static float previewRadius(LookSettings.Values values, float dp) {
        if (values == null || values.corners == LookSettings.CORNERS_INSTAGRAM) return dp;
        if (dp >= PILL_FROM_DP) return dp;
        return scaled(values.corners, dp);
    }

    /* The code-drawn text buttons: the patch sends their drawRoundRect here. */
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Button shapes");
    /** 0 not read yet, 1 nothing to change (Instagram's corners and buttons), 2 Look's shapes. */
    private static volatile int buttonMode;
    private static volatile boolean buttonsFailed;
    private static int buttons;
    private static int corners;
    private static float density;

    /**
     * From Application.onCreate: reads Buttons and Corners now, as the table is, so a code-drawn
     * button first drawn after a change and "Restart later" keeps the shape of the table's buttons.
     */
    static void readButtonsAtStart() {
        buttonMode();
    }

    private static int buttonMode() {
        int m = buttonMode;
        if (m == 0) {
            m = 1;
            try {
                if (LookEngine.supported() && LookPatch.SETTINGS.isActive()) {
                    buttons = LookSettings.BUTTONS.get();
                    corners = LookSettings.CORNERS.get();
                    density = android.content.res.Resources.getSystem().getDisplayMetrics().density;
                    // Corners round these too, like the buttons in the table.
                    if (buttons != LookSettings.BUTTONS_INSTAGRAM || corners != LookSettings.CORNERS_INSTAGRAM) {
                        m = 2;
                    }
                }
            } catch (Throwable t) {
                buttonsFailed = true;
                Health.report(FEATURE, t);
            }
            buttonMode = m;
        }
        return buttonsFailed ? 1 : m;
    }

    /**
     * A text button's corner radius in px from Instagram's {@code r} px, as buttonRadius has it
     * for the table: Instagram's and Rounder follow Corners, Pill and Square set their own.
     */
    private static float buttonPx(float r, float w, float h) {
        if (buttonMode() <= 1 || r <= 0f) return r;
        float cornered = scaled(corners, r / density) * density;
        switch (buttons) {
            case LookSettings.BUTTONS_ROUNDER:
                return Math.max(cornered, ROUNDER_DP * density);
            case LookSettings.BUTTONS_PILL:
                // Unknown size: GradientDrawable keeps a radius to half the shorter side.
                return w > 0f && h > 0f ? Math.min(w, h) / 2f : BUTTON_PILL_DP * density;
            case LookSettings.BUTTONS_SQUARE:
                return Math.min(r, SQUARE_DP * density);
            default:
                return cornered;
        }
    }

    /**
     * The corner Instagram's design system text buttons draw (Message, Edit profile, Email). Its
     * follow buttons and the Discover people button set 8dp, so next to each other they differ.
     */
    private static final float TEXT_BUTTON_DP = 12f;

    /**
     * GradientDrawable.setCornerRadius in Instagram's follow buttons (FollowButtonBase and the
     * IGDS follow button) and the profile's Discover people button, set once when the button is
     * made or restyled. With Look's shapes they start from the text buttons' corner, so Follow and
     * Message match for every Buttons choice. Pill makes a near square button round.
     */
    public static void buttonCornerRadius(android.graphics.drawable.GradientDrawable drawable, float radius) {
        try {
            if (buttonMode() > 1 && radius > 0f) {
                radius = buttonPx(Math.max(radius, TEXT_BUTTON_DP * density), 0f, 0f);
            }
        } catch (Throwable t) {
            buttonsFailed = true;
            Health.report(FEATURE, t);
        }
        drawable.setCornerRadius(radius);
    }

    /** Canvas.drawRoundRect in Instagram's text button styles. With Instagram's shapes it draws as it did. */
    public static void buttonRoundRect(Canvas canvas, RectF rect, float rx, float ry, Paint paint) {
        try {
            if (buttonMode() > 1 && rx > 0f) {
                rx = buttonPx(rx, rect.width(), rect.height());
                ry = rx;
            }
        } catch (Throwable t) {
            buttonsFailed = true;
            Health.report(FEATURE, t);
        }
        canvas.drawRoundRect(rect, rx, ry, paint);
    }
}
