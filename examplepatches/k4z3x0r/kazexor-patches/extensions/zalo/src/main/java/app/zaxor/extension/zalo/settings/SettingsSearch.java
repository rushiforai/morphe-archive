/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Dialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Accent-insensitive Vietnamese + English search engine, Aurora frosted pinned search pill,
 * and Smart Filter bar (All / Active / Inactive / ★ Favorites / ◷ Recent) for Zalo X0R Settings.
 */
public final class SettingsSearch {
    private SettingsSearch() { }

    private static final int SEARCH_HIDDEN_KEY = 0x7E4E5A11;
    private static final int SEARCH_KEYWORDS_KEY = 0x7E4E5A12;
    private static final int FEATURE_ID_KEY = 0x7E4E5A13;
    /** Shared view-tag key set by ZaxorSettingsPage when a category accordion is collapsed. */
    public static final int ACCORDION_COLLAPSED_KEY = 0x5A584143;

    /** Normalizes text for accent-insensitive Vietnamese, Turkish & English search (maps đ/Đ -> d, ı/İ -> i). */
    public static String normalize(String text) {
        String folded = app.zaxor.aurora.AuroraI18n.foldForSearch(text);
        if (folded.isEmpty()) return "";
        StringBuilder out = new StringBuilder(folded.length());
        boolean prevSpace = true;
        for (int i = 0; i < folded.length(); i++) {
            char c = folded.charAt(i);
            if (Character.isWhitespace(c)) {
                if (!prevSpace) {
                    out.append(' ');
                    prevSpace = true;
                }
            } else {
                out.append(c);
                prevSpace = false;
            }
        }
        int len = out.length();
        if (len > 0 && out.charAt(len - 1) == ' ') out.setLength(len - 1);
        return out.toString();
    }

    /** Returns true when every whitespace-delimited token in {@code query} occurs in {@code haystack}. */
    public static boolean matches(String haystack, String query) {
        String normQuery = normalize(query);
        if (normQuery.isEmpty()) return true;
        String normHaystack = normalize(haystack);
        if (normHaystack.isEmpty()) return false;
        int start = 0;
        int len = normQuery.length();
        while (start < len) {
            int space = normQuery.indexOf(' ', start);
            String token = space < 0 ? normQuery.substring(start) : normQuery.substring(start, space);
            if (!token.isEmpty() && !normHaystack.contains(token)) return false;
            if (space < 0) break;
            start = space + 1;
        }
        return true;
    }

    /** Clears the internal search-hidden marker when app logic explicitly sets a row's visibility. */
    public static void clearSearchHidden(View view) {
        if (view != null) {
            view.setTag(SEARCH_HIDDEN_KEY, null);
        }
    }

    /** Attaches extra bilingual search keywords to a settings row so both VI and EN queries find it. */
    public static void tagKeywords(View row, String keywords) {
        if (row != null && keywords != null && !keywords.isEmpty()) {
            row.setTag(SEARCH_KEYWORDS_KEY, keywords);
        }
    }

    /**
     * Pre-attaches deterministic feature IDs, Favorite star buttons, and Recent trackers on a
     * detached staging container BEFORE its children are added to the attached ScrollView list.
     * Eliminates layout/StaticLayout thrashing when SettingsSearch.attach() runs afterwards.
     */
    public static void preEnhanceDetached(LinearLayout staging, Context context, boolean darkMode,
            boolean vietnamese, Runnable[] onStarToggledRef) {
        if (staging == null || context == null) return;
        AuroraTokens.AuroraPalette p = ZaloUi.auroraPalette(context, darkMode);
        Set<String> initialFavs = AuroraConfig.getFavorites(context);
        String starLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(context, vietnamese);
        String addFavDesc = app.zaxor.aurora.AuroraI18n.s(starLang, app.zaxor.aurora.AuroraGlobalStrings.K_ADD_FAVORITE);
        String removeFavDesc = app.zaxor.aurora.AuroraI18n.s(starLang, app.zaxor.aurora.AuroraGlobalStrings.K_REMOVE_FAVORITE);
        int activeStarColor = AuroraTokens.ensureReadableInk(p.dark ? 0xFFFBBF24 : 0xFFB45309, p.cardBase, 4.5);
        int starSizePx = AuroraMotion.dp(context, 44);
        int starMarginPx = AuroraMotion.dp(context, 2);
        Runnable cb = () -> {
            if (onStarToggledRef != null && onStarToggledRef[0] != null) onStarToggledRef[0].run();
        };
        List<Section> sections = indexSections(staging, null);
        for (Section section : sections) {
            for (View item : section.items) {
                enhanceItemWithFavoriteAndRecent(context, p, item, initialFavs, addFavDesc, removeFavDesc,
                    activeStarColor, starSizePx, starMarginPx, cb);
            }
        }
    }

    /**
     * Installs an Aurora frosted search bar + Smart Filter chip strip (All / Active / Inactive /
     * Favorites / Recents) directly above {@code list}'s {@link ScrollView} inside {@link ZaloUi#page}.
     */
    public static void attach(Dialog page, LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        attach(page, list, context, darkMode, vietnamese, null);
    }

    /**
     * Overload accepting an optional {@code onMetricsChanged} callback fired whenever switch toggles
     * or favorites/recents change so the Aurora Hero dashboard stays live-synced with the filter strip.
     */
    public static void attach(Dialog page, LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            Runnable onMetricsChanged) {
        attach(page, list, context, darkMode, vietnamese, onMetricsChanged, null);
    }

    public static void attach(Dialog page, LinearLayout list, Context context, boolean darkMode, boolean vietnamese,
            Runnable onMetricsChanged, Runnable[] externalRefreshHook) {
        if (page == null || list == null || context == null) return;
        if (!(list.getParent() instanceof ScrollView)) return;
        ScrollView scroll = (ScrollView) list.getParent();
        if (!(scroll.getParent() instanceof LinearLayout)) return;
        LinearLayout screen = (LinearLayout) scroll.getParent();

        AuroraTokens.AuroraPalette p = ZaloUi.auroraPalette(context, darkMode);

        LinearLayout barWrap = new LinearLayout(context);
        barWrap.setOrientation(LinearLayout.VERTICAL);
        barWrap.setBackgroundColor(p.dark ? 0xFF000000 : 0xFFF2F2F7);
        barWrap.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6),
            ZaloUi.px(context, 12), ZaloUi.px(context, 6));

        final String[] selectedFilter = { AuroraHubChrome.FILTER_ALL };
        final String[] currentQuery = { "" };
        final Runnable[] refreshRef = new Runnable[1];
        final Runnable[] applyQueryRef = new Runnable[1];

        boolean turkish = !vietnamese && app.zaxor.extension.zalo.shared.ZaloEnv.isTurkish(context);
        View searchPill = AuroraComponents.makeSearchBar(context, p,
            vietnamese ? "Tìm 130+ cài đặt Zalo Aurora…"
                : (turkish ? "130+ Zalo Aurora ayarında ara…" : "Search 130+ Zalo Aurora settings…"),
            "",
            new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override
                public void afterTextChanged(Editable s) {
                    currentQuery[0] = normalize(s == null ? "" : s.toString());
                    if (applyQueryRef[0] != null) applyQueryRef[0].run();
                }
            });
        View rawSearchInput = searchPill.findViewWithTag("aurora-search-input");
        if (rawSearchInput != null) rawSearchInput.setContentDescription("Zaxor Settings Search");
        barWrap.addView(searchPill, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout chipHost = new FrameLayout(context);
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.topMargin = ZaloUi.px(context, 6);
        barWrap.addView(chipHost, chLp);

        View bottomLine = new View(context);
        bottomLine.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams blLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.75f)));
        blLp.topMargin = ZaloUi.px(context, 4);
        barWrap.addView(bottomLine, blLp);

        int scrollIndex = screen.indexOfChild(scroll);
        screen.addView(barWrap, scrollIndex, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView emptyView = ZaloUi.text(context,
            vietnamese ? "Không tìm thấy cài đặt phù hợp."
                : (turkish ? "Eşleşen ayar bulunamadı." : "No matching settings found."),
            darkMode);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        emptyView.setTextColor(p.textSecondary);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(ZaloUi.px(context, 24), ZaloUi.px(context, 40),
            ZaloUi.px(context, 24), ZaloUi.px(context, 40));
        emptyView.setVisibility(View.GONE);
        list.addView(emptyView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        List<Section> sections = indexSections(list, emptyView);
        List<View> prelude = indexPrelude(list, emptyView);

        // Attach deterministic feature IDs, 1-tap Favorite star button & Recent tracking on section rows.
        // Pre-resolve i18n, WCAG contrast, and favorites Set ONCE (eliminates 160+ repeated prefs/i18n scans).
        Set<String> initialFavs = AuroraConfig.getFavorites(context);
        String starLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(context, vietnamese);
        String addFavDesc = app.zaxor.aurora.AuroraI18n.s(starLang, app.zaxor.aurora.AuroraGlobalStrings.K_ADD_FAVORITE);
        String removeFavDesc = app.zaxor.aurora.AuroraI18n.s(starLang, app.zaxor.aurora.AuroraGlobalStrings.K_REMOVE_FAVORITE);
        int activeStarColor = AuroraTokens.ensureReadableInk(p.dark ? 0xFFFBBF24 : 0xFFB45309, p.cardBase, 4.5);
        int starSizePx = AuroraMotion.dp(context, 44);
        int starMarginPx = AuroraMotion.dp(context, 2);
        for (Section section : sections) {
            for (View item : section.items) {
                enhanceItemWithFavoriteAndRecent(context, p, item, initialFavs, addFavDesc, removeFavDesc,
                    activeStarColor, starSizePx, starMarginPx, () -> {
                        if (refreshRef[0] != null) refreshRef[0].run();
                    });
            }
        }

        applyQueryRef[0] = () -> {
            applyFilter(context, list, prelude, sections, emptyView, currentQuery[0], selectedFilter[0]);
            scroll.scrollTo(0, 0);
        };

        final boolean[] initialized = { false };
        refreshRef[0] = () -> {
            int totalRows = 0;
            int activeRows = 0;
            Set<String> favs = AuroraConfig.getFavorites(context);
            List<String> recents = AuroraConfig.getRecents(context);
            Set<String> recentSet = new HashSet<>(recents);
            int favMatches = 0;
            int recentMatches = 0;
            for (Section section : sections) {
                for (View item : section.items) {
                    int[] counts = countItemMetrics(item, favs, recentSet);
                    totalRows += counts[0];
                    activeRows += counts[1];
                    favMatches += counts[2];
                    recentMatches += counts[3];
                }
            }
            chipHost.removeAllViews();
            HorizontalScrollView strip = AuroraHubChrome.buildSmartFilterStrip(
                context, p, selectedFilter[0], totalRows, activeRows, favMatches, recentMatches,
                vietnamese, fid -> {
                    if (!fid.equals(selectedFilter[0])) {
                        selectedFilter[0] = fid;
                        refreshRef[0].run();
                        scroll.scrollTo(0, 0);
                    }
                });
            chipHost.addView(strip);
            boolean firstPass = !initialized[0];
            initialized[0] = true;
            if (!firstPass || !currentQuery[0].isEmpty() || !AuroraHubChrome.FILTER_ALL.equals(selectedFilter[0])) {
                applyFilter(context, list, prelude, sections, emptyView, currentQuery[0], selectedFilter[0]);
            }
            if (!firstPass && onMetricsChanged != null) onMetricsChanged.run();
        };

        if (externalRefreshHook != null && externalRefreshHook.length > 0) {
            externalRefreshHook[0] = refreshRef[0];
        }
        refreshRef[0].run();
    }

    private static void enhanceItemWithFavoriteAndRecent(Context ctx, AuroraTokens.AuroraPalette p,
            View item, Set<String> initialFavs, String addDesc, String removeDesc,
            int activeStarColor, int starSizePx, int starMarginPx, Runnable onStarToggled) {
        if (item == null) return;
        if (isLinkedContainer(item)) {
            ViewGroup vg = (ViewGroup) item;
            for (int i = 0; i < vg.getChildCount(); i++) {
                enhanceSingleRow(ctx, p, vg.getChildAt(i), initialFavs, addDesc, removeDesc,
                    activeStarColor, starSizePx, starMarginPx, onStarToggled);
            }
        } else {
            enhanceSingleRow(ctx, p, item, initialFavs, addDesc, removeDesc,
                activeStarColor, starSizePx, starMarginPx, onStarToggled);
        }
    }

    private static void enhanceSingleRow(Context ctx, AuroraTokens.AuroraPalette p,
            View row, Set<String> initialFavs, String addDesc, String removeDesc,
            int activeStarColor, int starSizePx, int starMarginPx, Runnable onStarToggled) {
        if (row == null || row.getTag(FEATURE_ID_KEY) != null) return;
        TextView titleView = ZaloUi.rowTitle(row);
        if (titleView == null) return;
        String fid = deriveFeatureId(titleView);
        if (fid == null) return;
        row.setTag(FEATURE_ID_KEY, fid);

        if (titleView.getParent() instanceof LinearLayout) {
            LinearLayout content = (LinearLayout) titleView.getParent();
            boolean isFav = initialFavs != null && initialFavs.contains(fid);
            View star = AuroraHubChrome.makeFavoriteStarButton(ctx, p, fid, isFav, addDesc, removeDesc,
                activeStarColor, onStarToggled);
            int childCount = content.getChildCount();
            View lastChild = childCount > 0 ? content.getChildAt(childCount - 1) : null;
            boolean hasTrailingControl = lastChild != null && lastChild != titleView
                && (lastChild instanceof CompoundButton || lastChild instanceof android.widget.ImageView);
            int insertIdx = hasTrailingControl ? (childCount - 1) : childCount;
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(starSizePx, starSizePx);
            slp.leftMargin = starMarginPx;
            content.addView(star, insertIdx, slp);

            // Track recents + live chip count refresh on content & switch touches (without consuming events).
            // Double-post so refresh runs strictly AFTER View.onTouchEvent(ACTION_UP)'s queued mPerformClick toggles the Switch.
            View.OnTouchListener recentTracker = (v, ev) -> {
                if (ev.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
                    AuroraConfig.recordRecent(ctx, fid);
                    if (onStarToggled != null) v.post(() -> v.post(onStarToggled));
                }
                return false;
            };
            content.setOnTouchListener(recentTracker);
            CompoundButton sw = findSwitch(content);
            if (sw != null) {
                sw.setOnTouchListener(recentTracker);
            }
        }
    }

    private static String deriveFeatureId(TextView titleView) {
        CharSequence cs = titleView.getText();
        if (cs == null) return null;
        String firstLine = cs.toString();
        int nl = firstLine.indexOf('\n');
        if (nl >= 0) firstLine = firstLine.substring(0, nl);
        String norm = normalize(firstLine);
        if (norm.isEmpty()) return null;
        StringBuilder slug = new StringBuilder("zalo_");
        for (int i = 0; i < norm.length() && slug.length() < 44; i++) {
            char c = norm.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) slug.append(c);
            else if (c == ' ') slug.append('_');
        }
        String id = slug.toString();
        return AuroraConfig.isValidFeatureId(id) ? id : null;
    }

    private static int[] countItemMetrics(View item, Set<String> favs, Set<String> recents) {
        int[] res = new int[4]; // total, active, fav, recent
        if (item == null || isNaturallyHidden(item)) return res;
        if (isLinkedContainer(item)) {
            ViewGroup vg = (ViewGroup) item;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (isNaturallyHidden(child)) continue;
                accumulateRow(child, favs, recents, res);
            }
            return res;
        }
        accumulateRow(item, favs, recents, res);
        return res;
    }

    private static void accumulateRow(View row, Set<String> favs, Set<String> recents, int[] res) {
        res[0]++;
        CompoundButton sw = findSwitch(row);
        if (sw != null && sw.isChecked()) res[1]++;
        Object fid = row.getTag(FEATURE_ID_KEY);
        if (fid instanceof String) {
            if (favs.contains(fid)) res[2]++;
            if (recents.contains(fid)) res[3]++;
        }
    }

    private static CompoundButton findSwitch(View view) {
        if (view instanceof CompoundButton) return (CompoundButton) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) view;
        for (int i = 0; i < vg.getChildCount(); i++) {
            CompoundButton found = findSwitch(vg.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    private static final class Section {
        final View spacer;
        final View heading;
        final List<View> items = new ArrayList<>();

        Section(View spacer, View heading) {
            this.spacer = spacer;
            this.heading = heading;
        }
    }

    private static List<View> indexPrelude(LinearLayout list, View emptyView) {
        List<View> prelude = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == emptyView) continue;
            if (ZaloUi.GROUP_SPACER_TAG.equals(child.getTag())
                    || ZaloUi.GROUP_HEADING_TAG.equals(child.getTag())) {
                break;
            }
            prelude.add(child);
        }
        return prelude;
    }

    private static List<Section> indexSections(LinearLayout list, View emptyView) {
        List<Section> sections = new ArrayList<>();
        Section current = null;
        View pendingSpacer = null;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == emptyView) continue;
            Object tag = child.getTag();
            if (ZaloUi.GROUP_SPACER_TAG.equals(tag)) {
                pendingSpacer = child;
                continue;
            }
            if (ZaloUi.GROUP_HEADING_TAG.equals(tag)) {
                current = new Section(pendingSpacer, child);
                pendingSpacer = null;
                sections.add(current);
                continue;
            }
            if (current != null) {
                current.items.add(child);
            }
        }
        return sections;
    }

    private static void applyFilter(Context ctx, LinearLayout list, List<View> prelude, List<Section> sections,
            TextView emptyView, String normalizedQuery, String filterMode) {
        boolean defaultFilter = AuroraHubChrome.FILTER_ALL.equals(filterMode);
        if (normalizedQuery.isEmpty() && defaultFilter) {
            for (View v : prelude) restoreIfSearchHidden(v);
            for (Section section : sections) {
                restoreIfSearchHidden(section.spacer);
                restoreIfSearchHidden(section.heading);
                for (View item : section.items) {
                    restoreTree(item);
                }
            }
            emptyView.setVisibility(View.GONE);
            ZaloUi.trimGroupDividers(list);
            return;
        }

        Set<String> favs = AuroraHubChrome.FILTER_FAVORITES.equals(filterMode)
            ? AuroraConfig.getFavorites(ctx) : null;
        Set<String> recents = AuroraHubChrome.FILTER_RECENTS.equals(filterMode)
            ? new HashSet<>(AuroraConfig.getRecents(ctx)) : null;

        for (View v : prelude) hideForSearch(v);
        int visibleSections = 0;
        for (Section section : sections) {
            String headingText = collectText(section.heading);
            boolean sectionMatched = false;
            for (View item : section.items) {
                if (filterItem(item, headingText, normalizedQuery, filterMode, favs, recents)) {
                    sectionMatched = true;
                }
            }
            if (sectionMatched) {
                restoreIfSearchHidden(section.spacer);
                restoreIfSearchHidden(section.heading);
                visibleSections++;
            } else {
                hideForSearch(section.spacer);
                hideForSearch(section.heading);
            }
        }
        emptyView.setVisibility(visibleSections == 0 ? View.VISIBLE : View.GONE);
        ZaloUi.trimGroupDividers(list);
    }

    private static boolean matchesSmartMode(View row, String filterMode, Set<String> favs, Set<String> recents) {
        if (AuroraHubChrome.FILTER_ALL.equals(filterMode)) return true;
        if (AuroraHubChrome.FILTER_ACTIVE.equals(filterMode)) {
            CompoundButton sw = findSwitch(row);
            return sw != null && sw.isChecked();
        }
        if (AuroraHubChrome.FILTER_INACTIVE.equals(filterMode)) {
            CompoundButton sw = findSwitch(row);
            return sw != null && !sw.isChecked();
        }
        Object fid = row.getTag(FEATURE_ID_KEY);
        if (!(fid instanceof String)) return false;
        if (AuroraHubChrome.FILTER_FAVORITES.equals(filterMode)) return favs != null && favs.contains(fid);
        if (AuroraHubChrome.FILTER_RECENTS.equals(filterMode)) return recents != null && recents.contains(fid);
        return true;
    }

    private static boolean filterItem(View item, String sectionHeading, String normalizedQuery,
            String filterMode, Set<String> favs, Set<String> recents) {
        if (item == null) return false;
        if (isNaturallyHidden(item)) return false;

        if (isLinkedContainer(item)) {
            ViewGroup group = (ViewGroup) item;
            int count = group.getChildCount();
            boolean anyMatched = false;
            boolean parentQueryMatched = false;
            if (count > 0 && !isNaturallyHidden(group.getChildAt(0))) {
                parentQueryMatched = !normalizedQuery.isEmpty()
                    && matches(sectionHeading + " " + collectText(group.getChildAt(0)), normalizedQuery);
            }
            for (int i = 0; i < count; i++) {
                View child = group.getChildAt(i);
                if (isNaturallyHidden(child)) continue;
                boolean queryOk = normalizedQuery.isEmpty()
                    || (i > 0 && parentQueryMatched)
                    || matches(sectionHeading + " " + collectText(child), normalizedQuery);
                boolean modeOk = matchesSmartMode(child, filterMode, favs, recents);
                if (queryOk && modeOk) {
                    revealForActiveFilter(child);
                    anyMatched = true;
                } else {
                    hideForSearch(child);
                }
            }
            if (anyMatched) {
                revealForActiveFilter(item);
            } else {
                hideForSearch(item);
            }
            return anyMatched;
        }

        boolean queryOk = normalizedQuery.isEmpty() || matches(sectionHeading + " " + collectText(item), normalizedQuery);
        boolean modeOk = matchesSmartMode(item, filterMode, favs, recents);
        if (queryOk && modeOk) {
            revealForActiveFilter(item);
            return true;
        }
        hideForSearch(item);
        return false;
    }

    private static boolean isLinkedContainer(View view) {
        if (!(view instanceof LinearLayout)) return false;
        return "LinkedRows".equals(view.getClass().getSimpleName());
    }

    private static boolean isAccordionCollapsed(View view) {
        return view != null && Boolean.TRUE.equals(view.getTag(ACCORDION_COLLAPSED_KEY));
    }

    private static boolean isNaturallyHidden(View view) {
        return view.getVisibility() == View.GONE
            && !Boolean.TRUE.equals(view.getTag(SEARCH_HIDDEN_KEY))
            && !isAccordionCollapsed(view);
    }

    /**
     * True iff {@code view} is visible OR only temporarily hidden by an active search/smart-filter query
     * or a collapsed category accordion (i.e. NOT a naturally-hidden {@code View.GONE} sub-container
     * of an inactive parent toggle).
     */
    public static boolean isNaturallyVisible(View view) {
        if (view == null) return false;
        return view.getVisibility() == View.VISIBLE
            || Boolean.TRUE.equals(view.getTag(SEARCH_HIDDEN_KEY))
            || isAccordionCollapsed(view);
    }

    private static void hideForSearch(View view) {
        if (view == null) return;
        if (view.getVisibility() != View.GONE) {
            view.setTag(SEARCH_HIDDEN_KEY, Boolean.TRUE);
            view.setVisibility(View.GONE);
        }
    }

    /** Reveals a matching row during an active search or smart-filter chip selection (even if accordion-collapsed). */
    private static void revealForActiveFilter(View view) {
        if (view == null) return;
        view.setTag(SEARCH_HIDDEN_KEY, null);
        if (view.getVisibility() != View.VISIBLE) {
            view.setVisibility(View.VISIBLE);
        }
    }

    /** Restores a view when clearing search/smart-filter back to All, preserving its accordion collapsed state. */
    private static void restoreIfSearchHidden(View view) {
        if (view == null) return;
        if (Boolean.TRUE.equals(view.getTag(SEARCH_HIDDEN_KEY))) {
            view.setTag(SEARCH_HIDDEN_KEY, null);
            view.setVisibility(isAccordionCollapsed(view) ? View.GONE : View.VISIBLE);
        } else if (isAccordionCollapsed(view) && view.getVisibility() == View.VISIBLE) {
            view.setVisibility(View.GONE);
        }
    }

    private static void restoreTree(View item) {
        if (item == null) return;
        restoreIfSearchHidden(item);
        if (isLinkedContainer(item)) {
            ViewGroup group = (ViewGroup) item;
            for (int i = 0; i < group.getChildCount(); i++) {
                restoreIfSearchHidden(group.getChildAt(i));
            }
        }
    }

    private static String collectText(View view) {
        if (view == null) return "";
        StringBuilder sb = new StringBuilder();
        appendText(view, sb);
        return sb.toString();
    }

    private static void appendText(View view, StringBuilder sb) {
        if (view == null) return;
        Object kw = view.getTag(SEARCH_KEYWORDS_KEY);
        if (kw instanceof String && !((String) kw).isEmpty()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append((String) kw);
        }
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(text);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                appendText(group.getChildAt(i), sb);
            }
        }
    }
}
