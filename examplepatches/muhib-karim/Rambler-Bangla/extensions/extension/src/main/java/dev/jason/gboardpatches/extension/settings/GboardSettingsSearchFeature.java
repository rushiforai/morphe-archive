package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.search.GboardSettingsSearchEngine;

final class GboardSettingsSearchFeature implements GboardPatchesSettingsContract.Feature {
    static final int RESULT_LIMIT = 50;
    private final GboardPatchesSettingsActivity activity;
    private volatile String query = "";
    private GboardSettingsSearchEngine engine;

    GboardSettingsSearchFeature(GboardPatchesSettingsActivity activity) { this.activity = activity; }
    String getQuery() { return query; }
    void setQuery(String query) { this.query = query == null ? "" : query; }
    synchronized void resetEngine() { engine = null; }
    @Override public String getEntryTitle() { return GboardSettingsText.get(activity, R.string.gboard_patches_search_title); }
    @Override public String getEntrySummary() { return ""; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext(); String title = getEntryTitle();
        if (query.trim().isEmpty()) return new GboardPatchesSettingsContract.Screen(title, "", title, "",
                Collections.emptyList(), Collections.singletonList(new GboardPatchesSettingsContract.Section(null,
                        GboardSettingsText.get(ctx, R.string.gboard_patches_search_empty_summary),
                        GboardPatchesSettingsContract.SectionStyle.DEFAULT, Collections.emptyList())));
        List<GboardSettingsSearchEngine.Result> results = engine().search(query, RESULT_LIMIT);
        if (results.isEmpty()) return new GboardPatchesSettingsContract.Screen(title, "", title, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        GboardSettingsText.get(ctx, R.string.gboard_patches_search_no_results_title),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_search_no_results_summary))),
                Collections.emptyList());
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>(results.size());
        for (var r : results) {
            String sum = summary(ctx, r);
            ResultRow row = new ResultRow(r.getTitle(), sum, () -> activity.openSearchResult(r),
                    String.join(">", r.getEntry().getPath()) + '#' + r.getEntry().getTitleRes() + '#' + (sum == null ? "" : sum));
            var root = r.getFeaturePath().get(0);
            if (root.getEntryIcon() != GboardPatchesIcons.NONE) row.setDecoration(new GboardPatchesSettingsContract.RowDecoration().leadingIcon(root.getEntryIcon(), root.getEntryTone()));
            rows.add(row);
        }
        return new GboardPatchesSettingsContract.Screen(title, "", title, "", Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(GboardSettingsText.quantity(ctx, R.plurals.gboard_patches_search_results, results.size()), rows)));
    }

    static final class ResultRow extends GboardPatchesSettingsContract.NavigationRow {
        private final String key;
        ResultRow(CharSequence t, String s, Runnable act, String k) { super(t, s, true, act); key = k; }
        String getKey() { return key; }
    }

    private synchronized GboardSettingsSearchEngine engine() {
        if (engine == null) engine = GboardSettingsSearchEngine.create(activity, activity.searchRoots());
        return engine;
    }
    private static String summary(Context c, GboardSettingsSearchEngine.Result r) {
        StringBuilder sb = new StringBuilder(r.getBreadcrumb());
        if (r.getEnglishMatch() != null) { if (sb.length() > 0) sb.append('\n'); sb.append(GboardSettingsText.format(c, R.string.gboard_patches_search_english_match, r.getEnglishMatch())); }
        return sb.length() == 0 ? null : sb.toString();
    }
}
