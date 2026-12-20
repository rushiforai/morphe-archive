package dev.jason.gboardpatches.extension.settings;

import java.util.ArrayList;
import java.util.List;

final class GboardPatchesSettingsScrollState {
    private int rootScrollY;
    private final List<Integer> featureScrollBackStack = new ArrayList<Integer>();

    void enterFeature(boolean fromRoot, int currentScrollY) {
        int y = Math.max(0, currentScrollY);
        if (fromRoot) { rootScrollY = y; featureScrollBackStack.clear(); }
        else featureScrollBackStack.add(Integer.valueOf(y));
    }

    int leaveFeature(boolean returningToRoot) {
        if (returningToRoot) {
            int restored = rootScrollY;
            rootScrollY = 0;
            featureScrollBackStack.clear();
            return restored;
        }
        return featureScrollBackStack.isEmpty() ? 0 : featureScrollBackStack.remove(featureScrollBackStack.size() - 1).intValue();
    }

    void resetForDirectPath(int featureAncestorCount) {
        rootScrollY = 0;
        featureScrollBackStack.clear();
        for (int i = 0; i < featureAncestorCount; i++) featureScrollBackStack.add(Integer.valueOf(0));
    }
}
