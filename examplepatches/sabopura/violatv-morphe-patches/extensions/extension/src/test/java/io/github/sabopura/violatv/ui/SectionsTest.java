package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;

/** The headings of the long pages of the settings (QA 1.1.0, DESIGN-5). */
public class SectionsTest {
    /**
     * The page of a group with headings shows only what is under one, so each switch of the group is under exactly one
     * heading, and nothing of another group or without a switch is: a feature added to the registry without a heading
     * fails here instead of going missing from its page.
     */
    @Test
    public void everySwitchOfAGroupWithHeadingsIsUnderExactlyOne() {
        int headed = 0;
        for (int group = 0; group < Features.GROUP_COUNT; group++) {
            Sections[] sections = Sections.of(group);
            if (sections == null) continue;
            headed++;
            int[] times = new int[Features.COUNT];
            for (Sections section : sections) {
                assertFalse(section.ja.isEmpty() || section.en.isEmpty());
                assertFalse(section.hintJa.isEmpty() || section.hintEn.isEmpty());
                for (int feature : section.features) {
                    assertEquals(Features.KEYS[feature] + " is on the page of its own group", group, Features.GROUP[feature]);
                    assertEquals(Features.KEYS[feature] + " has a switch", true, Features.SWITCH[feature]);
                    times[feature]++;
                }
            }
            for (int feature = 0; feature < Features.COUNT; feature++) {
                if (Features.GROUP[feature] == group && Features.SWITCH[feature]) assertEquals(Features.KEYS[feature] + " is under one heading", 1, times[feature]);
                else assertEquals(0, times[feature]);
            }
        }
        assertEquals("the player, chat, privacy and Home have headings", 4, headed);
    }

    @Test
    public void shortPagesHaveNone() {
        assertNull(Sections.of(Features.GROUP[Features.ADS_STITCHED]));
        assertNull(Sections.of(Features.GROUP[Features.INTERFACE_NOCTURNE]));
        assertNotNull(Sections.of(Features.GROUP[Features.PLAYBACK_SLEEP_TIMER]));
    }
}
