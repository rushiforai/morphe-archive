package dev.jason.gboardpatches.extension.languagemodels;

import android.content.*;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import static dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi.*;
import static dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

/** Interactive reference screen for the 9 Gboard language model families and shared browser helpers. */
final class GboardLanguageModelAboutFeature implements Feature {
    static final String GROUP_ALL = "all", GROUP_SUGGESTIONS = "suggestions",
            GROUP_CORRECTION = "correction", GROUP_AUXILIARY = "auxiliary";
    private static final String[] GROUP_IDS = {GROUP_SUGGESTIONS, GROUP_CORRECTION, GROUP_AUXILIARY};
    private static final int[] GROUP_LABEL_IDS = {R.string.language_models_group_suggestions,
            R.string.language_models_group_correction, R.string.language_models_group_auxiliary};
    private static final int[][] CATALOG_RES = {
            {0, R.string.language_models_hmm_about_title, R.string.language_models_hmm_help, R.string.language_models_hmm_about},
            {0, R.string.language_models_delight_about_title, R.string.language_models_delight_help, R.string.language_models_delight_about},
            {0, R.string.language_models_nwp_about_title, R.string.language_models_nwp_help, R.string.language_models_nwp_about},
            {0, R.string.language_models_mozc_about_title, R.string.language_models_mozc_help, R.string.language_models_mozc_about},
            {1, R.string.language_models_key_correction_about_title, R.string.language_models_key_correction_help, R.string.language_models_key_correction_about},
            {1, R.string.language_models_mozc_spell_about_title, R.string.language_models_mozc_spell_help, R.string.language_models_mozc_spell_about},
            {1, R.string.language_models_grammar_about_title, R.string.language_models_grammar_help, R.string.language_models_grammar_about},
            {2, R.string.language_models_saft_about_title, R.string.language_models_saft_help, R.string.language_models_saft_about},
            {2, R.string.language_models_langid_about_title, R.string.language_models_langid_help, R.string.language_models_langid_about}};

    interface CardRenderer { void render(String filter, String query, int[] limit, TextView countLabel, LinearLayout container, Runnable rerender); }
    interface ViewBuilder { View create(Context viewCtx); }

    private final Context context;
    GboardLanguageModelAboutFeature(Context context) { this.context = context; }

    @Override public String getEntryTitle() { return GboardSettingsText.get(context, R.string.language_models_about); }
    @Override public String getEntrySummary() { return GboardSettingsText.get(context, R.string.language_models_about_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_LANGUAGE_MODELS);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        Context active = host != null && host.getContext() != null ? host.getContext() : context;
        List<ModelAboutEntry> all = buildCatalog(active);
        return buildCardScreen(this, active, vc -> buildCardBrowser(vc,
                GboardSettingsText.get(vc, R.string.language_models_about_search_hint), "", Arrays.asList(
                        new FilterTab(GROUP_ALL, GboardSettingsText.get(vc, R.string.gboard_patches_interactive_all) + " (9)"),
                        new FilterTab(GROUP_SUGGESTIONS, GboardSettingsText.get(vc, R.string.language_models_group_suggestions) + " (4)"),
                        new FilterTab(GROUP_CORRECTION, GboardSettingsText.get(vc, R.string.language_models_group_correction) + " (3)"),
                        new FilterTab(GROUP_AUXILIARY, GboardSettingsText.get(vc, R.string.language_models_group_auxiliary) + " (2)")),
                GROUP_ALL, (group, query, limit, count, box, rr) -> {
                    List<ModelAboutEntry> vis = filterCatalog(all, group, query);
                    count.setText(GboardSettingsText.format(vc, R.string.language_models_about_count, vis.size()));
                    renderCards(vc, box, vis, Palette.from(vc));
                }));
    }

    static List<ModelAboutEntry> buildCatalog(Context ctx) {
        String[] labels = new String[GROUP_LABEL_IDS.length];
        for (int i = 0; i < labels.length; i++) labels[i] = GboardSettingsText.get(ctx, GROUP_LABEL_IDS[i]);
        List<ModelAboutEntry> list = new ArrayList<>(CATALOG_RES.length);
        for (int[] r : CATALOG_RES) list.add(new ModelAboutEntry(GROUP_IDS[r[0]], labels[r[0]],
                GboardSettingsText.get(ctx, r[1]), GboardSettingsText.get(ctx, r[2]), GboardSettingsText.get(ctx, r[3])));
        return Collections.unmodifiableList(list);
    }

    static List<ModelAboutEntry> filterCatalog(List<ModelAboutEntry> entries, String groupId, String query) {
        if (entries == null || entries.isEmpty()) return Collections.emptyList();
        String norm = groupId != null ? groupId : GROUP_ALL, q = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<ModelAboutEntry> out = new ArrayList<>();
        for (ModelAboutEntry e : entries) if ((GROUP_ALL.equals(norm) || norm.equals(e.groupId)) && (q.isEmpty() || e.matches(q))) out.add(e);
        return out;
    }

    private static void renderCards(Context ctx, LinearLayout box, List<ModelAboutEntry> entries, Palette pal) {
        box.removeAllViews();
        if (entries.isEmpty()) { box.addView(buildEmptyState(ctx, GboardSettingsText.get(ctx, R.string.language_models_about_no_matches), pal), lp(ctx, 0, 0)); return; }
        for (int i = 0; i < entries.size(); i++) {
            ModelAboutEntry e = entries.get(i);
            LinearLayout card = buildCard(ctx, pal), hdr = new LinearLayout(ctx);
            hdr.setGravity(Gravity.CENTER_VERTICAL);
            hdr.addView(tv(ctx, e.title, 14.5f, pal.accent, Typeface.create("sans-serif-medium", Typeface.BOLD), false), flexLp());
            boolean corr = GROUP_CORRECTION.equals(e.groupId), aux = GROUP_AUXILIARY.equals(e.groupId);
            hdr.addView(buildBadge(ctx, e.groupLabel, corr ? pal.warningBg : aux ? pal.neutralBg : pal.accentContainer,
                    corr ? pal.warningText : aux ? pal.neutralText : pal.onAccentContainer, false), wrapLp(ctx, 8));
            card.addView(hdr, lp(ctx, 0, 0));
            if (!e.summary.isEmpty()) card.addView(tv(ctx, e.summary, 12.5f, pal.secondaryText, Typeface.create("sans-serif-medium", Typeface.NORMAL), false), lp(ctx, 5, 0));
            TextView det = tv(ctx, e.details, 13.5f, pal.primaryText, null, false);
            det.setLineSpacing(0f, 1.22f);
            card.addView(det, lp(ctx, 8, 0));
            box.addView(card, lp(ctx, i > 0 ? 10 : 0, 0));
        }
    }

    static Screen buildCardScreen(Feature f, Context activeCtx, ViewBuilder builder) {
        return new Screen(f.getEntryTitle(), "", f.getEntryTitle(), f.getEntrySummary(), Collections.emptyList(),
                Collections.singletonList(new Section(null, null, SectionStyle.FULL_BLEED, Collections.singletonList(
                        new CustomViewRow(vh -> builder.create(vh != null && vh.getContext() != null ? vh.getContext() : activeCtx))))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    static LinearLayout buildCardBrowser(Context ctx, String hint, String initQuery, List<FilterTab> tabs, String defTab, CardRenderer r) {
        Palette pal = Palette.from(ctx);
        LinearLayout root = new LinearLayout(ctx), chips = new LinearLayout(ctx), cards = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL); cards.setOrientation(LinearLayout.VERTICAL); chips.setGravity(Gravity.CENTER_VERTICAL);
        String[] sel = {defTab}, qry = {initQuery != null ? initQuery : ""};
        int[] limit = {DEFAULT_BATCH_SIZE};
        Runnable[] run = new Runnable[1];
        root.addView(buildSearchBar(ctx, hint, qry[0], pal, q -> {
            qry[0] = q; limit[0] = DEFAULT_BATCH_SIZE; if (run[0] != null) run[0].run();
        }), lp(ctx, 0, 0));
        HorizontalScrollView scroll = createChipScrollView(ctx);
        scroll.addView(chips, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, lp(ctx, 12, 0));
        TextView count = buildCountCaption(ctx, pal);
        LinearLayout.LayoutParams cp = lp(ctx, 10, 4);
        cp.bottomMargin = dp(ctx, 6);
        root.addView(count, cp);
        root.addView(cards, lp(ctx, 0, 0));
        (run[0] = () -> {
            populateFilterChips(ctx, scroll, chips, tabs, sel[0], pal, t -> { sel[0] = t; limit[0] = DEFAULT_BATCH_SIZE; run[0].run(); });
            r.render(sel[0], qry[0], limit, count, cards, run[0]);
        }).run();
        return root;
    }

    static TextView tv(Context ctx, CharSequence text, float sp, int color, Typeface tf, boolean sel) {
        TextView v = new TextView(ctx); v.setText(text); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); v.setTextColor(color);
        if (tf != null) v.setTypeface(tf); if (sel) v.setTextIsSelectable(true);
        return v;
    }

    static LinearLayout.LayoutParams flexLp() { return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f); }
    static LinearLayout.LayoutParams wrapLp(Context ctx, int startDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (startDp > 0) p.setMarginStart(dp(ctx, startDp));
        return p;
    }
    static LinearLayout.LayoutParams lp(Context ctx, int topDp, int startDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (topDp > 0) p.topMargin = dp(ctx, topDp); if (startDp > 0) p.setMarginStart(dp(ctx, startDp));
        return p;
    }

    static final class ModelAboutEntry {
        final String groupId, groupLabel, title, summary, details;
        ModelAboutEntry(String groupId, String groupLabel, String title, String summary, String details) {
            this.groupId = n(groupId); this.groupLabel = n(groupLabel); this.title = n(title); this.summary = n(summary); this.details = n(details);
        }
        private static String n(String v) { return v != null ? v : ""; }
        boolean matches(String q) {
            return title.toLowerCase(Locale.ROOT).contains(q) || summary.toLowerCase(Locale.ROOT).contains(q)
                    || details.toLowerCase(Locale.ROOT).contains(q) || groupLabel.toLowerCase(Locale.ROOT).contains(q);
        }
    }
}
