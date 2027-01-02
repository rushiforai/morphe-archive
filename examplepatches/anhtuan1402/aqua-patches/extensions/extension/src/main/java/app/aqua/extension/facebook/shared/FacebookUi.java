package app.aqua.extension.facebook.shared;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.aqua.extension.glass.MaterialSwitch;

/** Clean Facebook-styled UI builders for Aqua Settings and dialogs. */
@SuppressWarnings("unused")
public final class FacebookUi {
    public static final int FB_BLUE = 0xFF0866FF;
    public static final int FB_BLUE_DARK = 0xFF4599FF;

    private FacebookUi() { }

    public static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    public static float dpF(Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }

    public static int accent(boolean dark) {
        return dark ? FB_BLUE_DARK : FB_BLUE;
    }

    public static GradientDrawable roundedRect(int fillColor, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        return d;
    }

    public static GradientDrawable roundedRect(int fillColor, int strokeColor, int strokePx, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) {
            d.setStroke(strokePx, strokeColor);
        }
        return d;
    }

    public static TextView label(Context context, String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return tv;
    }

    public static void addCategoryHeader(LinearLayout parent, Context context, String title, boolean dark) {
        TextView header = label(context, title, 13f, dark ? 0x8AFFFFFF : 0x8A000000, false);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(context, 18);
        lp.bottomMargin = dp(context, 8);
        lp.leftMargin = dp(context, 16);
        parent.addView(header, lp);
    }

    public static LinearLayout makeCard(Context context, boolean dark) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        // ColorOS 17 borderless squircle group card
        card.setBackground(roundedRect(
            dark ? 0xFF1A1A1A : 0xFFFFFFFF,
            dpF(context, 26f)
        ));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 4);
        card.setLayoutParams(lp);
        return card;
    }

    public static void addDivider(LinearLayout card, Context context, boolean dark) {
        View divider = new View(context);
        divider.setBackgroundColor(dark ? 0x1AFFFFFF : 0x12000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            Math.max(1, Math.round(dpF(context, 0.6f)))
        );
        lp.leftMargin = dp(context, 20);
        lp.rightMargin = dp(context, 20);
        card.addView(divider, lp);
    }

    public interface OnToggleListener {
        void onToggle(boolean checked);
    }

    @SuppressWarnings("deprecation")
    public static void addSwitchRow(
        LinearLayout card,
        Context context,
        String title,
        String summary,
        boolean initialValue,
        boolean dark,
        boolean addTopDivider,
        OnToggleListener listener
    ) {
        if (addTopDivider) {
            addDivider(card, context, dark);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 20), dp(context, 16), dp(context, 20), dp(context, 16));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        );
        textLp.rightMargin = dp(context, 12);

        TextView titleView = label(context, title, 15.5f, dark ? 0xF2FFFFFF : 0xED000000, false);
        textCol.addView(titleView);
        if (summary != null && !summary.isEmpty()) {
            TextView subView = label(context, summary, 13f, dark ? 0xFFB8BDC7 : 0xFF565E6A, false);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 2);
            textCol.addView(subView, subLp);
        }
        row.addView(textCol, textLp);

        MaterialSwitch toggle = new MaterialSwitch(context, dark, accent(dark));
        toggle.setContentDescription(title);
        toggle.setChecked(initialValue);
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onToggle(isChecked);
        });
        row.addView(toggle);

        row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        card.addView(row);
    }

    public static void addActionRow(
        LinearLayout card,
        Context context,
        String title,
        String summary,
        String trailingText,
        boolean dark,
        boolean addTopDivider,
        View.OnClickListener onClick
    ) {
        if (addTopDivider) {
            addDivider(card, context, dark);
        }
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        );
        textCol.addView(label(context, title, 15f, dark ? 0xFFE4E6EB : 0xFF050505, false));
        if (summary != null && !summary.isEmpty()) {
            TextView subView = label(context, summary, 12.5f, dark ? 0xFFB0B3B8 : 0xFF65676B, false);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 2);
            textCol.addView(subView, subLp);
        }
        row.addView(textCol, textLp);

        if (trailingText != null && !trailingText.isEmpty()) {
            TextView right = label(context, trailingText, 13.5f, accent(dark), true);
            row.addView(right);
        }
        row.setOnClickListener(onClick);
        card.addView(row);
    }

    public interface OnOptionSelectedListener {
        void onSelect(int index);
    }

    public static void addOptionRow(
        LinearLayout card,
        Context context,
        String title,
        String summary,
        String[] options,
        int initialIndex,
        boolean dark,
        boolean addTopDivider,
        OnOptionSelectedListener listener
    ) {
        if (options == null || options.length == 0) return;
        if (addTopDivider) {
            addDivider(card, context, dark);
        }
        int safeInitial = Math.max(0, Math.min(options.length - 1, initialIndex));
        final int[] current = new int[]{safeInitial};

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        );
        textLp.rightMargin = dp(context, 12);
        textCol.addView(label(context, title, 15f, dark ? 0xFFE4E6EB : 0xFF050505, false));
        if (summary != null && !summary.isEmpty()) {
            TextView subView = label(context, summary, 12.5f, dark ? 0xFFB0B3B8 : 0xFF65676B, false);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 2);
            textCol.addView(subView, subLp);
        }
        row.addView(textCol, textLp);

        TextView valueLabel = label(context, options[safeInitial], 13.5f, accent(dark), true);
        row.addView(valueLabel);

        row.setOnClickListener(v -> {
            current[0] = (current[0] + 1) % options.length;
            valueLabel.setText(options[current[0]]);
            if (listener != null) listener.onSelect(current[0]);
        });
        card.addView(row);
    }

    public static void showConfirmDialog(
        Activity activity,
        String title,
        String message,
        String confirmLabel,
        String cancelLabel,
        Runnable onConfirm
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean dark = isFacebookDarkMode(activity);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int surfaceBg = dark ? 0xFF242526 : 0xFFFFFFFF;
        int surfaceStroke = dark ? 0xFF3A3B3C : 0x0F000000;
        int titleColor = dark ? 0xFFE4E6EB : 0xFF050505;
        int msgColor = dark ? 0xFFB0B3B8 : 0xFF65676B;
        int cancelBg = dark ? 0xFF3A3B3C : 0xFFE4E6EB;
        int cancelText = dark ? 0xFFE4E6EB : 0xFF050505;
        int primaryBg = dark ? 0xFF2D88FF : FB_BLUE;

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(activity, 20), dp(activity, 20), dp(activity, 20), dp(activity, 18));
        card.setBackground(roundedRect(
            surfaceBg,
            surfaceStroke,
            Math.max(1, Math.round(activity.getResources().getDisplayMetrics().density * 0.5f)),
            dpF(activity, 16f)
        ));
        card.setElevation(dpF(activity, 12f));

        TextView titleView = label(activity, title, 18f, titleColor, true);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        card.addView(titleView);

        TextView msg = label(activity, message, 15f, msgColor, false);
        msg.setLineSpacing(dpF(activity, 2f), 1.0f);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        msgLp.topMargin = dp(activity, 8);
        msgLp.bottomMargin = dp(activity, 20);
        card.addView(msg, msgLp);

        // Facebook FDS equal-width 8dp rounded button pair
        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        int btnHeight = dp(activity, 40);
        float btnRadius = dpF(activity, 8f);

        TextView cancelBtn = buildFdsButton(
            activity,
            cancelLabel,
            cancelBg,
            cancelText,
            dark ? 0x26FFFFFF : 0x16000000,
            btnRadius
        );
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, btnHeight, 1f);
        cancelLp.rightMargin = dp(activity, 8);
        buttons.addView(cancelBtn, cancelLp);

        TextView confirmBtn = buildFdsButton(
            activity,
            confirmLabel,
            primaryBg,
            Color.WHITE,
            0x33FFFFFF,
            btnRadius
        );
        confirmBtn.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) onConfirm.run();
        });
        buttons.addView(confirmBtn, new LinearLayout.LayoutParams(0, btnHeight, 1f));

        card.addView(buttons, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        dialog.setContentView(card);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setWindowAnimations(android.R.style.Animation_Dialog);
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.50f);
            int width = Math.min(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.86f),
                dp(activity, 336)
            );
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static boolean isFacebookDarkMode(Activity activity) {
        if (FacebookEnv.isDarkMode(activity)) return true;
        try {
            TypedValue tv = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true)
                && tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                int c = tv.data;
                int lum = (((c >> 16) & 0xFF) * 299 + ((c >> 8) & 0xFF) * 587 + (c & 0xFF) * 114) / 1000;
                return lum < 128;
            }
        } catch (Throwable ignored) {
            // Fall back to config night mode.
        }
        return false;
    }

    private static TextView buildFdsButton(
        Context context,
        String text,
        int fillColor,
        int textColor,
        int rippleColor,
        float radiusPx
    ) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable content = roundedRect(fillColor, radiusPx);
        GradientDrawable mask = roundedRect(Color.WHITE, radiusPx);
        btn.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(rippleColor), content, mask
        ));
        return btn;
    }
}
