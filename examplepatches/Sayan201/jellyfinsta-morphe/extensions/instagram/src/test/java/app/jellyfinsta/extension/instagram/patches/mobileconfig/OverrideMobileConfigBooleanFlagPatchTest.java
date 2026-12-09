package app.jellyfinsta.extension.instagram.patches.mobileconfig;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.Map;

import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class OverrideMobileConfigBooleanFlagPatchTest {

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @Test
    public void extracts12BitAnd16BitFlagIds() {
        long legacySpec = (20L << 16); // bit 62 = 0 -> 12-bit mask
        assertEquals(20L, OverrideMobileConfigBooleanFlagPatch.getMobileConfigFlagId(legacySpec));

        long wideSpec = (1L << 62) | (0x1234L << 16); // bit 62 = 1 -> 16-bit mask
        assertEquals(0x1234L, OverrideMobileConfigBooleanFlagPatch.getMobileConfigFlagId(wideSpec));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void overridesRegisteredFlagsAndLeavesOthersNull() throws Exception {
        Field field = OverrideMobileConfigBooleanFlagPatch.class.getDeclaredField("OVERRIDES");
        field.setAccessible(true);
        Map<String, Boolean> map = (Map<String, Boolean>) field.get(null);
        map.put("58467::20", false);
        map.put("99999::1", true);

        long threadsSpec = (20L << 16);
        assertFalse(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(threadsSpec, 58467));
        assertTrue(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(1L << 16, 99999));
        assertNull(OverrideMobileConfigBooleanFlagPatch.overrideBooleanFlag(9L << 16, 71567));
    }
}
