package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.ToggleView;

/** Settings + manual controls for the background Auto Spotlight loop. */
public final class AutoSpotlightDialog extends Dialog {
    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private ToggleView enableSwitch;
    private TextView intervalButton;
    private TextView statusLabel;
    private TextView logLabel;
    private TextView runButton;
    private TextView permsLabel;
    private TextView filterSummaryLabel;
    private boolean running = false;
    private boolean overlayPrompted = false;
    private boolean exactPrompted = false;
    private boolean batteryPrompted = false;

    public AutoSpotlightDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.55f;
            window.setAttributes(lp);
        }
        setContentView(build());
        updateUi();
    }

    private TextView chipButton(Context c, String text, boolean primary) {
        int accent = BC.accent(c);
        TextView tv = BC.text(c, text, 13f, primary ? BC.onAccent(c) : BC.text(), true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 14f), BC.dp(c, 10f));
        tv.setBackground(primary
                ? BC.pressable(BC.round(accent, BC.dpf(c, 14f)), BC.alpha(0xFFFFFFFF, 0.18f))
                : BC.pressable(BC.round(BC.chip(), BC.dpf(c, 14f), BC.stroke(), BC.dpf(c, 1f)), BC.alpha(accent, 0.20f)));
        tv.setClickable(true);
        return tv;
    }

    private void sectionLabel(LinearLayout box, Context c, String text) {
        TextView tv = BC.text(c, text.toUpperCase(java.util.Locale.US), 10.5f, BC.faint(), true);
        tv.setLetterSpacing(0.10f);
        tv.setPadding(BC.dp(c, 2f), BC.dp(c, 14f), 0, BC.dp(c, 7f));
        box.addView(tv);
    }

    private View build() {
        final Context c = getContext();
        FrameLayout root = new FrameLayout(c);
        root.setBackgroundColor(BC.bg());
        LinearLayout column = BC.vertical(c);
        int top = BC.statusBar(c) + BC.dp(c, 8f);
        int nav = BC.navBar(c) + BC.dp(c, 8f);
        column.setPadding(BC.dp(c, 14f), top, BC.dp(c, 14f), nav);

        LinearLayout header = BC.horizontal(c);
        TextView title = BC.text(c, "Auto Spotlight", 22f, BC.text(), true);
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 24f, BC.text(), true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(c, 19f)), BC.alpha(BC.accent(c), 0.2f)));
        close.setClickable(true);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, BC.lp(BC.dp(c, 38f), BC.dp(c, 38f)));
        column.addView(header);

        TextView sub = BC.text(c, "Background-only native loop: fetch snapchat.com/spotlight, download the newest trending "
                + "video + description, paste the description, turn OFF Share to Story, post to Spotlight, repeat.", 12.5f, BC.dim());
        sub.setPadding(0, BC.dp(c, 5f), 0, BC.dp(c, 4f));
        sub.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        column.addView(sub);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        LinearLayout content = BC.vertical(c);
        content.setPadding(0, 0, 0, BC.dp(c, 20f));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        sectionLabel(content, c, "Background loop");
        LinearLayout schedCard = BC.horizontal(c);
        schedCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        schedCard.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, "Run every 2-3 minutes", 14.5f, BC.text(), true));
        texts.addView(BC.text(c, "Alarm + wake lock, invisible Snapchat window", 11.5f, BC.dim()));
        schedCard.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        enableSwitch = new ToggleView(c);
        enableSwitch.setChecked(Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false));
        enableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setBool(Prefs.AUTO_SPOTLIGHT_ENABLED, isChecked);
            AutoSpotlightScheduler.setEnabled(activity.getApplicationContext(), isChecked);
            updateUi();
            if (isChecked) {
                if (!canDrawOverlays()) {
                    overlayPrompted = true;
                    showBackgroundLaunchDialog();
                } else if (Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
                    exactPrompted = true;
                    showExactAlarmDialog();
                } else if (!BatteryOptimization.isIgnoring(activity)) {
                    batteryPrompted = true;
                    showBatteryOptimizationDialog();
                }
            }
        });
        schedCard.addView(enableSwitch, BC.margins(BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)), BC.dp(c, 8f), 0, 0, 0));
        content.addView(schedCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        LinearLayout cadenceRow = BC.horizontal(c);
        intervalButton = chipButton(c, "Every 2 min", false);
        intervalButton.setOnClickListener(v -> {
            AutoSpotlightScheduler.setIntervalMinutes(AutoSpotlightScheduler.nextIntervalChoice());
            if (AutoSpotlightScheduler.isEnabled()) {
                AutoSpotlightScheduler.scheduleAfterRun(activity.getApplicationContext());
            }
            updateUi();
        });
        TextView clearButton = chipButton(c, "Clear history", false);
        clearButton.setOnClickListener(v -> {
            AutoSpotlightRunner.clearHistory(activity.getApplicationContext());
            updateUi();
            Toast.makeText(activity, Loc.t("Auto Spotlight history cleared"), Toast.LENGTH_SHORT).show();
        });
        cadenceRow.addView(intervalButton, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 8f), 0));
        cadenceRow.addView(clearButton, BC.lp(0, BC.dp(c, 40f), 1f));
        content.addView(cadenceRow);

        sectionLabel(content, c, "Content filter");
        LinearLayout filterCard = BC.vertical(c);
        filterCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        filterCard.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));
        filterCard.addView(BC.text(c, "Only post content you choose", 14.5f, BC.text(), true));
        filterSummaryLabel = BC.text(c, "", 11.5f, BC.dim());
        filterSummaryLabel.setPadding(0, BC.dp(c, 4f), 0, BC.dp(c, 9f));
        filterSummaryLabel.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        filterCard.addView(filterSummaryLabel);
        TextView chooseContent = chipButton(c, "Choose topics, keywords & preview", true);
        chooseContent.setOnClickListener(v -> {
            AutoSpotlightFilterDialog fd = new AutoSpotlightFilterDialog(activity);
            fd.setOnDismissListener(d -> updateUi());
            fd.show();
        });
        filterCard.addView(chooseContent, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 40f)));
        content.addView(filterCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 4f)));

        statusLabel = BC.text(c, "", 12f, BC.dim());
        statusLabel.setPadding(BC.dp(c, 2f), BC.dp(c, 10f), 0, 0);
        statusLabel.setLineSpacing(BC.dpf(c, 2f), 1.06f);
        content.addView(statusLabel);

        permsLabel = BC.text(c, "", 12f, BC.accent(c), true);
        permsLabel.setPadding(BC.dp(c, 2f), BC.dp(c, 8f), 0, 0);
        permsLabel.setLineSpacing(BC.dpf(c, 2f), 1.06f);
        permsLabel.setOnClickListener(v -> {
            if (!canDrawOverlays()) {
                try {
                    Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + activity.getPackageName()));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(i);
                } catch (Throwable ignored) {
                }
            } else if (Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
                Intent i = AutoSnapScheduler.exactAlarmSettingsIntent(activity);
                if (i != null) {
                    try {
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                    }
                }
            } else if (!BatteryOptimization.isIgnoring(activity)) {
                BatteryOptimization.openRequest(activity);
            }
        });
        content.addView(permsLabel);

        sectionLabel(content, c, "Actions");
        LinearLayout actions = BC.horizontal(c);
        runButton = chipButton(c, "Run now", true);
        runButton.setOnClickListener(v -> startRun());
        TextView alarmButton = chipButton(c, "Test alarm (5s)", false);
        alarmButton.setOnClickListener(v -> {
            if (!Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false)) {
                Prefs.setBool(Prefs.AUTO_SPOTLIGHT_ENABLED, true);
                enableSwitch.setChecked(true);
                AutoSpotlightScheduler.applyPref(activity.getApplicationContext());
            }
            AutoSpotlightScheduler.scheduleTestIn(activity.getApplicationContext(), 5000L);
            Toast.makeText(activity, Loc.t("Real Auto Spotlight alarm armed in 5s"), Toast.LENGTH_SHORT).show();
        });
        actions.addView(runButton, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 8f), 0));
        actions.addView(alarmButton, BC.lp(0, BC.dp(c, 42f), 1f));
        content.addView(actions);

        sectionLabel(content, c, "Audience review (CC04)");
        LinearLayout reviewCard = BC.horizontal(c);
        reviewCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        reviewCard.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        reviewCard.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout reviewTexts = BC.vertical(c);
        reviewTexts.addView(BC.text(c, "Audience check before Post (manual Run now)", 14f, BC.text(), true));
        reviewTexts.addView(BC.text(c, "Shows destination, Share-to-Story state and caption; Cancel returns to the editor.", 11.5f, BC.dim()));
        reviewCard.addView(reviewTexts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ToggleView audienceSwitch = new ToggleView(c);
        audienceSwitch.setChecked(Prefs.getBool(Prefs.BC_SPOTLIGHT_AUDIENCE_CHECK, true));
        audienceSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> Prefs.setBool(Prefs.BC_SPOTLIGHT_AUDIENCE_CHECK, isChecked));
        reviewCard.addView(audienceSwitch, BC.margins(BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)), BC.dp(c, 8f), 0, 0, 0));
        content.addView(reviewCard);
        TextView audiencePreview = chipButton(c, "Preview audience check", false);
        audiencePreview.setOnClickListener(v -> SpotlightAudience.showPreview(activity, Prefs.getString(Prefs.AUTO_SPOTLIGHT_LAST_DESC, "Example caption: trending video description #spotlight")));
        content.addView(audiencePreview, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 40f)), 0, BC.dp(c, 8f), 0, 0));

        sectionLabel(content, c, "Activity log");
        logLabel = BC.text(c, "", 11.5f, BC.dim());
        logLabel.setLineSpacing(BC.dpf(c, 2f), 1.08f);
        logLabel.setPadding(BC.dp(c, 2f), BC.dp(c, 2f), 0, 0);
        content.addView(logLabel);

        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private boolean canDrawOverlays() {
        try {
            return Settings.canDrawOverlays(activity);
        } catch (Throwable t) {
            return true;
        }
    }

    private void showBackgroundLaunchDialog() {
        if (activity == null || activity.isFinishing()) return;
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow background launch"))
                .setMessage(Loc.t("Auto Spotlight opens Snapchat's own Spotlight upload screen from the alarm. ")
                        + Loc.t("Android 15+ needs “Display over other apps” for Snapchat so the background alarm can open it. ")
                        + Loc.t("SnapTweaks draws no overlay."))
                .setPositiveButton(Loc.t("Open settings"), (d, w) -> {
                    try {
                        Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + activity.getPackageName()));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false)) {
            updateUi();
            if (canDrawOverlays() && Build.VERSION.SDK_INT >= 31
                    && !AutoSnapScheduler.canScheduleExact(activity) && !exactPrompted) {
                exactPrompted = true;
                main.postDelayed(this::showExactAlarmDialog, 350L);
            } else if (canDrawOverlays() && !BatteryOptimization.isIgnoring(activity) && !batteryPrompted) {
                batteryPrompted = true;
                main.postDelayed(this::showBatteryOptimizationDialog, 350L);
            }
        }
    }

    private void showExactAlarmDialog() {
        if (activity == null || activity.isFinishing()) return;
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow exact alarms"))
                .setMessage(Loc.t("Auto Spotlight runs every 2–3 minutes. On Android 12+ allow “Alarms & reminders” ")
                        + Loc.t("so the loop stays on time while the screen is off."))
                .setPositiveButton(Loc.t("Open settings"), (d, w) -> {
                    try {
                        Intent i = AutoSnapScheduler.exactAlarmSettingsIntent(activity);
                        if (i != null) activity.startActivity(i);
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateUi();
        if (Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false)) {
            main.postDelayed(() -> {
                if (activity == null || activity.isFinishing()) return;
                if (!canDrawOverlays()) {
                    if (!overlayPrompted) {
                        overlayPrompted = true;
                        showBackgroundLaunchDialog();
                    }
                } else if (Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
                    if (!exactPrompted) {
                        exactPrompted = true;
                        showExactAlarmDialog();
                    }
                } else if (!BatteryOptimization.isIgnoring(activity) && !batteryPrompted) {
                    batteryPrompted = true;
                    showBatteryOptimizationDialog();
                }
            }, 450L);
        }
    }

    private void showBatteryOptimizationDialog() {
        if (activity == null || activity.isFinishing()) return;
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow background battery use"))
                .setMessage(Loc.t("Auto Spotlight runs every 2\u20133 minutes even while the screen is off. Allow Snapchat to ignore battery optimization so Android does not delay the loop."))
                .setPositiveButton(Loc.t("Open settings"), (d, w) -> BatteryOptimization.openRequest(activity))
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }

    private void startRun() {
        if (running) return;
        final Context app = activity.getApplicationContext();
        if (!canDrawOverlays()) {
            showBackgroundLaunchDialog();
            return;
        }
        running = true;
        updateUi();
        new Thread(() -> {
            // Run from a worker so the dialog stays responsive; callback arrives on main.
            AutoSpotlightRunner.run(app, (success, status) -> {
                running = false;
                updateUi();
                if (activity != null && !activity.isFinishing()) {
                    Toast.makeText(activity, Loc.t(status), Toast.LENGTH_LONG).show();
                }
            });
        }, "SnapTweaksAutoSpotlightStart").start();
    }

    private void updateUi() {
        if (enableSwitch == null) return;
        boolean enabled = Prefs.getBool(Prefs.AUTO_SPOTLIGHT_ENABLED, false);
        enableSwitch.setChecked(enabled);
        if (intervalButton != null) {
            intervalButton.setText(Loc.t("Every ") + AutoSpotlightScheduler.getIntervalMinutes() + Loc.t(" min"));
        }
        if (runButton != null) {
            runButton.setText(running || AutoSpotlightRunner.isRunning() ? Loc.t("Running…") : Loc.t("Run now"));
            runButton.setAlpha(running || AutoSpotlightRunner.isRunning() ? 0.5f : 1f);
        }
        if (filterSummaryLabel != null) {
            filterSummaryLabel.setText(AutoSpotlightFilter.summary());
        }
        if (statusLabel != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(enabled ? AutoSpotlightScheduler.nextTriggerLabel() : "Loop disabled");
            sb.append('\n').append(AutoSpotlightScheduler.lastRunLabel());
            sb.append("\nPosted: ").append(Prefs.getInt(Prefs.AUTO_SPOTLIGHT_COUNT, 0))
                    .append(" · Seen videos: ").append(AutoSpotlightRunner.seenCount());
            String lt = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LAST_TITLE, "");
            String ld = Prefs.getString(Prefs.AUTO_SPOTLIGHT_LAST_DESC, "");
            if (!lt.isEmpty() || !ld.isEmpty()) {
                sb.append("\nLast upload: ").append(lt);
                if (!ld.isEmpty()) sb.append(" — ").append(ld);
            }
            statusLabel.setText(sb.toString());
        }
        if (permsLabel != null) {
            StringBuilder sb = new StringBuilder();
            if (!canDrawOverlays()) {
                sb.append("Tap to allow “Display over other apps” for background runs.");
            }
            if (Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
                if (sb.length() > 0) sb.append('\n');
                sb.append("Tap to allow exact alarms for on-time 2-3 min runs.");
            }
            if (!BatteryOptimization.isIgnoring(activity)) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(Loc.t("Tap to allow background battery use for 2\u20133 minute runs."));
            }
            permsLabel.setText(sb.toString());
            permsLabel.setVisibility(sb.length() == 0 ? View.GONE : View.VISIBLE);
        }
        if (logLabel != null) {
            List<String> lines = AutoSpotlightRunner.logLines();
            if (lines.isEmpty()) {
                logLabel.setText(Loc.t("No runs yet. Trending items with captions are posted as unseen videos; duplicates are skipped."));
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < lines.size() && i < 10; i++) {
                    if (i > 0) sb.append('\n');
                    sb.append(lines.get(i));
                }
                logLabel.setText(sb.toString());
            }
        }
    }
}
