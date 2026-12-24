// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.settingssearch;

import android.util.AttributeSet;
import org.xmlpull.v1.XmlPullParser;

/** The rows a settings screen hides, which rif's Settings Search would list: it reads the screen's XML, not the screen. */
public final class HiddenRows {
    private static final String APP = "http://schemas.android.com/apk/res-auto";

    private HiddenRows() {}

    /**
     * The tag of the element {@code screen}, one of Android's compiled XML parsers, is at. Search lists elements whose
     * tag ends in "Preference": one with {@code app:isPreferenceVisible="false"} gets none.
     */
    public static String tag(XmlPullParser screen) {
        boolean visible = ((AttributeSet) screen).getAttributeBooleanValue(APP, "isPreferenceVisible", true);
        return visible ? screen.getName() : "";
    }
}
