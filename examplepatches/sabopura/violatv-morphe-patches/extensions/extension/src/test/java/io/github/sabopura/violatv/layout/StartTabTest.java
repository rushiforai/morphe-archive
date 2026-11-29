package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/** G8: "Default" becomes the chosen tab while on; any other destination stays. */
public class StartTabTest {
    /** Twitch's destinations, as its enum names them. */
    enum Destination { Default, Browse, Following, NotificationCenter }

    /** A destination enum without the chosen tab, as a changed Twitch might have. */
    enum Changed { Default }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void theAppOpensOnTheChosenTab() {
        assertEquals(0, StartTab.ordinal(Destination.Default));
        Switches.set(Features.INTERFACE_START_TAB, true);
        assertEquals(2, StartTab.ordinal(Destination.Default));
        assertEquals(3, StartTab.ordinal(Destination.NotificationCenter));
        assertEquals("Browse", StartTab.tabName("browse"));
        assertEquals(null, StartTab.tabName("home"));
    }

    @Test
    public void aFailureKeepsTwitchsDestination() {
        Switches.set(Features.INTERFACE_START_TAB, true);
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.INTERFACE_START_TAB)).thenReturn(true);
            settings.when(() -> Settings.choice(Features.CHOICE_INTERFACE_START_TAB_TAB)).thenReturn("browse");
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            // An enum without the chosen tab: Enum.valueOf throws.
            assertEquals(0, StartTab.ordinal(Changed.Default));
        }
        assertTrue(Guard.failed(Features.INTERFACE_START_TAB));
    }
}
