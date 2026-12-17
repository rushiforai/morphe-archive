package app.morphe.extension.music.settings.search;

import android.app.Activity;
import android.app.Dialog;
import android.preference.PreferenceScreen;
import android.widget.Toolbar;

import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.music.patches.utils.PatchStatus;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.settings.preference.ToolbarPreferenceFragment;
import app.morphe.extension.shared.settings.search.AiSearchType;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;

/**
 * YouTube Music-specific search view controller implementation.
 */
@SuppressWarnings("deprecation")
public class YouTubeMusicSearchViewController extends BaseSearchViewController {

    public YouTubeMusicSearchViewController(Activity activity, Toolbar toolbar, ToolbarPreferenceFragment fragment,
                                           List<PreferenceScreen> pagePath, @Nullable Dialog dialog,
                                           @Nullable BaseSearchViewController rootController) {
        super(activity, toolbar, fragment, pagePath, dialog, rootController);
    }

    @Override
    protected boolean isOnDeviceSearchSelected() {
        return PatchStatus.SettingsAssistant() && Settings.AI_SEARCH_TYPE.get() != AiSearchType.NONE;
    }

    @Override
    protected void addToolbarShortcuts() {
        addToolbarShortcut("revanced_app_info", "revanced_app_info_title", "revanced_settings_section_info");
    }

}
