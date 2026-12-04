package app.template.extension.fotmob;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Pins that only the match page keeps the screen on.
public class KeepScreenOnTest {

    @Test
    public void onlyTheMatchActivityIsKeptOn() {
        assertTrue(KeepScreenOn.isMatchActivity("com.fotmob.android.feature.match.ui.MatchActivity"));
        assertFalse(KeepScreenOn.isMatchActivity("com.fotmob.android.ui.MainActivity"));
        assertFalse(KeepScreenOn.isMatchActivity("com.fotmob.android.feature.match.ui.MatchActivity$Companion"));
        assertFalse(KeepScreenOn.isMatchActivity(null));
    }
}
