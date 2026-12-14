package dev.utaa.linimal.extension.settings;

import android.annotation.TargetApi;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import dev.utaa.linimal.extension.config.LinimalConfig;
import dev.utaa.linimal.extension.config.LinimalConfigBootstrap;
import dev.utaa.linimal.extension.config.LinimalConfigHealth;
import dev.utaa.linimal.extension.config.LinimalFeature;
import dev.utaa.linimal.extension.core.LinimalBuildInfo;
import dev.utaa.linimal.extension.i18n.LinimalText;
import dev.utaa.linimal.extension.settings.ui.BackArrowDrawable;
import dev.utaa.linimal.extension.settings.ui.LinimalPalette;
import dev.utaa.linimal.extension.status.PatchStatus;
import dev.utaa.linimal.extension.status.PatchStatusReadResult;
import dev.utaa.linimal.extension.status.PatchStatusReport;

/**
 * 新規導入時は使い方ガイド、更新時は前回からの変更点を一度だけ表示します。
 * Linimal 設定画面の「使い方ガイド」からもいつでも開き直せます。
 */
public class LinimalTutorialActivity extends Activity {
    private static final String EXTRA_AUTO_LAUNCHED = "linimal.tutorial.auto_launched";
    private static final String STATE_STEP = "linimal.tutorial.step";
    private static final String STATE_PREVIOUS_VERSION = "linimal.tutorial.previous_version";
    private static final String STATE_CHANGED_RESTART_FEATURES = "linimal.tutorial.changed_restart_features";
    private static final String GITHUB_REPOSITORY_URL = "https://github.com/uta-a/linimal";
    private static final String GITHUB_REPOSITORY_DISPLAY = "github.com/uta-a/linimal";

    private TutorialFlow flow;
    private String previousVersion;
    private final List<QuickSetupRow> quickSetupRows = new ArrayList<>();
    private final Map<LinimalFeature, Boolean> initialRestartFeatureValues = new EnumMap<>(LinimalFeature.class);

    private LinimalPalette palette;
    private Object systemBackCallback;
    private PatchStatusReadResult patchStatusResult;
    private boolean autoLaunched;
    private boolean tutorialMarkedSeen;

    private static final class QuickSetupRow {
        private final FeatureCatalog.Entry entry;
        private final PatchStatus patchStatus;
        private final TextView summary;
        private final Switch toggle;

        QuickSetupRow(
                FeatureCatalog.Entry entry,
                PatchStatus patchStatus,
                TextView summary,
                Switch toggle) {
            this.entry = entry;
            this.patchStatus = patchStatus;
            this.summary = summary;
            this.toggle = toggle;
        }
    }

    static Intent createAutoLaunchIntent(Context context) {
        // 背後の LINE を残すかは起動時に manifest のテーマで決まるため、更新時だけ別の入口を使います。
        Intent intent = new Intent(context, LinimalConfig.get().isInitialGuidePending()
                ? LinimalTutorialActivity.class : LinimalUpdateActivity.class);
        intent.putExtra(EXTRA_AUTO_LAUNCHED, true);
        return intent;
    }

    static Intent createManualLaunchIntent(Context context) {
        Intent intent = new Intent(context, LinimalTutorialActivity.class);
        intent.putExtra(EXTRA_AUTO_LAUNCHED, false);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinimalConfigBootstrap.initialize(this);
        palette = LinimalPalette.of(this);
        hideSystemActionBar();
        boolean updates = this instanceof LinimalUpdateActivity;
        if (!updates) {
            applySystemBars();
        }

        LinimalConfig config = LinimalConfig.get();
        patchStatusResult = config.getPatchStatusResult();
        autoLaunched = updates || (getIntent() != null && getIntent().getBooleanExtra(EXTRA_AUTO_LAUNCHED, false));
        flow = new TutorialFlow(autoLaunched, !updates,
                savedInstanceState == null ? null : savedInstanceState.getString(STATE_STEP));
        if (autoLaunched && savedInstanceState == null && !config.shouldShowTutorial(LinimalBuildInfo.version())) {
            finish();
            return;
        }
        previousVersion = savedInstanceState != null && savedInstanceState.containsKey(STATE_PREVIOUS_VERSION)
                ? savedInstanceState.getString(STATE_PREVIOUS_VERSION) : config.getTutorialSeenVersion();
        registerSystemBackCallback();
        if (savedInstanceState != null) {
            restoreInitialRestartFeatureValues(
                    savedInstanceState.getStringArray(STATE_CHANGED_RESTART_FEATURES));
        }
        renderCurrentStep();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_STEP, flow.serialize());
        outState.putString(STATE_PREVIOUS_VERSION, previousVersion);
        outState.putStringArray(STATE_CHANGED_RESTART_FEATURES, serializeInitialRestartFeatureValues());
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        unregisterSystemBackCallback();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    private void registerSystemBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        systemBackCallback = SystemBack.register(this);
    }

    private void unregisterSystemBackCallback() {
        if (systemBackCallback == null) {
            return;
        }
        SystemBack.unregister(this, systemBackCallback);
        systemBackCallback = null;
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static final class SystemBack {
        private SystemBack() {
        }

        static Object register(LinimalTutorialActivity activity) {
            OnBackInvokedCallback callback = activity::handleBack;
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            return callback;
        }

        static void unregister(LinimalTutorialActivity activity, Object callback) {
            activity.getOnBackInvokedDispatcher()
                    .unregisterOnBackInvokedCallback((OnBackInvokedCallback) callback);
        }
    }

    final void handleBack() {
        if (flow.previous()) {
            renderCurrentStep();
            return;
        }
        finishTutorial(false);
    }

    private void handleNext() {
        if (flow.next()) {
            if (flow.isLast()) {
                markSeenOnce();
            }
            renderCurrentStep();
            return;
        }
        finishTutorial(false);
    }

    private void markSeenOnce() {
        if (!autoLaunched || tutorialMarkedSeen) {
            return;
        }
        tutorialMarkedSeen = true;
        LinimalConfig.get().markTutorialSeen(LinimalBuildInfo.version());
    }

    private void finishTutorial(boolean openSettings) {
        markSeenOnce();
        if (openSettings) {
            try {
                startActivity(new Intent(this, LinimalSettingsActivity.class));
            } catch (Throwable ignored) {
                // 設定画面を開けなくてもチュートリアル自体は閉じます。
            }
            finish();
            return;
        }
        if (needsRestartConfirmation()) {
            AppRestarter.confirm(this, this::finish);
            return;
        }
        finish();
    }

    private boolean needsRestartConfirmation() {
        LinimalConfig config = LinimalConfig.get();
        if (config.getRuntimeHealth() != LinimalConfigHealth.OK) {
            return false;
        }
        if (config.isAnyRestartPending()) {
            return true;
        }
        for (Map.Entry<LinimalFeature, Boolean> entry : initialRestartFeatureValues.entrySet()) {
            if (config.isSuppressionEnabled(entry.getKey()) != entry.getValue()) {
                return true;
            }
        }
        return false;
    }

    private String[] serializeInitialRestartFeatureValues() {
        List<String> serialized = new ArrayList<>(initialRestartFeatureValues.size());
        for (Map.Entry<LinimalFeature, Boolean> entry : initialRestartFeatureValues.entrySet()) {
            serialized.add(entry.getKey().name() + "=" + entry.getValue());
        }
        return serialized.toArray(new String[0]);
    }

    private void restoreInitialRestartFeatureValues(String[] entries) {
        initialRestartFeatureValues.clear();
        if (entries == null) {
            return;
        }
        for (String item : entries) {
            if (item == null) {
                continue;
            }
            int separator = item.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            try {
                LinimalFeature feature = LinimalFeature.valueOf(item.substring(0, separator));
                boolean value = Boolean.parseBoolean(item.substring(separator + 1));
                initialRestartFeatureValues.put(feature, value);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private void renderCurrentStep() {
        quickSetupRows.clear();

        boolean modal = flow.getCurrentStep() == TutorialFlow.Step.UPDATES;
        LinearLayout root = modal ? new LinimalUpdateActivity.Panel(this) : new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (modal) {
            int surface = palette.dark ? palette.cardBackground : palette.background;
            root.setBackground(roundedRect(surface, 0, dp(20)));
            root.setClipToOutline(true);
        } else {
            root.setBackgroundColor(palette.background);
            applyWindowInsets(root);
            root.addView(createTopBar(), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        }

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        if (modal) {
            body.setPadding(0, dp(6), 0, 0);
        } else if (flow.getCurrentStep() == TutorialFlow.Step.QUICK_SETUP) {
            // スイッチ行は設定画面と揃えて画面幅いっぱいに広げます。
            body.setPadding(0, dp(12), 0, dp(24));
        } else {
            body.setPadding(dp(20), dp(12), dp(20), dp(24));
        }

        switch (flow.getCurrentStep()) {
            case UPDATES:
                renderUpdates(body);
                break;
            case WELCOME:
                renderWelcomeStep(body);
                break;
            case QUICK_SETUP:
                renderQuickSetupStep(body);
                break;
            case TIPS:
                renderTipsStep(body);
                break;
            case GITHUB_STAR:
                renderGithubStarStep(body);
                break;
            case READY:
            default:
                renderReadyStep(body);
                break;
        }

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(!modal);
        scrollView.setVerticalScrollBarEnabled(modal);
        scrollView.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, modal ? ViewGroup.LayoutParams.WRAP_CONTENT : 0, 1f));

        if (modal) {
            LinearLayout actions = new LinearLayout(this);
            actions.setPadding(dp(20), dp(12), dp(20), dp(20));
            actions.addView(createPrimaryButton(LinimalText.t("閉じる"), view -> finishTutorial(false)), matchWidth());
            root.addView(actions, matchWidth());
        } else {
            root.addView(createFooter(), matchWidth());
        }

        setContentView(root);
        renderQuickSetupState();
    }

    private View createTopBar() {
        FrameLayout bar = new FrameLayout(this);
        bar.setBackgroundColor(palette.background);

        if (!flow.isFirst() || !autoLaunched) {
            ImageView back = new ImageView(this);
            back.setImageDrawable(new BackArrowDrawable(palette.primaryText, density()));
            back.setScaleType(ImageView.ScaleType.CENTER);
            back.setBackground(borderlessRipple());
            back.setContentDescription(LinimalText.t("戻る"));
            back.setOnClickListener(view -> handleBack());
            bar.addView(back, new FrameLayout.LayoutParams(
                    dp(48), dp(48), Gravity.START | Gravity.CENTER_VERTICAL));
        }

        String stepCounter = (flow.getCurrentIndex() + 1) + " / " + flow.getTotalSteps();
        TextView counter = createText(stepCounter, 13, palette.secondaryText);
        counter.setFontFeatureSettings("tnum");
        bar.addView(counter, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        if (!flow.isLast()) {
            TextView skip = createText(LinimalText.t("スキップ"), 14, palette.secondaryText);
            skip.setSingleLine(true);
            skip.setPadding(dp(16), dp(12), dp(16), dp(12));
            skip.setBackground(borderlessRipple());
            skip.setOnClickListener(view -> finishTutorial(false));
            bar.addView(skip, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.END | Gravity.CENTER_VERTICAL));
        }

        return bar;
    }

    private void renderUpdates(LinearLayout parent) {
        UpdateNotes notes = UpdateNotes.since(previousVersion);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(16), dp(20), 0);
        TextView heading = createHeading(LinimalText.t("今回の変更点"));
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        heading.setAccessibilityHeading(true);
        content.addView(heading, matchWidthWithBottomMargin(dp(4)));
        content.addView(createCaptionText("Linimal v" + LinimalBuildInfo.version()),
                matchWidthWithBottomMargin(dp(14)));
        content.addView(createDivider(), dividerLayoutParams());
        for (UpdateNotes.Item item : notes.items) {
            addRuledItem(content, LinimalText.t(item.title), LinimalText.t(item.description));
        }
        parent.addView(content, matchWidth());

        if (patchStatusResult == null || !patchStatusResult.isAvailable()) {
            return;
        }
        PatchStatusReport report = patchStatusResult.getReport();
        List<FeatureCatalog.Entry> entries = notes.newFeatures(report.getFeatureIds());
        if (!entries.isEmpty()) {
            TextView label = createText(LinimalText.t("新機能"), 13, palette.secondaryText);
            label.setPadding(dp(20), dp(24), dp(20), dp(8));
            parent.addView(label, matchWidth());
            addFeatureRows(parent, report, entries);
        }
    }

    private void renderWelcomeStep(LinearLayout parent) {
        TextView heading = createHeading(LinimalText.t("Linimal へようこそ"));
        parent.addView(heading, matchWidthWithBottomMargin(dp(4)));

        String version = LinimalBuildInfo.version();
        if (!version.isEmpty()) {
            TextView versionMeta = createText("Linimal v" + version, 13, palette.secondaryText);
            versionMeta.setFontFeatureSettings("tnum");
            parent.addView(versionMeta, matchWidthWithBottomMargin(dp(16)));
        } else {
            addVerticalSpace(parent, dp(12));
        }

        TextView lead = createLeadText(LinimalText.t(
                "広告や使わない表示を消し、LINE をすっきり保ちます。すべての機能はいつでも切り替えられ、OFF にすれば公式 LINE に戻ります。"));
        parent.addView(lead, matchWidthWithBottomMargin(dp(28)));

        TextView sectionLabel = createText(LinimalText.t("最初から有効な機能"), 13, palette.secondaryText);
        parent.addView(sectionLabel, matchWidthWithBottomMargin(dp(8)));

        parent.addView(createDivider(), dividerLayoutParams());
        addRuledItem(
                parent,
                LinimalText.t("広告の非表示"),
                LinimalText.t("トーク一覧、ホーム、オープンチャットの広告を消します。"));
        addRuledItem(
                parent,
                LinimalText.t("AI 機能の入口を非表示"),
                LinimalText.t("Agent i と LINE AI のボタンやメニューを消します。"));
        addRuledItem(
                parent,
                LinimalText.t("通知・フォント・バックアップの復旧"),
                LinimalText.t("再署名で止まるプッシュ通知や Google 連携を動かします。"));

        TextView preserveNote = createCaptionText(LinimalText.t(
                "更新後も、これまでの設定はそのまま引き継がれます。"));
        LinearLayout.LayoutParams noteParams = matchWidth();
        noteParams.topMargin = dp(20);
        parent.addView(preserveNote, noteParams);
    }

    private void renderQuickSetupStep(LinearLayout parent) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(20), 0, dp(20), dp(16));
        header.addView(
                createHeading(LinimalText.t("よく使われる機能")),
                matchWidthWithBottomMargin(dp(8)));
        header.addView(
                createLeadText(LinimalText.t(
                        "気になる項目を今すぐ ON にできます。あとから設定画面でも変更できます。")),
                matchWidth());
        parent.addView(header, matchWidth());

        if (patchStatusResult == null || !patchStatusResult.isAvailable()) {
            TextView message = createText(
                    LinimalText.t("パッチ情報を読み取れないため、機能の設定を変更できません。"),
                    13,
                    palette.statusError);
            message.setPadding(dp(20), dp(8), dp(20), dp(8));
            parent.addView(message, matchWidth());
            return;
        }

        PatchStatusReport report = patchStatusResult.getReport();
        List<FeatureCatalog.Entry> entries = TutorialFlow.quickSetupEntries(report.getFeatureIds());
        if (entries.isEmpty()) {
            TextView message = createText(
                    LinimalText.t("このページで利用できる機能はありません。"),
                    13,
                    palette.statusError);
            message.setPadding(dp(20), dp(8), dp(20), dp(8));
            parent.addView(message, matchWidth());
            return;
        }

        addFeatureRows(parent, report, entries);
    }

    private void addFeatureRows(LinearLayout parent, PatchStatusReport report, List<FeatureCatalog.Entry> entries) {
        parent.addView(createDivider(), dividerLayoutParams());
        for (FeatureCatalog.Entry entry : entries) {
            addQuickSetupRow(parent, entry, report.getFeatureStatus(entry.getFeatureId()));
            parent.addView(createDivider(), insetDividerLayoutParams(dp(20)));
        }
    }

    private void addQuickSetupRow(
            LinearLayout parent, FeatureCatalog.Entry entry, PatchStatus patchStatus) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(20), dp(12), dp(16), dp(12));
        row.setBackground(rowRipple());
        row.setClickable(true);

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(createText(entry.getTitle(), 16, palette.primaryText), wrap());

        TextView summary = createText("", 13, palette.secondaryText);
        summary.setPadding(0, dp(4), 0, 0);
        summary.setLineSpacing(0f, 1.35f);
        labels.addView(summary, wrap());

        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.gravity = Gravity.CENTER_VERTICAL;
        row.addView(labels, labelParams);

        Switch toggle = new Switch(this);
        toggle.setContentDescription(entry.getTitle());
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.gravity = Gravity.CENTER_VERTICAL;
        toggleParams.leftMargin = dp(12);
        row.addView(toggle, toggleParams);

        row.setOnClickListener(view -> {
            if (toggle.isEnabled()) {
                toggle.toggle();
            }
        });

        quickSetupRows.add(new QuickSetupRow(entry, patchStatus, summary, toggle));
        parent.addView(row, matchWidth());
    }

    private void renderQuickSetupState() {
        if (quickSetupRows.isEmpty()) {
            return;
        }
        LinimalConfig config = LinimalConfig.get();
        LinimalConfigHealth health = config.getRuntimeHealth();
        for (QuickSetupRow row : quickSetupRows) {
            boolean available = row.patchStatus == PatchStatus.OK && health == LinimalConfigHealth.OK;
            boolean currentEnabled = available && config.isSuppressionEnabled(row.entry.getFeature());
            if (available && row.entry.getFeature().requiresRestart()
                    && !initialRestartFeatureValues.containsKey(row.entry.getFeature())) {
                initialRestartFeatureValues.put(row.entry.getFeature(), currentEnabled);
            }
            String summary = row.entry.getSummary();
            boolean restartChanged = available
                    && row.entry.getFeature().requiresRestart()
                    && (config.isRestartPending(row.entry.getFeature())
                    || (initialRestartFeatureValues.containsKey(row.entry.getFeature())
                    && initialRestartFeatureValues.get(row.entry.getFeature()) != currentEnabled));
            if (restartChanged) {
                summary = summary + "\n" + LinimalText.t(LinimalSettingsActivity.RESTART_PENDING_SUMMARY);
            }
            row.summary.setText(available
                    ? summary
                    : LinimalSettingsActivity.unavailableSummary(row.patchStatus, health));
            row.summary.setTextColor(available ? palette.secondaryText : palette.statusError);

            row.toggle.setOnCheckedChangeListener(null);
            row.toggle.setEnabled(available);
            row.toggle.setChecked(currentEnabled);
            applySwitchColors(row.toggle, available);
            row.toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton button, boolean checked) {
                    LinimalConfig.get().setSuppressionEnabled(row.entry.getFeature(), checked);
                    renderQuickSetupState();
                }
            });
        }
    }

    private void renderTipsStep(LinearLayout parent) {
        TextView heading = createHeading(LinimalText.t("使い方のポイント"));
        parent.addView(heading, matchWidthWithBottomMargin(dp(20)));

        parent.addView(createDivider(), dividerLayoutParams());
        addNumberedTip(
                parent,
                "1",
                LinimalText.t("既読をつけずに読む"),
                LinimalText.t(
                        "トーク一覧の長押しメニューか通知から開くと未読のまま読めます。読み終えたら画面上の案内やメニューから既読にできます。"));
        addNumberedTip(
                parent,
                "2",
                LinimalText.t("表示の変更は再起動で反映"),
                LinimalText.t(
                        "タブの非表示やダークモードの配色など、画面構成を変える設定は再起動後に反映されます。"));
        addNumberedTip(
                parent,
                "3",
                LinimalText.t("Google バックアップ"),
                LinimalText.t(
                        "MicroG-RE に LINE と同じ Google アカウントを追加しておくと、トーク履歴のバックアップと復元が使えます。"));
    }

    private void renderGithubStarStep(LinearLayout parent) {
        addVerticalSpace(parent, dp(20));

        ImageView starMark = new ImageView(this);
        starMark.setImageDrawable(new StarDrawable(palette.accentText));
        starMark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(28), dp(28));
        markParams.bottomMargin = dp(16);
        parent.addView(starMark, markParams);

        TextView heading = createHeading(LinimalText.t("Linimal を気に入ったら"));
        parent.addView(heading, matchWidthWithBottomMargin(dp(12)));

        TextView body = createLeadText(LinimalText.t(
                "Linimal はオープンソースで開発しています。使い心地が良くなったら、GitHub でスターをつけてもらえると開発の励みになります。"));
        parent.addView(body, matchWidthWithBottomMargin(dp(28)));

        parent.addView(createGithubStarButton(), matchWidthWithBottomMargin(dp(12)));

        TextView urlCaption = createCaptionText(GITHUB_REPOSITORY_DISPLAY);
        parent.addView(urlCaption, matchWidth());
    }

    private void renderReadyStep(LinearLayout parent) {
        addVerticalSpace(parent, dp(12));

        TextView heading = createHeading(LinimalText.t("準備ができました"));
        parent.addView(heading, matchWidthWithBottomMargin(dp(8)));

        TextView lead = createLeadText(LinimalText.t("すべての設定はいつでも変更できます。"));
        parent.addView(lead, matchWidthWithBottomMargin(dp(24)));

        LinearLayout well = new LinearLayout(this);
        well.setOrientation(LinearLayout.VERTICAL);
        well.setPadding(dp(20), dp(18), dp(20), dp(18));
        // 枠線なしの静かな面（tinted well）で設定の場所だけを際立たせます。
        well.setBackground(roundedRect(palette.cardBackground, 0, dp(14)));

        well.addView(
                createText(LinimalText.t("設定の開き方"), 13, palette.secondaryText),
                matchWidthWithBottomMargin(dp(6)));

        TextView location = createText(
                LinimalText.t("LINE の設定の一番下（Linimal）"),
                16,
                palette.primaryText);
        location.setTypeface(Typeface.DEFAULT_BOLD);
        location.setLineSpacing(0f, 1.3f);
        well.addView(location, matchWidthWithBottomMargin(dp(10)));

        well.addView(
                createCaptionText(LinimalText.t(
                        "広告・AI 機能・表示項目・プライバシー・既読者・トーク・外観・通知とログインの 8 ページに分かれています。")),
                matchWidth());
        parent.addView(well, matchWidthWithBottomMargin(dp(20)));

        TextView note = createCaptionText(LinimalText.t(
                "このガイドは Linimal 設定画面の「使い方ガイド」からいつでも見直せます。"));
        parent.addView(note, matchWidth());
    }

    private void addRuledItem(LinearLayout parent, String title, String description) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(14), 0, dp(14));

        TextView titleView = createText(title, 15, palette.primaryText);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(titleView, matchWidthWithBottomMargin(dp(4)));

        row.addView(createCaptionText(description), matchWidth());
        parent.addView(row, matchWidth());
        parent.addView(createDivider(), dividerLayoutParams());
    }

    private void addNumberedTip(LinearLayout parent, String number, String title, String description) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPadding(0, dp(16), 0, dp(16));

        TextView num = createText(number, 14, palette.accentText);
        num.setTypeface(Typeface.DEFAULT_BOLD);
        num.setFontFeatureSettings("tnum");
        LinearLayout.LayoutParams numParams = new LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT);
        numParams.topMargin = dp(2);
        row.addView(num, numParams);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = createText(title, 15, palette.primaryText);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(titleView, matchWidthWithBottomMargin(dp(4)));

        texts.addView(createCaptionText(description), matchWidth());
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        parent.addView(row, matchWidth());
        parent.addView(createDivider(), dividerLayoutParams());
    }

    private View createGithubStarButton() {
        LinearLayout button = new LinearLayout(this);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        button.setBackground(roundedRipple(palette.cardBackground, palette.cardBorder, dp(12), palette.ripple));
        button.setClickable(true);
        button.setOnClickListener(view -> openGithubRepository());

        ImageView star = new ImageView(this);
        star.setImageDrawable(new StarDrawable(palette.accentText));
        star.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams starParams = new LinearLayout.LayoutParams(dp(16), dp(16));
        starParams.rightMargin = dp(8);
        button.addView(star, starParams);

        TextView label = createText(LinimalText.t("GitHub でスターをつける"), 15, palette.primaryText);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setSingleLine(true);
        button.addView(label, wrap());
        return button;
    }

    private void openGithubRepository() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPOSITORY_URL));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable ignored) {
            // ブラウザを開けない端末でもチュートリアルの操作は続けられます。
        }
    }

    private View createFooter() {
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setBackgroundColor(palette.background);

        footer.addView(createDivider(), dividerLayoutParams());

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(20), dp(16), dp(20), dp(20));

        inner.addView(createStepDots(), matchWidthWithBottomMargin(dp(16)));

        if (!flow.isLast()) {
            inner.addView(
                    createPrimaryButton(LinimalText.t("次へ"), view -> handleNext()),
                    matchWidth());
        } else {
            inner.addView(
                    createPrimaryButton(LinimalText.t("はじめる"), view -> finishTutorial(false)),
                    matchWidth());
            if (autoLaunched) {
                LinearLayout.LayoutParams secondaryParams = matchWidth();
                secondaryParams.topMargin = dp(10);
                inner.addView(
                        createSecondaryButton(
                                LinimalText.t("Linimal 設定を開く"),
                                view -> finishTutorial(true)),
                        secondaryParams);
            }
        }

        footer.addView(inner, matchWidth());
        return footer;
    }

    private View createStepDots() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        for (int i = 0; i < flow.getTotalSteps(); i++) {
            boolean active = i == flow.getCurrentIndex();
            View dot = new View(this);
            dot.setBackground(roundedRect(
                    active ? palette.accent : palette.switchTrackOff,
                    0,
                    dp(3)));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    active ? dp(20) : dp(6), dp(6));
            if (i > 0) {
                params.leftMargin = dp(6);
            }
            row.addView(dot, params);
        }
        return row;
    }

    private TextView createPrimaryButton(String label, View.OnClickListener listener) {
        TextView button = createText(label, 15, palette.onAccent);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setSingleLine(true);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        button.setBackground(roundedRipple(palette.accent, 0, dp(12), palette.primaryRipple));
        button.setClickable(true);
        button.setOnClickListener(listener);
        return button;
    }

    private TextView createSecondaryButton(String label, View.OnClickListener listener) {
        TextView button = createText(label, 15, palette.primaryText);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setSingleLine(true);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(dp(46));
        button.setPadding(dp(16), dp(11), dp(16), dp(11));
        button.setBackground(roundedRipple(palette.background, palette.cardBorder, dp(12), palette.ripple));
        button.setClickable(true);
        button.setOnClickListener(listener);
        return button;
    }

    private TextView createHeading(String text) {
        TextView view = createText(text, 26, palette.primaryText);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setLetterSpacing(-0.02f);
        view.setLineSpacing(0f, 1.15f);
        return view;
    }

    private TextView createLeadText(String text) {
        TextView view = createText(text, 15, palette.secondaryText);
        view.setLineSpacing(0f, 1.45f);
        return view;
    }

    private TextView createCaptionText(String text) {
        TextView view = createText(text, 14, palette.secondaryText);
        view.setLineSpacing(0f, 1.45f);
        return view;
    }

    private void addVerticalSpace(LinearLayout parent, int heightPx) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightPx));
    }

    private View createDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(palette.divider);
        return divider;
    }

    private LinearLayout.LayoutParams dividerLayoutParams() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
    }

    private LinearLayout.LayoutParams insetDividerLayoutParams(int leftMarginPx) {
        LinearLayout.LayoutParams params = dividerLayoutParams();
        params.leftMargin = leftMarginPx;
        return params;
    }

    private TextView createText(String text, int textSizeSp, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        view.setTextColor(color);
        return view;
    }

    private void hideSystemActionBar() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
    }

    private void applyWindowInsets(View root) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    private void applySystemBars() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(palette.background));
        window.setStatusBarColor(palette.background);
        window.setNavigationBarColor(palette.background);
        View decorView = window.getDecorView();
        int flags = decorView.getSystemUiVisibility();
        if (palette.dark) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        decorView.setSystemUiVisibility(flags);
    }

    private void applySwitchColors(Switch toggle, boolean enabled) {
        int checkedColor = enabled ? palette.accent : palette.disabledText;
        ColorStateList thumb = new ColorStateList(
                new int[][] {new int[] {android.R.attr.state_checked}, new int[0]},
                new int[] {checkedColor, palette.dark ? 0xFF8A8A8A : 0xFFFFFFFF});
        ColorStateList track = new ColorStateList(
                new int[][] {new int[] {android.R.attr.state_checked}, new int[0]},
                new int[] {checkedColor, palette.switchTrackOff});
        Drawable thumbDrawable = toggle.getThumbDrawable();
        if (thumbDrawable != null) {
            thumbDrawable.setTintList(thumb);
        }
        Drawable trackDrawable = toggle.getTrackDrawable();
        if (trackDrawable != null) {
            trackDrawable.setTintList(track);
        }
    }

    private GradientDrawable roundedRect(int fillColor, int strokeColor, int radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(radiusPx);
        if (strokeColor != 0) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private Drawable roundedRipple(int fillColor, int strokeColor, int radiusPx, int rippleColor) {
        GradientDrawable content = roundedRect(fillColor, strokeColor, radiusPx);
        GradientDrawable mask = roundedRect(0xFFFFFFFF, 0, radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private Drawable rowRipple() {
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), null, new ColorDrawable(0xFFFFFFFF));
    }

    private Drawable borderlessRipple() {
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), null, null);
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams matchWidthWithBottomMargin(int bottomMarginPx) {
        LinearLayout.LayoutParams params = matchWidth();
        params.bottomMargin = bottomMarginPx;
        return params;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private float density() {
        return getResources().getDisplayMetrics().density;
    }

    private int dp(int value) {
        return Math.round(value * density());
    }

    /** GitHub スター案内用の星アイコン。外部リソースを使わずに描画します。 */
    private static final class StarDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        StarDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float outer = Math.min(bounds.width(), bounds.height()) / 2f;
            float inner = outer * 0.44f;

            Path path = new Path();
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(-90 + i * 36);
                float radius = (i % 2 == 0) ? outer : inner;
                float x = cx + (float) (Math.cos(angle) * radius);
                float y = cy + (float) (Math.sin(angle) * radius);
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
