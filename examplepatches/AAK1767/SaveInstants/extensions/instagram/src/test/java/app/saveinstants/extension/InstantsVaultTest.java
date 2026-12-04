package app.saveinstants.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class InstantsVaultTest {
    @Test
    public void basePkTakesTheMediaPkBeforeTheOwnersPk() {
        assertEquals("3456789", InstantsVault.basePk("3456789_1122"));
    }

    @Test
    public void basePkKeepsAnIdWithoutAnOwnerAndSurvivesNull() {
        assertEquals("3456789", InstantsVault.basePk("3456789"));
        assertEquals("", InstantsVault.basePk(null));
    }

    @Test
    public void cleanUrlDropsTheQueryThatMakesAnAddressExpire() {
        assertEquals("https://scontent.cdninstagram.com/v/a.jpg",
                InstantsVault.cleanUrl("https://scontent.cdninstagram.com/v/a.jpg?oh=1&oe=2"));
    }

    @Test
    public void cleanUrlAnswersNullForNothing() {
        assertNull(InstantsVault.cleanUrl(null));
        assertNull(InstantsVault.cleanUrl(""));
    }
}