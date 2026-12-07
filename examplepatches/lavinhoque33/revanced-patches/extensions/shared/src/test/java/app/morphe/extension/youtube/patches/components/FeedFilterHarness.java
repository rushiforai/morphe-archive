/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import static app.morphe.extension.shared.patches.components.Filter.FilterContentType.PATH;

import android.content.pm.PackageInfo;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;

import java.lang.reflect.Field;
import java.util.List;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.patches.components.LazyBufferFilter.Buffer;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * Runs a buffer filter of the feed the way the Litho filter does, for the tests of the filters that read the
 * element of a video: the path of the component, the screen that is shown, and the buffer of the element.
 */
final class FeedFilterHarness {
    /** Root of a video of the classic layout. */
    static final String CLASSIC_ROOT = "video_lockup_with_attachment.eml-fe|ae0b730421953a37|CellType|";

    /** Root of a video of the card layout. */
    static final String CARD_ROOT = "lockup.eml-fe|8c3f407b04ae7a1f|CellType|";

    /** For the filters that must not read the element. */
    static final Buffer UNEXPECTED_READ = () -> {
        throw new AssertionError("The buffer should not be read");
    };

    private FeedFilterHarness() {
    }

    /** Sets the app of the test to the version, on the home tab with no player. */
    static void install(String appVersion) throws ReflectiveOperationException {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = appVersion;
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(application);

        PlayerType.setFromString("NONE");
        selectNavigationButton(NavigationButton.HOME);
    }

    static void selectNavigationButton(NavigationButton button) throws ReflectiveOperationException {
        Field navigation = NavigationButton.class.getDeclaredField("selectedNavigationButton");
        navigation.setAccessible(true);
        navigation.set(null, button);
    }

    /**
     * @return If the filter hides the component. Each group is matched at the pattern that starts first in the
     *         path, like the search tree of the Litho filter.
     */
    @SuppressWarnings("unchecked")
    static boolean isFiltered(BufferPhraseFilter filter, String path, Buffer buffer)
            throws ReflectiveOperationException {
        Field callbacks = Filter.class.getDeclaredField("pathCallbacks");
        callbacks.setAccessible(true);

        for (StringFilterGroup group : (List<StringFilterGroup>) callbacks.get(filter)) {
            int matchedIndex = earliestMatch(group, path);
            if (matchedIndex >= 0 && filter.isFilteredLazy(path, "", "", buffer, group, PATH, matchedIndex)) {
                return true;
            }
        }

        return false;
    }

    static boolean isFiltered(BufferPhraseFilter filter, String path, byte[] element)
            throws ReflectiveOperationException {
        return isFiltered(filter, path, () -> element);
    }

    private static int earliestMatch(StringFilterGroup group, String path) {
        int earliest = -1;
        for (String pattern : group.filters) {
            int index = path.indexOf(pattern);
            if (index >= 0 && (earliest < 0 || index < earliest)) {
                earliest = index;
            }
        }

        return earliest;
    }
}
