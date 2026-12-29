package app.morphe.extension.swiftkey.mods.layout;

import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CustomKeyActionsTest {

    @Test
    public void resolveActionCodeMapsAllModTokensAndLegacyEnRu() {
        assertEquals(CustomKeyActions.CODE_LANG_SWITCH,
                CustomKeyActions.resolveActionCode("?", List.of(CustomKeyActions.TOKEN_LANG_SWITCH)));
        assertEquals(CustomKeyActions.CODE_LANG_SWITCH,
                CustomKeyActions.resolveActionCode("En", null));
        assertEquals(CustomKeyActions.CODE_LANG_SWITCH,
                CustomKeyActions.resolveActionCode("Ru", Collections.emptyList()));
        assertEquals(CustomKeyActions.CODE_NONE,
                CustomKeyActions.resolveActionCode("icon_LayoutSwitchingKey", Collections.emptyList()));

        assertEquals(CustomKeyActions.CODE_COPY,
                CustomKeyActions.resolveActionCode("Коп", List.of(CustomKeyActions.TOKEN_COPY)));
        assertEquals(CustomKeyActions.CODE_PASTE,
                CustomKeyActions.resolveActionCode("Вст", List.of(CustomKeyActions.TOKEN_PASTE)));
        assertEquals(CustomKeyActions.CODE_CUT,
                CustomKeyActions.resolveActionCode("Выр", List.of(CustomKeyActions.TOKEN_CUT)));
        assertEquals(CustomKeyActions.CODE_SELECT_ALL,
                CustomKeyActions.resolveActionCode("Всё", List.of(CustomKeyActions.TOKEN_SELECT_ALL)));
        assertEquals(CustomKeyActions.CODE_UNDO,
                CustomKeyActions.resolveActionCode("↶", List.of(CustomKeyActions.TOKEN_UNDO)));
        assertEquals(CustomKeyActions.CODE_REDO,
                CustomKeyActions.resolveActionCode("↷", List.of(CustomKeyActions.TOKEN_REDO)));
        assertEquals(CustomKeyActions.CODE_CURSOR_START,
                CustomKeyActions.resolveActionCode("⇤", List.of(CustomKeyActions.TOKEN_HOME)));
        assertEquals(CustomKeyActions.CODE_CURSOR_END,
                CustomKeyActions.resolveActionCode("⇥", List.of(CustomKeyActions.TOKEN_END)));
        assertEquals(CustomKeyActions.CODE_DELETE_WORD,
                CustomKeyActions.resolveActionCode("⌫w", List.of(CustomKeyActions.TOKEN_DEL_WORD)));
        assertEquals(CustomKeyActions.CODE_VOICE,
                CustomKeyActions.resolveActionCode("🎤", List.of(CustomKeyActions.TOKEN_VOICE)));
        assertEquals(CustomKeyActions.CODE_CLIPBOARD,
                CustomKeyActions.resolveActionCode("Буф", List.of(CustomKeyActions.TOKEN_CLIPBOARD)));
        assertEquals(CustomKeyActions.CODE_TEXT_EDITOR,
                CustomKeyActions.resolveActionCode("Ред", List.of(CustomKeyActions.TOKEN_EDITOR)));
        assertEquals(CustomKeyActions.CODE_HIDE_KEYBOARD,
                CustomKeyActions.resolveActionCode("⌄", List.of(CustomKeyActions.TOKEN_HIDE)));
    }

    @Test
    public void isCustomActionCodeBounds() {
        for (int code = -9001; code >= -9013; code--) {
            assertTrue("Expected custom code true for " + code, CustomKeyActions.isCustomActionCode(code));
        }
        assertFalse(CustomKeyActions.isCustomActionCode(CustomKeyActions.CODE_LANG_SWITCH));
        assertFalse(CustomKeyActions.isCustomActionCode(0));
        assertFalse(CustomKeyActions.isCustomActionCode(1));
        assertFalse(CustomKeyActions.isCustomActionCode(17));
        assertFalse(CustomKeyActions.isCustomActionCode(-22));
    }

    @Test
    public void applyActionAndDetectRoundTripForEverySpec() throws Exception {
        List<CustomKeyActions.ActionSpec> specs = CustomKeyActions.allSpecs();
        assertTrue("Expected at least 25 action specs", specs.size() >= 25);

        for (boolean isRu : new boolean[]{true, false}) {
            for (CustomKeyActions.ActionSpec spec : specs) {
                SwiftKeyLayoutCodec.Key key = new SwiftKeyLayoutCodec.Key(
                        null, "", null, "", "a", "", 9.09, (byte) 1, null, null);
                CustomKeyActions.applyAction(key, spec, isRu);
                assertEquals(34, key.prefix.length);

                CustomKeyActions.ActionSpec detected = CustomKeyActions.detectSpec(key);
                assertNotNull("Expected detected spec for " + spec.id, detected);
                assertEquals("Mismatch for spec " + spec.id + " (ru=" + isRu + ")", spec.id, detected.id);

                // Binary codec round-trip
                SwiftKeyLayoutCodec.Row row = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0, List.of(key));
                SwiftKeyLayoutCodec.Layout layout = new SwiftKeyLayoutCodec.Layout(null, List.of(row), new byte[0]);
                byte[] serialized = SwiftKeyLayoutCodec.serializeZlib(layout);
                SwiftKeyLayoutCodec.Layout reparsed = SwiftKeyLayoutCodec.parseZlib(serialized);
                SwiftKeyLayoutCodec.Key k2 = reparsed.rows.get(0).keys.get(0);
                assertEquals(key.action, k2.action);
                assertEquals(key.label, k2.label);
                assertEquals(key.hint, k2.hint);
                assertEquals(key.keyType(), k2.keyType());
                assertEquals(spec.id, CustomKeyActions.detectSpec(k2).id);
            }
        }
    }
}
