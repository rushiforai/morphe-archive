package app.template.extension.scores365;

import android.util.Log;
import android.view.View;

import app.template.extension.hevalcontrols.ui.ProfileShortcut;

/**
 * A long press on the profile picture in the dashboard's top bar opens Patch settings (#264), and
 * so does a long press on the 365Scores logo beside it, for when the picture is hidden. A tap stays
 * stock (the picture opens the profile; the logo has no tap action). Part of the "Patch settings" patch.
 */
@SuppressWarnings("unused")
public final class PatchSettingsShortcut {
    private static final String TAG = "HevalControls";

    static final String AVATAR = "iv_top_profile_avatar";
    static final String LOGO = "iv_app_logo";

    private PatchSettingsShortcut() {
    }

    /**
     * Patched in right after DashboardTopBarBrandView.onAttachedToWindow calls super, with the brand
     * view: both images are inflated in its constructor, and the stock code only sets a click
     * listener on the picture.
     */
    public static void addToTopBar(View brand) {
        try {
            if (brand == null) return;
            if (ProfileShortcut.attachByEntryName(brand, AVATAR, LOGO) == 0) {
                Log.w(TAG, "Patch settings shortcut not added to the top bar");
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings shortcut not added: " + failure.getClass().getName());
        }
    }
}
