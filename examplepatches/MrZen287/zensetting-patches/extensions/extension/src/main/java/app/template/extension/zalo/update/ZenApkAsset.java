package app.template.extension.zalo.update;

import java.util.List;

final class ZenApkAsset {
    private ZenApkAsset() {}

    static int select(List<String> labels, String packageName, String signingDigest) {
        String target = "zen:" + packageName + ":" + signingDigest;
        int matching = -1;
        for (int i = 0; i < labels.size(); i++) {
            if (signingDigest.isEmpty() || !target.equalsIgnoreCase(labels.get(i).trim())) continue;
            if (matching >= 0) return -1;
            matching = i;
        }
        if (matching >= 0) return matching;
        if (labels.size() == 1 && !labels.get(0).trim().regionMatches(true, 0, "zen:", 0, 4)) return 0;
        return -1;
    }
}
