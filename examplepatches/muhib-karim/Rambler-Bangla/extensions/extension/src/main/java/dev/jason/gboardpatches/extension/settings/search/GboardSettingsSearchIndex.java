package dev.jason.gboardpatches.extension.settings.search;

import android.content.Context;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardSettingsSearchIndex {
    private static final String TAG = "GboardPatches";
    private static final char OCCURRENCE_SEPARATOR = '@';
    private GboardSettingsSearchIndex() { }

    public static final class Entry {
        private final String[] path; private final int titleRes, summaryRes; private final boolean page;
        Entry(String[] path, int titleRes, int summaryRes, boolean page) { this.path = path; this.titleRes = titleRes; this.summaryRes = summaryRes; this.page = page; }
        public String[] getPath() { return path.clone(); }
        public int getTitleRes() { return titleRes; }
        public int getSummaryRes() { return summaryRes; }
        public boolean isPage() { return page; }
    }

    public static List<Entry> entries() {
        List<Entry> entries = new ArrayList<>(GboardSettingsSearchIndexData.ENTRIES.length);
        for (int[] e : GboardSettingsSearchIndexData.ENTRIES) entries.add(new Entry(GboardSettingsSearchIndexData.PATHS[e[0]], e[1], e[2], e[3] != 0));
        return Collections.unmodifiableList(entries);
    }

    public static String pathElement(List<? extends GboardPatchesSettingsContract.Feature> siblings, int index) {
        String cls = siblings.get(index).getClass().getName(); int occ = 0;
        for (int i = 0; i < index; i++) { var f = siblings.get(i); if (f != null && cls.equals(f.getClass().getName())) occ++; }
        return occ == 0 ? cls : cls + OCCURRENCE_SEPARATOR + occ;
    }

    public static final class PathResolver {
        private final Context context; private final List<GboardPatchesSettingsContract.Feature> roots;
        private final Map<String, List<GboardPatchesSettingsContract.Feature>> resolved = new HashMap<>();
        private final Map<GboardPatchesSettingsContract.Feature, Boolean> availability = new HashMap<>();

        public PathResolver(Context context, List<GboardPatchesSettingsContract.Feature> roots) {
            this.context = context; this.roots = roots == null ? Collections.emptyList() : roots;
        }

        public List<GboardPatchesSettingsContract.Feature> resolve(String[] path) {
            String key = String.join(">", path); if (resolved.containsKey(key)) return resolved.get(key);
            var features = resolveUncached(path); resolved.put(key, features); return features;
        }

        private List<GboardPatchesSettingsContract.Feature> resolveUncached(String[] path) {
            if (path.length == 0) return null;
            List<GboardPatchesSettingsContract.Feature> features = new ArrayList<>(path.length), candidates = roots;
            for (String el : path) {
                var match = find(candidates, el); if (match == null || !isAvailable(match)) return null;
                features.add(match);
                try { candidates = match.getNavigationChildren(); } catch (Throwable t) { Log.w(TAG, "Failed to list settings search children", t); return null; }
            }
            return Collections.unmodifiableList(features);
        }

        private static GboardPatchesSettingsContract.Feature find(List<GboardPatchesSettingsContract.Feature> cands, String el) {
            if (cands == null) return null;
            for (int i = 0; i < cands.size(); i++) if (cands.get(i) != null && el.equals(pathElement(cands, i))) return cands.get(i);
            return null;
        }

        private boolean isAvailable(GboardPatchesSettingsContract.Feature f) {
            Boolean c = availability.get(f); if (c != null) return c;
            boolean ok; try { ok = f.isAvailable(context); } catch (Throwable t) { Log.w(TAG, "Failed to evaluate settings search availability", t); ok = false; }
            availability.put(f, ok); return ok;
        }
    }
}
