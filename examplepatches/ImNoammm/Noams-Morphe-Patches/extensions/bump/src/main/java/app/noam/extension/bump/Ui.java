package app.noam.extension.bump;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Bump's own look, measured from its settings screens: colors, Aeonik fonts, cards, buttons. */
final class Ui {
    static final int BACKGROUND = 0xFFF0ECE9;
    static final int CARD = 0xFFFFFFFF;
    static final int TITLE = 0xFF1A1919;
    static final int TEXT = 0xFF2D2D2D;
    static final int SUBTEXT = 0xFF82807F;
    static final int CARD_SUBTEXT = 0xFFC0C0C5;
    static final int MUTED = 0xFFC0C0C5;
    static final int ERROR = 0xFFFF3B30;
    static final int BLUE = 0xFF3E55FF;
    static final int BLUE_DARK = 0xFF3B2BFF;
    static final int BLUE_LIGHT = 0xFF4A90FF;

    private static Typeface regular;
    private static Typeface medium;
    private static Typeface bold;
    private static Typeface boldItalic;

    private Ui() {
    }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static Typeface regular(Context context) {
        if (regular == null) regular = font(context, "aeonik_pro_regular", Typeface.DEFAULT);
        return regular;
    }

    static Typeface medium(Context context) {
        if (medium == null) medium = font(context, "aeonik_pro_medium", Typeface.DEFAULT_BOLD);
        return medium;
    }

    static Typeface bold(Context context) {
        if (bold == null) bold = font(context, "aeonik_pro_bold", Typeface.DEFAULT_BOLD);
        return bold;
    }

    static Typeface boldItalic(Context context) {
        if (boldItalic == null) boldItalic = font(context, "aeonik_pro_bold_italic", Typeface.create(Typeface.DEFAULT_BOLD, Typeface.ITALIC));
        return boldItalic;
    }

    private static Typeface font(Context context, String name, Typeface fallback) {
        Resources resources = context.getResources();
        for (String pkg : new String[] {context.getPackageName(), "co.amo.android.location"}) {
            int id = resources.getIdentifier(name, "font", pkg);
            if (id == 0) continue;
            try {
                return resources.getFont(id);
            } catch (Throwable ignored) {
                break;
            }
        }
        return fallback;
    }

    static TextView text(Context context, String value, float sp, int color, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        text.setTextColor(color);
        text.setTypeface(bold ? medium(context) : regular(context));
        text.setIncludeFontPadding(false);
        return text;
    }

    /** The centered screen title, like "Settings". */
    static TextView screenTitle(Context context, String value) {
        TextView title = text(context, value, 26, TITLE, false);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(context, 28), 0, dp(context, 28));
        return title;
    }

    /** A grey section header, like "Map Styles". */
    static TextView section(Context context, String value) {
        TextView header = text(context, value, 17, SUBTEXT, true);
        header.setPadding(dp(context, 16), dp(context, 12), 0, dp(context, 12));
        return header;
    }

    /** A white rounded card that holds rows. */
    static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(CARD, dp(context, 24)));
        card.setPadding(0, dp(context, 6), 0, dp(context, 6));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(context, 16);
        card.setLayoutParams(params);
        return card;
    }

    static GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    static GradientDrawable blueGradient(float radius) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {BLUE_DARK, BLUE, BLUE_LIGHT});
        shape.setCornerRadius(radius);
        return shape;
    }

    /** A row with a title, a smaller grey line under it and Bump's switch. */
    static LinearLayout switchRow(Context context, String title, String summary, String key) {
        return switchRow(context, title, summary, key, null);
    }

    /** The same, with something to do when the switch is turned on or off. */
    static LinearLayout switchRow(Context context, String title, String summary, String key,
            java.util.function.Consumer<Boolean> changed) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 20), dp(context, 14), dp(context, 20), dp(context, 14));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(context, title, 17, TEXT, true));
        TextView details = text(context, summary, 14, CARD_SUBTEXT, false);
        details.setPadding(0, dp(context, 5), dp(context, 12), 0);
        details.setLineSpacing(dp(context, 2), 1f);
        texts.addView(details);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(context, Utils.getBoolean(key, false));
        toggle.listener = checked -> {
            Utils.setBoolean(key, checked);
            if (changed != null) changed.accept(checked);
        };
        row.addView(toggle, new LinearLayout.LayoutParams(dp(context, 62), dp(context, 34)));
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    /** A full-width pill button: Bump's blue for the main action, a quiet one otherwise. */
    static TextView button(Context context, String label, boolean main) {
        TextView button = text(context, label, 17, main ? Color.WHITE : TEXT, true);
        button.setGravity(Gravity.CENTER);
        int height = dp(context, 54);
        button.setBackground(main ? blueGradient(height / 2f) : rounded(BACKGROUND, height / 2f));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
        params.topMargin = dp(context, 10);
        button.setLayoutParams(params);
        return button;
    }

    /**
     * A yes or no question the way Bump asks one: a rounded card in the middle of a dimmed screen, the
     * title and a grey line, Bump's blue button for the main answer and quiet ones under it.
     * The answers are label and action pairs; the last one is the way out.
     */
    static void ask(android.app.Activity activity, String title, String message, Object... answers) {
        android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        Context context = dialog.getContext();

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(0xFFFCFBFA, dp(context, 32)));
        int pad = dp(context, 24);
        card.setPadding(pad, dp(context, 28), pad, pad);

        TextView heading = text(context, title, 22, TITLE, true);
        heading.setGravity(Gravity.CENTER);
        card.addView(heading);
        TextView line = text(context, message, 15, SUBTEXT, false);
        line.setGravity(Gravity.CENTER);
        line.setLineSpacing(dp(context, 3), 1f);
        line.setPadding(0, dp(context, 10), 0, dp(context, 14));
        card.addView(line);

        for (int i = 0; i + 1 < answers.length; i += 2) {
            Runnable action = (Runnable) answers[i + 1];
            TextView button = button(context, (String) answers[i], i == 0);
            button.setOnClickListener(view -> {
                dialog.dismiss();
                if (action != null) action.run();
            });
            card.addView(button);
        }

        dialog.setContentView(card);
        android.view.Window window = dialog.getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        int width = activity.getResources().getDisplayMetrics().widthPixels - 2 * dp(context, 24);
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.45f);
        dialog.show();
    }

    /**
     * The same card as {@link #ask} with a number box: Send hands over the number, Cancel, back or a tap
     * outside calls cancel. The box opens with the keyboard up and its text selected, so typing replaces it.
     */
    static android.app.Dialog askNumber(android.app.Activity activity, String title, String message, String start,
            java.util.function.IntConsumer send, Runnable cancel) {
        android.app.Dialog dialog = new android.app.Dialog(activity);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        Context context = dialog.getContext();

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(0xFFFCFBFA, dp(context, 32)));
        int pad = dp(context, 24);
        card.setPadding(pad, dp(context, 28), pad, pad);

        TextView heading = text(context, title, 22, TITLE, true);
        heading.setGravity(Gravity.CENTER);
        card.addView(heading);
        TextView line = text(context, message, 15, SUBTEXT, false);
        line.setGravity(Gravity.CENTER);
        line.setPadding(0, dp(context, 10), 0, dp(context, 14));
        card.addView(line);

        android.widget.EditText input = new android.widget.EditText(context);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(4)});
        input.setSingleLine(true);
        input.setGravity(Gravity.CENTER);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        input.setTypeface(medium(context));
        input.setTextColor(TEXT);
        int height = dp(context, 54);
        input.setBackground(rounded(BACKGROUND, height / 2f));
        input.setText(start);
        input.setSelectAllOnFocus(true);
        card.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));

        boolean[] answered = {false};
        TextView sendButton = button(context, "Send", true);
        sendButton.setOnClickListener(view -> {
            int count;
            try {
                count = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException error) {
                return;
            }
            if (count <= 0) return;
            answered[0] = true;
            dialog.dismiss();
            send.accept(count);
        });
        card.addView(sendButton);
        TextView cancelButton = button(context, "Cancel", false);
        cancelButton.setOnClickListener(view -> dialog.cancel());
        card.addView(cancelButton);
        dialog.setOnDismissListener(view -> {
            if (!answered[0]) {
                answered[0] = true;
                cancel.run();
            }
        });

        dialog.setContentView(card);
        android.view.Window window = dialog.getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        int width = activity.getResources().getDisplayMetrics().widthPixels - 2 * dp(context, 24);
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.45f);
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();
        input.requestFocus();
        return dialog;
    }

    /** Bump's round white close button with a grey cross. */
    static View closeButton(Context context, int sizeDp, View.OnClickListener click) {
        FrameLayout button = new FrameLayout(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFFFCFBFA);
        circle.setStroke(Math.max(1, dp(context, 0.5f)), 0xFFE6E2DF);
        button.setBackground(circle);
        button.setElevation(dp(context, sizeDp / 8f));
        button.setForeground(new Cross(MUTED, dp(context, sizeDp / 4.4f), dp(context, sizeDp / 9f)));
        button.setOnClickListener(click);
        return button;
    }

    /** A count with a cross next to it, in the look of the countdown badge; as wide as the widest text it will show. */
    static LinearLayout progressPill(Context context, String widest, View.OnClickListener stop) {
        LinearLayout pill = new LinearLayout(context);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable shape = rounded(0xFFFCFBFA, dp(context, 24));
        shape.setStroke(Math.max(1, dp(context, 0.5f)), 0xFFE6E2DF);
        pill.setBackground(shape);
        pill.setElevation(dp(context, 4.5f));

        TextView count = text(context, "", 17, TEXT, true);
        count.setGravity(Gravity.CENTER);
        count.setFontFeatureSettings("tnum");
        count.setMinWidth((int) Math.ceil(count.getPaint().measureText(widest)) + dp(context, 4));
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countParams.setMarginStart(dp(context, 20));
        pill.addView(count, countParams);

        FrameLayout cross = new FrameLayout(context);
        cross.setForeground(new Cross(MUTED, dp(context, 12), dp(context, 3)));
        cross.setContentDescription("Stop");
        cross.setOnClickListener(stop);
        pill.addView(cross, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        return pill;
    }

    /** Bump's round white badge with a bold number, for the sticker-spam hold countdown. */
    static View countBadge(Context context, int sizeDp, int value) {
        FrameLayout badge = new FrameLayout(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFFFCFBFA);
        circle.setStroke(Math.max(1, dp(context, 0.5f)), 0xFFE6E2DF);
        badge.setBackground(circle);
        badge.setElevation(dp(context, sizeDp / 8f));
        TextView number = text(context, String.valueOf(value), sizeDp * 0.5f, TEXT, true);
        number.setGravity(Gravity.CENTER);
        badge.addView(number, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return badge;
    }

    /** A thick rounded cross, centered. */
    static final class Cross extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float half;

        Cross(int color, float size, float stroke) {
            paint.setColor(color);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            half = size / 2f;
        }

        @Override
        public void draw(Canvas canvas) {
            float x = getBounds().exactCenterX();
            float y = getBounds().exactCenterY();
            canvas.drawLine(x - half, y - half, x + half, y + half, paint);
            canvas.drawLine(x - half, y + half, x + half, y - half, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** Bump's switch: a grey outline with an empty ring when off, blue with a white checked knob when on. */
    static final class Switch extends View {
        interface Listener {
            void changed(boolean checked);
        }

        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint check = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final GradientDrawable on;
        private boolean checked;
        private float position;
        Listener listener;

        Switch(Context context, boolean checked) {
            super(context);
            this.checked = checked;
            position = checked ? 1f : 0f;
            float stroke = dp(context, 2.5f);
            track.setStyle(Paint.Style.STROKE);
            track.setStrokeWidth(stroke);
            track.setColor(MUTED);
            check.setStyle(Paint.Style.STROKE);
            check.setStrokeWidth(dp(context, 2.5f));
            check.setStrokeCap(Paint.Cap.ROUND);
            check.setStrokeJoin(Paint.Join.ROUND);
            check.setColor(BLUE);
            on = blueGradient(dp(context, 17));
            setOnClickListener(view -> toggle());
        }

        void toggle() {
            checked = !checked;
            animate().cancel();
            android.animation.ValueAnimator animator = android.animation.ValueAnimator.ofFloat(position, checked ? 1f : 0f);
            animator.setDuration(160);
            animator.addUpdateListener(a -> {
                position = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
            if (listener != null) listener.changed(checked);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float stroke = track.getStrokeWidth();
            float radius = h / 2f;
            float knobRadius = h / 2f - dp(getContext(), 5);
            float left = radius;
            float right = w - radius;
            float x = left + (right - left) * position;
            float y = h / 2f;

            on.setBounds(0, 0, (int) w, (int) h);
            on.setAlpha(Math.round(255 * position));
            on.draw(canvas);
            track.setAlpha(Math.round(255 * (1 - position)));
            canvas.drawRoundRect(stroke / 2, stroke / 2, w - stroke / 2, h - stroke / 2, radius, radius, track);

            if (position > 0.5f) {
                knob.setStyle(Paint.Style.FILL);
                knob.setColor(Color.WHITE);
                canvas.drawCircle(x, y, knobRadius, knob);
                float s = knobRadius * 0.45f;
                android.graphics.Path mark = new android.graphics.Path();
                mark.moveTo(x - s, y + s * 0.05f);
                mark.lineTo(x - s * 0.25f, y + s * 0.7f);
                mark.lineTo(x + s, y - s * 0.6f);
                canvas.drawPath(mark, check);
            } else {
                knob.setStyle(Paint.Style.STROKE);
                knob.setStrokeWidth(stroke);
                knob.setColor(MUTED);
                canvas.drawCircle(x, y, knobRadius - stroke / 2, knob);
            }
        }
    }

    /** A plain white sticker with a peeling corner, for one whose picture can't be loaded. */
    static final class StickerIcon extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        StickerIcon() {
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            paint.setStrokeWidth(2);
            paint.setColor(Color.WHITE);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
            android.graphics.Path path = new android.graphics.Path();
            // The outline, without its bottom right corner.
            path.moveTo(20, 14);
            path.lineTo(20, 7);
            path.quadTo(20, 4, 17, 4);
            path.lineTo(7, 4);
            path.quadTo(4, 4, 4, 7);
            path.lineTo(4, 17);
            path.quadTo(4, 20, 7, 20);
            path.lineTo(14, 20);
            path.close();
            // The fold.
            path.moveTo(20, 14);
            path.lineTo(17, 14);
            path.quadTo(14, 14, 14, 17);
            path.lineTo(14, 20);
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }
}
