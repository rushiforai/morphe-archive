/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 */
package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.util.List;

import app.morphe.extension.youtube.patches.utils.ProtoNode;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class ShortsDescriptionCommandTest {
    @Test
    public void commandShowsTheDescriptionPanelOfTheShortsSurface() throws IOException {
        List<ProtoNode> command = ProtoNode.parse(ShortsDescriptionCommand.build());
        assertNotNull(command);

        List<ProtoNode> endpoint = ProtoNode.message(command, 138681778);
        assertNotNull("ShowEngagementPanelEndpoint", endpoint);
        assertEquals("video-description-ep-identifier", ProtoNode.field(endpoint, 1).getText());

        // The app finds the panel of the Short that is open by its identifier: the surface and the panel id.
        List<ProtoNode> identifier = ProtoNode.message(command, 138681778, 10);
        assertNotNull("identifier", identifier);
        assertEquals("ENGAGEMENT_PANEL_SURFACE_SHORTS", 4L, (long) ProtoNode.field(identifier, 1).getVarint());
        assertEquals("video-description-ep-identifier", ProtoNode.field(identifier, 3).getText());
    }
}
