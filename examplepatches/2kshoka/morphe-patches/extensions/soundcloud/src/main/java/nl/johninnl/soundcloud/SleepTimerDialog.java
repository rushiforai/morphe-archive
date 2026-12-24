package nl.johninnl.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Sleep timer dialog: circular selector, fade-out slider, AMOLED support, and XML localization.
 */
final class SleepTimerDialog {
    private static final String PREFS = SleepTimer.PREFS;
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_LAST_MINUTES = "last_minutes";
    private static final String KEY_HIDE_HINT = "hide_hint";
    private static final int ACCENT = 0xFFFF5500;
    private static final int DEFAULT_MINUTES = 30;
    private static final int COLUMNS = 4;
    private static final int VISIBLE_ROWS = 2;

    private static WeakReference<Dialog> showing = new WeakReference<>(null);

    static void show(Activity activity) {
        Dialog previous = showing.get();
        if (previous != null && previous.isShowing()) previous.dismiss();
        new SleepTimerDialog(activity).display();
    }

    private final Activity activity;
    private final Context app;
    private final boolean dark;
    private final boolean amoled;
    private final float density;
    private final SharedPreferences prefs;
    private final List<Integer> favorites;
    private final SleepTimerController controller;

    private final String hintIdleText;
    private final String hintRunningText;

    private final int surfaceColor;
    private final int surfaceStrokeColor;
    private final int textColor;
    private final int subTextColor;
    private final int chipColor;

    private Dialog dialog;
    private LinearLayout root;
    private SleepTimerDial dial;
    private TextView hint;
    private ScrollView gridScroll;
    private LinearLayout gridColumn;
    private LinearLayout.LayoutParams gridParams;
    private int cardInnerWidth;
    private boolean hintHidden;
    private boolean lastRunning;

    private SleepTimerDialog(Activity activity) {
        this.activity = activity;
        this.app = activity.getApplicationContext();
        PatchStrings.init(activity);
        this.dark = isDark(activity);
        this.amoled = dark && isAmoledTheme(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        this.prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.favorites = SleepTimerMath.parseFavorites(prefs.getString(KEY_FAVORITES, ""));
        this.hintHidden = prefs.getBoolean(KEY_HIDE_HINT, false);
        this.controller = new SleepTimerController(new SleepTimerController.Backend() {
            @Override public boolean isRunning() { return SleepTimer.isRunning(); }
            @Override public void start(int minutes) { SleepTimer.start(activity, minutes); }
            @Override public void stop() { SleepTimer.stop(activity); }
            @Override public void extend(int minutes) { SleepTimer.extend(activity, minutes); }
        });

        hintIdleText = PatchStrings.get(activity, "morphe_sleep_timer_hint_idle",
                "Tap the center to start. Hold to save time.");
        hintRunningText = PatchStrings.get(activity, "morphe_sleep_timer_hint_running",
                "Tap the center to stop.");

        if (amoled) {
            surfaceColor = 0xFF000000;
            surfaceStrokeColor = 0xFF232329;
            chipColor = 0xFF141419;
        } else if (dark) {
            surfaceColor = 0xFF1E1E1E;
            surfaceStrokeColor = 0;
            chipColor = 0xFF303030;
        } else {
            surfaceColor = 0xFFFFFFFF;
            surfaceStrokeColor = 0;
            chipColor = 0xFFEFEFEF;
        }
        textColor = dark ? 0xFFFFFFFF : 0xFF1A1A1A;
        subTextColor = dark ? 0xB3FFFFFF : 0x99000000;
    }

    private static boolean isDark(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            int c = value.data;
            double luminance = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c);
            return luminance < 128;
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isAmoledTheme(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            if (isPureBlack(value.data)) return true;
        }
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        String[] keys = {
                "dialog_dark",
                "dark_mode_surface",
                "design_dark_default_color_surface",
                "design_dark_default_color_background"
        };
        for (String name : keys) {
            int id = res.getIdentifier(name, "color", pkg);
            if (id != 0) {
                try {
                    if (isPureBlack(res.getColor(id, context.getTheme()))) return true;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static boolean isPureBlack(int color) {
        return Color.alpha(color) >= 240
                && Color.red(color) <= 4
                && Color.green(color) <= 4
                && Color.blue(color) <= 4;
    }

    private int dp(float v) {
        return (int) (v * density + 0.5f);
    }

    private TextView text(String value, float sp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private GradientDrawable rounded(int fill, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private void display() {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int width = Math.min(dp(360), metrics.widthPixels - dp(32));
        cardInnerWidth = width - dp(40);
        int dialSize = (int) Math.min(dp(300), Math.min(cardInnerWidth, metrics.heightPixels * 0.5f));

        root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = rounded(surfaceColor, 28);
        if (surfaceStrokeColor != 0) {
            cardBg.setStroke(dp(1), surfaceStrokeColor);
        }
        root.setBackground(cardBg);
        root.setPadding(dp(20), dp(18), dp(20), dp(18));

        TextView title = text(
                PatchStrings.get(activity, "morphe_sleep_timer", "Sleep timer"),
                18, textColor, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dial = new SleepTimerDial(activity, dark);
        LinearLayout.LayoutParams dialParams = new LinearLayout.LayoutParams(dialSize, dialSize);
        dialParams.gravity = Gravity.CENTER_HORIZONTAL;
        dialParams.topMargin = dp(10);
        root.addView(dial, dialParams);

        hint = text(hintIdleText, 12, subTextColor, false);
        hint.setGravity(Gravity.CENTER);
        hint.setMinLines(2);
        hint.setPadding(dp(4), dp(4), dp(4), dp(2));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(4);
        if (hintHidden) {
            hint.setVisibility(View.GONE);
        } else {
            hint.setClickable(true);
            hint.setOnClickListener(v -> {
                hintHidden = true;
                prefs.edit().putBoolean(KEY_HIDE_HINT, true).apply();
                hint.setVisibility(View.GONE);
            });
        }
        root.addView(hint, hintParams);

        SleepTimerFadeSlider fadeSlider = new SleepTimerFadeSlider(
                activity, dark, SleepTimer.getFadeSeconds(app));
        fadeSlider.setListener(seconds -> SleepTimer.setFadeSeconds(activity, seconds));
        LinearLayout.LayoutParams fadeParams = new LinearLayout.LayoutParams(
                dialSize, ViewGroup.LayoutParams.WRAP_CONTENT);
        fadeParams.gravity = Gravity.CENTER_HORIZONTAL;
        fadeParams.topMargin = dp(8);
        root.addView(fadeSlider, fadeParams);

        TextView savedTitle = text(
                PatchStrings.get(activity, "morphe_sleep_timer_saved_title", "Saved"),
                13, subTextColor, true);
        savedTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams savedTitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        savedTitleParams.topMargin = dp(10);
        root.addView(savedTitle, savedTitleParams);

        gridColumn = new LinearLayout(activity);
        gridColumn.setOrientation(LinearLayout.VERTICAL);
        gridScroll = new ScrollView(activity);
        gridScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        gridScroll.setOnTouchListener((v, e) -> {
            if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        gridScroll.addView(gridColumn, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, chipHeight());
        gridParams.topMargin = dp(8);
        root.addView(gridScroll, gridParams);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dial.setSelectedMinutes(loadLastMinutes(), false);
        dial.setListener(new SleepTimerDial.Listener() {
            @Override public void onMinutesChanged(int minutes) { updateChipSelection(); }
            @Override public void onLongPressSave(int minutes) { saveFavorite(minutes); }
            @Override public void onCenterTap() {
                controller.onCenterTap(dial.getSelectedMinutes());
                rememberSelection();
                refresh();
            }
            @Override public void onAddTime() {
                if (controller.onAddTime()) refresh();
            }
        });
        rebuildChips();

        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(scroll);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        final Runnable tick = new Runnable() {
            @Override public void run() {
                refresh();
                root.postDelayed(this, 1000);
            }
        };
        final Application application = activity.getApplication();
        final Application.ActivityLifecycleCallbacks closeWithActivity = new DismissWithActivity(activity, dialog);
        if (application != null) application.registerActivityLifecycleCallbacks(closeWithActivity);
        dialog.setOnDismissListener(d -> {
            rememberSelection();
            root.removeCallbacks(tick);
            if (application != null) application.unregisterActivityLifecycleCallbacks(closeWithActivity);
            if (showing.get() == dialog) showing.clear();
        });

        showing = new WeakReference<>(dialog);
        dialog.show();
        refresh();
        root.postDelayed(tick, 1000);
    }

    private int loadLastMinutes() {
        int saved = prefs.getInt(KEY_LAST_MINUTES, DEFAULT_MINUTES);
        return saved >= SleepTimerMath.MIN_MINUTES && saved <= SleepTimerMath.MAX_MINUTES
                ? saved : DEFAULT_MINUTES;
    }

    private void rememberSelection() {
        prefs.edit().putInt(KEY_LAST_MINUTES, dial.getSelectedMinutes()).apply();
    }

    private int chipHeight() {
        return dp(40);
    }

    private int chipGap() {
        return dp(8);
    }

    private void refresh() {
        controller.sync();
        boolean running = SleepTimer.isRunning();
        dial.setRunning(running, SleepTimer.remainingMillis());
        if (running != lastRunning) {
            lastRunning = running;
            if (!hintHidden) {
                hint.setText(running ? hintRunningText : hintIdleText);
            }
        }
        updateChipSelection();
    }

    private void startPreset(int minutes) {
        dial.setSelectedMinutes(minutes, true);
        controller.onPreset(minutes);
        rememberSelection();
        refresh();
    }

    private void saveFavorite(int minutes) {
        if (SleepTimerMath.addFavorite(favorites, minutes)) {
            persist();
            rebuildChips();
            String msg = PatchStrings.fmt(activity, "morphe_sleep_timer_saved_toast_fmt",
                    "Saved: %1$d min", minutes);
            Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
        } else {
            if (Build.VERSION.SDK_INT >= 30) dial.performHapticFeedback(HapticFeedbackConstants.REJECT);
            Toast.makeText(app,
                    PatchStrings.get(activity, "morphe_sleep_timer_already_saved", "Already saved"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void removeFavorite(int minutes) {
        if (SleepTimerMath.removeFavorite(favorites, minutes)) {
            persist();
            rebuildChips();
            String msg = PatchStrings.fmt(activity, "morphe_sleep_timer_removed_toast_fmt",
                    "Removed: %1$d min", minutes);
            Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
        }
    }

    private void persist() {
        prefs.edit().putString(KEY_FAVORITES, SleepTimerMath.serializeFavorites(favorites)).apply();
    }

    private void rebuildChips() {
        gridColumn.removeAllViews();
        int count = favorites.size();
        if (count == 0) {
            TextView empty = text(
                    PatchStrings.get(activity, "morphe_sleep_timer_empty", "Empty"),
                    13, subTextColor, false);
            empty.setGravity(Gravity.CENTER);
            gridColumn.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, chipHeight()));
            gridParams.height = chipHeight();
            gridScroll.setLayoutParams(gridParams);
            return;
        }

        int gap = chipGap();
        int chipWidth = Math.max(dp(48), (cardInnerWidth - (COLUMNS - 1) * gap) / COLUMNS);
        int rows = (count + COLUMNS - 1) / COLUMNS;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, chipHeight());
            rowParams.topMargin = r == 0 ? 0 : gap;
            gridColumn.addView(row, rowParams);

            int itemsInRow = Math.min(COLUMNS, count - r * COLUMNS);
            if (itemsInRow == COLUMNS) {
                for (int c = 0; c < COLUMNS; c++) {
                    int index = r * COLUMNS + c;
                    LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, chipHeight(), 1f);
                    cell.leftMargin = c == 0 ? 0 : gap / 2;
                    cell.rightMargin = c == COLUMNS - 1 ? 0 : gap / 2;
                    row.addView(newChip(favorites.get(index)), cell);
                }
            } else {
                row.setGravity(Gravity.CENTER_HORIZONTAL);
                for (int c = 0; c < itemsInRow; c++) {
                    int index = r * COLUMNS + c;
                    LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(chipWidth, chipHeight());
                    if (c > 0) cell.leftMargin = gap;
                    row.addView(newChip(favorites.get(index)), cell);
                }
            }
        }

        int visibleRows = Math.min(rows, VISIBLE_ROWS);
        gridParams.height = visibleRows * chipHeight() + (visibleRows - 1) * gap;
        gridScroll.setLayoutParams(gridParams);
        updateChipSelection();
    }

    private TextView newChip(final int minutes) {
        TextView chip = text(
                PatchStrings.fmt(activity, "morphe_sleep_timer_chip_fmt", "%1$d min", minutes),
                13, textColor, false);
        chip.setTag(minutes);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setPadding(dp(4), 0, dp(4), 0);
        chip.setClickable(true);
        chip.setOnClickListener(v -> startPreset(minutes));
        chip.setOnLongClickListener(v -> {
            removeFavorite(minutes);
            return true;
        });
        return chip;
    }

    private void updateChipSelection() {
        int highlighted = SleepTimer.isRunning() ? controller.startedPreset() : dial.getSelectedMinutes();
        for (int r = 0; r < gridColumn.getChildCount(); r++) {
            View rowView = gridColumn.getChildAt(r);
            if (!(rowView instanceof LinearLayout)) continue;
            LinearLayout row = (LinearLayout) rowView;
            for (int c = 0; c < row.getChildCount(); c++) {
                View chip = row.getChildAt(c);
                if (!(chip.getTag() instanceof Integer)) continue;
                boolean selected = ((Integer) chip.getTag()) == highlighted;
                GradientDrawable bg = rounded(selected ? ((ACCENT & 0x00FFFFFF) | 0x33000000) : chipColor, 18);
                if (selected) bg.setStroke(dp(1.5f), ACCENT);
                chip.setBackground(bg);
            }
        }
    }

    private static final class DismissWithActivity implements Application.ActivityLifecycleCallbacks {
        private final WeakReference<Activity> target;
        private final WeakReference<Dialog> dialog;

        DismissWithActivity(Activity activity, Dialog dialog) {
            this.target = new WeakReference<>(activity);
            this.dialog = new WeakReference<>(dialog);
        }

        @Override public void onActivityDestroyed(Activity activity) {
            if (target.get() != activity) return;
            Dialog d = dialog.get();
            if (d != null && d.isShowing()) d.dismiss();
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityResumed(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
    }
}