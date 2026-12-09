// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyHomeListBridge.java
// Java / Android API 26+ / Patch-time bytecode bridge for obfuscated AndroidX RecyclerView/LinearLayoutManager
// Derived from sircoderin/morphe-patches (GPL-3.0).

package app.zaxor.extension.spotify.ui;

import android.view.View;

@SuppressWarnings("unused")
public final class SpotifyHomeListBridge {

    private SpotifyHomeListBridge() {
    }

    /** Body replaced at patch time with obfuscated LayoutManager.getPosition(View). */
    public static int childPosition(View child) {
        return -1;
    }

    /** Body replaced at patch time with obfuscated LinearLayoutManager.scrollToPositionWithOffset(int, int). */
    public static boolean scrollToPositionWithOffset(View list, int position, int offset, Object scratch) {
        return false;
    }

    /** Reorders Home shortcuts/sections putting user-pinned items first when pin_home_shortcuts is active. */
    public static java.util.List<?> applyPinnedShortcuts(java.util.List<?> items) {
        return SpotifyWaveVHelpers.reorderPinnedHomeItems(items);
    }
}
