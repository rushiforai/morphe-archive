package app.morphe.extension.newx.misc;

/** What the sheet's effect returns. The patch adds Compose's own result type to it. */
public final class GlassSheetGone {
    /** Called by Compose when the sheet leaves the screen. */
    public void dispose() {
        GlassSheet.onSheets(-1);
    }
}
