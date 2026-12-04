package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Map;

import org.junit.Test;

public class FotMobModelsTest {
    @Test
    public void unpatchedStubsKeepTheFieldNamesOfTheKey() {
        assertEquals("", FotMobModels.spoilerNames());
        assertEquals("", FotMobModels.filterNames());
        assertEquals("rawCountryCode", FotMobModels.name(FotMobModels.parse("", ""), "League.rawCountryCode"));
        assertEquals("StatusOfMatch", FotMobModels.name(FotMobModels.parse(), "Match.StatusOfMatch"));
    }

    @Test
    public void patchedNamesReplaceTheKeys() {
        Map<String, String> names = FotMobModels.parse("Match.id=c;Match.league=d", "League.id=b");
        assertEquals("c", FotMobModels.name(names, "Match.id"));
        assertEquals("d", FotMobModels.name(names, "Match.league"));
        assertEquals("b", FotMobModels.name(names, "League.id"));
    }

    @Test
    public void aKeyThePatchDidNotResolveFailsInsteadOfGuessing() {
        Map<String, String> names = FotMobModels.parse("Match.id=c");
        try {
            FotMobModels.name(names, "Match.league");
            fail("an unresolved key must throw once the patch wrote any names");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("Match.league"));
        }
    }

    @Test
    public void malformedEntriesFail() {
        try {
            FotMobModels.parse("Match.id=");
            fail("an empty name must throw");
        } catch (IllegalStateException expected) {
            // expected
        }
    }
}
