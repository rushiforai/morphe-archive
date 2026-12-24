// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import app.edbfi.runtime.rifisfun.settingssearch.HiddenRows;
import app.reseam.runtime.Export;
import org.xmlpull.v1.XmlPullParser;

/** Leaves the rows Enable golden platinum hides out of rif's Settings Search. */
public final class SettingsSearch {
    private SettingsSearch() {}

    /** Called by Search in place of its parser's getName(), at each element of a settings screen: {@link HiddenRows#tag}. */
    @Export
    public static String tag(XmlPullParser screen) {
        return HiddenRows.tag(screen);
    }
}
