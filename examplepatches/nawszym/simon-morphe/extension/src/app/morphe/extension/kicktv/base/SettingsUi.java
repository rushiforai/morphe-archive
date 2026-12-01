package app.morphe.extension.kicktv.base;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Shared view builders for the Simon's Patch Settings dialog.
 *
 * <p>Every section uses these helpers so both apps get the same typography,
 * spacing, card shape and TV focus behaviour. Only MorpheTheme changes between
 * apps, which makes the accent the single visible difference.</p>
 */
public final class SettingsUi {

    /** Callback for a toggle row. */
    public interface OnToggle {
        void changed(boolean checked);
    }

    /** Mutable parts of a toggle row, used to keep the state sentence current. */
    public static final class ToggleRow {
        private final View row;
        private final TextView state;

        private ToggleRow(View row, TextView state) {
            this.row = row;
            this.state = state;
        }

        public void setState(String value) {
            state.setText(value);
        }

        public void setEnabled(boolean enabled) {
            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : 0.45f);
        }
    }

    /** Mutable parts of a choice row. */
    public static final class ChoiceRow {
        private final View row;
        private final TextView value;

        private ChoiceRow(View row, TextView value) {
            this.row = row;
            this.value = value;
        }

        public void setValue(String text) {
            value.setText(text);
        }

        public void setEnabled(boolean enabled) {
            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : 0.45f);
        }
    }

    private SettingsUi() {
    }

    /** Top accent rule, title and subtitle used by the dialog header. */
    public static void header(Activity activity, LinearLayout root, String title, String subtitle) {
        View rule = new View(activity);
        rule.setBackgroundColor(MorpheTheme.COLOR_ACCENT);
        root.addView(rule, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, MorpheTheme.dp(activity, 3)));

        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextColor(MorpheTheme.COLOR_ACCENT);
        titleView.setTextSize(24);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setPadding(0, MorpheTheme.dp(activity, 16), 0, 0);
        root.addView(titleView, MorpheTheme.matchWidth());

        TextView subtitleView = new TextView(activity);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(MorpheTheme.COLOR_MUTED);
        subtitleView.setTextSize(14);
        subtitleView.setPadding(0, MorpheTheme.dp(activity, 4), 0, MorpheTheme.dp(activity, 14));
        root.addView(subtitleView, MorpheTheme.matchWidth());
    }

    /** Category label that groups cards of the same kind. */
    public static void category(Activity activity, LinearLayout parent, String label) {
        TextView view = new TextView(activity);
        view.setText(label.toUpperCase(Locale.US));
        view.setTextColor(MorpheTheme.COLOR_ACCENT);
        view.setTextSize(12);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            view.setLetterSpacing(0.12f);
        }
        view.setPadding(0, MorpheTheme.dp(activity, 14), 0, MorpheTheme.dp(activity, 6));
        parent.addView(view, MorpheTheme.matchWidth());
    }

    /** Neutral surface that holds the rows of one category. */
    public static LinearLayout card(Activity activity, LinearLayout parent) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(MorpheTheme.COLOR_SURFACE);
        shape.setCornerRadius(MorpheTheme.dp(activity, 14));
        shape.setStroke(Math.max(1, MorpheTheme.dp(activity, 1)), MorpheTheme.COLOR_ACCENT_DARK);
        card.setBackground(shape);
        card.setPadding(MorpheTheme.dp(activity, 4), MorpheTheme.dp(activity, 6),
                MorpheTheme.dp(activity, 4), MorpheTheme.dp(activity, 6));
        LinearLayout.LayoutParams params = MorpheTheme.matchWidth();
        params.bottomMargin = MorpheTheme.dp(activity, 6);
        card.setLayoutParams(params);
        parent.addView(card);
        return card;
    }

    /** Toggle row with a human title, muted patch tag, description and state sentence. */
    public static ToggleRow toggle(Activity activity, LinearLayout parent, String title,
                                   String patchName, String description, String state,
                                   boolean checked, OnToggle listener) {
        LinearLayout row = baseRow(activity);
        CheckBox box = new CheckBox(activity);
        box.setButtonTintList(ColorStateList.valueOf(MorpheTheme.COLOR_ACCENT));
        box.setChecked(checked);
        box.setClickable(false);
        box.setFocusable(false);
        box.setTextColor(MorpheTheme.COLOR_TEXT);

        LinearLayout head = new LinearLayout(activity);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.addView(box, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        head.addView(text(activity, title, 18, MorpheTheme.COLOR_TEXT, true), MorpheTheme.matchWidth());
        row.addView(head, MorpheTheme.matchWidth());

        row.addView(text(activity, patchName, 11, MorpheTheme.COLOR_ACCENT, true), MorpheTheme.matchWidth());
        row.addView(text(activity, description, 13, MorpheTheme.COLOR_MUTED, false), MorpheTheme.matchWidth());
        TextView stateView = text(activity, state, 13, MorpheTheme.COLOR_TEXT, false);
        row.addView(stateView, MorpheTheme.matchWidth());

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !box.isChecked();
                box.setChecked(next);
                listener.changed(next);
            }
        });
        parent.addView(row);
        return new ToggleRow(row, stateView);
    }

    /** Choice row that cycles through values with the OK button. */
    public static ChoiceRow choice(Activity activity, LinearLayout parent, String title,
                                   String patchName, String description, String value,
                                   final Runnable onClick) {
        LinearLayout row = baseRow(activity);
        row.addView(text(activity, title, 18, MorpheTheme.COLOR_TEXT, true), MorpheTheme.matchWidth());
        row.addView(text(activity, patchName, 11, MorpheTheme.COLOR_ACCENT, true), MorpheTheme.matchWidth());
        row.addView(text(activity, description, 13, MorpheTheme.COLOR_MUTED, false), MorpheTheme.matchWidth());
        final TextView valueView = text(activity, value, 16, MorpheTheme.COLOR_ACCENT, true);
        valueView.setPadding(0, MorpheTheme.dp(activity, 6), 0, 0);
        row.addView(valueView, MorpheTheme.matchWidth());
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClick.run();
            }
        });
        parent.addView(row);
        return new ChoiceRow(row, valueView);
    }

    /** Simple action row, used for reload buttons. */
    public static View action(Activity activity, LinearLayout parent, String title,
                              String patchName, String description, final Runnable onClick) {
        LinearLayout row = baseRow(activity);
        row.addView(text(activity, title, 18, MorpheTheme.COLOR_ACCENT, true), MorpheTheme.matchWidth());
        row.addView(text(activity, patchName, 11, MorpheTheme.COLOR_MUTED, true), MorpheTheme.matchWidth());
        row.addView(text(activity, description, 13, MorpheTheme.COLOR_MUTED, false), MorpheTheme.matchWidth());
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClick.run();
            }
        });
        parent.addView(row);
        return row;
    }

    private static LinearLayout baseRow(Activity activity) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(rowDrawable(activity, false));
        row.setPadding(MorpheTheme.dp(activity, 14), MorpheTheme.dp(activity, 12),
                MorpheTheme.dp(activity, 14), MorpheTheme.dp(activity, 12));
        LinearLayout.LayoutParams params = MorpheTheme.matchWidth();
        params.bottomMargin = MorpheTheme.dp(activity, 8);
        row.setLayoutParams(params);
        row.setFocusable(true);
        row.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(rowDrawable(activity, hasFocus));
            }
        });
        return row;
    }

    private static GradientDrawable rowDrawable(Activity activity, boolean focused) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(focused ? MorpheTheme.COLOR_FOCUS : MorpheTheme.COLOR_BG);
        shape.setCornerRadius(MorpheTheme.dp(activity, 10));
        shape.setStroke(focused ? MorpheTheme.dp(activity, 2) : 0, MorpheTheme.COLOR_ACCENT);
        return shape;
    }

    private static TextView text(Activity activity, String value, int size, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(size);
        view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        return view;
    }
}
