package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.util.Log;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class GboardFeatureGroup implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String headerSummary;
    private final String emptyTitle;
    private final String emptySummary;
    private final List<GboardPatchesSettingsContract.Feature> children;

    public GboardFeatureGroup(String entryTitle,
            String entrySummary,
            String headerBadge,
            String headerSummary,
            String emptyTitle,
            String emptySummary,
            List<GboardPatchesSettingsContract.Feature> children) {
        this.entryTitle = entryTitle;
        this.entrySummary = entrySummary;
        this.headerBadge = headerBadge;
        this.headerSummary = headerSummary;
        this.emptyTitle = emptyTitle;
        this.emptySummary = emptySummary;
        this.children = Collections.unmodifiableList(
                new ArrayList<GboardPatchesSettingsContract.Feature>(children));
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return !availableChildren(context).isEmpty();
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return children;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host == null ? null : host.getContext();
        List<GboardPatchesSettingsContract.Feature> visibleChildren =
                availableChildren(context);
        if (visibleChildren.isEmpty()) {
            List<GboardPatchesSettingsContract.StatusBlock> statusBlocks =
                    new ArrayList<GboardPatchesSettingsContract.StatusBlock>();
            statusBlocks.add(new GboardPatchesSettingsContract.StatusBlock(
                    emptyTitle,
                    emptySummary));
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle,
                    headerBadge,
                    entryTitle,
                    headerSummary,
                    statusBlocks,
                    Collections.emptyList());
        } else {
            List<GboardPatchesSettingsContract.Row> rows =
                    new ArrayList<GboardPatchesSettingsContract.Row>();
            for (GboardPatchesSettingsContract.Feature child : visibleChildren) {
                GboardPatchesSettingsContract.NavigationRow row =
                        new GboardPatchesSettingsContract.NavigationRow(
                                child.getEntryTitle(),
                                child.getEntrySummary(),
                                true,
                                () -> child.openRootEntry(host));
                GboardFeatureEntryState state = GboardFeatureEntryState.inspect(child, host);
                boolean highlighted = GboardNewSettingsHighlight.isFeatureHighlighted(
                        context, child);
                if (state.getMasterToggle() != null || highlighted) {
                    GboardPatchesSettingsContract.RowDecoration decoration =
                            new GboardPatchesSettingsContract.RowDecoration();
                    if (state.getMasterToggle() != null) {
                        decoration.entryToggle(state.getMasterToggle());
                        decoration.entryHasSubSettings(state.hasSubSettings());
                    }
                    if (highlighted) {
                        decoration.highlightDot(true);
                    }
                    row.setDecoration(decoration);
                }
                rows.add(row);
            }
            sortRowsAlphabetically(context, rows);
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle,
                    headerBadge,
                    entryTitle,
                    pageSummary(),
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(
                            null,
                            rows)));
        }
    }

    static void sortRowsAlphabetically(
            Context context, List<GboardPatchesSettingsContract.Row> rows) {
        if (rows == null || rows.size() < 2) {
            return;
        }
        final Collator collator = createCollator(context);
        Collections.sort(rows, (first, second) -> {
            String left = rowTitleKey(first);
            String right = rowTitleKey(second);
            if (collator != null) {
                int cmp = collator.compare(left, right);
                if (cmp != 0) {
                    return cmp;
                }
            }
            int ignoreCase = String.CASE_INSENSITIVE_ORDER.compare(left, right);
            return ignoreCase != 0 ? ignoreCase : left.compareTo(right);
        });
    }

    private static Collator createCollator(Context context) {
        Locale locale = resolveSortLocale(context);
        try {
            Collator collator = Collator.getInstance(locale);
            if (collator != null) {
                collator.setStrength(Collator.SECONDARY);
            }
            return collator;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Locale resolveSortLocale(Context context) {
        try {
            String tag = GboardSettingsText.languageTag(context);
            if (tag != null && !tag.isEmpty()) {
                return Locale.forLanguageTag(tag);
            }
        } catch (Throwable ignored) {
        }
        return Locale.getDefault();
    }

    private static String rowTitleKey(GboardPatchesSettingsContract.Row row) {
        if (row == null || row.getTitle() == null) {
            return "";
        }
        return row.getTitle().toString().trim();
    }

    private String pageSummary() {
        return headerSummary == null || headerSummary.isEmpty() ? entrySummary : headerSummary;
    }

    private List<GboardPatchesSettingsContract.Feature> availableChildren(Context context) {
        List<GboardPatchesSettingsContract.Feature> visible =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature child : children) {
            if (child == null) {
                continue;
            }
            try {
                if (child.isAvailable(context)) {
                    visible.add(child);
                }
            } catch (Throwable throwable) {
                Log.w(TAG, "Failed to evaluate grouped feature availability: "
                        + child.getClass().getName(), throwable);
            }
        }
        return visible;
    }
}
