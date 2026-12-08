package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GboardFeatureGroup implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    public static final class SubSection {
        final String title;
        final List<GboardPatchesSettingsContract.Feature> children;

        public SubSection(String title, List<GboardPatchesSettingsContract.Feature> children) {
            this.title = title;
            this.children = children == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(
                            new ArrayList<GboardPatchesSettingsContract.Feature>(children));
        }
    }

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String headerSummary;
    private final String emptyTitle;
    private final String emptySummary;
    private final List<GboardPatchesSettingsContract.Feature> children;
    private final List<SubSection> subSections;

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
        this.subSections = null;
    }

    private GboardFeatureGroup(String entryTitle,
            String entrySummary,
            String headerBadge,
            String headerSummary,
            String emptyTitle,
            String emptySummary,
            List<GboardPatchesSettingsContract.Feature> flattenedChildren,
            List<SubSection> subSections) {
        this.entryTitle = entryTitle;
        this.entrySummary = entrySummary;
        this.headerBadge = headerBadge;
        this.headerSummary = headerSummary;
        this.emptyTitle = emptyTitle;
        this.emptySummary = emptySummary;
        this.children = Collections.unmodifiableList(flattenedChildren);
        this.subSections = Collections.unmodifiableList(subSections);
    }

    public static GboardFeatureGroup withSubSections(String entryTitle,
            String entrySummary,
            String headerBadge,
            String headerSummary,
            String emptyTitle,
            String emptySummary,
            List<SubSection> subSections) {
        List<SubSection> safeSubSections = new ArrayList<SubSection>();
        List<GboardPatchesSettingsContract.Feature> flattened =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        if (subSections != null) {
            for (SubSection sub : subSections) {
                if (sub != null) {
                    safeSubSections.add(sub);
                    flattened.addAll(sub.children);
                }
            }
        }
        return new GboardFeatureGroup(
                entryTitle,
                entrySummary,
                headerBadge,
                headerSummary,
                emptyTitle,
                emptySummary,
                flattened,
                safeSubSections);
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
    public String getEntryBadge(Context context) {
        if (context == null) {
            return null;
        }
        int activeCount = 0;
        for (GboardPatchesSettingsContract.Feature child : availableChildren(context, children)) {
            try {
                if (Boolean.TRUE.equals(child.isEntryActive(context))) {
                    activeCount++;
                }
            } catch (Throwable ignored) {
                // Badge evaluation must never block rendering.
            }
        }
        return activeCount > 0 ? activeCount + " on" : null;
    }

    @Override
    public boolean isAvailable(Context context) {
        return !availableChildren(context, children).isEmpty();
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
                availableChildren(context, children);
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
        }
        if (subSections != null) {
            List<GboardPatchesSettingsContract.Section> builtSections =
                    new ArrayList<GboardPatchesSettingsContract.Section>();
            for (SubSection sub : subSections) {
                List<GboardPatchesSettingsContract.Feature> subVisible =
                        availableChildren(context, sub.children);
                if (subVisible.isEmpty()) {
                    continue;
                }
                builtSections.add(new GboardPatchesSettingsContract.Section(
                        sub.title,
                        buildChildRows(subVisible, host, context)));
            }
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle,
                    headerBadge,
                    entryTitle,
                    pageSummary(),
                    Collections.emptyList(),
                    builtSections);
        }
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                pageSummary(),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        null,
                        buildChildRows(visibleChildren, host, context))));
    }

    private List<GboardPatchesSettingsContract.Row> buildChildRows(
            List<GboardPatchesSettingsContract.Feature> visibleChildren,
            GboardPatchesSettingsContract.FeatureHost host,
            Context context) {
        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        for (GboardPatchesSettingsContract.Feature child : visibleChildren) {
            GboardFeatureEntryState state = GboardFeatureEntryState.inspect(child, host);
            String badge = null;
            if (state.getMasterToggle() == null && context != null) {
                try {
                    badge = child.getEntryBadge(context);
                } catch (Throwable ignored) {
                    badge = null;
                }
            }
            GboardPatchesSettingsContract.NavigationRow row =
                    new GboardPatchesSettingsContract.NavigationRow(
                            child.getEntryTitle(),
                            child.getEntrySummary(),
                            badge,
                            true,
                            () -> child.openRootEntry(host));
            if (state.getMasterToggle() != null) {
                row.setDecoration(new GboardPatchesSettingsContract.RowDecoration()
                        .entryToggle(state.getMasterToggle()));
            }
            rows.add(row);
        }
        return rows;
    }

    private String pageSummary() {
        return headerSummary == null || headerSummary.isEmpty() ? entrySummary : headerSummary;
    }

    private List<GboardPatchesSettingsContract.Feature> availableChildren(
            Context context, List<GboardPatchesSettingsContract.Feature> candidates) {
        List<GboardPatchesSettingsContract.Feature> visible =
                new ArrayList<GboardPatchesSettingsContract.Feature>();
        for (GboardPatchesSettingsContract.Feature child : candidates) {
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
