package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** Shared interactive diff viewer used by Backup Restore preview, Restore result, and Flag Store diff pages. */
public final class GboardInteractiveDiffView {
    public static final String CATEGORY_ALL = "all";
    public enum Tone { ADDED, CHANGED, REMOVED, ATTENTION, RESTORED }

    public static final class DiffItem {
        public final String key, categoryId, badgeLabel, oldLabel, oldValue, newLabel, newValue, note, copyText;
        public final Tone tone;
        private String lowerKey, lowerOldValue, lowerNewValue, lowerNote;

        public DiffItem(String key, String categoryId, String badgeLabel, Tone tone, String oldLabel,
                String oldValue, String newLabel, String newValue, String note, String copyText) {
            this.key = nonNull(key, ""); this.categoryId = nonNull(categoryId, CATEGORY_ALL);
            this.badgeLabel = nonNull(badgeLabel, ""); this.tone = tone != null ? tone : Tone.CHANGED;
            this.oldLabel = nonNull(oldLabel, ""); this.oldValue = oldValue; this.newLabel = nonNull(newLabel, ""); this.newValue = newValue;
            this.note = nonNull(note, ""); this.copyText = nonNull(copyText, this.key);
        }

        private static String nonNull(String s, String def) { return s != null ? s : def; }

        public boolean matches(String q) {
            if ((lowerKey != null ? lowerKey : (lowerKey = key.toLowerCase(Locale.ROOT))).contains(q)) return true;
            if (oldValue != null && (lowerOldValue != null ? lowerOldValue : (lowerOldValue = oldValue.toLowerCase(Locale.ROOT))).contains(q)) return true;
            if (newValue != null && (lowerNewValue != null ? lowerNewValue : (lowerNewValue = newValue.toLowerCase(Locale.ROOT))).contains(q)) return true;
            return !note.isEmpty() && (lowerNote != null ? lowerNote : (lowerNote = note.toLowerCase(Locale.ROOT))).contains(q);
        }
    }

    private static final int MAX_DISPLAY_VALUE_CHARS = 2048;
    private static volatile Typeface cachedSansSerifMedium;
    private static Typeface sansSerifMedium() { Typeface f = cachedSansSerifMedium; return f != null ? f : (cachedSansSerifMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL)); }
    private GboardInteractiveDiffView() { }

    public static GboardPatchesSettingsContract.Section diffSection(Context activeContext, List<DiffItem> items,
            List<GboardInteractiveCardsUi.FilterTab> tabs, String emptyMsg, String noMatchMsg) {
        return new GboardPatchesSettingsContract.Section(null, null, GboardPatchesSettingsContract.SectionStyle.FULL_BLEED,
                Collections.singletonList(new GboardPatchesSettingsContract.CustomViewRow(vh -> build(
                        vh != null && vh.getContext() != null ? vh.getContext() : activeContext, items, tabs, emptyMsg, noMatchMsg))));
    }

    public static void addCountTab(List<GboardInteractiveCardsUi.FilterTab> tabs, Context ctx, String categoryId, int labelRes, int count) {
        if (count > 0) tabs.add(new GboardInteractiveCardsUi.FilterTab(categoryId, GboardSettingsText.get(ctx, labelRes) + " (" + count + ")"));
    }

    public static List<DiffItem> filterItems(List<DiffItem> items, String categoryId, String query) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        String cat = categoryId != null ? categoryId : CATEGORY_ALL, needle = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<DiffItem> out = new ArrayList<>();
        for (DiffItem item : items) if ((CATEGORY_ALL.equals(cat) || cat.equals(item.categoryId)) && (needle.isEmpty() || item.matches(needle))) out.add(item);
        return out;
    }

    public static View build(Context context, List<DiffItem> allItems, List<GboardInteractiveCardsUi.FilterTab> filterTabs,
            String emptyListMessage, String noMatchMessage) {
        GboardInteractiveCardsUi.Palette palette = GboardInteractiveCardsUi.Palette.from(context);
        LinearLayout root = new LinearLayout(context); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(0, GboardInteractiveCardsUi.dp(context, 14), 0, 0);
        if (allItems == null || allItems.isEmpty()) { root.addView(GboardInteractiveCardsUi.buildEmptyState(context, emptyListMessage, palette), matchWrap()); return root; }
        final String[] selCat = { CATEGORY_ALL }, curQuery = { "" };
        final int[] limit = { GboardInteractiveCardsUi.DEFAULT_BATCH_SIZE };
        final Runnable[] render = new Runnable[1], renderChips = new Runnable[1];
        root.addView(GboardInteractiveCardsUi.buildSearchBar(context, GboardSettingsText.get(context, R.string.gboard_patches_diff_search_hint),
                "", palette, q -> { curQuery[0] = q; limit[0] = GboardInteractiveCardsUi.DEFAULT_BATCH_SIZE; if (render[0] != null) render[0].run(); }), matchWrap());
        HorizontalScrollView scroll = null; LinearLayout chipsRow = null;
        if (filterTabs != null && filterTabs.size() > 1) {
            scroll = GboardInteractiveCardsUi.createChipScrollView(context);
            chipsRow = new LinearLayout(context); chipsRow.setOrientation(LinearLayout.HORIZONTAL); chipsRow.setGravity(Gravity.CENTER_VERTICAL);
            scroll.addView(chipsRow, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addTopMargin(context, root, scroll, 12);
        }
        TextView countLabel = GboardInteractiveCardsUi.buildCountCaption(context, palette);
        LinearLayout.LayoutParams countLp = matchWrap();
        countLp.topMargin = GboardInteractiveCardsUi.dp(context, 10); countLp.bottomMargin = GboardInteractiveCardsUi.dp(context, 6); countLp.setMarginStart(GboardInteractiveCardsUi.dp(context, 4));
        root.addView(countLabel, countLp);
        LinearLayout cards = new LinearLayout(context); cards.setOrientation(LinearLayout.VERTICAL); root.addView(cards, matchWrap());
        final HorizontalScrollView finalScroll = scroll; final LinearLayout finalChips = chipsRow;
        final String copyLabel = GboardSettingsText.get(context, R.string.gboard_patches_interactive_copy);
        render[0] = () -> {
            List<DiffItem> visible = filterItems(allItems, selCat[0], curQuery[0]);
            countLabel.setText(GboardSettingsText.format(context, R.string.gboard_patches_diff_count, visible.size()));
            cards.removeAllViews();
            if (visible.isEmpty()) cards.addView(GboardInteractiveCardsUi.buildEmptyState(context, noMatchMessage, palette), matchWrap());
            else appendCardsBatch(context, cards, visible, 0, limit, copyLabel, palette);
        };
        renderChips[0] = () -> {
            if (finalChips != null && filterTabs != null) {
                GboardInteractiveCardsUi.populateFilterChips(context, finalScroll, finalChips, filterTabs, selCat[0], palette, tabId -> {
                    selCat[0] = tabId; limit[0] = GboardInteractiveCardsUi.DEFAULT_BATCH_SIZE; renderChips[0].run(); render[0].run();
                });
            }
        };
        renderChips[0].run(); render[0].run();
        return root;
    }

    private static void appendCardsBatch(Context context, LinearLayout container, List<DiffItem> items,
            int startIndex, int[] renderedLimit, String copyLabel, GboardInteractiveCardsUi.Palette palette) {
        int end = Math.min(items.size(), renderedLimit[0]);
        for (int i = startIndex; i < end; i++) addTopMargin(context, container, buildDiffCard(context, items.get(i), copyLabel, palette), i > 0 ? 8 : 0);
        int remaining = items.size() - end;
        if (remaining > 0) {
            final TextView[] pill = new TextView[1];
            pill[0] = GboardInteractiveCardsUi.buildShowMorePill(context,
                    GboardSettingsText.format(context, R.string.gboard_patches_interactive_show_more, remaining), palette, () -> {
                        if (pill[0] != null) container.removeView(pill[0]);
                        renderedLimit[0] += GboardInteractiveCardsUi.DEFAULT_BATCH_SIZE;
                        appendCardsBatch(context, container, items, end, renderedLimit, copyLabel, palette);
                    });
            addTopMargin(context, container, pill[0], 12);
        }
    }

    private static LinearLayout buildDiffCard(Context ctx, DiffItem item, String copyLabel, GboardInteractiveCardsUi.Palette palette) {
        LinearLayout card = GboardInteractiveCardsUi.buildCard(ctx, palette);
        LinearLayout headerRow = new LinearLayout(ctx); headerRow.setOrientation(LinearLayout.HORIZONTAL); headerRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView keyView = new TextView(ctx); keyView.setText(item.key); keyView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        keyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f); keyView.setTextColor(palette.primaryText); keyView.setTextIsSelectable(true);
        headerRow.addView(keyView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (!TextUtils.isEmpty(item.badgeLabel)) {
            int bg = switch (item.tone) { case ADDED, RESTORED -> palette.positiveBg; case CHANGED -> palette.warningBg; case REMOVED, ATTENTION -> palette.dangerBg; };
            int fg = switch (item.tone) { case ADDED, RESTORED -> palette.positiveText; case CHANGED -> palette.warningText; case REMOVED, ATTENTION -> palette.dangerText; };
            TextView badge = GboardInteractiveCardsUi.buildBadge(ctx, item.badgeLabel, bg, fg, false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(GboardInteractiveCardsUi.dp(ctx, 8)); headerRow.addView(badge, lp);
        }
        card.addView(headerRow, matchWrap());
        if (!TextUtils.isEmpty(item.note)) {
            TextView noteView = new TextView(ctx); noteView.setText(item.note);
            noteView.setTextColor(item.tone == Tone.ATTENTION ? palette.dangerText : palette.secondaryText);
            noteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f); noteView.setLineSpacing(0f, 1.16f);
            addTopMargin(ctx, card, noteView, 6);
        }
        boolean hasOld = item.oldValue != null, hasNew = item.newValue != null;
        if (hasOld || hasNew) {
            LinearLayout box = new LinearLayout(ctx); box.setOrientation(LinearLayout.VERTICAL);
            box.setBackground(GboardInteractiveCardsUi.roundedBox(palette.codeBackground, palette.stroke, GboardInteractiveCardsUi.dp(ctx, 1), GboardInteractiveCardsUi.dp(ctx, 10)));
            int px = GboardInteractiveCardsUi.dp(ctx, 12), py = GboardInteractiveCardsUi.dp(ctx, 8); box.setPadding(px, py, px, py);
            if (hasOld) box.addView(buildDiffLine(ctx, "\u2212 ", item.oldLabel, item.oldValue, item.tone == Tone.REMOVED ? palette.dangerText : palette.secondaryText, palette));
            if (hasNew) addTopMargin(ctx, box, buildDiffLine(ctx, "+ ", item.newLabel, item.newValue, item.tone == Tone.ADDED ? palette.positiveText : palette.accent, palette), hasOld ? 6 : 0);
            addTopMargin(ctx, card, box, 8);
        }
        LinearLayout footer = new LinearLayout(ctx); footer.setOrientation(LinearLayout.HORIZONTAL); footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        TextView copyPill = GboardInteractiveCardsUi.buildActionPill(ctx, copyLabel, false, palette);
        copyPill.setPadding(GboardInteractiveCardsUi.dp(ctx, 12), GboardInteractiveCardsUi.dp(ctx, 5), GboardInteractiveCardsUi.dp(ctx, 12), GboardInteractiveCardsUi.dp(ctx, 5));
        copyPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        copyPill.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            GboardInteractiveCardsUi.copyToClipboard(ctx, item.key, item.copyText, GboardSettingsText.format(ctx, R.string.gboard_patches_interactive_copied, item.key), null);
        });
        footer.addView(copyPill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addTopMargin(ctx, card, footer, 8);
        return card;
    }

    private static View buildDiffLine(Context ctx, String prefix, String label, String value, int prefixColor, GboardInteractiveCardsUi.Palette palette) {
        LinearLayout row = new LinearLayout(ctx); row.setOrientation(LinearLayout.VERTICAL);
        if (!TextUtils.isEmpty(label)) {
            TextView lbl = new TextView(ctx); lbl.setText(prefix + label); lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTypeface(sansSerifMedium()); lbl.setTextColor(prefixColor); row.addView(lbl);
        }
        String disp = value != null && value.length() > MAX_DISPLAY_VALUE_CHARS ? value.substring(0, MAX_DISPLAY_VALUE_CHARS) + "\u2026 (" + value.length() + " chars)" : value;
        TextView val = new TextView(ctx); val.setText(TextUtils.isEmpty(label) ? (prefix + disp) : disp);
        val.setTypeface(Typeface.MONOSPACE); val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); val.setTextColor(palette.codeText); val.setTextIsSelectable(true);
        row.addView(val);
        return row;
    }

    private static LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }

    private static void addTopMargin(Context ctx, LinearLayout parent, View child, int topDp) {
        LinearLayout.LayoutParams lp = matchWrap(); if (topDp > 0) lp.topMargin = GboardInteractiveCardsUi.dp(ctx, topDp); parent.addView(child, lp);
    }
}
