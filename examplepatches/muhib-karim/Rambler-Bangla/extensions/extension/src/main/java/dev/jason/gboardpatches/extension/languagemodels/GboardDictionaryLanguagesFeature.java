package dev.jason.gboardpatches.extension.languagemodels;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;
import org.json.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.languagemodels.GboardLanguageModelAboutFeature.*;
import static dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi.*;

/** Interactive dictionary language catalog with live search, filter chips, and comparison cards. */
final class GboardDictionaryLanguagesFeature implements GboardPatchesSettingsContract.Feature {
    static final String FILTER_ALL = "all", FILTER_PIXEL_NEWER = "pixel_newer", FILTER_SAME = "same";
    private final Context context;
    private final String initialQuery;

    GboardDictionaryLanguagesFeature(Context context, String query) {
        this.context = context;
        this.initialQuery = query != null ? query : "";
    }

    @Override public String getEntryTitle() { return GboardSettingsText.get(context, R.string.language_models_dictionary_languages); }
    @Override public String getEntrySummary() { return GboardSettingsText.get(context, R.string.language_models_dictionary_languages_help); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context active = host != null && host.getContext() != null ? host.getContext() : context;
        List<DictionaryEntry> all = loadEntries(active);
        return buildCardScreen(this, active, vc -> {
            Palette pal = Palette.from(vc);
            if (all == null) {
                LinearLayout root = new LinearLayout(vc); root.setOrientation(LinearLayout.VERTICAL);
                root.addView(buildEmptyState(vc, GboardSettingsText.get(vc, R.string.language_models_unavailable), pal), lp(vc, 0, 0));
                return root;
            }
            int newer = 0;
            for (DictionaryEntry e : all) if (e.pixelNewer) newer++;
            String apk = GboardSettingsText.get(vc, R.string.language_models_apk),
                    nb = GboardSettingsText.get(vc, R.string.language_models_dict_filter_pixel_newer);
            List<FilterTab> tabs = Arrays.asList(
                    new FilterTab(FILTER_ALL, GboardSettingsText.get(vc, R.string.gboard_patches_interactive_all) + " (" + all.size() + ")"),
                    new FilterTab(FILTER_PIXEL_NEWER, nb + " (" + newer + ")"),
                    new FilterTab(FILTER_SAME, GboardSettingsText.get(vc, R.string.language_models_dict_filter_same) + " (" + (all.size() - newer) + ")"));
            return buildCardBrowser(vc, GboardSettingsText.get(vc, R.string.language_models_search_hint), initialQuery, tabs, FILTER_ALL,
                    (filter, query, limit, count, box, rr) -> {
                        List<DictionaryEntry> vis = filterEntries(all, filter, query);
                        count.setText(GboardSettingsText.format(vc, R.string.language_models_results_count, vis.size()));
                        renderCards(vc, box, vis, limit, apk, nb, pal, rr);
                    });
        });
    }

    static List<DictionaryEntry> loadEntries(Context ctx) {
        if (ctx == null) return Collections.emptyList();
        try {
            JSONArray list = GboardLanguageModelContentVersions.dictionaries(ctx);
            Locale ui = ctx.getResources() != null && ctx.getResources().getConfiguration() != null
                    && !ctx.getResources().getConfiguration().getLocales().isEmpty()
                    ? ctx.getResources().getConfiguration().getLocales().get(0) : Locale.getDefault();
            List<DictionaryEntry> out = new ArrayList<>(list.length());
            for (int i = 0; i < list.length(); i++) {
                JSONObject it = list.getJSONObject(i);
                String tag = it.getString("locale");
                Locale lang = Locale.forLanguageTag(tag);
                long apk = it.optLong("apk", -1L), px = it.optLong("pixel", -1L);
                out.add(new DictionaryEntry(tag, lang.getDisplayName(ui), lang.getDisplayName(Locale.ENGLISH),
                        apk >= 0 ? Long.toString(apk) : String.valueOf(it.opt("apk")),
                        px >= 0 ? Long.toString(px) : String.valueOf(it.opt("pixel")), px > apk));
            }
            return Collections.unmodifiableList(out);
        } catch (Exception unavailable) { return null; }
    }

    static List<DictionaryEntry> filterEntries(List<DictionaryEntry> entries, String filter, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        String f = filter != null ? filter : FILTER_ALL, q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<DictionaryEntry> out = new ArrayList<>();
        for (DictionaryEntry e : entries) {
            if ((FILTER_PIXEL_NEWER.equals(f) && !e.pixelNewer) || (FILTER_SAME.equals(f) && e.pixelNewer)) continue;
            if (q.isEmpty() || e.matches(q)) out.add(e);
        }
        return out;
    }

    private static void renderCards(Context ctx, LinearLayout box, List<DictionaryEntry> entries, int[] limit,
            String apk, String nb, Palette pal, Runnable onMore) {
        box.removeAllViews();
        if (entries.isEmpty()) { box.addView(buildEmptyState(ctx, GboardSettingsText.get(ctx, R.string.language_models_refine_search), pal), lp(ctx, 0, 0)); return; }
        int count = Math.min(entries.size(), limit[0]);
        for (int i = 0; i < count; i++) box.addView(buildCard(ctx, entries.get(i), apk, nb, pal), lp(ctx, i > 0 ? 8 : 0, 0));
        int rem = entries.size() - count;
        if (rem > 0) box.addView(buildShowMorePill(ctx, GboardSettingsText.format(ctx, R.string.gboard_patches_interactive_show_more, rem), pal, () -> {
            limit[0] += DEFAULT_BATCH_SIZE; if (onMore != null) onMore.run();
        }), lp(ctx, 12, 0));
    }

    private static LinearLayout buildCard(Context ctx, DictionaryEntry e, String apk, String nb, Palette pal) {
        LinearLayout card = GboardInteractiveCardsUi.buildCard(ctx, pal), hdr = new LinearLayout(ctx), box = new LinearLayout(ctx);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.addView(tv(ctx, e.displayName, 14.5f, pal.primaryText, Typeface.create("sans-serif-medium", Typeface.BOLD), false), flexLp());
        hdr.addView(buildBadge(ctx, e.localeTag, pal.neutralBg, pal.neutralText, true), wrapLp(ctx, 8));
        if (e.pixelNewer) hdr.addView(buildBadge(ctx, nb, pal.positiveBg, pal.positiveText, false), wrapLp(ctx, 6));
        card.addView(hdr, lp(ctx, 0, 0));
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(roundedBox(pal.codeBackground, pal.stroke, dp(ctx, 1), dp(ctx, 10)));
        int px = dp(ctx, 12), py = dp(ctx, 8);
        box.setPadding(px, py, px, py);
        box.addView(col(ctx, apk, e.apkVersion, false, pal), flexLp());
        box.addView(col(ctx, "Pixel", e.pixelVersion, e.pixelNewer, pal), flexLp());
        card.addView(box, lp(ctx, 8, 0));
        return card;
    }

    private static LinearLayout col(Context ctx, String label, String ver, boolean hi, Palette pal) {
        LinearLayout c = new LinearLayout(ctx); c.setOrientation(LinearLayout.VERTICAL);
        c.addView(tv(ctx, label, 11f, pal.secondaryText, null, false));
        c.addView(tv(ctx, ver, 12.5f, hi ? pal.positiveText : pal.codeText, Typeface.create(Typeface.MONOSPACE, hi ? Typeface.BOLD : Typeface.NORMAL), true));
        return c;
    }

    static final class DictionaryEntry {
        final String localeTag, displayName, englishName, apkVersion, pixelVersion;
        final boolean pixelNewer;
        DictionaryEntry(String localeTag, String displayName, String englishName, String apkVersion, String pixelVersion, boolean pixelNewer) {
            this.localeTag = n(localeTag); this.displayName = n(displayName); this.englishName = n(englishName);
            this.apkVersion = n(apkVersion); this.pixelVersion = n(pixelVersion); this.pixelNewer = pixelNewer;
        }
        private static String n(String v) { return v != null ? v : ""; }
        boolean matches(String q) {
            return localeTag.toLowerCase(Locale.ROOT).contains(q) || displayName.toLowerCase(Locale.ROOT).contains(q)
                    || englishName.toLowerCase(Locale.ROOT).contains(q);
        }
    }
}
