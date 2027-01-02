package dev.roa.extension.github;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Utilidades de interfaz estilo Catppuccin Mocha + system24
 * (paneles con leyenda incrustada en el borde, esquinas 0px, acento lateral Mauve y tipografía monoespaciada).
 */
public final class MochaUi {
    public static final int CRUST = Color.parseColor("#11111B");
    public static final int MANTLE = Color.parseColor("#181825");
    public static final int BASE = Color.parseColor("#1E1E2E");
    public static final int SURFACE0 = Color.parseColor("#313244");
    public static final int SURFACE1 = Color.parseColor("#45475A");
    public static final int OVERLAY0 = Color.parseColor("#6C7086");
    public static final int SUBTEXT0 = Color.parseColor("#A6ADC8");
    public static final int TEXT = Color.parseColor("#CDD6F4");
    public static final int MAUVE = Color.parseColor("#CBA6F7");
    public static final int BLUE = Color.parseColor("#89B4FA");
    public static final int GREEN = Color.parseColor("#A6E3A1");
    public static final int YELLOW = Color.parseColor("#F9E2AF");
    public static final int RED = Color.parseColor("#F38BA8");
    public static final int MAUVE_TINT = 0x22CBA6F7;
    public static final int BLUE_TINT = 0x2289B4FA;

    public static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    public static GradientDrawable box(int bgColor, int borderColor, float strokeDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(0f);
        drawable.setColor(bgColor);
        if (strokeDp > 0f) {
            drawable.setStroke(Math.max(1, Math.round(strokeDp * context.getResources().getDisplayMetrics().density)), borderColor);
        }
        return drawable;
    }

    /**
     * Caja rectangular 0px con borde fino y barra vertical de acento a la izquierda (estilo item activo system24).
     */
    public static Drawable leftAccentBox(Context context, int bgColor, int borderColor, int leftAccentColor) {
        GradientDrawable outer = box(bgColor, borderColor, 1f, context);
        GradientDrawable accent = new GradientDrawable();
        accent.setShape(GradientDrawable.RECTANGLE);
        accent.setCornerRadius(0f);
        accent.setColor(leftAccentColor);

        LayerDrawable layer = new LayerDrawable(new Drawable[]{outer, accent});
        int accentW = Math.max(3, dp(context, 4));
        layer.setLayerInset(1, 0, 0, 0, 0);
        layer.setLayerGravity(1, Gravity.START | Gravity.FILL_VERTICAL);
        layer.setLayerWidth(1, accentW);
        return layer;
    }

    /**
     * Panel clásico de system24 con leyenda en minúsculas incrustada sobre el borde superior.
     */
    public static FrameLayout framedPanel(Context context, String legendLabel, View content, boolean focused) {
        return framedPanel(context, legendLabel, content, focused, CRUST, MANTLE);
    }

    public static FrameLayout framedPanel(
            Context context,
            String legendLabel,
            View content,
            boolean focused,
            int legendBgColor,
            int panelBgColor
    ) {
        FrameLayout wrapper = new FrameLayout(context);
        LinearLayout.LayoutParams wrapperLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        wrapperLp.bottomMargin = dp(context, 8);
        wrapper.setLayoutParams(wrapperLp);

        int borderColor = focused ? MAUVE : SURFACE0;
        FrameLayout inner = new FrameLayout(context);
        inner.setBackground(box(panelBgColor, borderColor, 1f, context));
        int px = dp(context, 9);
        inner.setPadding(px, dp(context, 12), px, dp(context, 9));
        inner.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        FrameLayout.LayoutParams innerLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        innerLp.topMargin = dp(context, 7);
        wrapper.addView(inner, innerLp);

        TextView legend = monoText(
                context,
                legendLabel.toLowerCase(java.util.Locale.ROOT),
                10.5f,
                focused ? MAUVE : OVERLAY0,
                focused
        );
        legend.setBackgroundColor(legendBgColor);
        legend.setPadding(dp(context, 5), 0, dp(context, 5), 0);
        legend.setSingleLine(true);
        legend.setEllipsize(TextUtils.TruncateAt.END);

        FrameLayout.LayoutParams legendLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        legendLp.gravity = Gravity.TOP | Gravity.START;
        legendLp.leftMargin = dp(context, 10);
        wrapper.addView(legend, legendLp);

        return wrapper;
    }

    /**
     * Etiqueta binaria 0px monoespaciada ([ on ] / [ off ]) en reemplazo de Switch redondeados.
     */
    public static TextView toggleBadge(Context context, boolean enabled) {
        TextView badge = monoText(
                context,
                enabled ? "[ on ]" : "[ off ]",
                10.5f,
                enabled ? MAUVE : OVERLAY0,
                enabled
        );
        applyToggleBadgeStyle(context, badge, enabled);
        badge.setGravity(Gravity.CENTER);
        badge.setSingleLine(true);
        badge.setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4));
        return badge;
    }

    public static void applyToggleBadgeStyle(Context context, TextView badge, boolean enabled) {
        badge.setText(enabled ? "[ on ]" : "[ off ]");
        badge.setTextColor(enabled ? MAUVE : OVERLAY0);
        badge.setTypeface(Typeface.MONOSPACE, enabled ? Typeface.BOLD : Typeface.NORMAL);
        badge.setBackground(box(enabled ? MAUVE_TINT : CRUST, enabled ? MAUVE : SURFACE0, 1f, context));
    }

    public static LinearLayout accentHairline(Context context, float ratio) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(2, dp(context, 2))
        ));
        float clamped = Math.max(0.05f, Math.min(1f, ratio));
        View left = new View(context);
        left.setBackgroundColor(MAUVE);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, clamped));
        View right = new View(context);
        right.setBackgroundColor(SURFACE0);
        right.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f - clamped));
        bar.addView(left);
        bar.addView(right);
        return bar;
    }

    public static TextView monoText(Context context, String text, float sizeSp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    public static TextView sectionHeader(Context context, String label) {
        TextView tv = monoText(context, label.toLowerCase(java.util.Locale.ROOT), 10.5f, OVERLAY0, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(context, 8);
        lp.bottomMargin = dp(context, 5);
        tv.setLayoutParams(lp);
        return tv;
    }

    public static TextView button(
            Context context,
            String label,
            int textColor,
            int borderColor,
            View.OnClickListener onClick
    ) {
        return button(context, label, MANTLE, textColor, borderColor, onClick);
    }

    public static TextView button(
            Context context,
            String label,
            int bgColor,
            int textColor,
            int borderColor,
            View.OnClickListener onClick
    ) {
        TextView btn = monoText(context, label, 11f, textColor, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(box(bgColor, borderColor, 1f, context));
        int px = dp(context, 10);
        int py = dp(context, 7);
        btn.setPadding(px, py, px, py);
        btn.setSingleLine(true);
        btn.setEllipsize(TextUtils.TruncateAt.END);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(onClick);
        return btn;
    }

    public static EditText input(Context context, String hint, String initialText) {
        EditText edit = new EditText(context);
        edit.setHint(hint);
        edit.setHintTextColor(OVERLAY0);
        edit.setTextColor(TEXT);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        edit.setTypeface(Typeface.MONOSPACE);
        edit.setSingleLine(true);
        edit.setBackground(box(MANTLE, SURFACE0, 1f, context));
        int p = dp(context, 8);
        edit.setPadding(p, p, p, p);
        if (initialText != null) {
            edit.setText(initialText);
        }
        return edit;
    }

    public static Dialog createMochaDialog(Activity activity, String title, View body) {
        return createMochaDialog(activity, title, body, false);
    }

    public static Dialog createMochaDialog(Activity activity, String title, View body, boolean fixedHeight) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(box(CRUST, MAUVE, 1f, activity));

        // Barra superior estilo "nav" de system24
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(box(MANTLE, SURFACE0, 0f, activity));
        int hp = dp(activity, 10);
        header.setPadding(hp, dp(activity, 8), hp, dp(activity, 8));

        View dot = new View(activity);
        dot.setBackgroundColor(MAUVE);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(activity, 3), dp(activity, 14));
        dotLp.rightMargin = dp(activity, 8);
        header.addView(dot, dotLp);

        TextView titleView = monoText(activity, title.toLowerCase(java.util.Locale.ROOT), 12f, MAUVE, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleView.setLayoutParams(titleLp);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(titleView);

        TextView closeBtn = button(activity, "[ x ]", CRUST, SUBTEXT0, SURFACE0, v -> {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        });
        closeBtn.setPadding(dp(activity, 7), dp(activity, 3), dp(activity, 7), dp(activity, 3));
        header.addView(closeBtn);

        View divider = new View(activity);
        divider.setBackgroundColor(SURFACE0);
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1)));

        body.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                fixedHeight ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
                fixedHeight ? 1f : 0f
        ));

        root.addView(header);
        root.addView(divider);
        root.addView(body);
        // Línea inferior estilo barra "player" de system24
        root.addView(accentHairline(activity, 0.72f));

        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        int dialogW = Math.round(screenW * 0.94f);
        int dialogH = fixedHeight ? Math.round(screenH * 0.85f) : ViewGroup.LayoutParams.WRAP_CONTENT;

        // ContentFrameLayout requires FrameLayout.LayoutParams (never raw ViewGroup.LayoutParams).
        dialog.setContentView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dialogH));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(dialogW, dialogH);
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.dimAmount = 0.76f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(attrs);
        }
        return dialog;
    }

    public static void addHorizontalGap(LinearLayout row, Context context, int dpSize) {
        View spacer = new View(context);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(dp(context, dpSize), 1));
        row.addView(spacer);
    }

    private MochaUi() {
    }
}
