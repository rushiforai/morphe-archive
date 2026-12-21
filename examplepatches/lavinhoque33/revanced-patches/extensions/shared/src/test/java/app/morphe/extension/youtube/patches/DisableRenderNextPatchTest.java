/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertSame;

import com.google.protobuf.BytesValue;
import com.google.protobuf.ByteString;

import org.junit.Test;

public class DisableRenderNextPatchTest {
    private static final byte[] STYLE_SHEET_KEY = {
            (byte) 0xEA, (byte) 0x81, (byte) 0xD5, (byte) 0xB8, 0x0E
    };
    private static final byte[] CLASS_PROPERTIES_KEY = {
            (byte) 0xEA, (byte) 0xEB, (byte) 0xD2, (byte) 0xFF, 0x0E
    };

    private static byte[] concat(byte[]... parts) {
        int length = 0;
        for (byte[] part : parts) {
            length += part.length;
        }
        byte[] result = new byte[length];
        int offset = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, result, offset, part.length);
            offset += part.length;
        }
        return result;
    }

    @Test
    public void configKeepsOnlyServerEnabledCss() {
        BytesValue css = BytesValue.newBuilder()
                .setValue(ByteString.copyFrom(concat(STYLE_SHEET_KEY, CLASS_PROPERTIES_KEY))).build();
        assertTrue(DisableRenderNextPatch.isRenderNextConfigEnabled(true, css));
        assertFalse(DisableRenderNextPatch.isRenderNextConfigEnabled(false, css));
        assertFalse(DisableRenderNextPatch.isRenderNextConfigEnabled(true,
                BytesValue.newBuilder().setValue(ByteString.copyFrom(STYLE_SHEET_KEY)).build()));
        assertFalse(DisableRenderNextPatch.isRenderNextConfigEnabled(true, null));
    }

    @Test
    public void keepsElementStyledWithCss() {
        byte[] element = concat(new byte[]{1, 2}, STYLE_SHEET_KEY, new byte[]{3}, CLASS_PROPERTIES_KEY, new byte[]{4});

        assertSame(element, DisableRenderNextPatch.getRenderNextCheckElement(element));
    }

    @Test
    public void emptiesElementWithoutClassProperties() {
        byte[] element = concat(new byte[]{1, 2}, STYLE_SHEET_KEY, new byte[]{3});

        assertArrayEquals(new byte[0], DisableRenderNextPatch.getRenderNextCheckElement(element));
    }

    @Test
    public void emptiesElementWithoutStyleSheet() {
        byte[] element = concat(new byte[]{1, 2}, CLASS_PROPERTIES_KEY, new byte[]{3});

        assertArrayEquals(new byte[0], DisableRenderNextPatch.getRenderNextCheckElement(element));
    }

    @Test
    public void emptiesPlainElement() {
        assertArrayEquals(new byte[0], DisableRenderNextPatch.getRenderNextCheckElement(new byte[]{1, 2, 3}));
    }

    @Test
    public void keepsNullElement() {
        assertNull(DisableRenderNextPatch.getRenderNextCheckElement(null));
    }
}
