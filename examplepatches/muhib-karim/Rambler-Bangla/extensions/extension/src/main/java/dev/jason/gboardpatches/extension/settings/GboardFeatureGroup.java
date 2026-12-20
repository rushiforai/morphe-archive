package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.util.Log;
import java.util.*;

public final class GboardFeatureGroup implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    public static final class SubSection {
        final String title; final List<GboardPatchesSettingsContract.Feature> children;
        public SubSection(String title, List<GboardPatchesSettingsContract.Feature> children) {
            this.title = title; this.children = children == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(children));
        }
    }

    private final String entryTitle, entrySummary, headerBadge, headerSummary, emptyTitle, emptySummary;
    private final List<GboardPatchesSettingsContract.Feature> children;
    private final List<SubSection> subSections;

    public GboardFeatureGroup(String et, String es, String hb, String hs, String emt, String ems, List<GboardPatchesSettingsContract.Feature> ch) {
        this(et, es, hb, hs, emt, ems, new ArrayList<>(ch), null);
    }

    private GboardFeatureGroup(String et, String es, String hb, String hs, String emt, String ems,
            List<GboardPatchesSettingsContract.Feature> flat, List<SubSection> subs) {
        entryTitle = et; entrySummary = es; headerBadge = hb; headerSummary = hs; emptyTitle = emt; emptySummary = ems;
        children = Collections.unmodifiableList(flat); subSections = subs == null ? null : Collections.unmodifiableList(subs);
    }

    public static GboardFeatureGroup withSubSections(String et, String es, String hb, String hs, String emt, String ems, List<SubSection> subs) {
        List<SubSection> safe = new ArrayList<>(); List<GboardPatchesSettingsContract.Feature> flat = new ArrayList<>();
        if (subs != null) for (SubSection sub : subs) if (sub != null) { safe.add(sub); flat.addAll(sub.children); }
        return new GboardFeatureGroup(et, es, hb, hs, emt, ems, flat, safe);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context c) { return !availableChildren(c, children).isEmpty(); }
    @Override public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return children; }

    @Override public String getEntryBadge(Context c) {
        if (c == null) return null; int active = 0;
        for (var f : availableChildren(c, children)) try { if (Boolean.TRUE.equals(f.isEntryActive(c))) active++; } catch (Throwable ignored) {}
        return active > 0 ? active + " on" : null;
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? null : host.getContext();
        var visible = availableChildren(ctx, children);
        if (visible.isEmpty()) return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, headerSummary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(emptyTitle, emptySummary)), Collections.emptyList());
        String summary = headerSummary == null || headerSummary.isEmpty() ? entrySummary : headerSummary;
        if (subSections != null) {
            List<GboardPatchesSettingsContract.Section> built = new ArrayList<>();
            for (SubSection sub : subSections) {
                var subVis = availableChildren(ctx, sub.children);
                if (!subVis.isEmpty()) built.add(new GboardPatchesSettingsContract.Section(sub.title, buildChildRows(subVis, host, ctx)));
            }
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, summary, Collections.emptyList(), built);
        }
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(null, buildChildRows(visible, host, ctx))));
    }

    private List<GboardPatchesSettingsContract.Row> buildChildRows(List<GboardPatchesSettingsContract.Feature> vis, GboardPatchesSettingsContract.FeatureHost host, Context ctx) {
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        for (var child : vis) {
            var state = GboardFeatureEntryState.inspect(child, host); String badge = null;
            if (state.getMasterToggle() == null && ctx != null) try { badge = child.getEntryBadge(ctx); } catch (Throwable ignored) {}
            var row = new GboardPatchesSettingsContract.NavigationRow(child.getEntryTitle(), child.getEntrySummary(), badge, true, () -> child.openRootEntry(host));
            if (state.getMasterToggle() != null) row.setDecoration(new GboardPatchesSettingsContract.RowDecoration().entryToggle(state.getMasterToggle()));
            rows.add(row);
        }
        return rows;
    }

    private List<GboardPatchesSettingsContract.Feature> availableChildren(Context ctx, List<GboardPatchesSettingsContract.Feature> cands) {
        List<GboardPatchesSettingsContract.Feature> vis = new ArrayList<>();
        for (var c : cands) {
            if (c == null) continue;
            try { if (c.isAvailable(ctx)) vis.add(c); }
            catch (Throwable t) { Log.w(TAG, "Failed to evaluate grouped feature availability: " + c.getClass().getName(), t); }
        }
        return vis;
    }
}
