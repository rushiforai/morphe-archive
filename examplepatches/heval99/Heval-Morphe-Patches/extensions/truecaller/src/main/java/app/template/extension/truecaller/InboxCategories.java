package app.template.extension.truecaller;

import java.util.Collection;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide inbox categories": the Messages tab (Business Home) adds its Categories tiles when the filters
 * list is non-empty. The patched builder also asks this class, and skips the tiles while the feature is
 * on and the Recents list is non-empty: Recents then shows "View all", which opens every category. With
 * no recents the tiles are the only way in, so they stay (issue #249).
 */
@SuppressWarnings("unused")
public final class InboxCategories {
    static final String FEATURE = "truecaller.hide_inbox_categories";

    private InboxCategories() {
    }

    /** Called with the screen state's recents list; true when the Categories tiles should be skipped. */
    public static boolean hide(Object recents) {
        try {
            return decide(HevalSettings.isEnabled(FEATURE), recents);
        } catch (Throwable failure) {
            return false;
        }
    }

    static boolean decide(boolean featureOn, Object recents) {
        return featureOn && recents instanceof Collection && !((Collection<?>) recents).isEmpty();
    }
}
