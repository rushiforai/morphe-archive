package app.morphe.extension.newx.misc;

/** What the button's effect returns. The patch adds Compose's own result type to it. */
public final class GlassBarButtonGone {
    /** Called by Compose when the button leaves the screen. */
    public void dispose() {
        GlassNavigationBar.onButtonGone();
    }
}
