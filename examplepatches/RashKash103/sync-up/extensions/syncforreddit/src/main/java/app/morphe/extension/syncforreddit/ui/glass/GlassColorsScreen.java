package app.morphe.extension.syncforreddit.ui.glass;

import android.os.Bundle;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.syncforreddit.ui.theme.PanePreview;

/**
 * The Glass style's colors: Sync's own preview, drawn as glass in Glass's colors, and a color row
 * for each part in light and in dark mode.
 *
 * @noinspection unused
 */
public class GlassColorsScreen extends pa.d {
    /** What the rows leading here point at, matching the integer the patch adds. */
    public static final int ID = 8602;

    /** The preview row's key, which Sync's preview sets to its own class's name. */
    private static final String PREVIEW = "ThemePreviewPreference";

    static {
        PanePreview.glazer = GlassPreview::glaze;
        PanePreview.threadGlazer = GlassPreview::glazeThread;
    }

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, "cat_sync_up_glass_colors"));
        super.C3(state, rootKey);
        PanePreview.forGlass(y(PREVIEW));
        GlassWash.settle(this);
    }
}
