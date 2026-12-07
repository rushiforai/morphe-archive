// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerDialog.java
// Java / Android API 26+ / Bilingual circular Sleep Timer dialog with saved presets & fade-out toggle
// Derived from 2kshoka/morphe-patches (GPL-3.0), upgraded with bilingual VI/EN UI and fade-out switch.

package app.zaxor.extension.soundcloud.sleeptimer;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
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
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

public final class SleepTimerDialog {
    private static final String PREFS = "zaxor_sc_sleep_timer";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_LAST_MINUTES = "last_minutes";
    private static final int ACCENT = 0xFFFF5500;
    private static final int DEFAULT_MINUTES = 30;
    private static final int COLUMNS = 4;
    private static final int VISIBLE_ROWS = 2;

    private static WeakReference<Dialog> showing = new WeakReference<>(null);

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Dialog previous = showing.get();
        if (previous != null && previous.isShowing()) previous.dismiss();
        new SleepTimerDialog(activity).display();
    }

    private final Activity activity;
    private final Context app;
    private final boolean dark;
    private final float density;
    private final SharedPreferences prefs;
    private final List<Integer> favorites;
    private final SleepTimerController controller;

    private final int surfaceColor;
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
    private boolean lastRunning;

    private SleepTimerDialog(Activity activity) {
        this.activity = activity;
        this.app = activity.getApplicationContext();
        this.dark = isDark(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        this.prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String rawFavs = prefs.getString(KEY_FAVORITES, "15,30,45,60");
        this.favorites = SleepTimerMath.parseFavorites(rawFavs);
        this.controller = new SleepTimerController(new SleepTimerController.Backend() {
            @Override public boolean isRunning() { return SleepTimerEngine.isRunning(); }
            @Override public void start(int minutes) { SleepTimerEngine.start(app, minutes); }
            @Override public void stop() { SleepTimerEngine.stop(app); }
            @Override public void extend(int minutes) { SleepTimerEngine.extend(app, minutes); }
        });
        surfaceColor = dark ? 0xFF161616 : 0xFFFFFFFF;
        textColor = dark ? 0xFFFFFFFF : 0xFF1A1A1A;
        subTextColor = dark ? 0xB3FFFFFF : 0x99000000;
        chipColor = dark ? 0xFF2A2A2A : 0xFFEFEFEF;
    }

    private static boolean isDark(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            int c = value.data;
            double lum = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c);
            return lum < 128;
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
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

    private String hintIdle() {
        return SoundCloudI18n.t(
                "Tap the centre to start. Hold the ring to save a preset.",
                "Chạm vào tâm để chạy. Nhấn giữ vòng xoay để lưu mốc nhanh."
        );
    }

    private String hintRunning() {
        return SoundCloudI18n.t(
                "Tap the centre to stop. Tap +5 min to extend.",
                "Chạm vào tâm để dừng. Chạm +5 phút để gia hạn."
        );
    }

    private void display() {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        int width = Math.min(dp(360), metrics.widthPixels - dp(32));
        int dialSize = (int) Math.min(dp(290), Math.min(width - dp(40), metrics.heightPixels * 0.48f));

        root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(rounded(surfaceColor, 26));
        root.setPadding(dp(20), dp(18), dp(20), dp(18));

        TextView title = text(SoundCloudI18n.t("Sleep timer", "Hẹn giờ tắt nhạc"), 18, textColor, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dial = new SleepTimerDial(activity, dark);
        LinearLayout.LayoutParams dialParams = new LinearLayout.LayoutParams(dialSize, dialSize);
        dialParams.gravity = Gravity.CENTER_HORIZONTAL;
        dialParams.topMargin = dp(10);
        root.addView(dial, dialParams);

        hint = text(hintIdle(), 12, subTextColor, false);
        hint.setGravity(Gravity.CENTER);
        hint.setMinLines(2);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(6);
        root.addView(hint, hintParams);

        CheckBox fadeBox = new CheckBox(activity);
        fadeBox.setText(SoundCloudI18n.t("Fade out smoothly over last 30s", "Giảm dần âm lượng êm ái 30 giây cuối"));
        fadeBox.setTextColor(textColor);
        fadeBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        fadeBox.setChecked(SoundCloudSettings.isSleepFadeOutEnabled());
        fadeBox.setOnCheckedChangeListener((b, checked) -> SoundCloudSettings.setSleepFadeOutEnabled(checked));
        LinearLayout.LayoutParams fadeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fadeParams.gravity = Gravity.CENTER_HORIZONTAL;
        fadeParams.topMargin = dp(4);
        root.addView(fadeBox, fadeParams);

        TextView endTrackBtn = text(
                SleepTimerEngine.isEndOfTrackArmed()
                        ? SoundCloudI18n.t("Cancel end-of-track stop", "Hủy dừng cuối bài hiện tại")
                        : SoundCloudI18n.t("Stop after current track", "Dừng sau khi hết bài hiện tại"),
                12.5f, ACCENT, true);
        endTrackBtn.setGravity(Gravity.CENTER);
        endTrackBtn.setPadding(dp(14), dp(8), dp(14), dp(8));
        endTrackBtn.setBackground(rounded(chipColor, 16));
        endTrackBtn.setClickable(true);
        endTrackBtn.setOnClickListener(v -> {
            if (SleepTimerEngine.isEndOfTrackArmed()) {
                SleepTimerEngine.stop(app);
            } else {
                SleepTimerEngine.startEndOfTrack(app);
            }
            if (dialog != null && dialog.isShowing()) dialog.dismiss();
        });
        LinearLayout.LayoutParams endTrackParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        endTrackParams.topMargin = dp(8);
        root.addView(endTrackBtn, endTrackParams);

        TextView savedTitle = text(
                SoundCloudI18n.t("Saved presets (hold chip to delete)", "Mốc yêu thích (giữ lâu để xóa)"),
                12.5f, subTextColor, true);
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
        gridParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, chipHeight());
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
        return saved >= SleepTimerMath.MIN_MINUTES && saved <= SleepTimerMath.MAX_MINUTES ? saved : DEFAULT_MINUTES;
    }

    private void rememberSelection() {
        prefs.edit().putInt(KEY_LAST_MINUTES, dial.getSelectedMinutes()).apply();
    }

    private int chipHeight() {
        return dp(38);
    }

    private int chipGap() {
        return dp(8);
    }

    private void refresh() {
        controller.sync();
        boolean running = SleepTimerEngine.isRunning();
        boolean eot = SleepTimerEngine.isEndOfTrackArmed();
        dial.setRunning(running, SleepTimerEngine.remainingMillis());
        if (eot) {
            lastRunning = true;
            hint.setText(SoundCloudI18n.t(
                    "Armed: pauses at end of track (tap +5m for countdown)",
                    "Đã bật: dừng sau bài hiện tại (chạm +5p để đếm ngược)"));
        } else if (running != lastRunning) {
            lastRunning = running;
            hint.setText(running ? hintRunning() : hintIdle());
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
        String label = SleepTimerMath.formatMinutes(minutes, SoundCloudI18n.isVietnamese());
        if (SleepTimerMath.addFavorite(favorites, minutes)) {
            persist();
            rebuildChips();
            Toast.makeText(app, SoundCloudI18n.t("Saved: " + label, "Đã lưu: " + label), Toast.LENGTH_SHORT).show();
        } else {
            if (Build.VERSION.SDK_INT >= 30) dial.performHapticFeedback(HapticFeedbackConstants.REJECT);
            Toast.makeText(app, SoundCloudI18n.t("Already saved", "Mốc này đã tồn tại"), Toast.LENGTH_SHORT).show();
        }
    }

    private void removeFavorite(int minutes) {
        String label = SleepTimerMath.formatMinutes(minutes, SoundCloudI18n.isVietnamese());
        if (SleepTimerMath.removeFavorite(favorites, minutes)) {
            persist();
            rebuildChips();
            Toast.makeText(app, SoundCloudI18n.t("Removed: " + label, "Đã xóa: " + label), Toast.LENGTH_SHORT).show();
        }
    }

    private void persist() {
        prefs.edit().putString(KEY_FAVORITES, SleepTimerMath.serializeFavorites(favorites)).apply();
    }

    private void rebuildChips() {
        gridColumn.removeAllViews();
        int count = favorites.size();
        if (count == 0) {
            TextView empty = text(SoundCloudI18n.t("No presets yet", "Chưa có mốc nào"), 13, subTextColor, false);
            empty.setGravity(Gravity.CENTER);
            gridColumn.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, chipHeight()));
            gridParams.height = chipHeight();
            gridScroll.setLayoutParams(gridParams);
            return;
        }
        int rows = (count + COLUMNS - 1) / COLUMNS;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, chipHeight());
            rowParams.topMargin = r == 0 ? 0 : chipGap();
            gridColumn.addView(row, rowParams);

            for (int c = 0; c < COLUMNS; c++) {
                int index = r * COLUMNS + c;
                LinearLayout.LayoutParams cell = new LinearLayout.LayoutParams(0, chipHeight(), 1f);
                cell.leftMargin = c == 0 ? 0 : chipGap() / 2;
                cell.rightMargin = c == COLUMNS - 1 ? 0 : chipGap() / 2;
                if (index < count) {
                    row.addView(newChip(favorites.get(index)), cell);
                } else {
                    row.addView(new View(activity), cell);
                }
            }
        }
        int visibleRows = Math.min(rows, VISIBLE_ROWS);
        gridParams.height = visibleRows * chipHeight() + (visibleRows - 1) * chipGap();
        gridScroll.setLayoutParams(gridParams);
        updateChipSelection();
    }

    private TextView newChip(final int minutes) {
        String unit = SoundCloudI18n.isVietnamese() ? "p" : "m";
        TextView chip = text(minutes + unit, 13, textColor, false);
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
        int highlighted = SleepTimerEngine.isRunning() ? controller.startedPreset() : dial.getSelectedMinutes();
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

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
    }
}
