package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The sport of a match and the kind of a header. */
public class FlashscoreKindsTest {
    @Test
    public void theAppsConstantNamesTheSport() {
        assertEquals("football", FlashscoreKinds.sport("SOCCER"));
        assertEquals("ice-hockey", FlashscoreKinds.sport("HOCKEY"));
        assertEquals("motorcycle-racing", FlashscoreKinds.sport("MOTORACING"));
        assertEquals("kabaddi", FlashscoreKinds.sport("KABADDI"));
        assertNull(FlashscoreKinds.sport("1_8bP2bXmH"));
        assertNull(FlashscoreKinds.sport(null));
    }

    @Test
    public void theHeaderSaysTheKind() {
        assertEquals("leagues", FlashscoreKinds.kind("football", "ENGLAND", "Premier League").kind);
        assertEquals("cups", FlashscoreKinds.kind("football", "ENGLAND", "FA Cup").kind);
        assertEquals("national", FlashscoreKinds.kind("football", "AFRICA", "Africa Cup of Nations - Qualification").kind);
        assertEquals("continental", FlashscoreKinds.kind("football", "EUROPE", "Champions League").kind);
        assertEquals("women", FlashscoreKinds.kind("football", "EUROPE", "Champions League Women").kind);
        assertEquals("~atp - singles", FlashscoreKinds.kind("tennis", "ATP - SINGLES", "Paris").kind);
        assertEquals("leagues", FlashscoreKinds.kind("football", "", "Some league").kind);
    }

    @Test
    public void sportsHaveTheAppsIcons() {
        assertEquals("app:sport_soccer", FlashscoreKinds.INSTANCE.groupIcon("football"));
        assertEquals("app:sport_ice_hockey", FlashscoreKinds.INSTANCE.groupIcon("ice-hockey"));
        assertNull(FlashscoreKinds.INSTANCE.groupIcon("football/women"));
    }
}
