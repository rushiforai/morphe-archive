// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.platinum;

/** What rif's settings say once Enable golden platinum makes the pro features work with ads off. */
public final class ProTexts {
    private ProTexts() {}

    /** The ads setting's title and summary. */
    public static final String ADS_TITLE = "Show ads";
    public static final String ADS_SUMMARY = "Pro features stay on either way";

    /** How many settings say they need ads on. */
    public static final int REQUIRE_ADS = 7;
    private static final String REQUIRES_ADS = "Requires ads enabled";

    /** A pro setting's summary without its "Requires ads enabled", or null for one that doesn't start so. */
    public static String withoutRequiresAds(String summary) {
        if (!summary.startsWith(REQUIRES_ADS)) return null;
        String rest = summary.substring(REQUIRES_ADS.length());
        return (rest.startsWith(".") ? rest.substring(1) : rest).trim();
    }
}
