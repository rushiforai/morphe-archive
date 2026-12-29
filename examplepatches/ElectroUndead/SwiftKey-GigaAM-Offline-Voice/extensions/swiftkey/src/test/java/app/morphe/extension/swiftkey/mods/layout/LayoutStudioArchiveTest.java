package app.morphe.extension.swiftkey.mods.layout;

import org.junit.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class LayoutStudioArchiveTest {
    @Test
    public void roundTripKeepsSlotNamesAndLayoutBytes() throws Exception {
        byte[] layout = SwiftKeyLayoutCodec.serializeZlib(new SwiftKeyLayoutCodec.Layout(null,
                Collections.singletonList(new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1,
                        Collections.emptyList())), new byte[0]));
        Map<String, byte[]> layouts = new LinkedHashMap<>();
        layouts.put("keyboard_layout_standard_qwerty", layout);
        layouts.put("keyboard_layout_symbols", layout);

        Map<String, byte[]> restored = LayoutStudioArchive.read(LayoutStudioArchive.encode(layouts));

        assertEquals(layouts.keySet(), restored.keySet());
        for (String name : layouts.keySet()) assertArrayEquals(layout, restored.get(name));
    }

    @Test(expected = java.io.IOException.class)
    public void rejectsInvalidLayoutBytes() throws Exception {
        LayoutStudioArchive.encode(Collections.singletonMap("keyboard_layout_symbols", new byte[]{1, 2}));
    }
}
