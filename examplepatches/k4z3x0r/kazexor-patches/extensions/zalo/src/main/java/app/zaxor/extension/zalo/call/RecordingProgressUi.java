/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * The popup that shows {@link RecordingProgress}: a card above the bottom of whichever Zalo screen
 * is in front, which the user can hide into a draggable chip on the side edge and reopen with a tap.
 * It is added to the resumed activity's decor view (no overlay permission) and moves along when
 * another Zalo screen comes to the front. Finished successes collapse and go away on their own;
 * problems stay until closed. With the option off, or with no Zalo screen in front, the old toasts
 * are shown instead ({@link #toastIfHidden}).
 */
public final class RecordingProgressUi implements RecordingProgress.Listener {
    private static final String TAG = "RecordingProgressUi";
    private static final String LAYER_TAG = "zaxor-recording-progress";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final RecordingProgressUi INSTANCE = new RecordingProgressUi();

    private static final int MODE_NONE = 0;
    private static final int MODE_CARD = 1;
    private static final int MODE_CHIP = 2;

    private static final int RED = 0xFFE5484D;
    private static final int AMBER = 0xFFD98A00;
    /** Gap between the card and the bottom: clears Zalo's tab bar and the chat input bar. */
    private static final int CARD_BOTTOM_DP = 72;
    private static final int CHIP_DP = 52;
    private static final long COLLAPSE_MS = 200;
    /** How long the collapsed chip of a finished success stays before it goes too. */
    private static final long CHIP_LINGER_MS = 1400;

    private static volatile boolean registered;
    private static volatile WeakReference<Activity> resumed = new WeakReference<>(null);

    // Main-thread state.
    private int mode = MODE_NONE;
    private Activity host;
    private FrameLayout layer;
    private View card;
    private ChipView chip;
    private boolean darkMode;
    private boolean chipLeft;
    private float chipY = 0.42f;
    private boolean dismissPending;
    private boolean progressPosted;
    private final Map<Integer, BarView> bars = new HashMap<>();
    private final Map<Integer, TextView> percents = new HashMap<>();

    private RecordingProgressUi() { }

    // ---- entry points ----

    /** Registers the activity tracking and the progress listener once; cheap afterwards. */
    static void ensureStarted(Context context) {
        if (registered || context == null) return;
        synchronized (RecordingProgressUi.class) {
            if (registered) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            if (!(app instanceof Application)) return;
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }

                @Override public void onActivityResumed(Activity activity) {
                    resumed = new WeakReference<>(activity);
                    INSTANCE.render();
                }

                @Override public void onActivityPaused(Activity activity) {
                    if (resumed.get() == activity) resumed = new WeakReference<>(null);
                    if (INSTANCE.host == activity) INSTANCE.detach();
                }

                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }

                @Override public void onActivityDestroyed(Activity activity) {
                    if (INSTANCE.host == activity) INSTANCE.detach();
                }
            });
            if (context instanceof Activity) resumed = new WeakReference<>((Activity) context);
            RecordingProgress.INSTANCE.setListener(INSTANCE);
            registered = true;
        }
    }

    /** The call ended: draw again, so an error held back during the call can open the card. */
    static void onCallEnded() {
        MAIN.post(() -> {
            if (RecordingProgress.INSTANCE.jobs().isEmpty()) return;
            INSTANCE.render();
        });
    }

    /** True when the popup reports recordings, so the saver's own toasts are not needed. */
    static boolean handles() {
        Activity activity = resumed.get();
        return activity != null && !activity.isFinishing() && enabled(activity);
    }

    /** Pure-JVM policy: fallback post-recording toasts only fire when the popup is off AND the user opted in. */
    static boolean shouldShowFallbackToast(boolean progressHandled, boolean postToastEnabled) {
        return !progressHandled && postToastEnabled;
    }

    /** Pure-JVM policy: in-call transition status toasts (video switch, pause/resume) stay silent when both popup & toasts are off. */
    static boolean shouldShowStatusToast(boolean progressEnabled, boolean postToastEnabled) {
        return progressEnabled || postToastEnabled;
    }

    static boolean shouldShowStatusToast(Context context) {
        return shouldShowStatusToast(enabled(context), postToastEnabled(context));
    }

    /** Optional post-recording toast: suppressed by default when the progress popup is turned off. */
    static void toastIfHidden(String message) {
        Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
        if (shouldShowFallbackToast(handles(), postToastEnabled(context))) {
            CallRecorder.toast(message);
        }
    }

    private static boolean enabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_PROGRESS, true);
    }

    private static boolean postToastEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_POST_TOAST, false);
    }

    @Override public void onChanged(boolean structural) {
        if (structural) {
            MAIN.post(this::render);
            return;
        }
        synchronized (this) {
            if (progressPosted) return;
            progressPosted = true;
        }
        MAIN.post(() -> {
            synchronized (this) {
                progressPosted = false;
            }
            updateProgress();
        });
    }

    // ---- rendering ----

    private void render() {
        try {
            List<RecordingProgress.Job> jobs = RecordingProgress.INSTANCE.jobs();
            if (jobs.isEmpty()) {
                mode = MODE_NONE;
                cancelDismiss();
                detach();
                return;
            }
            Activity activity = resumed.get();
            // Start small: the screen stays clean, and the call buttons stay free. A tap opens the card.
            if (mode == MODE_NONE) mode = MODE_CHIP;
            scheduleDismiss(jobs);
            if (activity == null || activity.isFinishing() || !enabled(activity)) {
                detach();
                return;
            }
            // An error opens the card once, but not over the call buttons; hidden again, it stays a chip.
            if (!CallScreen.isForeground(activity) && RecordingProgress.takeNewErrors(jobs)) mode = MODE_CARD;
            if (!attach(activity)) return;
            bars.clear();
            percents.clear();
            if (mode == MODE_CARD) {
                removeChip();
                showCard(jobs);
            } else {
                removeCard();
                showChip(jobs);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "progress popup failed", failure);
        }
    }

    private void updateProgress() {
        try {
            for (RecordingProgress.Job job : RecordingProgress.INSTANCE.jobs()) {
                BarView bar = bars.get(job.id);
                if (bar != null) bar.setPercent(job.percent());
                RecordingProgress.Step[] steps = job.steps();
                for (int index = 0; index < steps.length; index++) {
                    TextView text = percents.get(job.id * 16 + index);
                    if (text != null) text.setText(job.stepPercent(index) + "%");
                }
            }
            if (chip != null) chip.setPercent(RecordingProgress.overallPercent(RecordingProgress.INSTANCE.jobs()));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "progress update failed", failure);
        }
    }

    private boolean attach(Activity activity) {
        if (host == activity && layer != null && layer.getParent() != null) return true;
        detach();
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return false;
        host = activity;
        darkMode = ZaloUi.isDarkMode(activity);
        layer = new FrameLayout(activity);
        layer.setTag(LAYER_TAG);
        layer.setClipChildren(false);
        layer.setElevation(dp(24));
        ((ViewGroup) decor).addView(layer, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return true;
    }

    private void detach() {
        if (layer != null && layer.getParent() instanceof ViewGroup) ((ViewGroup) layer.getParent()).removeView(layer);
        layer = null;
        card = null;
        chip = null;
        host = null;
        bars.clear();
        percents.clear();
    }

    private void removeCard() {
        if (card != null && layer != null) layer.removeView(card);
        card = null;
    }

    private void removeChip() {
        if (chip != null && layer != null) layer.removeView(chip);
        chip = null;
    }

    private int[] insets() {
        int top = 0;
        int bottom = 0;
        try {
            WindowInsets insets = layer.getRootWindowInsets();
            if (insets != null) {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "window insets unavailable", failure);
        }
        return new int[] { top, bottom };
    }

    // ---- card ----

    private void showCard(List<RecordingProgress.Job> jobs) {
        Context context = host;
        boolean fresh = card == null;
        int scroll = 0;
        if (!fresh) {
            View body = card.findViewWithTag("body");
            if (body != null) scroll = body.getScrollY();
            layer.removeView(card);
        }
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClickable(true);
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, darkMode));
        background.setCornerRadius(dp(16));
        background.setStroke(Math.max(1, dp(1) / 2), withAlpha(ZaloUi.primaryText(context, darkMode), 0x18));
        box.setBackground(background);
        box.setElevation(dp(12));
        box.addView(header(jobs));

        MaxHeightScroll body = new MaxHeightScroll(context);
        body.setTag("body");
        body.setVerticalScrollBarEnabled(false);
        body.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(14), dp(2), dp(14), dp(12));
        for (int index = 0; index < jobs.size(); index++) {
            if (index > 0) {
                View line = new View(context);
                line.setBackgroundColor(ZaloUi.divider(context, darkMode));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
                params.setMargins(0, dp(10), 0, dp(10));
                list.addView(line, params);
            }
            list.addView(jobView(jobs.get(index)));
        }
        body.addView(list);
        box.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int[] insets = insets();
        int height = layer.getHeight() > 0 ? layer.getHeight() : context.getResources().getDisplayMetrics().heightPixels;
        body.maxHeight = (int) (height * 0.55f);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        params.setMargins(dp(10), 0, dp(10), insets[1] + dp(CARD_BOTTOM_DP));
        layer.addView(box, params);
        card = box;
        final int restore = scroll;
        if (restore > 0) body.post(() -> body.scrollTo(0, restore));
        if (fresh) {
            box.setAlpha(0f);
            box.setTranslationY(dp(18));
            box.animate().alpha(1f).translationY(0f).setDuration(220).start();
        }
    }

    private View header(List<RecordingProgress.Job> jobs) {
        Context context = host;
        RecordingProgress.Severity summary = RecordingProgress.summary(jobs);
        int running = RecordingProgress.running(jobs);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(4), dp(6));

        int tone = toneOf(summary);
        ImageView badge = new ImageView(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(withAlpha(tone, 0x24));
        badge.setBackground(circle);
        int glyph = summary == RecordingProgress.Severity.RUNNING ? Glyph.RECORD
            : summary == RecordingProgress.Severity.ERROR ? Glyph.ERROR
            : summary == RecordingProgress.Severity.WARNING ? Glyph.WARN
            : summary == RecordingProgress.Severity.DROPPED ? Glyph.DASH : Glyph.CHECK_CIRCLE;
        badge.setImageDrawable(new Glyph(glyph, tone));
        badge.setPadding(dp(7), dp(7), dp(7), dp(7));
        row.addView(badge, new LinearLayout.LayoutParams(dp(32), dp(32)));

        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(LinearLayout.VERTICAL);
        String title;
        if (summary == RecordingProgress.Severity.RUNNING) {
            title = running > 1 ? text("Đang xử lý " + running + " bản ghi", "Processing " + running + " recordings")
                : text("Đang xử lý bản ghi", "Processing recording");
        } else if (summary == RecordingProgress.Severity.ERROR) {
            title = text("Bản ghi gặp sự cố", "Recording problem");
        } else if (summary == RecordingProgress.Severity.WARNING) {
            title = text("Đã lưu, có lưu ý", "Saved, with a note");
        } else if (summary == RecordingProgress.Severity.DROPPED) {
            title = text("Không lưu bản ghi", "Recording not saved");
        } else {
            title = text("Đã xong bản ghi", "Recording done");
        }
        TextView titleView = label(title, 15, ZaloUi.primaryText(context, darkMode), true);
        titles.addView(titleView);
        String peer = jobs.get(jobs.size() - 1).peerName;
        TextView sub = label(TextUtils.isEmpty(peer) ? text("Ghi âm cuộc gọi", "Call recording")
            : text("Cuộc gọi với ", "Call with ") + peer, 12, ZaloUi.secondaryText(darkMode), false);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(sub);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMargins(dp(10), 0, dp(4), 0);
        row.addView(titles, titleParams);

        row.addView(iconButton(Glyph.CHEVRON_DOWN, text("Thu nhỏ thành bong bóng", "Minimize to chip"), view -> hideCard()));
        if (running == 0) {
            row.addView(iconButton(Glyph.CLOSE, text("Đóng", "Close"), view -> close()));
        }
        return row;
    }

    private View iconButton(int glyph, String description, View.OnClickListener listener) {
        ImageView button = new ImageView(host);
        button.setImageDrawable(new Glyph(glyph, ZaloUi.secondaryText(darkMode)));
        button.setPadding(dp(8), dp(8), dp(8), dp(8));
        button.setContentDescription(description);
        button.setBackground(ripple(true));
        button.setOnClickListener(listener);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        return button;
    }

    private View jobView(RecordingProgress.Job job) {
        Context context = host;
        int primary = ZaloUi.primaryText(context, darkMode);
        int secondary = ZaloUi.secondaryText(darkMode);
        int accent = ZaloUi.accentColor(darkMode);
        RecordingProgress.Result result = job.result();
        RecordingProgress.Severity severity = job.severity();
        boolean dropped = severity == RecordingProgress.Severity.DROPPED;
        boolean compact = severity == RecordingProgress.Severity.OK || dropped;

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        boolean videoCall = job.video || job.videoLost();
        ImageView kind = new ImageView(context);
        kind.setImageDrawable(new Glyph(videoCall ? Glyph.VIDEO : Glyph.MIC, secondary));
        head.addView(kind, new LinearLayout.LayoutParams(dp(18), dp(18)));
        LinearLayout names = new LinearLayout(context);
        names.setOrientation(LinearLayout.VERTICAL);
        names.addView(label(videoCall ? text("Ghi hình cuộc gọi video", "Video call recording")
            : text("Ghi âm cuộc gọi thoại", "Voice call recording"), 14, primary, false));
        String file = job.fileName();
        String line = (dropped || file == null ? "" : file + " · ") + clock(job.durationMs);
        TextView fileView = label(line, 11.5f, secondary, false);
        fileView.setSingleLine(true);
        fileView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        names.addView(fileView);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMargins(dp(8), 0, dp(8), 0);
        head.addView(names, nameParams);
        if (!dropped) {
            TextView ext = label(extensionOf(job).toUpperCase(Locale.ROOT), 11, secondary, true);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(ZaloUi.section(context, darkMode));
            pill.setCornerRadius(dp(9));
            ext.setBackground(pill);
            ext.setPadding(dp(7), dp(1), dp(7), dp(1));
            head.addView(ext);
        }
        box.addView(head);

        if (!compact) {
            BarView bar = new BarView(context, withAlpha(primary, 0x18),
                severity == RecordingProgress.Severity.ERROR ? RED : severity == RecordingProgress.Severity.WARNING ? AMBER : accent);
            bar.setPercent(job.percent());
            bars.put(job.id, bar);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
            barParams.setMargins(0, dp(8), 0, dp(6));
            box.addView(bar, barParams);
            RecordingProgress.Step[] steps = job.steps();
            for (int index = 0; index < steps.length; index++) box.addView(stepRow(job, steps[index], index));
        }

        if (result != null) {
            int tone = toneOf(severity);
            LinearLayout note = new LinearLayout(context);
            note.setOrientation(LinearLayout.HORIZONTAL);
            note.setPadding(dp(10), dp(8), dp(10), dp(8));
            GradientDrawable fill = new GradientDrawable();
            fill.setColor(withAlpha(tone, 0x1A));
            fill.setCornerRadius(dp(10));
            note.setBackground(fill);
            int glyph = severity == RecordingProgress.Severity.ERROR ? Glyph.ERROR
                : severity == RecordingProgress.Severity.WARNING ? Glyph.WARN : dropped ? Glyph.DASH : Glyph.CHECK_CIRCLE;
            ImageView icon = new ImageView(context);
            icon.setImageDrawable(new Glyph(glyph, tone));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(16), dp(16));
            iconParams.setMargins(0, dp(1), dp(8), 0);
            note.addView(icon, iconParams);
            note.addView(label(resultText(job), 13, primary, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noteParams.setMargins(0, dp(8), 0, 0);
            box.addView(note, noteParams);
            if (job.hasFile()) {
                LinearLayout actions = new LinearLayout(context);
                actions.setOrientation(LinearLayout.HORIZONTAL);
                actions.addView(action(Glyph.PLAY, text("Phát", "Play"), view -> play(job)));
                actions.addView(action(Glyph.SHARE, text("Chia sẻ", "Share"), view -> share(job)));
                actions.addView(action(Glyph.FOLDER, text("Mở thư mục", "Open folder"), view -> openFolder(job)));
                LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                actionParams.setMargins(-dp(6), dp(6), 0, 0);
                box.addView(actions, actionParams);
            }
        }
        return box;
    }

    private View stepRow(RecordingProgress.Job job, RecordingProgress.Step step, int index) {
        Context context = host;
        RecordingProgress.State state = job.state(index);
        int accent = ZaloUi.accentColor(darkMode);
        int color = state == RecordingProgress.State.FAILED ? RED
            : state == RecordingProgress.State.WARNED ? AMBER
            : state == RecordingProgress.State.ACTIVE || state == RecordingProgress.State.DONE ? ZaloUi.primaryText(context, darkMode)
            : ZaloUi.secondaryText(darkMode);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(24));
        if (state == RecordingProgress.State.SKIPPED) row.setAlpha(0.55f);
        View icon;
        if (state == RecordingProgress.State.ACTIVE) {
            ProgressBar spinner = new ProgressBar(context, null, android.R.attr.progressBarStyleSmall);
            spinner.setIndeterminate(true);
            spinner.setIndeterminateTintList(ColorStateList.valueOf(accent));
            icon = spinner;
        } else {
            int glyph = state == RecordingProgress.State.DONE ? Glyph.CHECK
                : state == RecordingProgress.State.FAILED ? Glyph.ERROR
                : state == RecordingProgress.State.WARNED ? Glyph.WARN
                : state == RecordingProgress.State.SKIPPED ? Glyph.DASH : Glyph.DOT;
            int tint = state == RecordingProgress.State.DONE ? accent : color;
            ImageView image = new ImageView(context);
            image.setImageDrawable(new Glyph(glyph, tint));
            icon = image;
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconParams.setMargins(dp(1), 0, dp(9), 0);
        row.addView(icon, iconParams);
        TextView name = label(stepText(job, step, state), 13, color, state == RecordingProgress.State.ACTIVE);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (state == RecordingProgress.State.ACTIVE && (step == RecordingProgress.Step.ENCODE || step == RecordingProgress.Step.MUX)) {
            TextView percent = label(job.stepPercent(index) + "%", 12, accent, true);
            percents.put(job.id * 16 + index, percent);
            row.addView(percent);
        }
        return row;
    }

    private View action(int glyph, String title, View.OnClickListener listener) {
        Context context = host;
        int accent = ZaloUi.accentColor(darkMode);
        LinearLayout button = new LinearLayout(context);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(10), dp(6), dp(10), dp(6));
        button.setBackground(ripple(false));
        button.setClickable(true);
        button.setOnClickListener(listener);
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(new Glyph(glyph, accent));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(16), dp(16));
        iconParams.setMargins(0, 0, dp(6), 0);
        button.addView(icon, iconParams);
        button.addView(label(title, 13, accent, true));
        return button;
    }

    // ---- chip ----

    private void showChip(List<RecordingProgress.Job> jobs) {
        boolean fresh = chip == null;
        if (fresh) {
            chip = new ChipView(host);
            chip.setContentDescription(text("Mở tiến trình bản ghi", "Open recording progress"));
            layer.addView(chip, new FrameLayout.LayoutParams(dp(CHIP_DP), dp(CHIP_DP)));
            chip.setScaleX(0.5f);
            chip.setScaleY(0.5f);
            chip.setAlpha(0f);
            chip.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).start();
        }
        RecordingProgress.Severity summary = RecordingProgress.summary(jobs);
        int running = RecordingProgress.running(jobs);
        int tone = summary == RecordingProgress.Severity.ERROR ? RED : summary == RecordingProgress.Severity.WARNING ? AMBER
            : ZaloUi.accentColor(darkMode);
        boolean indeterminate = running > 0;
        boolean videoRunning = false;
        for (RecordingProgress.Job job : jobs) {
            if (job.result() != null) continue;
            if (job.video) videoRunning = true;
            RecordingProgress.Step active = job.activeStep();
            if (active == RecordingProgress.Step.ENCODE || active == RecordingProgress.Step.MUX) indeterminate = false;
        }
        int glyph = running > 0 ? (videoRunning ? Glyph.VIDEO : Glyph.MIC)
            : summary == RecordingProgress.Severity.ERROR ? Glyph.ERROR
            : summary == RecordingProgress.Severity.WARNING ? Glyph.WARN : Glyph.CHECK;
        String badge = running > 1 ? String.valueOf(running)
            : running == 0 && (summary == RecordingProgress.Severity.ERROR || summary == RecordingProgress.Severity.WARNING) ? "!" : null;
        chip.setLook(tone, glyph, badge, indeterminate);
        chip.setPercent(RecordingProgress.overallPercent(jobs));
        layer.post(this::placeChip);
    }

    private void placeChip() {
        if (chip == null || layer == null || chip.dragging) return;
        int width = layer.getWidth();
        int height = layer.getHeight();
        if (width == 0 || height == 0) return;
        int[] insets = insets();
        int size = dp(CHIP_DP);
        int top = insets[0] + dp(40);
        int bottom = height - insets[1] - dp(CARD_BOTTOM_DP) - size;
        chip.setX(chipLeft ? dp(8) : width - size - dp(8));
        chip.setY(top + chipY * Math.max(0, bottom - top));
    }

    /** Released after a drag: snap to the nearer side edge; the spot is kept for this session only. */
    private void snapChip() {
        if (chip == null || layer == null) return;
        int width = layer.getWidth();
        int height = layer.getHeight();
        int[] insets = insets();
        int size = dp(CHIP_DP);
        int top = insets[0] + dp(40);
        int bottom = height - insets[1] - dp(CARD_BOTTOM_DP) - size;
        chipLeft = chip.getX() + size / 2f < width / 2f;
        float y = Math.max(top, Math.min(bottom, chip.getY()));
        chipY = bottom > top ? (y - top) / (bottom - top) : 0f;
        chip.animate().x(chipLeft ? dp(8) : width - size - dp(8)).y(y).setDuration(200).start();
    }

    // ---- actions ----

    private void hideCard() {
        View current = card;
        if (current == null) return;
        mode = MODE_CHIP;
        current.animate().alpha(0f).scaleX(0.4f).scaleY(0.4f).translationX(current.getWidth() * 0.22f)
            .setDuration(COLLAPSE_MS).setListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    current.animate().setListener(null);
                    if (card == current) render();
                }
            }).start();
    }

    private void expand() {
        mode = MODE_CARD;
        render();
    }

    private void close() {
        cancelDismiss();
        RecordingProgress.INSTANCE.clearFinished();
    }

    private void play(RecordingProgress.Job job) {
        Object value = job.saved();
        if (!(value instanceof RecordingSaver.Saved) || host == null) return;
        RecordingSaver.Saved saved = (RecordingSaver.Saved) value;
        String name = job.fileName() == null ? "" : job.fileName();
        try {
            Uri uri = saved.uri != null ? saved.uri : Uri.fromFile(saved.file);
            String mime = name.endsWith(".mp4") ? "video/mp4" : name.endsWith(".wav") ? "audio/x-wav"
                : name.endsWith(".ogg") ? "audio/ogg" : "audio/mp4";
            Intent intent = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            host.startActivity(Intent.createChooser(intent, name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "opening the recording failed", failure);
            Toast.makeText(host, text("Không mở được bản ghi: ", "Cannot open the recording: ") + name, Toast.LENGTH_LONG).show();
        }
    }

    private void openFolder(RecordingProgress.Job job) {
        if (host == null) return;
        String name = job.fileName();
        CallRecorder.openFolder(host, name != null && name.endsWith(".mp4"));
    }

    private void share(RecordingProgress.Job job) {
        Object value = job.saved();
        if (!(value instanceof RecordingSaver.Saved) || host == null) return;
        RecordingSaver.Saved saved = (RecordingSaver.Saved) value;
        String name = job.fileName() == null ? "" : job.fileName();
        try {
            Uri uri = saved.uri != null ? saved.uri : Uri.fromFile(saved.file);
            String mime = name.endsWith(".mp4") ? "video/mp4" : name.endsWith(".wav") ? "audio/x-wav"
                : name.endsWith(".ogg") ? "audio/ogg" : "audio/mp4";
            Intent send = new Intent(Intent.ACTION_SEND)
                .setType(mime)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            host.startActivity(Intent.createChooser(send, text("Chia sẻ bản ghi", "Share recording"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "sharing the recording failed", failure);
            Toast.makeText(host, text("Không chia sẻ được bản ghi: ", "Cannot share the recording: ") + name,
                Toast.LENGTH_LONG).show();
        }
    }

    // ---- auto dismiss ----

    private final Runnable dismiss = this::dismissNow;

    private void scheduleDismiss(List<RecordingProgress.Job> jobs) {
        long delay = RecordingProgress.autoDismissMs(jobs);
        if (delay < 0) {
            cancelDismiss();
            return;
        }
        if (dismissPending) return;
        dismissPending = true;
        MAIN.postDelayed(dismiss, delay);
    }

    private void cancelDismiss() {
        dismissPending = false;
        MAIN.removeCallbacks(dismiss);
    }

    /** Success: the card shrinks into the chip, which then goes away with the finished jobs. */
    private void dismissNow() {
        if (RecordingProgress.autoDismissMs(RecordingProgress.INSTANCE.jobs()) < 0) {
            dismissPending = false;
            return;
        }
        if (mode == MODE_CARD && card != null) {
            hideCard();
            MAIN.postDelayed(dismiss, COLLAPSE_MS + CHIP_LINGER_MS);
            return;
        }
        dismissPending = false;
        if (chip != null) {
            ChipView current = chip;
            current.animate().scaleX(0.5f).scaleY(0.5f).alpha(0f).setDuration(220).setListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    current.animate().setListener(null);
                    RecordingProgress.INSTANCE.clearFinished();
                }
            }).start();
        } else {
            RecordingProgress.INSTANCE.clearFinished();
        }
    }

    // ---- texts ----

    private String stepText(RecordingProgress.Job job, RecordingProgress.Step step, RecordingProgress.State state) {
        String folder = job.folder();
        String peer = TextUtils.isEmpty(job.peerName) ? text("người nhận", "the other person") : job.peerName;
        switch (step) {
            case FINISH_AUDIO:
                return text("Hoàn tất ghi âm", "Finishing the recording");
            case FINISH_VIDEO:
                if (state == RecordingProgress.State.WARNED && !job.videoLost() && job.videoCodecFallback()) {
                    return text("Không dùng được H.265, đã ghi bằng H.264", "Could not use H.265, recorded with H.264");
                }
                return state == RecordingProgress.State.WARNED ? text("Không hoàn tất được hình", "Could not finish the video")
                    : text("Hoàn tất ghi hình", "Finishing the video");
            case ENCODE:
                if (state == RecordingProgress.State.WARNED && !job.wavFallback() && job.audioCodecFallback()) {
                    return text("Không mã hoá được Opus, đã dùng AAC", "Could not encode Opus, used AAC");
                }
                return state == RecordingProgress.State.WARNED ? text("Không mã hoá được, giữ WAV", "Could not encode, WAV kept")
                    : text("Mã hoá âm thanh", "Encoding audio");
            case MUX:
                return state == RecordingProgress.State.WARNED ? text("Không ghép được hình, giữ âm thanh", "Could not merge the video, audio kept")
                    : text("Ghép hình và âm thanh", "Merging video and audio");
            case SAVE:
                if (state == RecordingProgress.State.FAILED) return text("Không lưu được", "Could not save");
                if (folder == null) return text("Lưu bản ghi", "Save the recording");
                if (state == RecordingProgress.State.ACTIVE) return text("Đang lưu vào ", "Saving to ") + folder;
                if (state == RecordingProgress.State.DONE) return text("Đã lưu vào ", "Saved to ") + folder;
                return text("Lưu vào ", "Save to ") + folder;
            case SEND:
                if (state == RecordingProgress.State.ACTIVE) return text("Đang gửi cho ", "Sending to ") + peer + "…";
                if (state == RecordingProgress.State.DONE) return text("Đã gửi cho ", "Sent to ") + peer;
                if (state == RecordingProgress.State.FAILED) return text("Gửi cho " + peer + " thất bại", "Sending to " + peer + " failed");
                if (state == RecordingProgress.State.SKIPPED) return text("Không gửi", "Not sent");
                return text("Gửi cho ", "Send to ") + peer;
            default:
                return step.name();
        }
    }

    private String resultText(RecordingProgress.Job job) {
        String peer = TextUtils.isEmpty(job.peerName) ? text("người nhận", "the other person") : job.peerName;
        List<String> parts = new ArrayList<>();
        if (job.videoLost()) parts.add(text("Không ghi được hình, đã lưu âm thanh", "Couldn't record the video, saved the audio"));
        else if (job.wavFallback()) parts.add(text("Không chuyển được sang m4a, đã lưu WAV", "Couldn't convert to m4a, saved as WAV"));
        else if (job.audioCodecFallback()) parts.add(text("Không mã hoá được Opus, đã lưu AAC (.m4a)", "Couldn't encode Opus, saved as AAC (.m4a)"));
        if (job.videoCodecFallback() && !job.videoLost()) {
            parts.add(text("Máy không mã hoá được H.265, đã ghi bằng H.264", "Couldn't encode H.265, recorded with H.264"));
        }
        if (job.folderFallback()) {
            parts.add(text("Không ghi được vào thư mục đã chọn, đã lưu vào ", "Could not write to the chosen folder, saved to ") + job.folder());
        }
        RecordingProgress.Result result = job.result();
        if (result != null) {
            switch (result) {
                case SAVED:
                    parts.add(text("Đã lưu (không tự động gửi)", "Saved (not sent automatically)"));
                    break;
                case SENT:
                    parts.add(text("Đã gửi cho ", "Sent to ") + peer);
                    if (job.deleteFailed()) parts.add(text("không xoá được bản ghi trên máy", "the recording could not be deleted"));
                    break;
                case SENT_DELETED:
                    parts.add(text("Đã gửi cho " + peer + ", đã xoá bản trên máy", "Sent to " + peer + ", deleted from this device"));
                    break;
                case DROPPED:
                    parts.add(text("Bản ghi quá ngắn, đã bỏ", "Recording too short, discarded"));
                    break;
                case NO_DATA:
                    parts.add(text("Không có dữ liệu ghi âm", "No recorded data"));
                    break;
                case SAVE_FAILED:
                    parts.add(job.keptPath() == null ? text("Lưu bản ghi thất bại", "Saving the recording failed")
                        : text("Lưu bản ghi thất bại. Tệp tạm vẫn ở ", "Saving failed. The temporary file is still at ") + job.keptPath());
                    break;
                case SEND_FAILED:
                    parts.add(text("Gửi bản ghi thất bại, đã giữ tệp trên máy", "Sending failed, the file is kept on this device"));
                    break;
                case SEND_SKIPPED:
                    parts.add(job.skipReason() == RecordingProgress.SKIP_TOO_LARGE
                        ? text("Bản ghi lớn hơn 1 GB, không tự động gửi (đã lưu trên máy)", "The recording is over 1 GB, not sent (kept on this device)")
                        : text("Không xác định được người nhận, chưa gửi bản ghi", "Recipient unknown, recording not sent"));
                    break;
                default:
                    break;
            }
        }
        return TextUtils.join(". ", parts);
    }

    private static String extensionOf(RecordingProgress.Job job) {
        String name = job.fileName();
        int dot = name == null ? -1 : name.lastIndexOf('.');
        if (dot >= 0) return name.substring(dot + 1);
        return job.video ? "mp4" : "m4a";
    }

    private static String clock(long ms) {
        long seconds = Math.max(0, ms / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    private String text(String vietnamese, String english) {
        Context context = host != null ? host : ZaloEnv.appContext(Patch.CALL_RECORDING);
        return context == null || ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context) ? vietnamese : english;
    }

    // ---- view helpers ----

    private int toneOf(RecordingProgress.Severity severity) {
        if (severity == RecordingProgress.Severity.ERROR) return RED;
        if (severity == RecordingProgress.Severity.WARNING) return AMBER;
        if (severity == RecordingProgress.Severity.DROPPED) return ZaloUi.secondaryText(darkMode);
        return ZaloUi.accentColor(darkMode);
    }

    private TextView label(String value, float sp, int color, boolean medium) {
        TextView view = new TextView(host);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setLineSpacing(0, 1.2f);
        if (medium) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private Drawable ripple(boolean borderless) {
        TypedValue value = new TypedValue();
        int attribute = borderless ? android.R.attr.selectableItemBackgroundBorderless : android.R.attr.selectableItemBackground;
        if (host.getTheme().resolveAttribute(attribute, value, true) && value.resourceId != 0) {
            try {
                return host.getDrawable(value.resourceId);
            } catch (RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "ripple unavailable", failure);
            }
        }
        return null;
    }

    private int dp(float value) {
        Context context = host != null ? host : ZaloEnv.appContext(Patch.CALL_RECORDING);
        return context == null ? Math.round(value * 3) : ZaloUi.px(context, value);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    /** ScrollView capped at {@link #maxHeight} so a long job list scrolls instead of covering the screen. */
    private static final class MaxHeightScroll extends ScrollView {
        int maxHeight = Integer.MAX_VALUE;

        MaxHeightScroll(Context context) {
            super(context);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST));
        }
    }

    /** Thin rounded progress bar. */
    private static final class BarView extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int percent;

        BarView(Context context, int trackColor, int fillColor) {
            super(context);
            track.setColor(trackColor);
            fill.setColor(fillColor);
        }

        void setPercent(int value) {
            if (value == percent) return;
            percent = value;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float radius = getHeight() / 2f;
            rect.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(rect, radius, radius, track);
            rect.right = getWidth() * percent / 100f;
            if (rect.right > 0) canvas.drawRoundRect(rect, radius, radius, fill);
        }
    }

    /** Round chip with a progress ring, an icon and an optional badge; tap to open, drag to move. */
    private final class ChipView extends View {
        private final Paint surface = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arc = new RectF();
        private final int slop;
        private int tone;
        private int percent;
        private boolean indeterminate;
        private String badge;
        private Glyph icon;
        private float downX;
        private float downY;
        private float startX;
        private float startY;
        private boolean dragging;

        ChipView(Context context) {
            super(context);
            slop = ViewConfiguration.get(context).getScaledTouchSlop();
            surface.setColor(ZaloUi.dialogColor(context, darkMode));
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeCap(Paint.Cap.ROUND);
            badgeText.setColor(Color.WHITE);
            badgeText.setTextAlign(Paint.Align.CENTER);
            badgeText.setTypeface(Typeface.DEFAULT_BOLD);
            setClickable(true);
            setFocusable(true);
            setElevation(dp(8));
            setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            setOnClickListener(view -> expand());
        }

        void setLook(int tone, int glyph, String badge, boolean indeterminate) {
            this.tone = tone;
            this.badge = badge;
            this.indeterminate = indeterminate;
            icon = new Glyph(glyph, tone);
            invalidate();
        }

        void setPercent(int value) {
            percent = value;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float size = Math.min(getWidth(), getHeight());
            float center = size / 2f;
            canvas.drawCircle(center, center, center, surface);
            float stroke = dp(3.5f);
            float inset = dp(3) + stroke / 2f;
            arc.set(inset, inset, size - inset, size - inset);
            ring.setStrokeWidth(stroke);
            ring.setColor(withAlpha(tone, 0x30));
            canvas.drawOval(arc, ring);
            ring.setColor(tone);
            if (indeterminate) {
                float start = (SystemClock.uptimeMillis() % 1000L) * 0.36f;
                canvas.drawArc(arc, start, 100, false, ring);
                postInvalidateOnAnimation();
            } else if (percent > 0) {
                canvas.drawArc(arc, -90, 360f * percent / 100f, false, ring);
            }
            if (icon != null) {
                int half = dp(11);
                icon.setBounds((int) center - half, (int) center - half, (int) center + half, (int) center + half);
                icon.draw(canvas);
            }
            if (badge != null) {
                float radius = dp(9);
                float cx = size - radius + dp(1);
                float cy = radius - dp(1);
                badgeFill.setColor(surface.getColor());
                canvas.drawCircle(cx, cy, radius + dp(2), badgeFill);
                badgeFill.setColor(tone);
                canvas.drawCircle(cx, cy, radius, badgeFill);
                badgeText.setTextSize(dp(11));
                canvas.drawText(badge, cx, cy - (badgeText.descent() + badgeText.ascent()) / 2f, badgeText);
            }
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = getX();
                    startY = getY();
                    dragging = false;
                    animate().cancel();
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (!dragging && Math.hypot(dx, dy) > slop) {
                        dragging = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                        // Not a tap any more: let the view drop its pressed state and pending click.
                        MotionEvent cancel = MotionEvent.obtain(event);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.onTouchEvent(cancel);
                        cancel.recycle();
                    }
                    if (dragging) {
                        View parent = (View) getParent();
                        setX(Math.max(0, Math.min(parent.getWidth() - getWidth(), startX + dx)));
                        setY(Math.max(0, Math.min(parent.getHeight() - getHeight(), startY + dy)));
                        return true;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (dragging) {
                        dragging = false;
                        snapChip();
                        setPressed(false);
                        return true;
                    }
                    break;
                default:
                    break;
            }
            return super.onTouchEvent(event);
        }
    }

    /** Small stroked icons drawn on a 24-unit grid, so the popup does not depend on Zalo's drawables. */
    private static final class Glyph extends Drawable {
        static final int CHECK = 1;
        static final int CHECK_CIRCLE = 2;
        static final int WARN = 3;
        static final int ERROR = 4;
        static final int DOT = 5;
        static final int DASH = 6;
        static final int CHEVRON_DOWN = 7;
        static final int CLOSE = 8;
        static final int PLAY = 9;
        static final int FOLDER = 10;
        static final int MIC = 11;
        static final int VIDEO = 12;
        static final int RECORD = 13;
        static final int SHARE = 14;

        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF oval = new RectF();
        private final int kind;

        Glyph(int kind, int color) {
            this.kind = kind;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(color);
            fill.setColor(color);
        }

        @Override public void draw(Canvas canvas) {
            float left = getBounds().left;
            float top = getBounds().top;
            float unit = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(left, top);
            canvas.scale(unit, unit);
            stroke.setStrokeWidth(1.9f);
            path.reset();
            switch (kind) {
                case CHECK:
                    path.moveTo(5, 12.5f);
                    path.lineTo(9.5f, 17);
                    path.lineTo(19, 7.5f);
                    canvas.drawPath(path, stroke);
                    break;
                case CHECK_CIRCLE:
                    canvas.drawCircle(12, 12, 8.5f, stroke);
                    path.moveTo(8, 12.3f);
                    path.lineTo(10.7f, 15);
                    path.lineTo(16, 9.6f);
                    canvas.drawPath(path, stroke);
                    break;
                case WARN:
                    path.moveTo(12, 4);
                    path.lineTo(21, 20);
                    path.lineTo(3, 20);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawLine(12, 10, 12, 14.5f, stroke);
                    canvas.drawCircle(12, 17, 1.1f, fill);
                    break;
                case ERROR:
                    canvas.drawCircle(12, 12, 8.5f, stroke);
                    canvas.drawLine(12, 7.5f, 12, 13, stroke);
                    canvas.drawCircle(12, 16.3f, 1.1f, fill);
                    break;
                case DOT:
                    fill.setAlpha(110);
                    canvas.drawCircle(12, 12, 3.5f, fill);
                    break;
                case DASH:
                    canvas.drawLine(7, 12, 17, 12, stroke);
                    break;
                case CHEVRON_DOWN:
                    path.moveTo(6, 9.5f);
                    path.lineTo(12, 15.5f);
                    path.lineTo(18, 9.5f);
                    canvas.drawPath(path, stroke);
                    break;
                case CLOSE:
                    canvas.drawLine(6.5f, 6.5f, 17.5f, 17.5f, stroke);
                    canvas.drawLine(17.5f, 6.5f, 6.5f, 17.5f, stroke);
                    break;
                case PLAY:
                    path.moveTo(8, 5.5f);
                    path.lineTo(18.5f, 12);
                    path.lineTo(8, 18.5f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                case FOLDER:
                    path.moveTo(3.5f, 7);
                    path.lineTo(3.5f, 17.5f);
                    path.lineTo(20.5f, 17.5f);
                    path.lineTo(20.5f, 9);
                    path.lineTo(11, 9);
                    path.lineTo(9, 6);
                    path.lineTo(3.5f, 6);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                case MIC:
                    oval.set(9, 3.5f, 15, 14.5f);
                    canvas.drawRoundRect(oval, 3, 3, stroke);
                    oval.set(6, 5.5f, 18, 17.5f);
                    canvas.drawArc(oval, 0, 180, false, stroke);
                    canvas.drawLine(12, 17.5f, 12, 20.5f, stroke);
                    break;
                case VIDEO:
                    oval.set(3, 6.5f, 15.5f, 17.5f);
                    canvas.drawRoundRect(oval, 2, 2, stroke);
                    path.moveTo(15.5f, 10.5f);
                    path.lineTo(20.5f, 7.5f);
                    path.lineTo(20.5f, 16.5f);
                    path.lineTo(15.5f, 13.5f);
                    canvas.drawPath(path, stroke);
                    break;
                case RECORD:
                    canvas.drawCircle(12, 12, 8, stroke);
                    canvas.drawCircle(12, 12, 3.8f, fill);
                    break;
                case SHARE:
                    canvas.drawCircle(17.5f, 5.5f, 2.3f, stroke);
                    canvas.drawCircle(6.5f, 12f, 2.3f, stroke);
                    canvas.drawCircle(17.5f, 18.5f, 2.3f, stroke);
                    canvas.drawLine(8.6f, 10.8f, 15.4f, 6.7f, stroke);
                    canvas.drawLine(8.6f, 13.2f, 15.4f, 17.3f, stroke);
                    break;
                default:
                    break;
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) {
            stroke.setAlpha(alpha);
            fill.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            stroke.setColorFilter(filter);
            fill.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override public int getIntrinsicWidth() {
            return -1;
        }

        @Override public int getIntrinsicHeight() {
            return -1;
        }
    }
}
