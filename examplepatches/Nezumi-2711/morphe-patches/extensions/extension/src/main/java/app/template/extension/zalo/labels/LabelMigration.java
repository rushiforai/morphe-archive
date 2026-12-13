package app.template.extension.zalo.labels;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Turns the custom folders of the retired Conversation folders patch ({@link LegacyFolders}) into
 * Zalo's own server-synced labels. Offered once per launch the first time Messages shows (see
 * {@link #onMessagesShown}) and from Nezumi Settings ({@link #start}). The work itself is
 * {@link MigrationRunner}; this class owns the dialogs and the background thread. The old
 * preferences are never deleted.
 */
public final class LabelMigration {
    private LabelMigration() { }

    private static final String TAG = "LabelMigration";
    private static final Patch PATCH = Patch.CONVERSATION_LABELS;

    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    /** The prompt was shown (and maybe put off) in this process: not again until the next launch. */
    private static volatile boolean prompted;

    /** The Messages tab is up (main thread): ask about moving the old folders, once per launch. */
    public static void onMessagesShown() {
        if (prompted || RUNNING.get()) return;
        try {
            Context context = ZaloEnv.appContext(PATCH);
            Activity activity = LabelTabs.activity();
            if (context == null || activity == null || activity.isFinishing() || !LegacyFolders.shouldPrompt(context)) return;
            prompted = true;
            new Handler(Looper.getMainLooper()).post(() -> ask(activity));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "migration prompt failed", failure);
        }
    }

    /** Settings row "Move old folders": the same flow, on demand. */
    public static void start(Activity activity) {
        if (activity == null) activity = LabelTabs.activity();
        if (activity == null || activity.isFinishing()) {
            NezumiLog.w(PATCH, TAG, "no activity to ask about the folders");
            return;
        }
        if (RUNNING.get()) return;
        ask(activity);
    }

    // ==================== dialogs ====================

    private static void ask(Activity activity) {
        try {
            Context app = activity.getApplicationContext();
            List<LegacyFolder> folders = MigrationRunner.remaining(LegacyFolders.load(app), LegacyFolders.doneKeys(app));
            if (folders.isEmpty()) return;
            show(activity, "Thư mục hội thoại cũ",
                "Phát hiện " + folders.size() + " thư mục cũ. Chuyển thành thẻ phân loại (đồng bộ Web/PC)?",
                true, new String[] { "Không", "Để sau", "Chuyển" },
                new Runnable[] {
                    () -> LegacyFolders.markDeclined(app),
                    () -> { },
                    () -> migrate(activity),
                });
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "migration prompt failed", failure);
        }
    }

    /**
     * A Zalo-styled dialog with a row of buttons (last one primary). Back or a tap outside runs the
     * "later" action (index 1 of three, else the first).
     */
    private static Dialog show(Activity activity, String title, String message, boolean cancelable,
            String[] labels, Runnable[] actions) {
        boolean darkMode = ZaloUi.isDarkMode(activity);
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 22), ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(activity, darkMode));
        background.setCornerRadius(ZaloUi.px(activity, 12));
        box.setBackground(background);
        TextView heading = ZaloUi.text(activity, title, darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(android.graphics.Typeface.create(heading.getTypeface(), android.graphics.Typeface.BOLD));
        box.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView body = ZaloUi.text(activity, message, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        body.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = ZaloUi.px(activity, 8);
        bodyParams.bottomMargin = ZaloUi.px(activity, 18);
        box.addView(body, bodyParams);
        boolean[] decided = { false };
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        for (int index = 0; index < labels.length; index++) {
            int chosen = index;
            TextView button = ZaloUi.button(activity, labels[index], index == labels.length - 1, darkMode);
            button.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 9), ZaloUi.px(activity, 12), ZaloUi.px(activity, 9));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (index > 0) params.leftMargin = ZaloUi.px(activity, 8);
            row.addView(button, params);
            button.setOnClickListener(view -> {
                if (decided[0]) return;
                decided[0] = true;
                dialog.dismiss();
                run(actions[chosen]);
            });
        }
        box.addView(row);
        dialog.setCancelable(cancelable);
        dialog.setCanceledOnTouchOutside(cancelable);
        dialog.setOnCancelListener(view -> {
            if (decided[0]) return;
            decided[0] = true;
            run(actions[labels.length == 3 ? 1 : 0]);
        });
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 40), ZaloUi.px(activity, 340));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        return dialog;
    }

    private static void run(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "dialog action failed", failure);
        }
    }

    /** A non-cancelable "Đang chuyển… x/y" dialog; {@code progress[0]} updates it. */
    private static Dialog progressDialog(Activity activity, TextView[] label, ProgressBar[] bar) {
        boolean darkMode = ZaloUi.isDarkMode(activity);
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 22), ZaloUi.px(activity, 20), ZaloUi.px(activity, 22));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(activity, darkMode));
        background.setCornerRadius(ZaloUi.px(activity, 12));
        box.setBackground(background);
        label[0] = ZaloUi.text(activity, "Đang chuyển…", darkMode);
        box.addView(label[0], new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bar[0] = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar[0].setMax(1);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barParams.topMargin = ZaloUi.px(activity, 14);
        box.addView(bar[0], barParams);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        window.setLayout(Math.min(activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(activity, 40),
            ZaloUi.px(activity, 320)), ViewGroup.LayoutParams.WRAP_CONTENT);
        return dialog;
    }

    // ==================== the run ====================

    private static void migrate(Activity activity) {
        if (!RUNNING.compareAndSet(false, true)) return;
        Context app = activity.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        TextView[] label = new TextView[1];
        ProgressBar[] bar = new ProgressBar[1];
        Dialog progress;
        try {
            progress = progressDialog(activity, label, bar);
        } catch (RuntimeException failure) {
            RUNNING.set(false);
            NezumiLog.w(PATCH, TAG, "progress dialog failed", failure);
            return;
        }
        List<LegacyFolder> folders = LegacyFolders.load(app);
        Set<String> doneKeys = LegacyFolders.doneKeys(app);
        Thread worker = new Thread(() -> {
            MigrationResult result = null;
            try {
                NezumiLog.i(PATCH, TAG, "moving " + folders.size() + " old folders to labels");
                result = MigrationRunner.run(folders, doneKeys, new ZaloMigrationBackend(), (done, total) ->
                    main.post(() -> {
                        try {
                            label[0].setText("Đang chuyển… " + done + "/" + total);
                            bar[0].setMax(Math.max(total, 1));
                            bar[0].setProgress(done);
                        } catch (RuntimeException ignored) {
                            // The dialog went away with its activity; the run goes on.
                        }
                    }));
                // Save what is done now, so even a killed app does not redo it.
                LegacyFolders.saveDoneKeys(app, result.doneKeys);
                if (result.complete) LegacyFolders.markMigrated(app);
                syncAll();
                NezumiLog.i(PATCH, TAG, "done: " + result.foldersDone + " folders, " + result.conversationsDone
                    + " conversations, failed " + result.failedFolders.size() + "/" + result.failedConversations
                    + ", limited " + result.limitedConversations);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(PATCH, TAG, "migration crashed", failure);
            } finally {
                RUNNING.set(false);
            }
            String text = result == null ? "Không chuyển được thư mục cũ. Thử lại trong Cài đặt Nezumi." : result.summary();
            main.post(() -> {
                try {
                    progress.dismiss();
                } catch (RuntimeException ignored) {
                    // Already gone.
                }
                LabelTabs.refresh();
                main.postDelayed(LabelTabs::refresh, 2000);
                if (activity.isFinishing()) return;
                try {
                    show(activity, "Thư mục hội thoại cũ", text, true, new String[] { "Đóng" }, new Runnable[] { () -> { } });
                } catch (RuntimeException failure) {
                    NezumiLog.w(PATCH, TAG, "result dialog failed", failure);
                }
            });
        }, "NezumiLabelMigration");
        worker.start();
    }

    /** fo4.b().c(): Zalo's own full label sync, so the local copy matches the server. */
    private static void syncAll() {
        try {
            Object sync = Class.forName("fo4").getMethod("b").invoke(null);
            sync.getClass().getMethod("c").invoke(sync);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "full sync unavailable (fo4.b().c)", failure);
        }
    }
}
