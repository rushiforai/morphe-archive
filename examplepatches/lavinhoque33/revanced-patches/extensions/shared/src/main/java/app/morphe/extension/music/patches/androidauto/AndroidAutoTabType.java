/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5325
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02: ported to the RVX fork (hand-written protobuf reader).
 */

package app.morphe.extension.music.patches.androidauto;

import java.util.Base64;

/**
 * Reads what a root tab of Android Auto shows from its media ID, like YTM does.
 * The media IDs of YTM's own tabs are URL safe Base64 of a message that stores the tab type in field 4.
 */
final class AndroidAutoTabType {
    /** Declared in the order of the protobuf enum numbers. */
    enum ContainerType { UNKNOWN, LAST_PLAYED, HOME, LIBRARY, PODCASTS }

    // YTM serves its offline Home, Library and Downloads from local content with plain text IDs.
    private static final String LOCAL_MEDIA_ID_PREFIX = "__";
    private static final int CONTAINER_TYPE_FIELD = 4;

    private AndroidAutoTabType() {
    }

    /** @return the type of the tab, or {@link ContainerType#UNKNOWN} for IDs that are not an encoded message. */
    static ContainerType containerType(String mediaId) {
        if (mediaId.startsWith(LOCAL_MEDIA_ID_PREFIX)) return ContainerType.UNKNOWN;
        try {
            return containerType(Base64.getUrlDecoder().decode(mediaId));
        } catch (IllegalArgumentException ex) {
            // Plain text IDs, such as the ones of this patch, are not valid Base64 or protobuf.
            return ContainerType.UNKNOWN;
        }
    }

    /** @throws IllegalArgumentException if the bytes are not a protobuf message */
    static ContainerType containerType(byte[] mediaIdMessage) {
        long number = new ProtoMessage(mediaIdMessage).varintField(CONTAINER_TYPE_FIELD);
        ContainerType[] types = ContainerType.values();
        return number >= 0 && number < types.length ? types[(int) number] : ContainerType.UNKNOWN;
    }
}
