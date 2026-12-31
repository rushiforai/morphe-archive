package app.template.extension.zalo.navigation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TabDotsTest {
    @Test
    public void onlyTheNewLabelIsHidden() {
        assertTrue(TabDots.isNewLabel("N"));
        assertFalse(TabDots.isNewLabel("5"));
        assertFalse(TabDots.isNewLabel("5+"));
        assertFalse(TabDots.isNewLabel(""));
        assertFalse(TabDots.isNewLabel(null));
    }
}
