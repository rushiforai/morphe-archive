package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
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

import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.NativeUi;
import fr.josselinonduty.snapchat.ui.ToggleView;

/**
 * Multi-select Auto Snap Streak dialog. Opened from a chat-row long-press (that person is
 * pre-selected), the Chat options sheet ("Auto Snap Streak"), or the Auto & Score detail page.
 * Targets combine streak-positive chats and/or checked people (including no-streak friends).
 */
public final class AutoStreakDialog extends Dialog {
    private final Activity activity;
    private LinearLayout listBox;
    private TextView modeDesc, statusLabel, targetSummary;
    private View refreshLabel;
    private View chipStreaks, chipSelected, chipBoth, chipSnap, chipChat;
    private View testButton, runButton;
    private EditText repeatField, delayField, messageField;
    private ToggleView backgroundSwitch;
    private boolean running = false;
    private boolean recipientReviewPending = false;
    private String recipientReviewBeforeRaw = null;
    private TextView recipientReviewLabel;

    public AutoStreakDialog(Activity activity) {
        this(activity, null);
    }

    public AutoStreakDialog(Activity activity, String preselectConv) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.activity = activity;
        if (preselectConv != null && !preselectConv.isEmpty()) {
            AutoStreak.ensureTarget(preselectConv, MessageVault.titleForConversationHex(preselectConv));
            AutoStreak.setMode(AutoStreak.MODE_SELECTED);
            AutoStreak.selectOnly(preselectConv);
        }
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
        updateModeUi();
        updateStatus();
    }

    private EditText field(Context c, String hint, String value, boolean numeric) {
        EditText e = new EditText(c);
        e.setHint(Loc.t(hint));
        e.setText(value == null ? Loc.t("") : value);
        e.setHintTextColor(BC.faint());
        e.setTextColor(BC.text());
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        e.setSingleLine(true);
        if (numeric) e.setInputType(InputType.TYPE_CLASS_NUMBER);
        else e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        e.setBackground(BC.round(BC.chip(), BC.dpf(c, 12f), BC.stroke(), BC.dpf(c, 1f)));
        e.setPadding(BC.dp(c, 12f), BC.dp(c, 9f), BC.dp(c, 12f), BC.dp(c, 9f));
        return e;
    }

    /** Real Snapchat SnapButtonView (small yellow/gray style) with TextView fallback. */
    private View chipButton(Context c, String text, boolean primary) {
        return NativeUi.button(c, text, primary, true, null);
    }

    private void styleChip(View chip, boolean selected) {
        if (chip == null) return;
        NativeUi.setButtonStyle(chip, selected, true);
    }

    private void label(LinearLayout box, Context c, String text) {
        TextView tv = BC.text(c, text.toUpperCase(Locale.US), 10.5f, BC.faint(), true);
        tv.setLetterSpacing(0.10f);
        tv.setPadding(BC.dp(c, 2f), BC.dp(c, 13f), 0, BC.dp(c, 6f));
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
        header.addView(BC.text(c, "Auto Snap Streak", 22f, BC.text(), true), BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 24f, BC.text(), true);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription(Loc.t("Close"));
        close.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(0xFFFFFFFF, 0.12f)));
        close.setClickable(true);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, BC.lp(BC.dp(c, 40f), BC.dp(c, 40f)));
        column.addView(header);

        TextView sub = BC.text(c, "Native multi-recipient send: one MessageDestinations request carries every selected conversation UUID. "
                + "Long-press a chat row to pre-select that person, then tick more people.", 12f, BC.dim());
        sub.setPadding(0, BC.dp(c, 5f), 0, BC.dp(c, 4f));
        sub.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        column.addView(sub);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        LinearLayout content = BC.vertical(c);
        content.setPadding(0, 0, 0, BC.dp(c, 20f));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        label(content, c, "Who to snap");
        LinearLayout modeRow = BC.horizontal(c);
        chipStreaks = chipButton(c, "Streaks only", false);
        chipStreaks.setOnClickListener(v -> { AutoStreak.setMode(AutoStreak.MODE_STREAKS); updateModeUi(); });
        chipSelected = chipButton(c, "Selected", false);
        chipSelected.setOnClickListener(v -> { AutoStreak.setMode(AutoStreak.MODE_SELECTED); updateModeUi(); });
        chipBoth = chipButton(c, "Streaks + selected", false);
        chipBoth.setOnClickListener(v -> { AutoStreak.setMode(AutoStreak.MODE_BOTH); updateModeUi(); });
        modeRow.addView(chipStreaks, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 6f), 0));
        modeRow.addView(chipSelected, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 6f), 0));
        modeRow.addView(chipBoth, BC.lp(0, BC.dp(c, 40f), 1f));
        content.addView(modeRow);
        modeDesc = BC.text(c, "", 11.5f, BC.dim());
        modeDesc.setPadding(BC.dp(c, 2f), BC.dp(c, 6f), 0, 0);
        modeDesc.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        content.addView(modeDesc);

        label(content, c, "People (multi-select)");
        LinearLayout peopleActions = BC.horizontal(c);
        refreshLabel = chipButton(c, "Refresh users", false);
        refreshLabel.setOnClickListener(v -> {
            String beforeRaw = AutoStreak.exportTargetsRaw();
            List<RecipientReview.Party> before = RecipientReview.toParties(AutoStreak.allTargets());
            int added = AutoStreak.refreshFromKnown(getContext());
            List<RecipientReview.Party> after = RecipientReview.toParties(AutoStreak.allTargets());
            RecipientReview.Diff diff = RecipientReview.diff(before, after);
            rebuildList();
            if (!diff.added.isEmpty() || !diff.removed.isEmpty()) {
                recipientReviewBeforeRaw = beforeRaw;
                recipientReviewPending = true;
                RecipientReview.show(activity, diff,
                        () -> {
                            recipientReviewPending = false;
                            recipientReviewBeforeRaw = null;
                            rebuildList();
                            Toast.makeText(activity, Loc.t("Recipient changes accepted"), Toast.LENGTH_SHORT).show();
                        },
                        () -> {
                            if (recipientReviewBeforeRaw != null) AutoStreak.restoreTargetsRaw(recipientReviewBeforeRaw);
                            recipientReviewPending = false;
                            recipientReviewBeforeRaw = null;
                            rebuildList();
                            Toast.makeText(activity, Loc.t("Recipient changes cancelled; previous list kept"), Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(activity, Loc.t("Refreshed \u00b7 ") + AutoStreak.summary() + (added > 0 ? " (+" + added + ")" : "") + Loc.t(" \u00b7 no recipient changes"), Toast.LENGTH_SHORT).show();
            }
        });
        View selAll = chipButton(c, "Select all", false);
        selAll.setOnClickListener(v -> { AutoStreak.selectAll(); rebuildList(); });
        View clear = chipButton(c, "Clear", false);
        clear.setOnClickListener(v -> { AutoStreak.clearSelected(); rebuildList(); });
        peopleActions.addView(refreshLabel, BC.margins(BC.lp(0, BC.dp(c, 38f), 1.2f), 0, 0, BC.dp(c, 6f), 0));
        peopleActions.addView(selAll, BC.margins(BC.lp(0, BC.dp(c, 38f), 1f), 0, 0, BC.dp(c, 6f), 0));
        peopleActions.addView(clear, BC.lp(0, BC.dp(c, 38f), 0.8f));
        content.addView(peopleActions);
        targetSummary = BC.text(c, "", 11.5f, BC.faint());
        targetSummary.setPadding(BC.dp(c, 2f), BC.dp(c, 6f), 0, BC.dp(c, 4f));
        content.addView(targetSummary);
        recipientReviewLabel = BC.text(c, "Review recipients (isolates groups, flags duplicate names)", 11.5f, BC.accent(c), true);
        recipientReviewLabel.setPadding(BC.dp(c, 2f), 0, 0, BC.dp(c, 6f));
        recipientReviewLabel.setClickable(true);
        recipientReviewLabel.setOnClickListener(v ->
                RecipientReview.showSummary(activity, RecipientReview.toParties(AutoStreak.targetsForRun())));
        content.addView(recipientReviewLabel);
        TextView forgetLabel = BC.text(c, "Forget learned targets (keeps chat history; Refresh re-learns known chats)", 11.5f, BC.faint(), true);
        forgetLabel.setPadding(BC.dp(c, 2f), 0, 0, BC.dp(c, 6f));
        forgetLabel.setClickable(true);
        forgetLabel.setOnClickListener(v -> {
            AutoStreak.clearTargets();
            recipientReviewPending = false;
            recipientReviewBeforeRaw = null;
            rebuildList();
            Toast.makeText(activity, Loc.t("Learned targets cleared \u00b7 tap Refresh users to re-learn"), Toast.LENGTH_SHORT).show();
        });
        content.addView(forgetLabel);

        listBox = BC.vertical(c);
        listBox.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        listBox.setPadding(BC.dp(c, 6f), BC.dp(c, 6f), BC.dp(c, 6f), BC.dp(c, 6f));
        content.addView(listBox, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        label(content, c, "Send kind");
        LinearLayout kindRow = BC.horizontal(c);
        chipSnap = chipButton(c, "Photo Snaps (camera)", false);
        chipSnap.setOnClickListener(v -> { AutoStreak.setKind(AutoStreak.KIND_SNAP); updateModeUi(); });
        chipChat = chipButton(c, "Chat spam", false);
        chipChat.setOnClickListener(v -> { AutoStreak.setKind(AutoStreak.KIND_CHAT); updateModeUi(); });
        kindRow.addView(chipSnap, BC.margins(BC.lp(0, BC.dp(c, 40f), 1f), 0, 0, BC.dp(c, 8f), 0));
        kindRow.addView(chipChat, BC.lp(0, BC.dp(c, 40f), 1f));
        content.addView(kindRow);
        TextView kindHint = BC.text(c, "Photo Snap: one front-camera capture + STREAK overlay + one media package -> native multi-recipient SNAP. "
                + "Chat spam: one native text body -> multi-recipient CHAT.", 11.5f, BC.faint());
        kindHint.setPadding(BC.dp(c, 2f), BC.dp(c, 6f), 0, 0);
        content.addView(kindHint);

        label(content, c, "Spam burst");
        LinearLayout burstRow = BC.horizontal(c);
        repeatField = field(c, "Times (1-50)", String.valueOf(AutoSnapRunner.getRepeatCount()), true);
        delayField = field(c, "Delay s (1-60)", String.valueOf(AutoSnapRunner.getRepeatDelaySec()), true);
        burstRow.addView(repeatField, BC.margins(BC.lp(0, BC.dp(c, 44f), 1f), 0, 0, BC.dp(c, 8f), 0));
        burstRow.addView(delayField, BC.lp(0, BC.dp(c, 44f), 1f));
        content.addView(burstRow);
        messageField = field(c, "Chat text (Chat spam mode)", Prefs.getString(Prefs.AUTO_MESSAGE, "streak \uD83D\uDD25 keep it alive"), false);
        content.addView(messageField, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)), 0, BC.dp(c, 8f), 0, 0));

        label(content, c, "Background schedule");
        LinearLayout schedCard = BC.horizontal(c);
        schedCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        schedCard.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, "Run Auto Snap Streak on alarm", 14.5f, BC.text(), true));
        texts.addView(BC.text(c, "Uses the Auto-Sender schedule (interval / daily, 6-24 h or fixed time)", 11.5f, BC.dim()));
        schedCard.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        backgroundSwitch = new ToggleView(c);
        backgroundSwitch.setChecked(AutoStreak.isEnabled());
        backgroundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveFields();
            Prefs.setBool(Prefs.AUTO_STREAK_ENABLED, isChecked);
            if (isChecked && !AutoSnapScheduler.isEnabled()) {
                AutoSnapScheduler.setEnabled(activity.getApplicationContext(), true);
            }
            updateStatus();
        });
        schedCard.addView(backgroundSwitch, BC.margins(BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)), BC.dp(c, 8f), 0, 0, 0));
        content.addView(schedCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        label(content, c, "Actions");
        LinearLayout actions = BC.horizontal(c);
        testButton = chipButton(c, "Test 1 send", false);
        testButton.setOnClickListener(v -> startRun(true));
        runButton = chipButton(c, "Spam snaps", true);
        runButton.setOnClickListener(v -> startRun(false));
        actions.addView(testButton, BC.margins(BC.lp(0, BC.dp(c, 42f), 1f), 0, 0, BC.dp(c, 8f), 0));
        actions.addView(runButton, BC.lp(0, BC.dp(c, 42f), 1f));
        content.addView(actions);

        statusLabel = BC.text(c, AutoStreakRunner.lastStatus(), 12f, BC.dim());
        statusLabel.setPadding(BC.dp(c, 2f), BC.dp(c, 12f), 0, 0);
        statusLabel.setLineSpacing(BC.dpf(c, 2f), 1.06f);
        content.addView(statusLabel);

        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        rebuildList();
        return root;
    }

    private void rebuildList() {
        if (listBox == null) return;
        listBox.removeAllViews();
        Context c = getContext();
        List<AutoStreak.Target> all = AutoStreak.allTargets();
        if (all.isEmpty()) {
            TextView empty = BC.text(c, "No chats learned yet — open Snapchat's Chat list once, then tap Refresh users.", 12.5f, BC.dim());
            empty.setPadding(BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f));
            listBox.addView(empty);
        } else {
            for (final AutoStreak.Target t : all) {
                LinearLayout row = BC.horizontal(c);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(BC.dp(c, 10f), BC.dp(c, 9f), BC.dp(c, 10f), BC.dp(c, 9f));
                row.setBackground(BC.pressable(BC.round(t.selected ? BC.alpha(BC.accent(c), 0.18f) : BC.card(), BC.dpf(c, 12f),
                        BC.stroke(), BC.dpf(c, 1f)), BC.alpha(BC.accent(c), 0.16f)));
                row.setClickable(true);
                row.setOnClickListener(v -> {
                    AutoStreak.toggleSelected(t.conv);
                    rebuildList();
                });
                TextView check = BC.text(c, t.selected ? "\u2713" : "\u25CB", 18f, t.selected ? BC.accent(c) : BC.faint(), true);
                check.setGravity(Gravity.CENTER);
                row.addView(check, BC.lp(BC.dp(c, 28f), BC.dp(c, 32f)));
                TextView title = BC.text(c, t.title == null ? MessageVault.shortId(t.conv) : t.title, 14f, BC.text(), true);
                title.setSingleLine(true);
                title.setEllipsize(android.text.TextUtils.TruncateAt.END);
                row.addView(title, BC.margins(BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), BC.dp(c, 4f), 0, BC.dp(c, 4f), 0));
                String badge = t.streakCount > 0
                        ? ("\uD83D\uDD25 " + t.streakCount + (t.streakFrozen ? " \u2744" : ""))
                        : "no streak";
                TextView st = BC.text(c, badge, 11.5f, t.streakCount > 0 ? 0xFFFF9A3D : BC.faint(), true);
                st.setPadding(BC.dp(c, 6f), BC.dp(c, 4f), BC.dp(c, 6f), BC.dp(c, 4f));
                row.addView(st);
                listBox.addView(row, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 5f)));
            }
        }
        if (targetSummary != null) {
            List<AutoStreak.Target> run = AutoStreak.targetsForRun();
            targetSummary.setText(Loc.t("Known ") + all.size() + Loc.t(" · streaks ") + AutoStreak.streakCount()
                    + Loc.t(" · run targets ") + run.size() + Loc.t(" (") + AutoStreak.modeLabel() + Loc.t(")"));
        }
        updateModeUi();
    }

    private void updateModeUi() {
        if (modeDesc == null) return;
        String mode = AutoStreak.mode();
        styleChip(chipStreaks, AutoStreak.MODE_STREAKS.equals(mode));
        styleChip(chipSelected, AutoStreak.MODE_SELECTED.equals(mode));
        styleChip(chipBoth, AutoStreak.MODE_BOTH.equals(mode));
        boolean snap = AutoStreak.KIND_SNAP.equals(AutoStreak.kind());
        styleChip(chipSnap, snap);
        styleChip(chipChat, !snap);
        if (AutoStreak.MODE_STREAKS.equals(mode)) {
            modeDesc.setText(Loc.t("Auto targets every learned chat with an active streak (streak count > 0). ")
                    + Loc.t("Anyone checked below is ignored in this mode."));
        } else if (AutoStreak.MODE_SELECTED.equals(mode)) {
            modeDesc.setText(Loc.t("Targets only the people you check below — including friends with no streak yet. ")
                    + Loc.t("Long-press a chat row to pre-select that person, then tick more."));
        } else {
            modeDesc.setText(Loc.t("Targets everyone with a streak PLUS every checked person (even without a streak)."));
        }
        if (runButton != null) NativeUi.setButtonLabel(runButton, snap ? "Spam snaps" : "Spam chats");
        if (targetSummary != null) {
            List<AutoStreak.Target> all = AutoStreak.allTargets();
            List<AutoStreak.Target> run = AutoStreak.targetsForRun();
            targetSummary.setText(Loc.t("Known ") + all.size() + Loc.t(" · streaks ") + AutoStreak.streakCount()
                    + Loc.t(" · run targets ") + run.size() + Loc.t(" (") + AutoStreak.modeLabel() + Loc.t(")"));
        }
    }

    private void updateStatus() {
        if (statusLabel == null) return;
        if (running) return;
        String last = AutoStreakRunner.lastStatus();
        String sched = AutoStreak.isEnabled()
                ? ("Background ON · " + AutoSnapScheduler.nextTriggerLabel())
                : "Background OFF · turn on to run on the Auto-Sender alarm";
        statusLabel.setText(last + Loc.t("\n") + sched + Loc.t("\n") + AutoStreak.summary());
    }

    private void saveFields() {
        try {
            if (messageField != null) Prefs.setString(Prefs.AUTO_MESSAGE, messageField.getText().toString().trim());
            int count = 1;
            try { count = Integer.parseInt(repeatField.getText().toString().trim()); } catch (Throwable ignored) {}
            Prefs.setInt(Prefs.AUTO_REPEAT_COUNT, Math.max(1, Math.min(50, count)));
            int sec = 2;
            try { sec = Integer.parseInt(delayField.getText().toString().trim()); } catch (Throwable ignored) {}
            Prefs.setInt(Prefs.AUTO_REPEAT_DELAY_SEC, Math.max(1, Math.min(60, sec)));
        } catch (Throwable ignored) {
        }
    }

    private void startRun(boolean test) {
        if (running) return;
        if (recipientReviewPending) {
            Toast.makeText(activity, Loc.t("Review recipient changes: Accept or Cancel first"), Toast.LENGTH_SHORT).show();
            return;
        }
        saveFields();
        AutoStreak.refreshFromKnown(getContext());
        List<AutoStreak.Target> run = AutoStreak.targetsForRun();
        if (run.isEmpty()) {
            String msg = AutoStreak.allTargets().isEmpty()
                    ? "Open Snapchat's Chat list once so SnapTweaks can learn chats, then tap Refresh users"
                    : "No targets for " + AutoStreak.modeLabel() + " — select people or change mode";
            statusLabel.setText(msg);
            Toast.makeText(activity, Loc.t(msg), Toast.LENGTH_LONG).show();
            return;
        }
        running = true;
        if (testButton != null) testButton.setAlpha(0.5f);
        if (runButton != null) runButton.setAlpha(0.5f);
        statusLabel.setText((test ? "Test: " : "Spam: ") + Loc.t("sending ") + AutoStreak.kind() + Loc.t(" via multi-recipient to ")
                + run.size() + Loc.t(" target(s)…"));
        AutoStreakRunner.run(activity.getApplicationContext(), test, (success, text) -> activity.runOnUiThread(() -> {
            running = false;
            if (testButton != null) testButton.setAlpha(1f);
            if (runButton != null) runButton.setAlpha(1f);
            if (statusLabel != null) statusLabel.setText(text);
            rebuildList();
            updateStatus();
        }));
    }

    @Override
    public void dismiss() {
        saveFields();
        super.dismiss();
    }
}
