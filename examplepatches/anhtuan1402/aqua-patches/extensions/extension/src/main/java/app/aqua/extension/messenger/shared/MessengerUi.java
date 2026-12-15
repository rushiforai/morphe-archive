package app.aqua.extension.messenger.shared;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.aqua.extension.glass.MaterialSwitch;

/** Clean Messenger-styled UI builders for Aqua Settings and dialogs. */
public final class MessengerUi {
    public static final int ACCENT_BLUE = 0xFF0084FF;
    public static final int LIVE_GREEN_BG_LIGHT = 0x1F18A957;
    public static final int LIVE_GREEN_BG_DARK = 0x2E34D399;
    public static final int LIVE_GREEN_TEXT_LIGHT = 0xFF128043;
    public static final int LIVE_GREEN_TEXT_DARK = 0xFF5EEAD4;

    private MessengerUi() { }

    public static int dp(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()
        ));
    }

    public static int accentColor(boolean dark) {
        return dark ? 0xFF6EB5FF : ACCENT_BLUE;
    }

    public static int screenBackground(boolean dark) {
        return dark ? 0xFF0B0D11 : 0xFFF2F4F8;
    }

    public static int cardBackground(boolean dark) {
        return dark ? 0xFF181B22 : 0xFFFFFFFF;
    }

    public static int primaryText(boolean dark) {
        return dark ? 0xFFF3F5F8 : 0xFF0F1419;
    }

    public static int secondaryText(boolean dark) {
        return dark ? 0xFFA2ACB9 : 0xFF606770;
    }

    public static int dividerColor(boolean dark) {
        return dark ? 0xFF262B35 : 0xFFE5E9F0;
    }

    public static GradientDrawable roundedRect(int fillColor, float radiusPx, int strokeWidthPx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            d.setStroke(strokeWidthPx, strokeColor);
        }
        return d;
    }

    public static View makeRippleCard(Context context, boolean dark, float radiusDp) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        float radius = dp(context, radiusDp);
        GradientDrawable bg = roundedRect(
            cardBackground(dark),
            radius,
            dp(context, 1),
            dark ? 0x1EFFFFFF : 0x12000000
        );
        card.setBackground(bg);
        return card;
    }

    public static void applyRowRipple(View view, Context context, boolean dark, float cornerRadiusDp) {
        int rippleColor = dark ? 0x22FFFFFF : 0x16000000;
        GradientDrawable mask = roundedRect(0xFFFFFFFF, dp(context, cornerRadiusDp), 0, 0);
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
        view.setBackground(ripple);
    }

    public static TextView addCategoryHeader(LinearLayout parent, Context context, String title, boolean dark) {
        TextView header = new TextView(context);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setAllCaps(true);
        header.setLetterSpacing(0.06f);
        header.setTextColor(dark ? 0xFF6EB5FF : ACCENT_BLUE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(context, 18);
        lp.bottomMargin = dp(context, 6);
        lp.leftMargin = dp(context, 6);
        parent.addView(header, lp);
        return header;
    }

    public static LinearLayout createGroupCard(LinearLayout parent, Context context, boolean dark) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(
            cardBackground(dark),
            dp(context, 16),
            dp(context, 1),
            dark ? 0x16FFFFFF : 0x0E000000
        ));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        parent.addView(card, lp);
        return card;
    }

    public static void addDivider(LinearLayout card, Context context, boolean dark) {
        View divider = new View(context);
        divider.setBackgroundColor(dividerColor(dark));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 0.7f))
        );
        lp.leftMargin = dp(context, 16);
        lp.rightMargin = dp(context, 16);
        card.addView(divider, lp);
    }

    public interface OnToggleListener {
        void onToggled(boolean enabled);
    }

    public static void addToggleRow(
        LinearLayout card,
        Context context,
        String title,
        String subtitle,
        boolean initialValue,
        boolean isLive,
        boolean dark,
        OnToggleListener listener
    ) {
        if (card.getChildCount() > 0) {
            addDivider(card, context, dark);
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = dp(context, 16);
        int vPad = dp(context, 13);
        row.setPadding(hPad, vPad, hPad, vPad);
        row.setClickable(true);
        row.setFocusable(true);
        applyRowRipple(row, context, dark, 12);

        LinearLayout textColumn = new LinearLayout(context);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        colLp.rightMargin = dp(context, 12);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setTextColor(primaryText(dark));
        titleRow.addView(titleView);

        if (isLive) {
            TextView badge = new TextView(context);
            badge.setText("Live");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(dark ? LIVE_GREEN_TEXT_DARK : LIVE_GREEN_TEXT_LIGHT);
            badge.setBackground(roundedRect(
                dark ? LIVE_GREEN_BG_DARK : LIVE_GREEN_BG_LIGHT, dp(context, 99), 0, 0
            ));
            badge.setPadding(dp(context, 7), dp(context, 2), dp(context, 7), dp(context, 2));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            badgeLp.leftMargin = dp(context, 8);
            titleRow.addView(badge, badgeLp);
        }
        textColumn.addView(titleRow);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
            subView.setTextColor(secondaryText(dark));
            subView.setLineSpacing(dp(context, 1.5f), 1.0f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 3);
            textColumn.addView(subView, subLp);
        }

        row.addView(textColumn, colLp);

        MaterialSwitch toggle = new MaterialSwitch(context, dark, accentColor(dark));
        toggle.setChecked(initialValue);
        toggle.setOnCheckedChangeListener((btn, checked) -> {
            if (listener != null) listener.onToggled(checked);
        });
        row.addView(toggle, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));

        card.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    public interface OnOptionSelectedListener {
        void onSelect(int index);
    }

    public static void addOptionRow(
        LinearLayout card,
        Context context,
        String title,
        String subtitle,
        String[] options,
        int initialIndex,
        boolean dark,
        OnOptionSelectedListener listener
    ) {
        if (options == null || options.length == 0) return;
        if (card.getChildCount() > 0) {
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
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        colLp.rightMargin = dp(context, 12);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        titleView.setTextColor(primaryText(dark));
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
            subView.setTextColor(secondaryText(dark));
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 3);
            textCol.addView(subView, subLp);
        }
        row.addView(textCol, colLp);

        TextView valueLabel = new TextView(context);
        valueLabel.setText(options[safeInitial]);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valueLabel.setTextColor(accentColor(dark));
        valueLabel.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(valueLabel);

        row.setOnClickListener(v -> {
            current[0] = (current[0] + 1) % options.length;
            valueLabel.setText(options[current[0]]);
            if (listener != null) listener.onSelect(current[0]);
        });

        card.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    public static void addActionRow(
        LinearLayout card,
        Context context,
        String title,
        String subtitle,
        String trailingText,
        boolean dark,
        View.OnClickListener onClick
    ) {
        if (card.getChildCount() > 0) {
            addDivider(card, context, dark);
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = dp(context, 16);
        int vPad = dp(context, 14);
        row.setPadding(hPad, vPad, hPad, vPad);
        row.setClickable(true);
        row.setFocusable(true);
        applyRowRipple(row, context, dark, 12);
        row.setOnClickListener(onClick);

        LinearLayout textColumn = new LinearLayout(context);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.2f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleView.setTextColor(primaryText(dark));
        textColumn.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.6f);
            subView.setTextColor(secondaryText(dark));
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = dp(context, 3);
            textColumn.addView(subView, subLp);
        }
        row.addView(textColumn, colLp);

        if (trailingText != null && !trailingText.isEmpty()) {
            TextView trailing = new TextView(context);
            trailing.setText(trailingText);
            trailing.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            trailing.setTypeface(Typeface.DEFAULT_BOLD);
            trailing.setTextColor(dark ? 0xFF6EB5FF : ACCENT_BLUE);
            row.addView(trailing);
        }

        card.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    /** Crisp custom iOS/Messenger-style pill toggle switch (zero theme/drawable/software-layer dependency). */
    private static final class PillSwitch extends View {
        private final boolean dark;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final float shadowOffsetY;
        private boolean checked;

        PillSwitch(Context context, boolean dark) {
            super(context);
            this.dark = dark;
            this.shadowOffsetY = Math.max(1f, dp(context, 0.9f));
            shadowPaint.setColor(0x28000000);
            thumbPaint.setColor(Color.WHITE);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean checked) {
            this.checked = checked;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float r = h * 0.5f;
            trackRect.set(0f, 0f, w, h);
            trackPaint.setColor(checked ? ACCENT_BLUE : (dark ? 0xFF3A4150 : 0xFFCFD6E2));
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            float pad = h * 0.11f;
            float thumbR = (h - pad * 2f) * 0.5f;
            float cx = checked ? (w - pad - thumbR) : (pad + thumbR);
            float cy = h * 0.5f;
            canvas.drawCircle(cx, cy + shadowOffsetY, thumbR + 0.5f, shadowPaint);
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
        }
    }
}
