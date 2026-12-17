/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-16
 */

package app.morphe.extension.assistant;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.Test;

public class AssistantModelReplyTest {
    @Test
    public void routeAcceptsOnlyCatalogIdsWithDuplicatesRemovedInModelOrder() {
        Map<String, String> pages = AssistantModel.parsePageTitles(
                "player | Player | Speed\nplayer/audio | Audio | Normalization\nlayout | Layout | Tabs");
        String reply = "1. `player/audio`\nunsupported | Not in this app\n- layout\nplayer/audio\nplayer";

        assertEquals(List.of("player/audio", "layout", "player"), AssistantModel.parsePageIds(pages, reply));
    }

    @Test
    public void routeDoesNotTurnProseIntoPageSuggestions() {
        Map<String, String> pages = Map.of("layout", "Layout", "player", "Player");
        assertEquals(List.of(), AssistantModel.parsePageIds(pages, "Open layout, then player."));
    }
}
