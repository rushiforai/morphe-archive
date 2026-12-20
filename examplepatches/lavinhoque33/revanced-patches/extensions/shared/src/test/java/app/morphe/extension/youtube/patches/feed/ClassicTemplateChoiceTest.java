/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-19.
 */
package app.morphe.extension.youtube.patches.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class ClassicTemplateChoiceTest {
    private static final String HOME = "video_lockup_with_attachment.eml-fe|6e8aa9cc545a6f95";
    private static final String WATCH = "video_lockup_with_attachment.eml-fe|d61614757c842cff";

    @Test
    public void relatedVideosOfTheWatchPageDoNotReplaceTheVersionOfTheCache() {
        ClassicTemplateChoice choice = new ClassicTemplateChoice();
        choice.observe(WATCH, false);

        // The version of the cache was not seen with elements yet, so it is not known to lack inline commands.
        assertFalse(choice.accepts(HOME, WATCH, false));
    }

    @Test
    public void anElementWithInlineCommandsReplacesAnyVersion() {
        ClassicTemplateChoice choice = new ClassicTemplateChoice();
        for (int i = 0; i < 5; i++) {
            choice.observe(WATCH, false);
        }
        choice.observe(HOME, true);

        assertTrue(choice.accepts(WATCH, HOME, true));
        assertTrue(choice.isWired(HOME));
    }

    @Test
    public void theFirstVersionIsTakenEvenWithoutInlineCommandsAndFollowedOnlyBetweenVersionsWithout() {
        ClassicTemplateChoice choice = new ClassicTemplateChoice();

        assertTrue(choice.accepts(null, WATCH, false));
        choice.observe(WATCH, false);
        choice.observe(WATCH, false);
        // Not enough elements yet to know that the version has no inline player.
        assertFalse(choice.accepts(WATCH, HOME, false));
        choice.observe(WATCH, false);
        assertTrue(choice.accepts(WATCH, HOME, false));
    }

    @Test
    public void aVideoWithoutAPreviewDoesNotMakeAWiredVersionPlain() {
        ClassicTemplateChoice choice = new ClassicTemplateChoice();
        choice.observe(HOME, false);
        choice.observe(HOME, true);
        for (int i = 0; i < 5; i++) {
            choice.observe(HOME, false);
        }

        assertFalse(choice.accepts(HOME, WATCH, false));
        assertTrue(choice.isWired(HOME));
    }

    @Test
    public void theCacheGivesTheNewestVersionWithInlineCommandsThenTheNewestNotKnownToLackThem() {
        ClassicTemplateChoice choice = new ClassicTemplateChoice();
        String unknown = "video_lockup_with_attachment.eml-fe|1111";
        assertEquals(WATCH, choice.chooseCached(Arrays.asList(HOME, WATCH)));

        choice.observe(HOME, true);
        // Ordered from the oldest to the newest, so the version of the watch page is the newest.
        assertEquals(HOME, choice.chooseCached(Arrays.asList(HOME, WATCH)));

        ClassicTemplateChoice plainOnly = new ClassicTemplateChoice();
        for (int i = 0; i < 3; i++) {
            plainOnly.observe(WATCH, false);
        }
        assertEquals(unknown, plainOnly.chooseCached(Arrays.asList(unknown, WATCH)));
        assertEquals(WATCH, plainOnly.chooseCached(Collections.singletonList(WATCH)));
        assertNull(plainOnly.chooseCached(Collections.emptyList()));
    }
}
