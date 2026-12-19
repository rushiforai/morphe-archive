package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colours and small view builders shared by the Hub's pages. Code only, no resources. */
final class Ui {
    final Activity activity;
    final boolean dark;
    final int background;
    final int surface;
    final int primary;
    final int secondary;
    final int divider;

    Ui(Activity activity) {
        this.activity = activity;
        dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? 0xFF000000 : 0xFFFFFFFF;
        surface = dark ? 0xFF1E1E1E : 0xFFF1F1F2;
        primary = dark ? 0xFFFFFFFF : 0xFF161823;
        secondary = dark ? 0x99FFFFFF : 0x99161823;
        divider = dark ? 0x1FFFFFFF : 0x1F161823;
    }

    int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    TextView text(String value, int sp, int color) {
        TextView view = new TextView(activity);
        view.setText(Tr.t(value));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        return view;
    }

    View line() {
        View line = new View(activity);
        line.setBackgroundColor(divider);
        line.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return line;
    }

    /** Small grey heading above a group of rows. */
    TextView sectionHeader(String value) {
        TextView view = text(value, 13, secondary);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setPadding(dp(16), dp(20), dp(16), dp(6));
        return view;
    }

    /** A Settings-style row: title, grey subtitle, chevron on the right. */
    View row(String title, String subtitle, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(8), dp(12));
        row.setMinimumHeight(dp(56));
        row.setClickable(true);
        row.setOnClickListener(onClick);
        ripple(row);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, primary));
        if (subtitle != null) {
            TextView sub = text(subtitle, 13, secondary);
            sub.setPadding(0, dp(2), 0, 0);
            texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Chevron chevron = new Chevron(activity, secondary, dp(2), false);
        chevron.setClickable(false);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        return row;
    }

    /** A row with a switch on the right; the whole row toggles it. */
    View switchRow(String title, String subtitle, boolean checked,
                   final android.widget.CompoundButton.OnCheckedChangeListener onChange) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(56));
        ripple(row);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, primary));
        if (subtitle != null) {
            TextView sub = text(subtitle, 13, secondary);
            sub.setPadding(0, dp(2), dp(8), 0);
            texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final android.widget.Switch toggle = new android.widget.Switch(activity);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener(onChange);
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle.toggle();
            }
        });
        return row;
    }

    /** A text field in the Hub's colours. */
    android.widget.EditText input(String value, String hint, boolean multiLine) {
        android.widget.EditText input = new android.widget.EditText(activity);
        input.setText(value);
        input.setHint(Tr.t(hint));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(primary);
        input.setHintTextColor(secondary);
        GradientDrawable field = new GradientDrawable();
        field.setColor(surface);
        field.setCornerRadius(dp(8));
        input.setBackground(field);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (multiLine) {
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setMinLines(2);
            input.setMaxLines(6);
            input.setGravity(Gravity.TOP | Gravity.START);
        } else {
            input.setSingleLine(true);
        }
        return input;
    }

    interface Choice {
        void chosen(int index);
    }

    interface Slide {
        void moved(int value);
    }

    /** A single-choice list, one row per label; the chosen row has its dot filled. */
    View choices(String[] labels, int selected, final Choice listener) {
        android.widget.RadioGroup group = new android.widget.RadioGroup(activity);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setPadding(dp(8), 0, dp(16), 0);
        for (int i = 0; i < labels.length; i++) {
            android.widget.RadioButton button = new android.widget.RadioButton(activity);
            button.setId(View.generateViewId());
            button.setText(Tr.t(labels[i]));
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            button.setTextColor(primary);
            button.setPadding(dp(8), dp(10), dp(8), dp(10));
            button.setTag(i);
            group.addView(button, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i == selected) button.setChecked(true);
        }
        group.setOnCheckedChangeListener(new android.widget.RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.RadioGroup radioGroup, int id) {
                View checked = radioGroup.findViewById(id);
                if (checked != null && checked.getTag() instanceof Integer) listener.chosen((Integer) checked.getTag());
            }
        });
        return group;
    }

    /** A labelled slider from [min] to [max]; [format] turns the value into its label ("%d %%"). */
    View slider(String label, final int min, int max, int value, final String format, final Slide listener) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(8), dp(16), dp(8));
        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.addView(text(label, 16, primary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView shown = text(String.format(java.util.Locale.ROOT, format, value), 15, secondary);
        head.addView(shown);
        box.addView(head);
        android.widget.SeekBar bar = new android.widget.SeekBar(activity);
        bar.setMax(max - min);
        bar.setProgress(value - min);
        bar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar seekBar, int progress, boolean fromUser) {
                shown.setText(String.format(java.util.Locale.ROOT, format, progress + min));
                if (fromUser) listener.moved(progress + min);
            }

            @Override
            public void onStartTrackingTouch(android.widget.SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(android.widget.SeekBar seekBar) {
            }
        });
        box.addView(bar);
        return box;
    }

    /** A row of round color swatches; the chosen one gets a ring. */
    View swatches(final int[] colors, int selected, final Choice listener) {
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(12), dp(6), dp(12), dp(6));
        for (int i = 0; i < colors.length; i++) {
            final int index = i;
            View dot = new View(activity);
            dot.setBackground(swatch(colors[i], i == selected));
            dot.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    for (int c = 0; c < row.getChildCount(); c++) {
                        row.getChildAt(c).setBackground(swatch(colors[c], c == index));
                    }
                    listener.chosen(index);
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(40), dp(40));
            params.setMargins(dp(4), 0, dp(4), 0);
            row.addView(dot, params);
        }
        scroll.addView(row);
        return scroll;
    }

    private GradientDrawable swatch(int color, boolean chosen) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        shape.setStroke(chosen ? dp(3) : dp(1), chosen ? (dark ? 0xFFFFFFFF : 0xFF161823) : divider);
        return shape;
    }

    /** One label/value pair, used on the Info page. */
    View fact(String label, String value) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.addView(text(label, 15, secondary), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueView = text(value, 15, primary);
        valueView.setGravity(Gravity.END);
        row.addView(valueView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
        return row;
    }

    /** Running text such as licence notices. */
    TextView paragraph(String value) {
        TextView view = text(value, 13, secondary);
        view.setPadding(dp(16), dp(4), dp(16), dp(8));
        view.setLineSpacing(0, 1.15f);
        return view;
    }

    /** A rounded, filled button, for the action bar of a page. */
    TextView button(String label, View.OnClickListener onClick) {
        TextView view = text(label, 14, primary);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(8), dp(10), dp(8), dp(10));
        view.setSingleLine(true);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(8));
        view.setBackground(shape);
        view.setForeground(selectable());
        view.setClickable(true);
        view.setOnClickListener(onClick);
        return view;
    }

    private void ripple(View view) {
        view.setBackground(selectable());
    }

    private android.graphics.drawable.Drawable selectable() {
        TypedArray attrs = activity.obtainStyledAttributes(new int[]{android.R.attr.selectableItemBackground});
        try {
            return attrs.getDrawable(0);
        } finally {
            attrs.recycle();
        }
    }

    /** A chevron pointing left (back arrow) or right (row arrow), drawn without image resources. */
    static final class Chevron extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean left;

        Chevron(Context context, int color, int stroke, boolean left) {
            super(context);
            this.left = left;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float half = Math.min(getWidth(), getHeight()) / 6f;
            float tip = left ? -half / 2f : half / 2f;
            path.reset();
            path.moveTo(cx - tip, cy - half);
            path.lineTo(cx + tip, cy);
            path.lineTo(cx - tip, cy + half);
            canvas.drawPath(path, paint);
        }
    }
}
