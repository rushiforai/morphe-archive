// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.settingssearch;

import app.edbfi.runtime.syncforreddit.settingssearch.RetiredRows;
import app.reseam.runtime.Export;

/** Leaves the rows Enable Sync Ultra retires out of Sync's Settings Search. */
public final class SettingsSearch {
    private SettingsSearch() {}

    /** {@link RetiredRows#isRetired}, asked first by Search's own check of a row's key. */
    @Export
    public static boolean isRetired(String key) {
        return RetiredRows.isRetired(key);
    }
}
