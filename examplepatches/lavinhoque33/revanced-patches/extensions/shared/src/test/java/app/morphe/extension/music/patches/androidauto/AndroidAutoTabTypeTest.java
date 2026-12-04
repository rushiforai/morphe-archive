/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.androidauto;

import static app.morphe.extension.music.patches.androidauto.AndroidAutoTabType.ContainerType;
import static app.morphe.extension.music.patches.androidauto.AndroidAutoTabType.containerType;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.CodedOutputStream;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AndroidAutoTabTypeTest {
    private static byte[] mediaIdMessage(int containerType) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CodedOutputStream output = CodedOutputStream.newInstance(bytes);
            output.writeString(1, "FEmusic_home");
            output.writeInt32(4, containerType);
            output.flush();
        } catch (IOException ex) {
            throw new AssertionError(ex);
        }
        return bytes.toByteArray();
    }

    private static String mediaId(int containerType) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(mediaIdMessage(containerType));
    }

    @Test public void tabTypeIsReadFromTheMessageOfTheMediaId() {
        assertEquals(ContainerType.LAST_PLAYED, containerType(mediaId(1)));
        assertEquals(ContainerType.HOME, containerType(mediaId(2)));
        assertEquals(ContainerType.LIBRARY, containerType(mediaId(3)));
        assertEquals(ContainerType.PODCASTS, containerType(mediaId(4)));
    }

    @Test public void paddedBase64OfTheSameMessageIsRecognized() {
        String padded = Base64.getUrlEncoder().encodeToString(mediaIdMessage(3));
        assertEquals(ContainerType.LIBRARY, containerType(padded));
    }

    @Test public void messageWithoutATypeOrWithAnUnknownTypeIsUnknown() {
        assertEquals(ContainerType.UNKNOWN, containerType(mediaId(0)));
        assertEquals(ContainerType.UNKNOWN, containerType(mediaId(5)));
        assertEquals(ContainerType.UNKNOWN, containerType(mediaId(-1)));
        assertEquals(ContainerType.UNKNOWN, containerType(new byte[0]));
    }

    @Test public void localAndPlainTextMediaIdsAreUnknown() {
        // YTM's offline tabs and this patch's folders are not an encoded message.
        assertEquals(ContainerType.UNKNOWN, containerType("__DEFAULT_PROMOTION_ITEM_ID__"));
        assertEquals(ContainerType.UNKNOWN, containerType("__" + mediaId(2)));
        assertEquals(ContainerType.UNKNOWN, containerType("morphe-aa-downloads://library"));
        assertEquals(ContainerType.UNKNOWN, containerType("promotion_version_1"));
        assertEquals(ContainerType.UNKNOWN, containerType(""));
    }

    @Test public void bytesThatAreNotAMessageAreRejected() {
        byte[] truncatedVarint = "\u0020\u0080".getBytes(StandardCharsets.ISO_8859_1);
        assertThrows(IllegalArgumentException.class, () -> containerType(truncatedVarint));
    }
}
