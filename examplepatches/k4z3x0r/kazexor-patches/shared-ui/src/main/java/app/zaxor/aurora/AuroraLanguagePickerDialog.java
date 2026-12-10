/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Futuristic searchable native-script Universal Language &amp; Region Center for Aurora X0R (§15.4–§15.6).
 *
 * <p>Implements:
 * <ul>
 *   <li>Permanently pinned 1-tap {@code Tiếng Việt} &amp; {@code English} primary controls at top
 *       (zero confirmation dialog, zero Apply/Save button, strict Patch-Settings-only isolation).</li>
 *   <li>{@code Follow System} automatic locale detection card with script-safe resolution.</li>
 *   <li>Collapsed-by-default {@code Browse All Languages} expandable selector displaying dynamic
 *       {@link AuroraGlobalStrings#DISTINCT_LANGUAGE_COUNT} and
 *       {@link AuroraGlobalStrings#REGIONAL_VARIANT_COUNT} from the bundled offline registry.</li>
 *   <li>Instant 100% offline multilingual search via {@link AuroraLocaleSearchEngine} supporting
 *       native/English/Vietnamese names, countries, ISO/BCP-47 codes, scripts, aliases, Vietnamese
 *       {@code đ/Đ} &amp; diacritic folding, and conservative typographical fuzzy matching.</li>
 * </ul>
 */
public final class AuroraLanguagePickerDialog {
    private static final int PAGE_SIZE = 60;
    private static final int FILTER_DISTINCT = 0;
    private static final int FILTER_ALL_OFFLINE = 1;
    private static final int FILTER_REGIONAL = 2;
    private static final int FILTER_RTL = 3;
    private static final int FILTER_FAVORITES = 4;
    private static final int FILTER_RECENT = 5;

    private AuroraLanguagePickerDialog() { }

    public interface OnLanguageSelected {
        void onSelected(String languageMode);
    }

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand,
            String currentMode, OnLanguageSelected listener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        AuroraLanguagePackManager.init(activity);
        final String initialMode = AuroraI18n.normalizeMode(
            currentMode != null ? currentMode : AuroraConfig.getLanguageMode(activity));
        final String uiLang = AuroraI18n.resolveEffective(initialMode);
        AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, uiLang);
        dialog.setContentView(host);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        // --- Header ---
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 10));

        AuroraGraphics.IconMedallionView globe = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.GLOBE, p.accent, p);
        int gSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(gSz, gSz);
        glp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(globe, glp);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        titleCol.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_BROWSE_ALL_DESC,
            AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT,
            AuroraGlobalStrings.REGIONAL_VARIANT_COUNT));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(p.textSecondary);
        sub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        sub.setMaxLines(2);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(sub);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        final OnLanguageSelected commitSelection = chosen -> {
            String norm = AuroraI18n.normalizeMode(chosen);
            AuroraConfig.setLanguageMode(activity, norm);
            AuroraI18n.syncActiveLanguageMode(norm);
            String targetLang = AuroraI18n.resolveEffective(norm);
            String label = AuroraI18n.displayLabel(norm);
            try {
                Toast.makeText(activity,
                    AuroraI18n.sf(targetLang, AuroraGlobalStrings.K_LANG_APPLIED_TOAST, label),
                    Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) { }
            dialog.dismiss();
            if (listener != null) listener.onSelected(norm);
        };

        // --- Mandatory Pinned 1-Tap Primary Languages: Tiếng Việt & English (§15.4) ---
        TextView primaryHeading = new TextView(activity);
        primaryHeading.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_QUICK_SWITCH));
        primaryHeading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        primaryHeading.setTypeface(Typeface.DEFAULT_BOLD);
        primaryHeading.setTextColor(p.textSecondary);
        primaryHeading.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.bottomMargin = AuroraMotion.dp(activity, 6);
        root.addView(primaryHeading, phLp);

        LinearLayout pinnedRow = new LinearLayout(activity);
        pinnedRow.setOrientation(LinearLayout.HORIZONTAL);
        pinnedRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.bottomMargin = AuroraMotion.dp(activity, 10);

        boolean viSel = AuroraI18n.LANG_VI.equals(uiLang) && !AuroraI18n.LANG_AUTO.equals(initialMode);
        boolean enSel = AuroraI18n.LANG_EN.equals(uiLang) && !AuroraI18n.LANG_AUTO.equals(initialMode);
        View viCard = buildPrimaryOneTapCard(activity, p, "Tiếng Việt", "Vietnamese • VI", viSel,
            v -> commitSelection.onSelected(AuroraI18n.LANG_VI));
        View enCard = buildPrimaryOneTapCard(activity, p, "English", "Tiếng Anh • EN", enSel,
            v -> commitSelection.onSelected(AuroraI18n.LANG_EN));
        LinearLayout.LayoutParams p1Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p1Lp.setMarginEnd(AuroraMotion.dp(activity, 8));
        pinnedRow.addView(viCard, p1Lp);
        pinnedRow.addView(enCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(pinnedRow, prLp);

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, AuroraMotion.dp(activity, 4), 0, AuroraMotion.dp(activity, 20));

        final Runnable[] renderList = new Runnable[1];
        final String[] queryHolder = { "" };
        final int[] filterHolder = { FILTER_DISTINCT };
        final int[] limitHolder = { PAGE_SIZE };
        // §15.5: Full language list is collapsed by default; 1 tap expands/collapses, search auto-expands.
        final boolean[] listExpanded = { false };

        // --- Instant Offline Search Bar (§15.6) ---
        LinearLayout searchBar = AuroraComponents.makeSearchBar(
            activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_SEARCH_HINT),
            "",
            new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    queryHolder[0] = s != null ? s.toString() : "";
                    limitHolder[0] = PAGE_SIZE;
                    if (!queryHolder[0].trim().isEmpty()) {
                        listExpanded[0] = true;
                    }
                    if (renderList[0] != null) renderList[0].run();
                }
                @Override public void afterTextChanged(Editable s) { }
            });
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(searchBar, sblp);

        // --- Filter Chips Bar (visible when Browse All Languages is expanded) ---
        final HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams cslp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cslp.bottomMargin = AuroraMotion.dp(activity, 6);
        root.addView(chipScroll, cslp);

        final String[] filterLabels = new String[] {
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_ALL) + " (" + AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + ")",
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_OFFLINE_BADGE) + " (" + AuroraGlobalStrings.LOCALE_COUNT + ")",
            "Regional (" + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT + ")",
            "RTL (" + AuroraGlobalStrings.RTL_LOCALE_COUNT + ")",
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_FILTER_FAVORITES),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_FILTER_RECENT),
        };

        final TextView[] filterChips = new TextView[filterLabels.length];
        final Runnable updateChipStates = () -> {
            for (int i = 0; i < filterChips.length; i++) {
                TextView chip = filterChips[i];
                if (chip == null) continue;
                boolean active = filterHolder[0] == i;
                chip.setSelected(active);
                chip.setTextColor(active ? AuroraTokens.pickOnAccent(p.chipSelectedBg) : p.textSecondary);
                chip.setBackground(AuroraGraphics.makePill(activity, p, active, true, 0));
            }
        };
        for (int i = 0; i < filterLabels.length; i++) {
            final int idx = i;
            boolean active = filterHolder[0] == idx;
            TextView chip = AuroraComponents.makeChip(activity, p, filterLabels[i], active, 0, v -> {
                filterHolder[0] = idx;
                limitHolder[0] = PAGE_SIZE;
                listExpanded[0] = true;
                updateChipStates.run();
                if (renderList[0] != null) renderList[0].run();
            });
            filterChips[i] = chip;
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd(AuroraMotion.dp(activity, 6));
            chipRow.addView(chip, clp);
        }

        final TextView liveCountBanner = new TextView(activity);
        liveCountBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        liveCountBanner.setTextColor(p.textSecondary);
        liveCountBanner.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        liveCountBanner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lclp.bottomMargin = AuroraMotion.dp(activity, 4);
        root.addView(liveCountBanner, lclp);

        renderList[0] = () -> {
            listContainer.removeAllViews();
            String rawQuery = queryHolder[0] != null ? queryHolder[0].trim() : "";
            String q = AuroraI18n.foldForSearch(rawQuery);
            boolean expanded = listExpanded[0] || !q.isEmpty();
            chipScroll.setVisibility(expanded ? View.VISIBLE : View.GONE);
            liveCountBanner.setVisibility(expanded ? View.VISIBLE : View.GONE);

            int gap = AuroraMotion.dp(activity, 8);
            String sysCode = AuroraI18n.resolveSystemLanguage();
            AuroraGlobalStrings.LocaleInfo sysInfo = AuroraGlobalStrings.findLocale(sysCode);
            Set<String> favs = AuroraConfig.getFavoriteLanguages(activity);
            List<String> recents = AuroraConfig.getRecentLanguages(activity);

            // Follow System Card
            boolean showAuto = q.isEmpty()
                || AuroraI18n.foldForSearch(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM)).contains(q)
                || "auto".contains(q) || "system".contains(q);
            if (showAuto) {
                boolean isAutoSel = AuroraI18n.LANG_AUTO.equals(initialMode);
                View autoRow = buildLocaleRow(
                    activity, p, uiLang,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM),
                    AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM_DESC,
                        AuroraI18n.bidiIsolate(sysInfo.nativeName) + " " + AuroraI18n.bidiIsolate("(" + sysInfo.code + ")")),
                    "AUTO", AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_OFFLINE_BADGE),
                    sysInfo.rtl, isAutoSel, false, null,
                    v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(autoRow, lp);
            }

            // Recent / Recommended quick strip when collapsed (only render header when non-primary recents exist)
            if (!expanded && !recents.isEmpty()) {
                List<AuroraGlobalStrings.LocaleInfo> extraRecents = new ArrayList<>();
                for (String recCode : recents) {
                    if (AuroraI18n.LANG_VI.equals(recCode) || AuroraI18n.LANG_EN.equals(recCode)) continue;
                    AuroraGlobalStrings.LocaleInfo info = AuroraGlobalStrings.findLocale(recCode);
                    if (info != null) {
                        extraRecents.add(info);
                        if (extraRecents.size() >= 4) break;
                    }
                }
                if (!extraRecents.isEmpty()) {
                    TextView recLbl = new TextView(activity);
                    recLbl.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_FILTER_RECENT));
                    recLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    recLbl.setTypeface(Typeface.DEFAULT_BOLD);
                    recLbl.setTextColor(p.textSecondary);
                    recLbl.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                    recLbl.setPadding(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 4));
                    listContainer.addView(recLbl);
                    for (AuroraGlobalStrings.LocaleInfo info : extraRecents) {
                        View row = buildLocaleRow(activity, p, uiLang, info.nativeName,
                            info.englishName + " • " + info.vietnameseName + " • " + info.region,
                            info.code.toUpperCase(Locale.ROOT), "100%", info.rtl,
                            info.code.equalsIgnoreCase(initialMode), favs.contains(info.code),
                            v -> AuroraConfig.toggleFavoriteLanguage(activity, info.code),
                            v -> commitSelection.onSelected(info.code));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.bottomMargin = gap;
                        listContainer.addView(row, lp);
                    }
                }
            }

            // Expand / Collapse "Browse All Languages" Toggle Card (§15.5)
            if (q.isEmpty()) {
                String toggleTitle = expanded
                    ? ("▾ " + AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_COLLAPSE_ALL))
                    : ("▸ " + AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_BROWSE_ALL));
                String toggleSub = AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_BROWSE_ALL_DESC,
                    AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT,
                    AuroraGlobalStrings.REGIONAL_VARIANT_COUNT);
                View toggleCard = buildLocaleRow(
                    activity, p, uiLang, toggleTitle, toggleSub,
                    AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + "+",
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_OFFLINE_BADGE),
                    false, expanded, false, null,
                    v -> {
                        listExpanded[0] = !listExpanded[0];
                        limitHolder[0] = PAGE_SIZE;
                        renderList[0].run();
                    });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(toggleCard, lp);
            }

            if (!expanded) {
                return;
            }

            // Instant Offline Search & Filter via AuroraLocaleSearchEngine (§15.6)
            List<AuroraGlobalStrings.LocaleInfo> candidates = AuroraLocaleSearchEngine.search(rawQuery);
            List<AuroraGlobalStrings.LocaleInfo> matched = new ArrayList<>();
            int filter = filterHolder[0];
            for (AuroraGlobalStrings.LocaleInfo info : candidates) {
                if (q.isEmpty()) {
                    if (filter == FILTER_DISTINCT && info.regionalVariant) continue;
                    if (filter == FILTER_REGIONAL && !info.regionalVariant) continue;
                    if (filter == FILTER_RTL && !info.rtl) continue;
                    if (filter == FILTER_FAVORITES && !favs.contains(info.code)) continue;
                    if (filter == FILTER_RECENT && !recents.contains(info.code)) continue;
                } else {
                    if (filter == FILTER_REGIONAL && !info.regionalVariant) continue;
                    if (filter == FILTER_RTL && !info.rtl) continue;
                    if (filter == FILTER_FAVORITES && !favs.contains(info.code)) continue;
                    if (filter == FILTER_RECENT && !recents.contains(info.code)) continue;
                }
                matched.add(info);
            }

            int totalMatched = matched.size();
            int toRender = Math.min(totalMatched, limitHolder[0]);
            liveCountBanner.setText(AuroraI18n.bidiIsolate(toRender + " / " + totalMatched)
                + " • " + filterLabels[filterHolder[0]]);

            for (int i = 0; i < toRender; i++) {
                final AuroraGlobalStrings.LocaleInfo info = matched.get(i);
                boolean selected = info.code.equalsIgnoreCase(initialMode);
                boolean isFav = favs.contains(info.code);

                String subtitle = info.englishName
                    + (info.vietnameseName.isEmpty() || info.vietnameseName.equals(info.englishName)
                        ? "" : (" • " + info.vietnameseName))
                    + " • " + info.region + " • " + info.script;
                String statusBadge = info.regionalVariant ? "REGIONAL" : "100%";

                View row = buildLocaleRow(
                    activity, p, uiLang,
                    info.nativeName,
                    subtitle,
                    info.code.toUpperCase(Locale.ROOT),
                    statusBadge,
                    info.rtl,
                    selected,
                    isFav,
                    v -> {
                        AuroraConfig.toggleFavoriteLanguage(activity, info.code);
                        if (filterHolder[0] == FILTER_FAVORITES) {
                            renderList[0].run();
                        }
                    },
                    v -> commitSelection.onSelected(info.code));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(row, lp);
            }

            if (totalMatched > toRender) {
                int remaining = totalMatched - toRender;
                TextView moreBtn = AuroraComponents.makeButton(activity, p,
                    AuroraI18n.bidiIsolate("+" + Math.min(PAGE_SIZE, remaining) + " / " + remaining), 0,
                    v -> {
                        limitHolder[0] += PAGE_SIZE;
                        renderList[0].run();
                    });
                listContainer.addView(moreBtn);
            }

            if (totalMatched == 0 && !showAuto) {
                TextView empty = new TextView(activity);
                empty.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_NO_RESULTS));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                empty.setTextColor(p.textSecondary);
                empty.setGravity(Gravity.CENTER);
                empty.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
                empty.setPadding(0, AuroraMotion.dp(activity, 32), 0, AuroraMotion.dp(activity, 32));
                listContainer.addView(empty);
            }
        };

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(listContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // --- Bottom Bar: Report Translation Issue + Restore System + Close ---
        boolean stackedFooter = activity.getResources().getConfiguration().fontScale >= 1.5f;
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(stackedFooter ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        footer.setPadding(0, AuroraMotion.dp(activity, 10), 0, AuroraMotion.dp(activity, 6));

        TextView reportBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CAT_TRANSLATION), 0,
            v -> {
                dialog.dismiss();
                AuroraSupportCenterDialog.show(activity, brand, 0, 0, uiLang,
                    "Locale=" + uiLang + ", System=" + AuroraI18n.resolveSystemLanguage(), null);
            });
        LinearLayout.LayoutParams repLp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (stackedFooter) repLp.bottomMargin = AuroraMotion.dp(activity, 6);
        else repLp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(reportBtn, repLp);

        TextView resetBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_RESET_SYSTEM), 1,
            v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
        LinearLayout.LayoutParams rlp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (stackedFooter) rlp.bottomMargin = AuroraMotion.dp(activity, 6);
        else rlp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(resetBtn, rlp);

        TextView closeFooterBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> dialog.dismiss());
        LinearLayout.LayoutParams cflp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.8f);
        footer.addView(closeFooterBtn, cflp);
        root.addView(footer);

        renderList[0].run();
        host.addView(root, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        return dialog;
    }

    private static View buildPrimaryOneTapCard(Activity activity, AuroraTokens.AuroraPalette p,
            String primaryTitle, String subTitle, boolean selected, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(AuroraMotion.dp(activity, 56));
        int hPad = AuroraMotion.dp(activity, 14);
        int vPad = AuroraMotion.dp(activity, 10);
        card.setPaddingRelative(hPad, vPad, hPad, vPad);
        card.setBackground(AuroraGraphics.makeGlassCard(
            activity, p, selected, true, selected ? p.accent : 0));
        card.setSelected(selected);
        card.setClickable(true);
        card.setFocusable(true);
        AuroraComponents.setButtonRole(card);

        TextView tv = new TextView(activity);
        tv.setText(selected ? ("✓ " + primaryTitle) : primaryTitle);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(selected ? p.accentInk : p.textPrimary);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(tv);

        TextView sub = new TextView(activity);
        sub.setText(subTitle);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        sub.setTextColor(p.textSecondary);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(sub);

        AuroraMotion.attachSpringPress(card, p);
        card.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return card;
    }

    private static View buildLocaleRow(Activity activity, AuroraTokens.AuroraPalette p,
            String uiLang,
            String primaryLabel, String secondaryLabel, String codeBadge, String statusBadge,
            boolean isRtl, boolean selected, boolean isFavorite,
            View.OnClickListener onFavClick, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AuroraMotion.dp(activity, 56));
        int hPad = AuroraMotion.dp(activity, 14);
        int vPad = AuroraMotion.dp(activity, 10);
        row.setPaddingRelative(hPad, vPad, hPad, vPad);
        row.setBackground(AuroraGraphics.makeGlassCard(
            activity, p, selected, true, selected ? p.accent : 0));
        row.setSelected(selected);
        row.setClickable(true);
        row.setFocusable(true);
        AuroraComponents.setButtonRole(row);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView primary = new TextView(activity);
        primary.setText(primaryLabel);
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        primary.setTypeface(Typeface.DEFAULT_BOLD);
        primary.setTextColor(selected ? p.accentInk : p.textPrimary);
        primary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        primary.setMaxLines(2);
        primary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(primary);

        TextView secondary = new TextView(activity);
        secondary.setText(secondaryLabel);
        secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        secondary.setTextColor(p.textSecondary);
        secondary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        secondary.setMaxLines(2);
        secondary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(secondary);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginEnd(AuroraMotion.dp(activity, 8));
        row.addView(textCol, tlp);

        if (isRtl) {
            TextView rtlBadge = makeSmallBadge(activity, p, "RTL", p.warning);
            LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rblp.setMarginEnd(AuroraMotion.dp(activity, 4));
            row.addView(rtlBadge, rblp);
        }

        if (statusBadge != null && !statusBadge.isEmpty()) {
            int stColor = "REGIONAL".equals(statusBadge) ? p.info : p.success;
            TextView stPill = makeSmallBadge(activity, p, statusBadge, stColor);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.setMarginEnd(AuroraMotion.dp(activity, 4));
            row.addView(stPill, slp);
        }

        TextView codePill = makeSmallBadge(activity, p, codeBadge, selected ? p.accent : p.info);
        row.addView(codePill);

        if (onFavClick != null) {
            final boolean[] favState = { isFavorite };
            final int starInk = AuroraTokens.ensureReadableInk(p.warning, p.cardBase, 4.6);
            TextView star = new TextView(activity);
            star.setText(isFavorite ? "★" : "☆");
            star.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            star.setGravity(Gravity.CENTER);
            star.setTextColor(isFavorite ? starInk : p.textSecondary);
            int sz48 = AuroraMotion.dp(activity, 48);
            star.setMinimumWidth(sz48);
            star.setMinimumHeight(sz48);
            star.setClickable(true);
            star.setFocusable(true);
            star.setSelected(isFavorite);
            star.setBackground(AuroraGraphics.makePill(activity, p, false, true, 0));
            AuroraComponents.setButtonRole(star);
            star.setContentDescription(AuroraI18n.s(uiLang,
                isFavorite ? AuroraGlobalStrings.K_REMOVE_FAVORITE : AuroraGlobalStrings.K_ADD_FAVORITE)
                + ": " + primaryLabel);
            star.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                favState[0] = !favState[0];
                star.setText(favState[0] ? "★" : "☆");
                star.setTextColor(favState[0] ? starInk : p.textSecondary);
                star.setSelected(favState[0]);
                star.setContentDescription(AuroraI18n.s(uiLang,
                    favState[0] ? AuroraGlobalStrings.K_REMOVE_FAVORITE : AuroraGlobalStrings.K_ADD_FAVORITE)
                    + ": " + primaryLabel);
                onFavClick.onClick(v);
            });
            LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(sz48, sz48);
            starLp.setMarginStart(AuroraMotion.dp(activity, 4));
            row.addView(star, starLp);
        }

        if (selected) {
            TextView check = new TextView(activity);
            check.setText("✓");
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setTextColor(p.accentInk);
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ckLp.setMarginStart(AuroraMotion.dp(activity, 6));
            row.addView(check, ckLp);
        }

        AuroraMotion.attachSpringPress(row, p);
        row.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return row;
    }

    private static TextView makeSmallBadge(Activity activity, AuroraTokens.AuroraPalette p,
            String text, int tint) {
        TextView badge = new TextView(activity);
        badge.setText(text);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        int badgeBgColor = AuroraTokens.blend(p.cardBase, tint, p.dark ? 0.16f : 0.10f);
        badge.setTextColor(AuroraTokens.ensureReadableInk(tint, badgeBgColor, 4.6));
        badge.setPadding(AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3),
            AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(AuroraTokens.withAlpha(tint, p.dark ? 42 : 26));
        gd.setCornerRadius(AuroraMotion.dp(activity, 8));
        badge.setBackground(gd);
        return badge;
    }
}
