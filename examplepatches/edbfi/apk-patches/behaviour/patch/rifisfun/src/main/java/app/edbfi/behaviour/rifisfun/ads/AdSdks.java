// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.ads;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** What starts rif's ad SDKs outside its own ad code: one left out would start, and nothing on the screen would show it. */
public final class AdSdks {
    private AdSdks() {}

    /** The SDKs' manifest providers, which start them at process start, before rif runs any code of its own. */
    public static final List<String> INIT_PROVIDERS = Collections.unmodifiableList(
            Arrays.asList("com.applovin.sdk.AppLovinInitProvider", "com.google.android.gms.ads.MobileAdsInitProvider"));

    /** The settings screen, by its name in res/xml, with the row that revokes consent. Settings Search reads it too. */
    public static final String PRIVACY_SCREEN = "security_privacy_preferences";

    /** Removes the row that revokes consent, given the screen's root: it would start an SDK, then do nothing. */
    public static void removeConsentRow(XmlNode root) {
        root.only("android:key", "REVOKE_ADS_GDPR_CONSENT", "Preference").remove();
    }
}
