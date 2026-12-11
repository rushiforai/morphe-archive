/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 */

package app.morphe.extension.youtube.patches.shorts;

import java.io.IOException;

import app.morphe.extension.youtube.patches.utils.ProtoNode;

/**
 * The command that shows the description panel of the Short that is open, the same panel that the
 * Description row of the Shorts menu shows.
 * <p>
 * It is a {@code Command} with the extension 138681778, the {@code ShowEngagementPanelEndpoint}, that holds the
 * id of the panel (field 1) and the identifier of the panel (field 10). The identifier is made of the surface
 * of the panel (field 1) and the id of the panel (field 3). The panel itself is not in the command, as the
 * app already has the panel of the Short that is open and finds it by its identifier.
 */
final class ShortsDescriptionCommand {
    static final int SHOW_ENGAGEMENT_PANEL_ENDPOINT_FIELD = 138681778;
    static final int ENDPOINT_PANEL_ID_FIELD = 1;
    static final int ENDPOINT_IDENTIFIER_FIELD = 10;
    static final int IDENTIFIER_SURFACE_FIELD = 1;
    static final int IDENTIFIER_PANEL_ID_FIELD = 3;

    /** The panels of the Shorts player. */
    static final int SURFACE_SHORTS = 4;
    static final String DESCRIPTION_PANEL_ID = "video-description-ep-identifier";

    private ShortsDescriptionCommand() {
    }

    static byte[] build() throws IOException {
        byte[] identifier = ProtoNode.encode(output -> {
            output.writeEnum(IDENTIFIER_SURFACE_FIELD, SURFACE_SHORTS);
            output.writeString(IDENTIFIER_PANEL_ID_FIELD, DESCRIPTION_PANEL_ID);
        });
        byte[] endpoint = ProtoNode.concat(
                ProtoNode.encodeString(ENDPOINT_PANEL_ID_FIELD, DESCRIPTION_PANEL_ID),
                ProtoNode.encodeMessage(ENDPOINT_IDENTIFIER_FIELD, identifier));

        return ProtoNode.encodeMessage(SHOW_ENGAGEMENT_PANEL_ENDPOINT_FIELD, endpoint);
    }
}
