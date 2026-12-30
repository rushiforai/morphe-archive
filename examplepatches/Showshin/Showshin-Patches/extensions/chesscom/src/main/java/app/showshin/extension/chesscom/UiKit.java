package app.showshin.extension.chesscom;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.showshin.extension.chesscom.theme.Amoled;

/**
 * Shared Chess Studio visual primitives (palette, tactile CTA, pill switch, sheets, icons)
 * consumed by Settings, ReviewChooser, ColorPicker, WebView bars, Logs and Crash screens.
 */
public final class UiKit {
    public static final int BG = 0xFF201F1C;
    public static final int SURFACE = 0xFF2A2825;
    public static final int ELEVATED = 0xFF34322E;
    public static final int WELL = 0xFF181714;
    public static final int LINE = 0xFF3A3733;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFFA5A29C;
    public static final int DANGER = 0xFFE57373;

    public static int bg() { return Amoled.enabled() ? 0xFF000000 : BG; }
    public static int surface() { return Amoled.enabled() ? 0xFF0E0E0E : SURFACE; }
    public static int elevated() { return Amoled.enabled() ? 0xFF181818 : ELEVATED; }
    public static int well() { return Amoled.enabled() ? 0xFF050505 : WELL; }
    public static int line() { return Amoled.enabled() ? 0xFF222222 : LINE; }

    public static final String REPO_URL = "https://github.com/Showshin/Showshin-Patches";

    public interface OnChecked {
        void onChecked(boolean checked);
    }

    private UiKit() {}

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /**
     * White ink on rich/dark accents (including Chess.com green and Sunset), dark ink on genuinely
     * bright/pastel accents (Gold, Ice, yellow, white) using WCAG relative luminance.
     */
    public static int contrast(int color) {
        double lum = 0.2126 * linearize(Color.red(color))
            + 0.7152 * linearize(Color.green(color))
            + 0.0722 * linearize(Color.blue(color));
        return lum > 0.46 ? 0xFF191815 : TEXT;
    }

    private static double linearize(int channel) {
        double s = channel / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | ((a & 0xFF) << 24);
    }

    public static int darken(int color, float factor) {
        int r = Math.max(0, Math.round(Color.red(color) * factor));
        int g = Math.max(0, Math.round(Color.green(color) * factor));
        int b = Math.max(0, Math.round(Color.blue(color) * factor));
        return Color.rgb(r, g, b);
    }

    public static String patchVersion(Context context) {
        if (context == null) return "dev";
        try {
            int id = Utils.resourceId("morphe_patches_version", "string");
            if (id != 0) {
                String v = context.getString(id);
                if (v != null && !v.trim().isEmpty()) return v.trim();
            }
        } catch (Throwable ignored) {
            // Fall through when string resource is absent.
        }
        return "dev";
    }

    public static GradientDrawable rounded(Context context, int fill, float radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(context, radiusDp));
        if (strokeColor != 0) d.setStroke(Math.max(1, dp(context, 1)), strokeColor);
        return d;
    }

    public static Drawable ripple(Context context) {
        return new RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), null, new ColorDrawable(Color.WHITE));
    }

    public static Drawable ripple(Context context, int fill, float radiusDp, int strokeColor) {
        GradientDrawable bg = rounded(context, fill, radiusDp, strokeColor);
        GradientDrawable mask = rounded(context, Color.WHITE, radiusDp, 0);
        return new RippleDrawable(ColorStateList.valueOf(0x2EFFFFFF), bg, mask);
    }

    public static LinearLayout card(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(rounded(context, surface(), 14, line()));
        box.setClipToOutline(true);
        return box;
    }

    public static TextView text(Context context, String value, float sp, int color) {
        TextView tv = new TextView(context);
        tv.setText(value);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return tv;
    }

    /** Chess Studio tactile 3D-lipped primary CTA button. */
    public static TextView cta(Context context, String label, int accent) {
        int solid = accent | 0xFF000000;
        GradientDrawable lip = rounded(context, darken(solid, 0.72f), 12, 0);
        GradientDrawable face = rounded(context, solid, 12, 0);
        LayerDrawable layered = new LayerDrawable(new Drawable[] {lip, face});
        int lipPx = dp(context, 3);
        layered.setLayerInset(1, 0, 0, 0, lipPx);
        GradientDrawable mask = rounded(context, Color.WHITE, 12, 0);

        int ink = contrast(solid);
        TextView btn = text(context, label, 14.5f, ink);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 16), dp(context, 11), dp(context, 16), dp(context, 11) + lipPx);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(ink == TEXT ? 0x33FFFFFF : 0x24000000), layered, mask));
        return btn;
    }

    public static TextView secondaryButton(Context context, String label) {
        TextView btn = text(context, label, 13.5f, TEXT);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        btn.setBackground(ripple(context, elevated(), 12, line()));
        return btn;
    }

    /** Compact rounded-square back button matching Chess Studio bars. */
    public static View backButton(Context context, Runnable onBack) {
        View v = glyph(context, "glyph_arrow_chevron_left", MUTED);
        if (v instanceof ImageView) {
            ((ImageView) v).setScaleType(ImageView.ScaleType.CENTER);
        } else {
            TextView tv = text(context, "‹", 22, MUTED);
            tv.setGravity(Gravity.CENTER);
            v = tv;
        }
        v.setContentDescription("Back");
        v.setBackground(ripple(context, surface(), 10, line()));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 36), dp(context, 36)));
        if (onBack != null) v.setOnClickListener(view -> onBack.run());
        return v;
    }

    /** Loads a Chess.com drawable glyph (tinted if tint != 0) or official brand PNG (tint == 0). */
    public static ImageView glyph(Context context, String name, int tint) {
        int id = Utils.resourceId(name, "drawable");
        if (id == 0) return null;
        try {
            Drawable d = context.getDrawable(id);
            if (d == null) return null;
            if (tint != 0) {
                d = d.mutate();
                d.setTint(tint);
            }
            ImageView iv = new ImageView(context);
            iv.setImageDrawable(d);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            return iv;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Chess Studio rounded sheet/dialog replacing stock Android AlertDialog chrome. */
    public static AlertDialog showDialog(Activity activity, String title, String subtitle, View body,
                                         String primaryLabel, Runnable onPrimary,
                                         String secondaryLabel, Runnable onSecondary, int accent) {
        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(rounded(activity, surface(), 20, line()));
        sheet.setClipToOutline(true);
        sheet.setPadding(dp(activity, 18), dp(activity, 18), dp(activity, 18), dp(activity, 16));

        if (title != null && !title.isEmpty()) {
            TextView tv = text(activity, title, 17, TEXT);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            sheet.addView(tv);
        }
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = text(activity, subtitle, 12.5f, MUTED);
            sub.setPadding(0, dp(activity, 4), 0, 0);
            sheet.addView(sub);
        }
        if (body != null) {
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.topMargin = dp(activity, 14);
            sheet.addView(body, bp);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
            .setView(sheet)
            .create();

        if (primaryLabel != null || secondaryLabel != null) {
            LinearLayout buttons = new LinearLayout(activity);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowP.topMargin = dp(activity, 16);

            if (secondaryLabel != null) {
                TextView sec = secondaryButton(activity, secondaryLabel);
                sec.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onSecondary != null) onSecondary.run();
                });
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (primaryLabel != null) sp.setMarginEnd(dp(activity, 8));
                buttons.addView(sec, sp);
            }
            if (primaryLabel != null) {
                TextView pri = cta(activity, primaryLabel, accent);
                pri.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onPrimary != null) onPrimary.run();
                });
                LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                buttons.addView(pri, pp);
            }
            sheet.addView(buttons, rowP);
        }

        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return dialog;
    }

    /** Crisp 4-point sparkle emblem matching morphe_patches_icon. */
    public static View sparkleIcon(Context context, int sizeDp, int color) {
        View v = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.44f, c = r * 0.24f;
                path.reset();
                path.moveTo(cx, cy - r);
                path.cubicTo(cx + c, cy - c, cx + c, cy - c, cx + r, cy);
                path.cubicTo(cx + c, cy + c, cx + c, cy + c, cx, cy + r);
                path.cubicTo(cx - c, cy + c, cx - c, cy + c, cx - r, cy);
                path.cubicTo(cx - c, cy - c, cx - c, cy - c, cx, cy - r);
                path.close();
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color | 0xFF000000);
                canvas.drawPath(path, paint);
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp)));
        return v;
    }

    /** Crisp 5-point filled star icon for Give a star. */
    public static View starIcon(Context context, int sizeDp, int color) {
        View v = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();

            @Override
            protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float outer = Math.min(getWidth(), getHeight()) * 0.44f;
                float inner = outer * 0.44f;
                path.reset();
                for (int i = 0; i < 10; i++) {
                    double angle = Math.toRadians(-90 + i * 36);
                    float r = (i % 2 == 0) ? outer : inner;
                    float x = cx + (float) (Math.cos(angle) * r);
                    float y = cy + (float) (Math.sin(angle) * r);
                    if (i == 0) path.moveTo(x, y);
                    else path.lineTo(x, y);
                }
                path.close();
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color | 0xFF000000);
                canvas.drawPath(path, paint);
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp)));
        return v;
    }

    /** Sleek pill switch replacing Android's bulky stock Switch widget. */
    public static final class PillSwitch extends View {
        private final boolean small;
        private final int accent;
        private final OnChecked listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF track = new RectF();
        private boolean checked;

        public PillSwitch(Context context, boolean initial, boolean small, int accent, OnChecked listener) {
            super(context);
            this.checked = initial;
            this.small = small;
            this.accent = accent | 0xFF000000;
            this.listener = listener;
            setClickable(true);
            setFocusable(true);
            setContentDescription(initial ? "On" : "Off");
            setOnClickListener(v -> toggle());
        }

        public boolean isChecked() {
            return checked;
        }

        public void toggle() {
            setChecked(!checked);
            if (listener != null) listener.onChecked(checked);
        }

        public void setChecked(boolean value) {
            if (checked == value) return;
            checked = value;
            setContentDescription(checked ? "On" : "Off");
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(dp(getContext(), small ? 34 : 40), dp(getContext(), small ? 20 : 23));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            track.set(0, 0, w, h);
            paint.setColor(checked ? accent : 0x2BFFFFFF);
            canvas.drawRoundRect(track, r, r, paint);
            float pad = dp(getContext(), small ? 2.5f : 3f);
            float tr = r - pad;
            float cx = checked ? (w - pad - tr) : (pad + tr);
            paint.setColor(checked ? contrast(accent) : 0xFFECEAE5);
            canvas.drawCircle(cx, r, tr, paint);
        }
    }
}
