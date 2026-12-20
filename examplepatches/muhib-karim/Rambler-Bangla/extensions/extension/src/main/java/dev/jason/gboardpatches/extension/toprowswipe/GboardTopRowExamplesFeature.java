package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.JavaScriptExampleSnippet;

public final class GboardTopRowExamplesFeature implements GboardPatchesSettingsContract.Feature {
    static final String CATEGORY_ALL = "all", CATEGORY_BASICS = "basics", CATEGORY_HOST_APIS = "host_apis";
    static final String CATEGORY_NETWORK = "network", CATEGORY_UTILS = "utils";
    private static final int CODE_COLLAPSED_MAX_LINES = 3;

    private final GboardTopRowSwipeStrings entryStrings;

    public GboardTopRowExamplesFeature() { this(null); }
    public GboardTopRowExamplesFeature(Context context) { this.entryStrings = GboardTopRowSwipeStrings.from(context); }

    @Override public String getEntryTitle() { return entryStrings.javaScriptGuideExamplesTitle; }
    @Override public String getEntrySummary() { return entryStrings.javaScriptGuideExamplesSummary; }
    @Override public boolean isAvailable(Context c) {
        return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context c = host != null ? host.getContext() : null;
        GboardTopRowSwipeStrings st = GboardTopRowSwipeStrings.from(c);
        if (c == null) return GboardTopRowSwipeScreenBuilder.buildErrorScreen(st);
        List<JavaScriptExampleSnippet> all = GboardTopRowSwipeSlotActions.buildJavaScriptExamples(st);
        View view = GboardTopRowUi.buildInteractiveFilterView(c, st.examplesSearchHint, CATEGORY_ALL, buildCategoryTabs(all, st),
                (ctx, box, cnt, cat, q) -> {
                    List<JavaScriptExampleSnippet> vis = filterExamples(all, cat, q);
                    cnt.setText(st.examplesCountLabel(vis.size()));
                    renderExampleCards(ctx, host, box, vis, st, GboardInteractiveCardsUi.Palette.from(ctx));
                });
        return GboardTopRowUi.buildFullBleedScreen(st.javaScriptGuideExamplesDialogTitle, st.headerBadge,
                st.javaScriptGuideExamplesSummary, view);
    }

    static List<JavaScriptExampleSnippet> filterExamples(List<JavaScriptExampleSnippet> examples, String cat, String q) {
        if (examples == null || examples.isEmpty()) return Collections.emptyList();
        String effCat = cat != null ? cat : CATEGORY_ALL, lq = q != null ? q.trim().toLowerCase(Locale.ROOT) : "";
        List<JavaScriptExampleSnippet> out = new ArrayList<>();
        for (JavaScriptExampleSnippet ex : examples) {
            if ((CATEGORY_ALL.equals(effCat) || effCat.equals(ex.category)) && (lq.isEmpty() || matchesQuery(ex, lq))) out.add(ex);
        }
        return out;
    }

    private static boolean matchesQuery(JavaScriptExampleSnippet e, String q) {
        return e.title.toLowerCase(Locale.ROOT).contains(q) || e.summary.toLowerCase(Locale.ROOT).contains(q)
                || e.code.toLowerCase(Locale.ROOT).contains(q) || e.category.toLowerCase(Locale.ROOT).contains(q);
    }

    private static List<GboardInteractiveCardsUi.FilterTab> buildCategoryTabs(List<JavaScriptExampleSnippet> all, GboardTopRowSwipeStrings st) {
        int basics = 0, hostApis = 0, net = 0, utils = 0;
        for (JavaScriptExampleSnippet item : all) {
            if (CATEGORY_BASICS.equals(item.category)) basics++;
            else if (CATEGORY_HOST_APIS.equals(item.category)) hostApis++;
            else if (CATEGORY_NETWORK.equals(item.category)) net++;
            else if (CATEGORY_UTILS.equals(item.category)) utils++;
        }
        return Arrays.asList(
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_ALL, st.hostApiCatAll + " (" + all.size() + ")"),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_BASICS, st.examplesCatBasics + " (" + basics + ")"),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_HOST_APIS, st.examplesCatHostApis + " (" + hostApis + ")"),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_NETWORK, st.examplesCatNetwork + " (" + net + ")"),
                new GboardInteractiveCardsUi.FilterTab(CATEGORY_UTILS, st.examplesCatUtils + " (" + utils + ")"));
    }

    private static void renderExampleCards(Context c, GboardPatchesSettingsContract.FeatureHost host,
            LinearLayout container, List<JavaScriptExampleSnippet> examples, GboardTopRowSwipeStrings st, GboardInteractiveCardsUi.Palette pal) {
        container.removeAllViews();
        if (examples.isEmpty()) {
            container.addView(GboardInteractiveCardsUi.buildEmptyState(c, st.examplesNoMatches, pal),
                    GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (int i = 0; i < examples.size(); i++) {
            container.addView(buildExampleCard(c, host, examples.get(i), st, pal),
                    GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, i > 0 ? GboardTopRowUi.dp(c, 10) : 0));
        }
    }

    private static LinearLayout buildExampleCard(Context c, GboardPatchesSettingsContract.FeatureHost host,
            JavaScriptExampleSnippet ex, GboardTopRowSwipeStrings st, GboardInteractiveCardsUi.Palette pal) {
        LinearLayout card = GboardInteractiveCardsUi.buildCard(c, pal);
        GboardTopRowUi.addCardHeader(c, card, ex.title, Typeface.create("sans-serif-medium", Typeface.BOLD),
                15f, pal.primaryText, false, categoryLabel(ex.category, st), false, pal);
        if (!TextUtils.isEmpty(ex.summary)) {
            card.addView(GboardTopRowUi.textView(c, ex.summary, 13f, pal.secondaryText, null, 1.18f),
                    GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 6)));
        }
        TextView[] codeHolder = new TextView[1];
        card.addView(GboardInteractiveCardsUi.buildCodeBlock(c, ex.code, pal, codeHolder),
                GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 10)));

        TextView codeView = codeHolder[0];
        if (ex.codeLineCount() > CODE_COLLAPSED_MAX_LINES && codeView != null) {
            codeView.setMaxLines(CODE_COLLAPSED_MAX_LINES);
            TextView toggle = GboardTopRowUi.textView(c, st.javaScriptGuideExamplesExpandButton, 12.5f, pal.accent,
                    Typeface.create("sans-serif-medium", Typeface.NORMAL), 0f);
            toggle.setPadding(GboardTopRowUi.dp(c, 4), GboardTopRowUi.dp(c, 6), GboardTopRowUi.dp(c, 8), GboardTopRowUi.dp(c, 2));
            toggle.setBackground(GboardTopRowUi.ripplePill(Color.TRANSPARENT, Color.TRANSPARENT, 0, GboardTopRowUi.dp(c, 8), pal.ripple));
            toggle.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowExamplesFeature setOnClickListener", v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                boolean expanded = codeView.getMaxLines() > CODE_COLLAPSED_MAX_LINES;
                codeView.setMaxLines(expanded ? CODE_COLLAPSED_MAX_LINES : Integer.MAX_VALUE);
                toggle.setText(expanded ? st.javaScriptGuideExamplesExpandButton : st.javaScriptGuideExamplesCollapseButton);
            }));
            card.addView(toggle, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 4)));
        }

        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView copyPill = GboardInteractiveCardsUi.buildActionPill(c, st.javaScriptGuideExamplesCopyButton, false, pal);
        copyPill.setMinimumHeight(GboardTopRowUi.dp(c, 38));
        copyPill.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowExamplesFeature setOnClickListener", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            GboardInteractiveCardsUi.copyToClipboard(c, ex.title, ex.code,
                    String.format(st.javaScriptGuideExamplesCopiedFormat, ex.title), st.javaScriptGuideExamplesClipboardUnavailable);
        }));
        row.addView(copyPill, GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView applyPill = GboardInteractiveCardsUi.buildActionPill(c, st.javaScriptGuideExamplesApplyButton, true, pal);
        applyPill.setMinimumHeight(GboardTopRowUi.dp(c, 38));
        applyPill.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowExamplesFeature setOnClickListener", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (c instanceof Activity act) GboardTopRowSwipeSlotActions.showApplyExampleToSlotDialog(act, host, ex, st);
        }));
        LinearLayout.LayoutParams applyLp = GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        applyLp.setMarginStart(GboardTopRowUi.dp(c, 8));
        row.addView(applyPill, applyLp);
        card.addView(row, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, GboardTopRowUi.dp(c, 10)));
        return card;
    }

    private static String categoryLabel(String category, GboardTopRowSwipeStrings st) {
        if (CATEGORY_BASICS.equals(category)) return st.examplesCatBasics;
        if (CATEGORY_HOST_APIS.equals(category)) return st.examplesCatHostApis;
        if (CATEGORY_NETWORK.equals(category)) return st.examplesCatNetwork;
        if (CATEGORY_UTILS.equals(category)) return st.examplesCatUtils;
        return st.hostApiCatAll;
    }
}
