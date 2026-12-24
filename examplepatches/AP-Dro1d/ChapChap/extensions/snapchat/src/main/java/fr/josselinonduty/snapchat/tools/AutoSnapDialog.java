package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.ToggleView;

/** Native-only auto-sender config: sends chat messages through Snapchat's ConversationManager. */
public final class AutoSnapDialog extends Dialog {
    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private EditText recipientsField;
    private EditText messageField;
    private EditText repeatField;
    private EditText delayField;
    private ToggleView scheduleSwitch;
    private TextView cadenceButton;
    private TextView valueButton;
    private TextView scheduleStatus;
    private TextView statusLabel;
    private TextView sendButton;
    private TextView bgButton;
    private TextView modeMessageChip;
    private TextView modePhotoChip;
    private TextView engineButton;
    private TextView subLabel;
    private boolean running = false;

    public AutoSnapDialog(Activity activity) {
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
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        setContentView(build());
        updateScheduleUi();
    }

    private EditText field(Context c, String hint, String value, boolean numeric) {
        EditText e = new EditText(c);
        e.setHint(Loc.t(hint));
        e.setText(value == null ? Loc.t("") : value);
        e.setHintTextColor(BC.faint());
        e.setTextColor(BC.text());
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
        e.setSingleLine(true);
        if (numeric) e.setInputType(InputType.TYPE_CLASS_NUMBER);
        else e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        e.setBackground(BC.round(BC.chip(), BC.dpf(c, 12f), BC.stroke(), BC.dpf(c, 1f)));
        e.setPadding(BC.dp(c, 12f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        return e;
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

    private void label(LinearLayout box, Context c, String text) {
        TextView tv = BC.text(c, text.toUpperCase(java.util.Locale.US), 10.5f, BC.faint(), true);
        tv.setLetterSpacing(0.10f);
        tv.setPadding(BC.dp(c, 2f), BC.dp(c, 14f), 0, BC.dp(c, 7f));
        box.addView(tv);
    }

    private View build() {
        Context c = getContext();
        FrameLayout root = new FrameLayout(c);
        root.setBackgroundColor(BC.bg());
        LinearLayout column = BC.vertical(c);
        int top = BC.statusBar(c) + BC.dp(c, 8f);
        int nav = BC.navBar(c) + BC.dp(c, 8f);
        column.setPadding(BC.dp(c, 14f), top, BC.dp(c, 14f), nav);

        LinearLayout header = BC.horizontal(c);
        TextView title = BC.text(c, "Native Auto-Sender", 22f, BC.text(), true);
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 24f, BC.text(), true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(c, 19f)), BC.alpha(BC.accent(c), 0.2f)));
        close.setClickable(true);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, BC.lp(BC.dp(c, 38f), BC.dp(c, 38f)));
        column.addView(header);

        subLabel = BC.text(c, "", 12.5f, BC.dim());
        subLabel.setPadding(0, BC.dp(c, 5f), 0, BC.dp(c, 4f));
        subLabel.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        column.addView(subLabel);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        LinearLayout content = BC.vertical(c);
        content.setPadding(0, 0, 0, BC.dp(c, 20f));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        label(content, c, "Auto-Snap type");
        LinearLayout modeRow = BC.horizontal(c);
        modeMessageChip = chipButton(c, "Chat message", false);
        modeMessageChip.setOnClickListener(v -> {
            saveFields();
            Prefs.setString(Prefs.AUTO_MODE, "message");
            updateScheduleUi();
        });
        modePhotoChip = chipButton(c, "Photo Snap (camera)", false);
        modePhotoChip.setOnClickListener(v -> {
            saveFields();
            Prefs.setString(Prefs.AUTO_MODE, "photo");
            updateScheduleUi();
        });
        modeRow.addView(modeMessageChip, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 8f), 0));
        modeRow.addView(modePhotoChip, BC.lp(0, BC.dp(c, 40f), 1f));
        content.addView(modeRow);
        TextView lensInfo = BC.text(c, "Photo mode: Snapchat's front camera via the recipient's camera-reply button, "
                + "lens " + PhotoSnapRunner.lensLabel() + ", auto capture + send.", 11.5f, BC.faint());
        lensInfo.setPadding(BC.dp(c, 2f), BC.dp(c, 6f), 0, 0);
        lensInfo.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        content.addView(lensInfo);
        engineButton = chipButton(c, "Engine: Visible Snapchat UI", false);
        engineButton.setOnClickListener(v -> {
            saveFields();
            String cur = PhotoSnapRunner.engine();
            String next = "ui".equals(cur) ? "stealth" : ("stealth".equals(cur) ? "headless" : "ui");
            Prefs.setString(Prefs.AUTO_PHOTO_ENGINE, next);
            if ("headless".equals(next)) {
                HeadlessSnapRunner.ensureWarmService(activity.getApplicationContext());
            } else {
                HeadlessSnapRunner.stopWarmService(activity.getApplicationContext());
            }
            updateScheduleUi();
        });
        content.addView(engineButton, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f)), 0, BC.dp(c, 8f), 0, 0));

        label(content, c, "Message");
        messageField = field(c, "Message text", Prefs.getString(Prefs.AUTO_MESSAGE, "streak \uD83D\uDD25 keep it alive"), false);
        content.addView(messageField, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)));

        label(content, c, "Recipients");
        recipientsField = field(c, "alice, bob \u2014 chat names from your chat list", Prefs.getString(Prefs.AUTO_RECIPIENTS, ""), false);
        content.addView(recipientsField, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)));
        TextView learned = BC.text(c, NativeSender.knownConversationsHint(), 11.5f, BC.faint());
        learned.setPadding(BC.dp(c, 2f), BC.dp(c, 6f), 0, 0);
        content.addView(learned);

        label(content, c, "Burst");
        LinearLayout burstRow = BC.horizontal(c);
        repeatField = field(c, "Times (1-50)", String.valueOf(AutoSnapRunner.getRepeatCount()), true);
        delayField = field(c, "Delay s (1-60)", String.valueOf(AutoSnapRunner.getRepeatDelaySec()), true);
        burstRow.addView(repeatField, BC.margins(BC.lp(0, BC.dp(c, 44f), 1f), 0, 0, BC.dp(c, 8f), 0));
        burstRow.addView(delayField, BC.lp(0, BC.dp(c, 44f), 1f));
        content.addView(burstRow);

        label(content, c, "Background schedule");
        LinearLayout schedCard = BC.horizontal(c);
        schedCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        schedCard.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, "Run in background", 14.5f, BC.text(), true));
        texts.addView(BC.text(c, "Alarm + wake lock, app can stay closed", 11.5f, BC.dim()));
        schedCard.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        scheduleSwitch = new ToggleView(c);
        scheduleSwitch.setChecked(AutoSnapScheduler.isEnabled());
        scheduleSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveFields();
            Prefs.setBool(Prefs.AUTO_SCHEDULE_ENABLED, isChecked);
            AutoSnapScheduler.setEnabled(activity.getApplicationContext(), isChecked);
            updateScheduleUi();
        });
        schedCard.addView(scheduleSwitch, BC.margins(BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)), BC.dp(c, 8f), 0, 0, 0));
        content.addView(schedCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        LinearLayout cadenceRow = BC.horizontal(c);
        cadenceButton = chipButton(c, "Every 12 h", false);
        cadenceButton.setOnClickListener(v -> {
            saveFields();
            String cur = AutoSnapScheduler.getMode();
            AutoSnapScheduler.setMode(AutoSnapScheduler.MODE_DAILY.equals(cur) ? AutoSnapScheduler.MODE_INTERVAL : AutoSnapScheduler.MODE_DAILY);
            if (AutoSnapScheduler.isEnabled()) {
                Prefs.remove(Prefs.AUTO_NEXT_TRIGGER);
                AutoSnapScheduler.schedule(activity.getApplicationContext());
            }
            updateScheduleUi();
        });
        valueButton = chipButton(c, "Change hours", false);
        valueButton.setOnClickListener(v -> {
            if (AutoSnapScheduler.MODE_DAILY.equals(AutoSnapScheduler.getMode())) {
                int minutes = AutoSnapScheduler.getMinutes();
                TimePickerDialog d = new TimePickerDialog(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert,
                        (view, hourOfDay, minute) -> {
                            AutoSnapScheduler.setMinutes(hourOfDay * 60 + minute);
                            if (AutoSnapScheduler.isEnabled()) {
                                Prefs.remove(Prefs.AUTO_NEXT_TRIGGER);
                                AutoSnapScheduler.schedule(activity.getApplicationContext());
                            }
                            updateScheduleUi();
                        }, minutes / 60, minutes % 60, true);
                d.show();
            } else {
                AutoSnapScheduler.setIntervalHours(AutoSnapScheduler.nextIntervalChoice());
                if (AutoSnapScheduler.isEnabled()) {
                    Prefs.remove(Prefs.AUTO_NEXT_TRIGGER);
                    AutoSnapScheduler.schedule(activity.getApplicationContext());
                }
                updateScheduleUi();
            }
        });
        cadenceRow.addView(cadenceButton, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 8f), 0));
        cadenceRow.addView(valueButton, BC.lp(0, BC.dp(c, 40f), 1f));
        content.addView(cadenceRow);

        scheduleStatus = BC.text(c, "", 11.5f, BC.dim());
        scheduleStatus.setPadding(BC.dp(c, 2f), BC.dp(c, 8f), 0, 0);
        scheduleStatus.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        scheduleStatus.setOnClickListener(v -> {
            if (PhotoSnapRunner.isPhotoMode() && !canDrawOverlays()) {
                offerOverlayPermission();
            } else {
                offerExactAlarmPermission();
            }
        });
        content.addView(scheduleStatus);

        label(content, c, "Actions");
        LinearLayout actions = BC.horizontal(c);
        bgButton = chipButton(c, "Test background", false);
        bgButton.setOnClickListener(v -> startRun(true));
        sendButton = chipButton(c, "Send now", true);
        sendButton.setOnClickListener(v -> startRun(false));
        actions.addView(bgButton, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 8f), 0));
        actions.addView(sendButton, BC.lp(0, BC.dp(c, 42f), 1f));
        content.addView(actions);

        TextView alarmTest = chipButton(c, "Test background alarm (5s)", false);
        alarmTest.setOnClickListener(v -> {
            saveFields();
            if (Prefs.getString(Prefs.AUTO_RECIPIENTS, "").trim().isEmpty()) {
                Toast.makeText(activity, Loc.t("Add at least one recipient first"), Toast.LENGTH_SHORT).show();
                return;
            }
            AutoSnapScheduler.scheduleTestIn(activity.getApplicationContext(), 5000L);
            Toast.makeText(activity, Loc.t("Real alarm armed: background run in 5s"), Toast.LENGTH_SHORT).show();
            dismiss();
        });
        content.addView(alarmTest, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 40f)), 0, BC.dp(c, 8f), 0, 0));

        TextView streakPicker = chipButton(c, "Auto Snap Streak multi-select (streaks / selected people)", false);
        streakPicker.setOnClickListener(v -> {
            saveFields();
            AutoStreak.refreshFromKnown(activity);
            new AutoStreakDialog(activity).show();
        });
        content.addView(streakPicker, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 40f)), 0, BC.dp(c, 8f), 0, 0));

        statusLabel = BC.text(c, AutoSnapScheduler.lastRunLabel(), 12f, BC.dim());
        statusLabel.setPadding(BC.dp(c, 2f), BC.dp(c, 12f), 0, 0);
        statusLabel.setLineSpacing(BC.dpf(c, 2f), 1.06f);
        content.addView(statusLabel);

        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private void saveFields() {
        try {
            Prefs.setString(Prefs.AUTO_RECIPIENTS, recipientsField.getText().toString().trim());
            Prefs.setString(Prefs.AUTO_MESSAGE, messageField.getText().toString().trim());
            int count = 1;
            try {
                count = Integer.parseInt(repeatField.getText().toString().trim());
            } catch (Throwable ignored) {
            }
            Prefs.setInt(Prefs.AUTO_REPEAT_COUNT, Math.max(1, Math.min(50, count)));
            int sec = 2;
            try {
                sec = Integer.parseInt(delayField.getText().toString().trim());
            } catch (Throwable ignored) {
            }
            Prefs.setInt(Prefs.AUTO_REPEAT_DELAY_SEC, Math.max(1, Math.min(60, sec)));
        } catch (Throwable ignored) {
        }
    }

    private boolean canDrawOverlays() {
        try {
            return android.provider.Settings.canDrawOverlays(activity);
        } catch (Throwable t) {
            return true;
        }
    }

    private void offerOverlayPermission() {
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow background launch"))
                .setMessage(Loc.t("Photo Snap opens Snapchat's camera from the alarm. Android 15+ needs ")
                        + Loc.t("\u201CDisplay over other apps\u201D for Snapchat so the background alarm can open it. ")
                        + Loc.t("SnapTweaks does not draw any overlay."))
                .setPositiveButton(Loc.t("Open settings"), (d, w) -> {
                    try {
                        Intent i = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:" + activity.getPackageName()));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }

    private void updateScheduleUi() {
        if (scheduleSwitch == null) return;
        boolean enabled = AutoSnapScheduler.isEnabled();
        boolean photo = PhotoSnapRunner.isPhotoMode();
        scheduleSwitch.setChecked(enabled);
        boolean daily = AutoSnapScheduler.MODE_DAILY.equals(AutoSnapScheduler.getMode());
        cadenceButton.setText(daily ? Loc.t("Mode: Daily") : Loc.t("Every ") + AutoSnapScheduler.getIntervalHours() + Loc.t(" h"));
        valueButton.setText(daily ? AutoSnapScheduler.timeLabel(AutoSnapScheduler.getMinutes()) : Loc.t("Change hours"));
        String line = enabled ? AutoSnapScheduler.nextTriggerLabel() + "\n" + AutoSnapScheduler.lastRunLabel()
                : "Schedule off\n" + AutoSnapScheduler.lastRunLabel();
        if (photo && !canDrawOverlays()) {
            line += "\nPhoto Snap needs \u201CDisplay over other apps\u201D for background runs \u2014 tap to grant.";
        }
        if (enabled && Build.VERSION.SDK_INT >= 31 && !AutoSnapScheduler.canScheduleExact(activity)) {
            line += "\nTap to allow exact alarms for on-time runs.";
        }
        scheduleStatus.setText(line);
        if (!running) statusLabel.setText(AutoSnapScheduler.lastRunLabel());
        styleModeChips(photo);
        if (engineButton != null) {
            String e = PhotoSnapRunner.engine();
            engineButton.setText(Loc.t("Engine: ") + ("stealth".equals(e) ? "Invisible window (no visible UI)"
                    : ("virtual".equals(e) ? "Virtual display (blocked)"
                    : ("headless".equals(e) ? "Headless camera + native upload" : "Visible Snapchat UI"))));
        }
        if (subLabel != null) {
            subLabel.setText(photo
                    ? Loc.t("Photo Snap: Snapchat's front camera capture with the ") + PhotoSnapRunner.lensLabel().split(" · ")[0]
                    + Loc.t(" lens, then native send \u2014 no gallery, no photo picker.")
                    : Loc.t("Chat message: native ConversationManager send \u2014 no WebView, no screen."));
        }
    }

    private void styleModeChips(boolean photo) {
        styleChip(modeMessageChip, !photo);
        styleChip(modePhotoChip, photo);
    }

    private void styleChip(TextView chip, boolean selected) {
        if (chip == null) return;
        Context c = getContext();
        chip.setTextColor(selected ? BC.onAccent(c) : BC.text());
        chip.setBackground(selected
                ? BC.pressable(BC.round(BC.accent(c), BC.dpf(c, 14f)), BC.alpha(0xFFFFFFFF, 0.18f))
                : BC.pressable(BC.round(BC.chip(), BC.dpf(c, 14f), BC.stroke(), BC.dpf(c, 1f)), BC.alpha(BC.accent(c), 0.20f)));
    }

    private void offerExactAlarmPermission() {
        if (Build.VERSION.SDK_INT < 31 || AutoSnapScheduler.canScheduleExact(activity)) return;
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Allow exact alarms"))
                .setMessage(Loc.t("Android 12+ needs Alarms & reminders so background runs fire at the exact slot."))
                .setPositiveButton(Loc.t("Allow"), (d, w) -> {
                    Intent i = AutoSnapScheduler.exactAlarmSettingsIntent(activity);
                    if (i != null) {
                        try {
                            activity.startActivity(i);
                        } catch (Throwable ignored) {
                        }
                    }
                })
                .setNegativeButton(Loc.t("Later"), null)
                .show();
    }

    private void startRun(boolean background) {
        if (running) return;
        saveFields();
        if (Prefs.getString(Prefs.AUTO_RECIPIENTS, "").trim().isEmpty()) {
            Toast.makeText(activity, Loc.t("Add at least one recipient first"), Toast.LENGTH_SHORT).show();
            return;
        }
        running = true;
        sendButton.setAlpha(0.5f);
        bgButton.setAlpha(0.5f);
        boolean photo = PhotoSnapRunner.isPhotoMode();
        statusLabel.setText(photo
                ? (background ? "Running native camera photo Snap in background\u2026" : "Opening Snapchat camera for photo Snap\u2026")
                : (background ? "Running native background send\u2026" : "Sending natively\u2026"));
        AutoSnapRunner.Callback cb = (success, text) -> main.post(() -> {
            running = false;
            sendButton.setAlpha(1f);
            bgButton.setAlpha(1f);
            statusLabel.setText(text);
            updateScheduleUi();
            statusLabel.setText(text);
        });
        if (photo) {
            PhotoSnapRunner.run(activity.getApplicationContext(), cb);
        } else {
            AutoSnapRunner.run(activity.getApplicationContext(), cb);
        }
    }

    @Override
    public void dismiss() {
        saveFields();
        super.dismiss();
    }
}
