package io.github.forsigh.waze.extension.alertdistances;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * A bottom sheet in Waze's own look: a level selector, then one row per alert type with its distance
 * and minus/plus buttons. Every change is saved and written into Waze at once. Declared in the
 * manifest by the patch. Colours are Waze's: panel #202124 in the dark, white in the light, accent
 * #0099FF.
 */
public final class AlertDistancesActivity extends Activity {

    /** Intent extra: Waze's own night mode where the sheet was opened (absent: the system's). */
    public static final String EXTRA_NIGHT = "night";

    private static final int ACCENT = Color.parseColor("#0099FF");
    private static final long STEP = 100;
    private static final long MIN = 100;
    private static final long MAX = 5000;

    private boolean night;
    private AlertDistances.Choice choice;
    private final TextView[] levelViews = new TextView[3];
    private final TextView[] priorityViews = new TextView[AlertDistances.PRIORITIES.length];
    private final TextView[] refreshViews = new TextView[AlertDistances.REFRESH_CHOICES.length];
    private final TextView[] valueViews = new TextView[AlertDistances.KEYS.length];
    private final TextView[] captionViews = new TextView[AlertDistances.KEYS.length];
    /** Waze's own value per key, read once when the sheet opens; 0 when unknown. */
    private final long[] wazeValues = new long[AlertDistances.KEYS.length];
    private TextView restartButton;
    private TextView doneButton;

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private int panelColor() {
        return night ? Color.parseColor("#202124") : Color.WHITE;
    }

    private int textColor() {
        return night ? Color.WHITE : Color.parseColor("#202124");
    }

    private int mutedColor() {
        return night ? Color.parseColor("#9AA0A6") : Color.parseColor("#5F6368");
    }

    private int dividerColor() {
        return night ? Color.parseColor("#3C4043") : Color.parseColor("#E8EAED");
    }

    private int neutralColor() {
        return night ? Color.parseColor("#3C4043") : Color.parseColor("#E8EAED");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean systemNight = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        night = getIntent().getBooleanExtra(EXTRA_NIGHT, systemNight);
        final Context context = getApplicationContext();
        choice = AlertDistances.load(context);
        for (int i = 0; i < wazeValues.length; i++) {
            wazeValues[i] = AlertDistances.wazeValue(context, i);
        }

        getWindow().setNavigationBarColor(panelColor());
        if (!night && android.os.Build.VERSION.SDK_INT >= 26) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#99000000"));
        root.setOnClickListener(v -> finish());

        final LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true); // taps inside the sheet must not reach the dismiss layer
        GradientDrawable sheetBackground = new GradientDrawable();
        sheetBackground.setColor(panelColor());
        float corner = dp(28);
        sheetBackground.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(sheetBackground);
        final int side = dp(24);
        sheet.setPadding(side, dp(12), side, dp(20));

        View handle = new View(this);
        GradientDrawable handleShape = new GradientDrawable();
        handleShape.setColor(night ? Color.parseColor("#5F6368") : Color.parseColor("#DADCE0"));
        handleShape.setCornerRadius(dp(2));
        handle.setBackground(handleShape);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(40), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(16);
        sheet.addView(handle, handleParams);

        sheet.addView(text(Texts.rowTitle(), 24, textColor(), true));
        TextView subtitle = text(Texts.subtitle(), 15, mutedColor(), false);
        subtitle.setPadding(0, dp(6), 0, dp(16));
        sheet.addView(subtitle);

        LinearLayout levels = new LinearLayout(this);
        levels.setOrientation(LinearLayout.HORIZONTAL);
        for (int level = 0; level < levelViews.length; level++) {
            final int chosen = level;
            TextView pill = text(Texts.levelShort(level), 15, textColor(), true);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(4), 0, dp(4), 0);
            fitOneLine(pill, 15);
            pill.setOnClickListener(v -> {
                choice.level = chosen;
                changed();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(44), 1f);
            if (level > 0) {
                params.leftMargin = dp(8);
            }
            levels.addView(pill, params);
            levelViews[level] = pill;
        }
        sheet.addView(levels);

        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(0, dp(8), 0, 0);
        rows.addView(prioritySection());
        rows.addView(refreshSection());
        for (int i = 0; i < AlertDistances.KEYS.length; i++) {
            View divider = new View(this);
            divider.setBackgroundColor(dividerColor());
            rows.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            rows.addView(row(i));
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(rows);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        restartButton = text(Texts.restart(), 17, Color.WHITE, true);
        restartButton.setGravity(Gravity.CENTER);
        restartButton.setPadding(dp(16), 0, dp(16), 0);
        fitOneLine(restartButton, 17);
        GradientDrawable restartShape = new GradientDrawable();
        restartShape.setColor(ACCENT);
        restartShape.setCornerRadius(dp(28));
        restartButton.setBackground(restartShape);
        restartButton.setVisibility(View.GONE); // only once something changed
        restartButton.setOnClickListener(v -> {
            restartButton.setEnabled(false);
            // Write everything first, then restart from the main thread.
            new Thread(() -> {
                AlertDistances.apply();
                runOnUiThread(() -> AlertDistances.restart(this));
            }, "AlertDistances").start();
        });
        LinearLayout.LayoutParams restartParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        restartParams.topMargin = dp(12);
        sheet.addView(restartButton, restartParams);

        TextView done = text(Texts.done(), 17, Color.WHITE, true);
        done.setGravity(Gravity.CENTER);
        fitOneLine(done, 17);
        GradientDrawable doneShape = new GradientDrawable();
        doneShape.setColor(ACCENT);
        doneShape.setCornerRadius(dp(28));
        done.setBackground(doneShape);
        done.setOnClickListener(v -> finish());
        doneButton = done;
        LinearLayout.LayoutParams doneParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        doneParams.topMargin = dp(12);
        sheet.addView(done, doneParams);

        root.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        // Edge-to-edge: keep the button clear of the navigation bar, and cap the sheet at 85% height.
        final int basePadding = sheet.getPaddingBottom();
        sheet.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(side + insets.getSystemWindowInsetLeft(), dp(12),
                    side + insets.getSystemWindowInsetRight(), basePadding + insets.getSystemWindowInsetBottom());
            return insets;
        });
        root.post(() -> {
            int max = (int) (root.getHeight() * 0.85f);
            if (sheet.getHeight() > max) {
                sheet.getLayoutParams().height = max;
                sheet.requestLayout();
            }
        });

        setContentView(root);
        refresh();
    }

    /** "Priority alert": one chip per type; takes effect at once, no restart. */
    private View prioritySection() {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(0, dp(12), 0, dp(12));
        section.addView(text(Texts.priorityTitle(), 17, textColor(), false));
        TextView caption = text(Texts.priorityCaption(), 13, mutedColor(), false);
        caption.setPadding(0, 0, 0, dp(10));
        section.addView(caption);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < AlertDistances.PRIORITIES.length; i++) {
            final String value = AlertDistances.PRIORITIES[i];
            TextView chip = text(Texts.priority(value), 15, textColor(), true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), 0, dp(16), 0);
            chip.setOnClickListener(v -> {
                AlertDistances.savePriority(getApplicationContext(), value);
                refreshPriority();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            if (i > 0) {
                params.leftMargin = dp(8);
            }
            chips.addView(chip, params);
            priorityViews[i] = chip;
        }
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        strip.addView(chips);
        section.addView(strip);
        refreshPriority();
        return section;
    }

    /** "Alert updates": how often Waze asks for new reports; applies after a restart. */
    private View refreshSection() {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(0, 0, 0, dp(12));
        section.addView(text(Texts.refreshTitle(), 17, textColor(), false));
        TextView caption = text(Texts.refreshCaption(), 13, mutedColor(), false);
        caption.setPadding(0, 0, 0, dp(10));
        section.addView(caption);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < AlertDistances.REFRESH_CHOICES.length; i++) {
            final long value = AlertDistances.REFRESH_CHOICES[i];
            TextView chip = text(Texts.refresh(value), 15, textColor(), true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), 0, dp(16), 0);
            chip.setOnClickListener(v -> {
                if (AlertDistances.refreshMs(getApplicationContext()) == value) {
                    return;
                }
                AlertDistances.saveRefresh(getApplicationContext(), value);
                new Thread(AlertDistances::apply, "AlertDistances").start();
                showRestart();
                refreshRefresh();
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            if (i > 0) {
                params.leftMargin = dp(8);
            }
            chips.addView(chip, params);
            refreshViews[i] = chip;
        }
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setOverScrollMode(View.OVER_SCROLL_NEVER);
        strip.addView(chips);
        section.addView(strip);
        refreshRefresh();
        return section;
    }

    private void refreshRefresh() {
        long current = AlertDistances.refreshMs(getApplicationContext());
        for (int i = 0; i < refreshViews.length; i++) {
            boolean on = AlertDistances.REFRESH_CHOICES[i] == current;
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(dp(20));
            shape.setColor(on ? ACCENT : neutralColor());
            refreshViews[i].setBackground(shape);
            refreshViews[i].setTextColor(on ? Color.WHITE : textColor());
        }
    }

    private void refreshPriority() {
        String current = AlertDistances.priority();
        for (int i = 0; i < priorityViews.length; i++) {
            boolean on = AlertDistances.PRIORITIES[i].equals(current);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(dp(20));
            shape.setColor(on ? ACCENT : neutralColor());
            priorityViews[i].setBackground(shape);
            priorityViews[i].setTextColor(on ? Color.WHITE : textColor());
        }
    }

    private TextView text(String value, float sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    /** Keeps a fixed-size label on one line in every language: the text shrinks (down to 10sp) to fit. */
    private void fitOneLine(TextView view, int sp) {
        view.setMaxLines(1);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            view.setAutoSizeTextTypeUniformWithConfiguration(Math.min(10, sp), sp, 1, TypedValue.COMPLEX_UNIT_SP);
        } else {
            view.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
    }

    private View row(final int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(Texts.key(index), 17, textColor(), false));
        TextView caption = text("", 13, mutedColor(), false);
        labels.addView(caption);
        captionViews[index] = caption;
        // A custom value goes back to the level's.
        labels.setOnClickListener(v -> {
            if (choice.custom[index] > 0) {
                choice.custom[index] = 0;
                changed();
            }
        });
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(stepButton("−", index, -STEP));
        TextView value = text("", 16, textColor(), true);
        value.setGravity(Gravity.CENTER);
        fitOneLine(value, 16);
        row.addView(value, new LinearLayout.LayoutParams(dp(84), dp(40)));
        valueViews[index] = value;
        row.addView(stepButton("+", index, STEP));
        return row;
    }

    private View stepButton(String symbol, final int index, final long delta) {
        TextView button = text(symbol, 20, textColor(), true);
        button.setGravity(Gravity.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(neutralColor());
        button.setBackground(shape);
        button.setOnClickListener(v -> {
            long start = shown(index);
            if (start == 0) {
                start = 500; // the camera row has no number until one is set
            }
            long next = Math.max(MIN, Math.min(MAX, start + delta));
            choice.custom[index] = next;
            changed();
        });
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        return button;
    }

    /** The effective value, or Waze's real value when Waze decides (its usual number if unread). */
    private long shown(int index) {
        long value = choice.effective(index);
        if (value > 0) {
            return value;
        }
        return wazeValues[index] > 0 ? wazeValues[index] : choice.shown(index);
    }

    private void changed() {
        AlertDistances.save(getApplicationContext(), choice);
        // Native calls off the main thread; apply() is serialised.
        new Thread(AlertDistances::apply, "AlertDistances").start();
        showRestart();
        refresh();
    }

    /** A change that needs a restart: the restart button comes up and "Done" steps back. */
    private void showRestart() {
        if (restartButton.getVisibility() != View.VISIBLE) {
            restartButton.setVisibility(View.VISIBLE);
            // "Done" steps back: closing keeps the change for the next start.
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(neutralColor());
            shape.setCornerRadius(dp(28));
            doneButton.setBackground(shape);
            doneButton.setTextColor(textColor());
        }
    }

    private void refresh() {
        for (int level = 0; level < levelViews.length; level++) {
            boolean on = level == choice.level;
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(dp(22));
            shape.setColor(on ? ACCENT : neutralColor());
            levelViews[level].setBackground(shape);
            levelViews[level].setTextColor(on ? Color.WHITE : textColor());
        }
        for (int i = 0; i < valueViews.length; i++) {
            boolean custom = choice.custom[i] > 0;
            boolean waze = choice.effective(i) == 0;
            long shown = shown(i);
            valueViews[i].setText(shown > 0 ? Texts.settingDistance(shown) : "–");
            valueViews[i].setTextColor(custom ? ACCENT : waze ? mutedColor() : textColor());
            captionViews[i].setText(custom ? Texts.custom() : waze ? Texts.wazeDecides() : Texts.fromLevel());
        }
    }
}
