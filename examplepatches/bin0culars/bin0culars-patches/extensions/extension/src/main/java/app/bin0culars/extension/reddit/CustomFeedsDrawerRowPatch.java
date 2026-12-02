package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

import java.util.List;

public final class CustomFeedsDrawerRowPatch {

    private CustomFeedsDrawerRowPatch() {}

    private static boolean isEnabled() {
        return BinocularsMods.isEnabled("custom_feeds_drawer_row");
    }

    public static void addToCommunities(List<Object> list, Object row) {
        if (!isEnabled()) {
            list.add(row);
        }
    }

    public static void addStandaloneRow(List<Object> list, Object row) {
        if (isEnabled() && row != null) {
            list.add(row);
        }
    }
}
