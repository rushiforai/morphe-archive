package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import app.southstar21.extension.instagram.community.InstagramCommunity;

/** Themes of the other apps in Instagram. */
public class InstagramThemesTest {
    /** One look the server's own tests have of each app ({@code tests/look-codes.tsv} there). */
    private static final Map<String, String> CODES = new LinkedHashMap<>();

    static {
        CODES.put("instagram", "SS21-G1-FZFF-D1Q1-Q52S-EX9G-30BC-2MAB-JV9G-PHXE");
        CODES.put("reddit", "SS21-RG1-FZFY-WAGS-E2BJ-THQF-5FGA-4SJ4-HGHE-GRJV-B");
        CODES.put("x", "SS21-XG1-FZZZ-W5PB-JGX2-DA41-2H78-TAR2-KJQS-PDEK-C0");
        CODES.put("youtube", "SS21-YG1-FZFY-WF9H-M58F-7P03-5HSS-NS27-NG7Q-1840-S");
        CODES.put("pinterest", "SS21-PG1-FZFY-C2CH-GVB6-4X41-18HJ-15CM-JSAS-K49Q-0");
    }

    private static String body(String code) {
        return code.substring(code.indexOf("G1-"));
    }

    private final CommunityApp.Looks looks = new InstagramCommunity().looks();

    @Test
    public void everyAppsLookIsTheSameOneHere() {
        for (Map.Entry<String, String> one : CODES.entrySet()) {
            assertEquals(one.getKey(), "SS21-" + body(one.getValue()), ThemeCodes.own(one.getValue(), "instagram", looks));
        }
    }

    @Test
    public void whatDoesNotFitIsNotOffered() {
        // Frosted edges off or edge only on, which Instagram's builds can't say; a tint only a newer version has.
        assertNull(ThemeCodes.own("SS21-XG1-ZZZY-Z62X-9426-JN88-4AP2-RDMR-VHWB-P4ZV-TXHV-V9R", "instagram", looks));
        assertNull(ThemeCodes.own("SS21-RG1-ZZZT-X84B-4D68-A345-4TGY-VCCW-QPDR-6ZME-G", "instagram", looks));
        assertNull(ThemeCodes.own("SS21-MG1-0000-R38G", "instagram", looks));
    }
}
