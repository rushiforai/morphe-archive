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
 * Futuristic searchable native-script Universal Language & Region Center for Aurora X0R.
 *
 * <p>Supports all verified embedded languages, regional/script variants via parent inheritance,
 * and the full 659+ CLDR/IANA global locale registry with windowed lazy rendering, filter chips
 * (All, Verified, Regional, RTL, Favorites, Recent, Global Catalog), script/region search,
 * completeness indicators, and direct translation-issue reporting.
 */
public final class AuroraLanguagePickerDialog {
    private static final int PAGE_SIZE = 80;
    private static final int FILTER_VERIFIED = 0;
    private static final int FILTER_ALL_GLOBAL = 1;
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
        sub.setText(AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_SUBTITLE,
            AuroraGlobalStrings.LOCALE_COUNT)
            + " • " + AuroraI18n.bidiIsolate(AuroraLocaleRegistry.TOTAL_DISCOVERED_LOCALES + " CLDR"));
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

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, AuroraMotion.dp(activity, 6), 0, AuroraMotion.dp(activity, 20));

        final Runnable[] renderList = new Runnable[1];
        final String[] queryHolder = { "" };
        final int[] filterHolder = { FILTER_VERIFIED };
        final int[] limitHolder = { PAGE_SIZE };

        // --- Live Search Bar ---
        LinearLayout searchBar = AuroraComponents.makeSearchBar(
            activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_SEARCH_HINT),
            "",
            new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    queryHolder[0] = s != null ? s.toString() : "";
                    limitHolder[0] = PAGE_SIZE;
                    if (renderList[0] != null) renderList[0].run();
                }
                @Override public void afterTextChanged(Editable s) { }
            });
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(searchBar, sblp);

        // --- Filter Chips Bar ---
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams cslp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cslp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(chipScroll, cslp);

        final String[] filterLabels = new String[] {
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_ACTIVE) + " (" + AuroraGlobalStrings.LOCALE_COUNT + ")",
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_ALL) + " (" + AuroraLocaleRegistry.TOTAL_DISCOVERED_LOCALES + ")",
            "Regional",
            "RTL",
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

        renderList[0] = () -> {
            listContainer.removeAllViews();
            String q = AuroraI18n.foldForSearch(queryHolder[0]);
            int gap = AuroraMotion.dp(activity, 8);
            String sysCode = AuroraI18n.resolveSystemLanguage();
            AuroraGlobalStrings.LocaleInfo sysInfo = AuroraGlobalStrings.findLocale(sysCode);
            Set<String> favs = AuroraConfig.getFavoriteLanguages(activity);
            List<String> recents = AuroraConfig.getRecentLanguages(activity);

            // Follow System Card
            boolean showAuto = (filterHolder[0] == FILTER_VERIFIED || filterHolder[0] == FILTER_ALL_GLOBAL)
                && (q.isEmpty()
                    || AuroraI18n.foldForSearch(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM)).contains(q)
                    || "auto".contains(q) || "system".contains(q));
            if (showAuto) {
                boolean isAutoSel = AuroraI18n.LANG_AUTO.equals(initialMode);
                View autoRow = buildLocaleRow(
                    activity, p, uiLang,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM),
                    AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM_DESC,
                        AuroraI18n.bidiIsolate(sysInfo.nativeName) + " " + AuroraI18n.bidiIsolate("(" + sysInfo.code + ")")),
                    "AUTO", "100%", sysInfo.rtl, isAutoSel, false, null,
                    v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(autoRow, lp);
            }

            List<AuroraLocaleRegistry.GlobalLocaleEntry> matched = new ArrayList<>();
            int filter = filterHolder[0];
            if (filter == FILTER_VERIFIED && q.isEmpty()) {
                for (AuroraGlobalStrings.LocaleInfo info : AuroraI18n.supportedLocales()) {
                    AuroraLocaleRegistry.GlobalLocaleEntry reg = AuroraLocaleRegistry.find(info.code);
                    matched.add(reg != null ? reg : new AuroraLocaleRegistry.GlobalLocaleEntry(
                        info.code, info.nativeName, info.englishName, "", "", info.region,
                        info.rtl, "en", "VERIFIED", 100));
                }
            } else {
                for (AuroraLocaleRegistry.GlobalLocaleEntry entry : AuroraLocaleRegistry.allLocales()) {
                    if (filter == FILTER_VERIFIED && !"VERIFIED".equals(entry.status)) continue;
                    if (filter == FILTER_REGIONAL && !"PARTIALLY_SUPPORTED".equals(entry.status)) continue;
                    if (filter == FILTER_RTL && !entry.rtl) continue;
                    if (filter == FILTER_FAVORITES && !favs.contains(entry.bcp47)) continue;
                    if (filter == FILTER_RECENT && !recents.contains(entry.bcp47)) continue;

                    if (!q.isEmpty()) {
                        String hay = AuroraI18n.foldForSearch(
                            entry.nativeName + " " + entry.englishName + " " + entry.bcp47
                                + " " + entry.regionName + " " + entry.script + " " + entry.scriptName);
                        if (!hay.contains(q)) continue;
                    }
                    matched.add(entry);
                }
            }

            int totalMatched = matched.size();
            int toRender = Math.min(totalMatched, limitHolder[0]);
            liveCountBanner.setText(AuroraI18n.bidiIsolate(toRender + " / " + totalMatched)
                + " • " + filterLabels[filterHolder[0]]);
            for (int i = 0; i < toRender; i++) {
                final AuroraLocaleRegistry.GlobalLocaleEntry entry = matched.get(i);
                final boolean selectable = "VERIFIED".equals(entry.status)
                    || "PARTIALLY_SUPPORTED".equals(entry.status)
                    || AuroraGlobalStrings.canonicalize(entry.parentLocale) != null;
                boolean selected = entry.bcp47.equalsIgnoreCase(initialMode);
                boolean isFav = favs.contains(entry.bcp47);

                String subtitle = entry.englishName + " • " + entry.regionName
                    + (entry.scriptName.isEmpty() ? "" : " • " + entry.scriptName);
                String statusBadge = entry.completenessPct > 0
                    ? entry.completenessPct + "%"
                    : ("PARTIALLY_SUPPORTED".equals(entry.status) ? "INHERITED" : "PENDING");

                View row = buildLocaleRow(
                    activity, p, uiLang,
                    entry.nativeName,
                    subtitle,
                    entry.bcp47.toUpperCase(Locale.ROOT),
                    statusBadge,
                    entry.rtl,
                    selected,
                    isFav,
                    v -> {
                        AuroraConfig.toggleFavoriteLanguage(activity, entry.bcp47);
                        if (filterHolder[0] == FILTER_FAVORITES) {
                            renderList[0].run();
                        }
                    },
                    v -> {
                        if (selectable) {
                            commitSelection.onSelected(entry.bcp47);
                        } else {
                            Toast.makeText(activity,
                                entry.englishName + " (" + entry.bcp47 + "): " + entry.status,
                                Toast.LENGTH_SHORT).show();
                        }
                    });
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
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (stackedFooter) repLp.bottomMargin = AuroraMotion.dp(activity, 6);
        else repLp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(reportBtn, repLp);

        TextView resetBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_RESET_SYSTEM), 1,
            v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
        LinearLayout.LayoutParams rlp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (stackedFooter) rlp.bottomMargin = AuroraMotion.dp(activity, 6);
        else rlp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(resetBtn, rlp);

        TextView closeFooterBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> dialog.dismiss());
        LinearLayout.LayoutParams cflp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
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
            int stColor = "PENDING".equals(statusBadge) ? p.textSecondary : p.success;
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
