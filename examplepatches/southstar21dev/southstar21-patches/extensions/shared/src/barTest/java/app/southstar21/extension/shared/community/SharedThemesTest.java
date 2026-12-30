package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import app.southstar21.extension.shared.bar.CommunityLooks;
import app.southstar21.extension.shared.bar.TestPreferences;

/** Themes of the other apps in one with the shared bar: Reddit here. */
public class SharedThemesTest {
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

    private final CommunityApp.Looks looks = new CommunityLooks();

    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void everyAppsLookIsTheSameOneHere() {
        for (Map.Entry<String, String> one : CODES.entrySet()) {
            String own = ThemeCodes.own(one.getValue(), "reddit", looks);
            assertEquals(one.getKey(), "SS21-R" + body(one.getValue()), own);
            assertNotNull(looks.values(own));
        }
    }

    @Test
    public void aLookReadsAsTheServerSays() {
        Map<String, Integer> values = looks.values(CODES.get("reddit"));
        Object[] said = {"blur_radius", 10, "bottom_gap", 17, "drop_size", 112, "edge_clarity", 57,
            "edge_colors", 58, "glare", 27, "glass_while_dragging", 1, "glassy_pill", 0,
            "height", 79, "opacity", 23, "refraction", 67, "rim", 106,
            "roundness", 35, "selection_inset", 8, "selection_shade", 145, "selection_width", 16,
            "shadow", 94, "side_margin", 1, "southstar21_style", 0, "tab_inset", 36,
            "tilt_light", 0, "tint", 5, "vibrancy", 59};
        for (int i = 0; i < said.length; i += 2) assertEquals((String) said[i], said[i + 1], values.get("liquid_glass_" + said[i]));
    }

    @Test
    public void edgesComeAlongBetweenTheFour() {
        // With frosted edges off or edge only on: X's own settings, which Reddit has too.
        String own = ThemeCodes.own("SS21-XG1-ZZZY-Z62X-9426-JN88-4AP2-RDMR-VHWB-P4ZV-TXHV-V9R", "reddit", looks);
        assertNotNull(own);
        assertTrue(own.startsWith("SS21-RG1-"));
    }

    @Test
    public void whatDoesNotFitIsNotOffered() {
        // A tint only a newer version has, from another app; YouTube Music's; and the Expressive bars'.
        assertNull(ThemeCodes.own("SS21-XG1-ZZZT-X84B-4D68-A345-4TGY-VCCW-QPDR-6ZME-G", "reddit", looks));
        assertNull(ThemeCodes.own("SS21-MG1-0000-R38G", "reddit", looks));
        assertNull(ThemeCodes.own("SS21-RE1-0001-T3R", "reddit", looks));
        assertNull(ThemeCodes.own("not a code", "reddit", looks));
        assertNull(ThemeCodes.own("SS21-XG1-0000-1K4X", "reddit", looks));
    }

    @Test
    public void aLookIsFoundUnderEveryAppsCode() {
        assertEquals(java.util.Arrays.asList("SS21-RG1-0000-1K4W", "SS21-G1-0000-1K4W", "SS21-XG1-0000-1K4W",
                "SS21-YG1-0000-1K4W", "SS21-PG1-0000-1K4W"), ThemeCodes.everywhere("SS21-RG1-0000-1K4W", "reddit"));
    }

    @Test
    public void addedOnceUnderItsName() {
        String code = CODES.get("reddit");
        assertNull(looks.save("Dusk", code));
        assertTrue(looks.isSaved(code));
        assertNull(looks.save("Again", code));
        assertEquals(1, looks.saved().size());
        assertEquals("Dusk", looks.saved().get(0)[0]);
    }

    @Test
    public void whatCanBeSharedReads() {
        assertNotNull(looks.canonical(looks.barCode()));
        assertTrue(looks.starters().size() >= 4);
        for (String code : looks.starters()) assertEquals(code, looks.canonical(code));
    }
}
