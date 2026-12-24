// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import app.edbfi.runtime.syncforreddit.settingssearch.RetiredRows;
import app.reseam.runtime.Export;

/** Leaves the rows Enable Sync Ultra retires, and rows their screen hides, out of Sync's Settings Search. */
public final class SettingsSearch {
    private SettingsSearch() {}

    /** Called by Search in place of a row's getKey(), for its check of whether to list it: {@link RetiredRows#searchKey}. */
    @Export
    public static String key(Object row) {
        return RetiredRows.searchKey(rowKey(row), isShown(row));
    }

    /** The row's getKey(), which the patch makes this call. */
    @Export
    private static native String rowKey(Object row);

    /** Whether the row and the group it is in are visible: the patch makes this ask both. */
    @Export
    private static native boolean isShown(Object row);
}
