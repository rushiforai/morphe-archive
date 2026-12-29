package dev.materialtidal.extension.tidal.jam;

/**
 * Context menu item adapter subclassed at patch time to TIDAL's obfuscated {@code ContextMenuItem}
 * base class ({@code Lgs3;}).
 */
@SuppressWarnings("unused")
public final class JamContextMenuItemAdapter {

    private final Object trackObj;
    private final int mode;

    public JamContextMenuItemAdapter(
            Object titleWrapper,
            int iconRes,
            String analyticsId,
            Object contentMetadata,
            int arg5,
            int colorRes,
            int arg7,
            int flags,
            Object trackObj,
            int mode
    ) {
        this.trackObj = trackObj;
        this.mode = mode;
    }

    public void onClickedImpl(Object activity) {
        JamTidalBridge.handleContextMenuClick(trackObj, mode);
    }
}
