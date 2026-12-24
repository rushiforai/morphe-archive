package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.ToggleView;

/** Configures which types of Spotlight trending videos Auto Spotlight is allowed to post. */
public final class AutoSpotlightFilterDialog extends Dialog {
    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private TextView topicsSummary;
    private TextView includeSummary;
    private TextView excludeSummary;
    private ToggleView baitSwitch;
    private TextView previewButton;
    private boolean previewing = false;
    private boolean refreshing = false;

    public AutoSpotlightFilterDialog(Activity activity) {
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
        refresh();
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

    private TextView addRow(LinearLayout card, Context c, String title, String subtitle, Runnable action, boolean divider) {
        LinearLayout row = BC.horizontal(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setBackground(BC.pressable(new ColorDrawable(Color.TRANSPARENT), BC.alpha(BC.accent(c), 0.10f)));
        row.setPadding(BC.dp(c, 14f), BC.dp(c, 11f), BC.dp(c, 10f), BC.dp(c, 11f));
        LinearLayout texts = BC.vertical(c);
        texts.addView(BC.text(c, title, 14.5f, BC.text(), true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = BC.text(c, subtitle, 11.5f, BC.dim());
            sub.setPadding(0, BC.dp(c, 2f), 0, 0);
            sub.setLineSpacing(BC.dpf(c, 2f), 1.04f);
            texts.addView(sub);
        }
        TextView sum = BC.text(c, "", 12f, BC.accent(c), true);
        sum.setPadding(0, BC.dp(c, 4f), 0, 0);
        texts.addView(sum);
        row.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chev = BC.text(c, "\u203A", 20f, BC.faint(), false);
        chev.setPadding(BC.dp(c, 8f), 0, 0, 0);
        row.addView(chev);
        row.setOnClickListener(v -> action.run());
        card.addView(row);
        if (divider) {
            card.addView(BC.hDivider(c));
        }
        return sum;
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
        TextView title = BC.text(c, "Spotlight content filter", 22f, BC.text(), true);
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 24f, BC.text(), true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(c, 19f)), BC.alpha(BC.accent(c), 0.2f)));
        close.setClickable(true);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, BC.lp(BC.dp(c, 38f), BC.dp(c, 38f)));
        column.addView(header);

        TextView sub = BC.text(c, "Pick what Auto Spotlight is allowed to post. Matching checks the caption, hashtags, "
                + "title, creator name and username. If topics or include keywords are set, only matching videos are posted; "
                + "blocked content is skipped without being marked seen.", 12.5f, BC.dim());
        sub.setPadding(0, BC.dp(c, 5f), 0, BC.dp(c, 4f));
        sub.setLineSpacing(BC.dpf(c, 2f), 1.05f);
        column.addView(sub);

        ScrollView scroll = new ScrollView(c);
        scroll.setFillViewport(true);
        LinearLayout content = BC.vertical(c);
        content.setPadding(0, 0, 0, BC.dp(c, 20f));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        sectionLabel(content, c, "Topics & keywords");
        LinearLayout card = BC.vertical(c);
        card.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        topicsSummary = addRow(card, c, "Topics to post",
                "Pick one or more. None selected = any topic.", this::openTopicsDialog, true);
        includeSummary = addRow(card, c, "Must include keywords",
                "Comma or newline separated. Combined with topics (any match).", this::editInclude, true);
        excludeSummary = addRow(card, c, "Never post keywords",
                "Comma or newline separated. Any match skips the video.", this::editExclude, false);
        content.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel(content, c, "Bait filter");
        LinearLayout baitCard = BC.horizontal(c);
        baitCard.setGravity(Gravity.CENTER_VERTICAL);
        baitCard.setBackground(BC.round(BC.card(), BC.dpf(c, 16f), BC.stroke(), BC.dpf(c, 1f)));
        baitCard.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 12f), BC.dp(c, 10f));
        LinearLayout baitTexts = BC.vertical(c);
        baitTexts.addView(BC.text(c, "Block thirst-trap / bait preset", 14.5f, BC.text(), true));
        TextView baitSub = BC.text(c, "Skips hashtags/tags like #baddie, #onlyfans, #bikini, #ginger, #blonde, "
                + "age-bait captions (#im22 / #iam23yearsold), and repeated #fyp-only captions.", 11.5f, BC.dim());
        baitSub.setPadding(0, BC.dp(c, 2f), 0, 0);
        baitSub.setLineSpacing(BC.dpf(c, 2f), 1.04f);
        baitTexts.addView(baitSub);
        baitCard.addView(baitTexts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        baitSwitch = new ToggleView(c);
        baitSwitch.setChecked(AutoSpotlightFilter.avoidThirstTraps());
        baitSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (refreshing) return;
            AutoSpotlightFilter.setAvoidThirstTraps(isChecked);
        });
        baitCard.addView(baitSwitch, BC.margins(BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)), BC.dp(c, 8f), 0, 0, 0));
        content.addView(baitCard, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 8f)));

        sectionLabel(content, c, "Preview & reset");
        previewButton = chipButton(c, "Preview trending matches", true);
        previewButton.setOnClickListener(v -> previewTrending());
        content.addView(previewButton, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 42f)), 0, 0, 0, BC.dp(c, 6f)));
        TextView previewNote = BC.text(c, "Fetches snapchat.com/spotlight and shows what would match. It does not post or change history.", 11.5f, BC.dim());
        previewNote.setPadding(BC.dp(c, 2f), 0, 0, BC.dp(c, 8f));
        previewNote.setLineSpacing(BC.dpf(c, 2f), 1.04f);
        content.addView(previewNote);
        TextView resetButton = chipButton(c, "Reset content filter", false);
        resetButton.setOnClickListener(v -> {
            AutoSpotlightFilter.reset();
            refresh();
            Toast.makeText(activity, Loc.t("Auto Spotlight content filter reset"), Toast.LENGTH_SHORT).show();
        });
        content.addView(resetButton, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 42f)), 0, 0, 0, BC.dp(c, 8f)));

        column.addView(scroll, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        TextView done = chipButton(c, "Done", true);
        done.setOnClickListener(v -> dismiss());
        column.addView(done, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f)), 0, BC.dp(c, 8f), 0, 0));
        root.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private void refresh() {
        if (topicsSummary == null) return;
        Set<String> selected = AutoSpotlightFilter.selectedTopics();
        if (selected.isEmpty()) {
            topicsSummary.setText(Loc.t("Any topic (none selected)"));
        } else {
            StringBuilder sb = new StringBuilder();
            for (AutoSpotlightFilter.Topic t : AutoSpotlightFilter.topics()) {
                if (!selected.contains(t.key)) continue;
                if (sb.length() > 0) sb.append(", ");
                sb.append(t.label);
            }
            topicsSummary.setText(sb.toString());
        }
        List<String> inc = AutoSpotlightFilter.includeKeywords();
        includeSummary.setText(inc.isEmpty() ? Loc.t("None") : AutoSpotlightFilter.formatKeywords(inc));
        List<String> exc = AutoSpotlightFilter.excludeKeywords();
        excludeSummary.setText(exc.isEmpty() ? Loc.t("None") : AutoSpotlightFilter.formatKeywords(exc));
        refreshing = true;
        try {
            baitSwitch.setChecked(AutoSpotlightFilter.avoidThirstTraps());
        } finally {
            refreshing = false;
        }
        if (previewButton != null) {
            previewButton.setText(previewing ? Loc.t("Checking snapchat.com/spotlight…") : Loc.t("Preview trending matches"));
            previewButton.setAlpha(previewing ? 0.5f : 1f);
        }
    }

    private void openTopicsDialog() {
        final List<AutoSpotlightFilter.Topic> topics = AutoSpotlightFilter.topics();
        final Set<String> selected = AutoSpotlightFilter.selectedTopics();
        final CharSequence[] labels = new CharSequence[topics.size()];
        final boolean[] checked = new boolean[topics.size()];
        for (int i = 0; i < topics.size(); i++) {
            labels[i] = topics.get(i).label;
            checked[i] = selected.contains(topics.get(i).key);
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Topics to post"))
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Set<String> out = new LinkedHashSet<>();
                    for (int i = 0; i < topics.size(); i++) {
                        if (checked[i]) out.add(topics.get(i).key);
                    }
                    AutoSpotlightFilter.setSelectedTopics(out);
                    refresh();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    AutoSpotlightFilter.setSelectedTopics(Collections.emptySet());
                    refresh();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private void editInclude() {
        editKeywords(true);
    }

    private void editExclude() {
        editKeywords(false);
    }

    private void editKeywords(final boolean include) {
        final String key = include ? Prefs.AUTO_SPOTLIGHT_INCLUDE_KEYWORDS : Prefs.AUTO_SPOTLIGHT_EXCLUDE_KEYWORDS;
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        input.setMaxLines(7);
        input.setText(Prefs.getString(key, ""));
        input.setHint(include ? Loc.t("e.g. dog, cooking, comedy, #travel") : Loc.t("e.g. spoiler, onlyfans, #baddie"));
        input.setTextColor(BC.text());
        input.setHintTextColor(BC.faint());
        input.setPadding(BC.dp(activity, 16f), BC.dp(activity, 12f), BC.dp(activity, 16f), BC.dp(activity, 12f));
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(BC.dp(activity, 12f), BC.dp(activity, 8f), BC.dp(activity, 12f), 0);
        wrap.addView(input, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(include ? Loc.t("Must include keywords") : Loc.t("Never post keywords"))
                .setMessage(include
                        ? Loc.t("Video must match any selected topic or one of these keywords. Separate with commas or new lines.")
                        : Loc.t("Any caption, hashtag, title, creator or username containing one of these keywords is skipped. Separate with commas or new lines."))
                .setView(wrap)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setString(key, input.getText().toString().trim());
                    refresh();
                })
                .setNeutralButton(Loc.t("Clear"), (d, w) -> {
                    Prefs.setString(key, "");
                    refresh();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static String shorten(String s, int max) {
        if (s == null) return "";
        String t = s.replace('\n', ' ').trim();
        return t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }

    private void previewTrending() {
        if (previewing) return;
        previewing = true;
        refresh();
        new Thread(() -> {
            String message;
            try {
                List<SpotlightTrends.Item> items = SpotlightTrends.fetchNewest(40);
                int captioned = 0;
                int matched = 0;
                int filteredOut = 0;
                List<String> matchLines = new ArrayList<>();
                List<String> rejectLines = new ArrayList<>();
                for (SpotlightTrends.Item it : items) {
                    if (!it.hasDescription()) continue;
                    captioned++;
                    AutoSpotlightFilter.Evaluation ev = AutoSpotlightFilter.evaluate(it);
                    if (ev.allowed) {
                        matched++;
                        if (matchLines.size() < 6) {
                            matchLines.add("• " + it.displayName() + " — " + shorten(it.caption, 76)
                                    + " [" + ev.reason + "]");
                        }
                    } else {
                        filteredOut++;
                        if (rejectLines.size() < 5) {
                            rejectLines.add("• " + it.displayName() + " — " + ev.reason);
                        }
                    }
                }
                StringBuilder sb = new StringBuilder();
                sb.append("Filter: ").append(AutoSpotlightFilter.summary()).append("\n\n");
                sb.append("Scanned ").append(items.size()).append(" trending videos · ")
                        .append(captioned).append(" with captions\n");
                sb.append("Matches: ").append(matched).append(" · Filtered out: ").append(filteredOut).append("\n");
                if (captioned == 0) {
                    sb.append("\nNo captioned trending videos right now. Auto Spotlight only posts videos with a description.");
                } else if (matched == 0) {
                    sb.append("\nNo captioned video matches this filter right now. Auto Spotlight will idle instead of posting unwanted content.\n");
                    if (!rejectLines.isEmpty()) {
                        sb.append("\nSkipped examples:\n");
                        for (String line : rejectLines) sb.append(line).append('\n');
                    }
                } else {
                    sb.append("\nMatches:\n");
                    for (String line : matchLines) sb.append(line).append('\n');
                    if (!rejectLines.isEmpty()) {
                        sb.append("\nSkipped examples:\n");
                        for (String line : rejectLines) sb.append(line).append('\n');
                    }
                }
                message = sb.toString().trim();
            } catch (Throwable t) {
                message = "Trending fetch failed: " + t.getClass().getSimpleName() + " "
                        + (t.getMessage() == null ? "" : t.getMessage());
            }
            final String msg = message;
            main.post(() -> {
                previewing = false;
                if (!isShowing()) return;
                refresh();
                if (activity != null && !activity.isFinishing()) {
                    new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Trending preview"))
                            .setMessage(Loc.t(msg))
                            .setPositiveButton(Loc.t("Close"), null)
                            .show();
                }
            });
        }, "SnapTweaksSpotlightPreview").start();
    }
}
