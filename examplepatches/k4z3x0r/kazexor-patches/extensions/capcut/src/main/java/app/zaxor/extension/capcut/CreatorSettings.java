/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.StatFs;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraI18n;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.WeakHashMap;

public final class CreatorSettings implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "CapCutCreator";
    private static final String PILL = "cc.creator.pill";
    private static final String PREFLIGHT = "cc.creator.preflight";
    private static final String AWAKE = "cc.creator.awake";
    private static final String MAIN = "com.vega.main.MainActivity";
    private static final String SETTINGS = "com.vega.nativesettings.SettingActivity";
    private static final String EDIT = "com.vega.edit.editpage.activity.EditActivity";
    private static final long MINIMUM_FREE_BYTES = 512L * 1024L * 1024L;
    private static final Map<View, Stripe> CONTRAST_OVERLAYS = new WeakHashMap<>();
    private static final Map<Activity, Object> CHECKS = new WeakHashMap<>();

    private static final class Stripe extends ColorDrawable implements View.OnLayoutChangeListener {
        Stripe() { super(0xffffda24); }
        @Override public void onLayoutChange(View v, int l, int t, int r, int b,
                                             int oldL, int oldT, int oldR, int oldB) {
            setBounds(0, 0, r - l, b - t);
        }
    }
    private static final Map<View, Option> CONTRAST_OPTIONS = new WeakHashMap<>();
    private static volatile SharedPreferences prefs;
    private static boolean callbacksRegistered;
    private static boolean warned;

    private enum Option {
        TIMELINE("Highlight timeline playhead", "Làm nổi vạch phát trên dòng thời gian", "Video editor", "Trình chỉnh sửa video"),
        AUDIO("Highlight music preview playhead", "Làm nổi vạch phát khi nghe thử nhạc", "Audio preview", "Nghe thử âm thanh"),
        PROGRESS("High contrast export progress", "Tăng tương phản tiến độ xuất", "Photo and video export", "Xuất ảnh và video"),
        SCREEN("Keep export and result screens awake", "Giữ sáng màn hình xuất và kết quả", "Display", "Hiển thị"),
        SHORTCUT("Floating X0R button", "Nút X0R nổi", "Quick access", "Truy cập nhanh"),
        PREFLIGHT("Export storage preflight", "Kiểm tra dung lượng trước khi xuất", "Export safety", "An toàn xuất");

        final String en;
        final String vi;
        final String sectionEn;
        final String sectionVi;
        Option(String en, String vi, String sectionEn, String sectionVi) {
            this.en = en;
            this.vi = vi;
            this.sectionEn = sectionEn;
            this.sectionVi = sectionVi;
        }
        String title() { return AuroraI18n.localize(en, vi); }
        boolean enabled() { return isApplied() && prefs.getBoolean(name(), false); }
    }

    private CreatorSettings() {}

    // The only entry point is injected by the same atomic patch as all six controls.
    static boolean isApplied() { return prefs != null; }

    public static synchronized void install(Activity activity) {
        if (isApplied() || callbacksRegistered) return;
        try {
            Application app = activity.getApplication();
            SharedPreferences settings = app.getSharedPreferences("cc_creator_accessibility", 0);
            app.registerActivityLifecycleCallbacks(new CreatorSettings());
            callbacksRegistered = true;
            prefs = settings;
        } catch (Throwable error) { warn(error); }
    }

    private static synchronized void warn(Throwable error) {
        if (warned) return;
        warned = true;
        Log.w(TAG, "Creator controls unavailable: " + error.getClass().getSimpleName());
    }

    public static void timeline(View root) { schedule(root, Option.TIMELINE, "ivPlayHead"); }
    public static void audio(View root) { schedule(root, Option.AUDIO, "music_playhead"); }

    private static void schedule(View root, Option option, String name) {
        try {
            if (!option.enabled() || root == null) return;
            root.post(() -> {
                try {
                    if (!option.enabled()) return;
                    int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
                    if (id == 0) id = root.getResources().getIdentifier(name, "id", "com.lemon.lvoverseas");
                    View head = id == 0 ? null : root.findViewById(id);
                    if (head == null) return;
                    removeContrastOverlay(head);
                    Stripe stripe = new Stripe();
                    head.getOverlay().add(stripe);
                    CONTRAST_OVERLAYS.put(head, stripe);
                    CONTRAST_OPTIONS.put(head, option);
                    head.addOnLayoutChangeListener(stripe);
                    stripe.setBounds(0, 0, head.getWidth(), head.getHeight());
                    Log.i(TAG, option == Option.AUDIO ? "CC audio contrast applied" : "CC timeline contrast applied");
                } catch (RuntimeException error) { warn(error); }
            });
        } catch (Throwable error) { warn(error); }
    }

    // Only the label retains its listener and original drawable strongly.
    private static final Map<TextView, WeakReference<ProgressStyle>> STYLES = new WeakHashMap<>();
    private static final class ProgressStyle implements View.OnAttachStateChangeListener {
        final ColorStateList original, contrast = ColorStateList.valueOf(Color.WHITE);
        final Drawable background;
        final ColorDrawable dark = new ColorDrawable(0xff161616);
        final boolean bold;

        ProgressStyle(TextView label) {
            original = label.getTextColors();
            background = label.getBackground();
            bold = label.getPaint().isFakeBoldText();
        }
        void restore(TextView label) {
            label.removeOnAttachStateChangeListener(this);
            STYLES.remove(label);
            if (label.getTextColors() == contrast) label.setTextColor(original);
            if (label.getBackground() == dark && dark.getColor() == 0xff161616) label.setBackground(background);
            if (!bold && label.getPaint().isFakeBoldText()) label.getPaint().setFakeBoldText(false);
            label.requestLayout();
            label.invalidate();
        }
        @Override public void onViewAttachedToWindow(View v) {
            if (!Option.PROGRESS.enabled()) restore((TextView) v);
        }
        @Override public void onViewDetachedFromWindow(View v) {}
    }

    public static void progress(Object view) {
        try {
            if (!Option.PROGRESS.enabled() || !(view instanceof TextView)) return;
            TextView label = (TextView) view;
            if (STYLES.containsKey(label)) return;
            ProgressStyle style = new ProgressStyle(label);
            label.addOnAttachStateChangeListener(style);
            STYLES.put(label, new WeakReference<>(style));
            label.setTextColor(style.contrast);
            label.setBackground(style.dark);
            label.getPaint().setFakeBoldText(true);
            label.requestLayout();
            Log.i(TAG, "CC progress contrast applied");
        } catch (Throwable error) { warn(error); }
    }

    @Override public void onActivityResumed(Activity a) {
        try {
            if (!isApplied()) return;
            String name = a.getClass().getName();
            if (MAIN.equals(name)) {
                AuroraExclusiveSettingsEntry.ensureLauncherShortcut(a, "cc.creator", "CapCut X0R", "CapCut X0R", null);
                if (AuroraExclusiveSettingsEntry.consumeOpenHubIntent(a)) show(a);
            }
            if (SETTINGS.equals(name)) {
                AuroraExclusiveSettingsEntry.attachToSettingsActivity(a,
                    new AuroraExclusiveSettingsEntry.EntrySpec("CapCut X0R",
                        AuroraI18n.localize("Editing accessibility", "Hỗ trợ chỉnh sửa"), "X0R",
                        0xff00796b, 0xff003d36, false, () -> show(a)));
            }
            syncWindow(a);
        } catch (Throwable error) { warn(error); }
    }

    private static void syncWindow(Activity a) {
        String name = a.getClass().getName();
        boolean export = ExportScope.includes(name);
        if (!export && !MAIN.equals(name) && !EDIT.equals(name) && !SETTINGS.equals(name)) return;
        cleanupDisabledOverlays();
        ViewGroup content = a.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        if (export) syncStorage(a, content);
        View marker = content.findViewWithTag(AWAKE);
        if (export && Option.SCREEN.enabled()) {
            if (marker == null) {
                marker = new View(a);
                marker.setTag(AWAKE);
                marker.setKeepScreenOn(true);
                content.addView(marker, new FrameLayout.LayoutParams(1, 1));
                Log.i(TAG, "CC export awake active");
            }
        } else if (marker != null) content.removeView(marker);
        View pill = content.findViewWithTag(PILL);
        if (!Option.SHORTCUT.enabled()) {
            if (pill != null) content.removeView(pill);
        } else if (pill == null) {
            Button button = new Button(a);
            button.setText("X0R");
            button.setTag(PILL);
            button.setOnClickListener(v -> show(a));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.END | Gravity.CENTER_VERTICAL);
            content.addView(button, params);
        }
    }

    private static final ThreadPoolExecutor STORAGE = new ThreadPoolExecutor(
            0, 1, 15, TimeUnit.SECONDS, new ArrayBlockingQueue<>(4),
            task -> new Thread(task, "CapCut-storage"));

    private static void syncStorage(Activity activity, ViewGroup root) {
        if (!Option.PREFLIGHT.enabled()) {
            clearStorage(activity, root);
            return;
        }
        if (CHECKS.containsKey(activity)) return;
        Object ticket = new Object();
        CHECKS.put(activity, ticket);
        WeakReference<Activity> ref = new WeakReference<>(activity);
        Application app = activity.getApplication();
        Runnable check = () -> {
            long available = -1;
            try { available = new StatFs(app.getFilesDir().getAbsolutePath()).getAvailableBytes(); }
            catch (RuntimeException error) { warn(error); }
            final long free = available;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Activity a = ref.get();
                    if (a == null || CHECKS.get(a) != ticket) return;
                    CHECKS.remove(a);
                    if (a.isFinishing() || a.isDestroyed()) return;
                    ViewGroup content = a.findViewById(android.R.id.content);
                    if (!(content instanceof FrameLayout)) return;
                    if (!Option.PREFLIGHT.enabled() || !storageWarningRequired(free)) {
                        clearStorage(a, content);
                        return;
                    }
                    if (content.findViewWithTag(PREFLIGHT) != null) return;
                    TextView warning = new TextView(a);
                    warning.setTag(PREFLIGHT);
                    warning.setText(AuroraI18n.localize("Low storage. Export may fail.", "Ít dung lượng. Xuất có thể thất bại."));
                    warning.setTextColor(Color.WHITE);
                    warning.setBackgroundColor(0xff9b1c1c);
                    warning.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
                    int pad = Math.round(8 * a.getResources().getDisplayMetrics().density);
                    warning.setPadding(pad, pad, pad, pad);
                    content.addView(warning, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
                    Log.i(TAG, "CC export storage preflight warning");
                } catch (RuntimeException error) { warn(error); }
            });
        };
        try { STORAGE.execute(check); }
        catch (RejectedExecutionException error) {
            clearStorage(activity, root);
            warn(error);
        }
    }

    private static void clearStorage(Activity a, ViewGroup content) {
        CHECKS.remove(a);
        View warning = content == null ? null : content.findViewWithTag(PREFLIGHT);
        if (warning != null) content.removeView(warning);
    }

    static boolean storageWarningRequired(long availableBytes) {
        return availableBytes >= 0 && availableBytes < MINIMUM_FREE_BYTES;
    }

    static long minimumFreeBytes() {
        return MINIMUM_FREE_BYTES;
    }

    private static void removeContrastOverlay(View view) {
        Stripe stripe = CONTRAST_OVERLAYS.remove(view);
        CONTRAST_OPTIONS.remove(view);
        if (stripe != null && view != null) {
            view.removeOnLayoutChangeListener(stripe);
            view.getOverlay().remove(stripe);
        }
    }

    private static void cleanupDisabledOverlays() {
        if (!Option.PROGRESS.enabled()) {
            for (TextView label : new ArrayList<>(STYLES.keySet())) {
                WeakReference<ProgressStyle> ref = STYLES.get(label);
                ProgressStyle style = ref == null ? null : ref.get();
                if (label != null && style != null) style.restore(label);
            }
        }
        for (View view : new ArrayList<>(CONTRAST_OVERLAYS.keySet())) {
            Option option = CONTRAST_OPTIONS.get(view);
            if (view == null || option == null || !option.enabled()) removeContrastOverlay(view);
        }
    }

    private static void show(Activity a) {
        if (!isApplied() || a.isFinishing() || a.isDestroyed()) return;
        try {
            LinearLayout panel = new LinearLayout(a);
            panel.setOrientation(LinearLayout.VERTICAL);
            int space = Math.round(18 * a.getResources().getDisplayMetrics().density);
            panel.setPadding(space, space, space, space);
            EditText search = new EditText(a);
            search.setSingleLine(true);
            search.setHint(AuroraI18n.localize("Search", "Tìm kiếm"));
            panel.addView(search);
            TextView hint = new TextView(a);
            hint.setText(AuroraI18n.localize("Reopen the editor or export screen to refresh colors.",
                    "Mở lại trình chỉnh sửa hoặc màn hình xuất để cập nhật màu."));
            panel.addView(hint);
            TextView packageName = new TextView(a);
            packageName.setText(a.getPackageName());
            panel.addView(packageName);
            for (Option option : Option.values()) {
                Switch toggle = new Switch(a);
                toggle.setText(AuroraI18n.localize(option.sectionEn, option.sectionVi) + "\n" + option.title());
                toggle.setMinHeight(space * 3);
                toggle.setChecked(option.enabled());
                toggle.setTag(option);
                toggle.setOnCheckedChangeListener((v, checked) -> {
                    try {
                        prefs.edit().putBoolean(option.name(), checked).apply();
                        syncWindow(a);
                    } catch (RuntimeException error) { warn(error); }
                });
                panel.addView(toggle);
            }
            search.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                public void afterTextChanged(Editable s) {}
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    for (Option option : Option.values()) {
                        View row = panel.findViewWithTag(option);
                        boolean found = AuroraI18n.matchesCrossLanguage(s.toString(), option.title(), option.en, option.vi, option.name());
                        row.setVisibility(found ? View.VISIBLE : View.GONE);
                    }
                }
            });
            ScrollView scroll = new ScrollView(a);
            scroll.addView(panel);
            new AlertDialog.Builder(a).setTitle("CapCut X0R").setView(scroll)
                    .setPositiveButton(android.R.string.ok, null).show();
        } catch (RuntimeException error) { warn(error); }
    }

    @Override public void onActivityPaused(Activity a) {
        try {
            if (!ExportScope.includes(a.getClass().getName())) return;
            ViewGroup content = a.findViewById(android.R.id.content);
            clearStorage(a, content);
            View marker = content == null ? null : content.findViewWithTag(AWAKE);
            if (marker != null) content.removeView(marker);
        } catch (RuntimeException error) { warn(error); }
    }
    @Override public void onActivityCreated(Activity a, Bundle state) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
