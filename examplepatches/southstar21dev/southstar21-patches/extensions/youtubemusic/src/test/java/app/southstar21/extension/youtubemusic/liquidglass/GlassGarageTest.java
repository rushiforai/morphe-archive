package app.southstar21.extension.youtubemusic.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.bar.CommunityLooks;
import app.southstar21.extension.shared.bar.GarageItem;
import app.southstar21.extension.shared.bar.LookCode;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.youtubemusic.settings.TestPreferences;

/** What the kit is handed. Its insides are its own package's, so they are reached by reflection. */
public class GlassGarageTest {
    private GlassGarage garage;

    @Before
    public void setUp() throws Exception {
        TestPreferences prefs = TestPreferences.load(new HashMap<>());
        NavbarStyle.reload();
        // The kit as init() leaves it, without a phone.
        Method app = GlassGarage.class.getDeclaredMethod("app");
        app.setAccessible(true);
        Method use = BarKit.class.getDeclaredMethod("use", BarApp.class,
                android.content.SharedPreferences.class, android.content.SharedPreferences.class);
        use.setAccessible(true);
        use.invoke(null, app.invoke(null), prefs, prefs);
        garage = GlassGarage.of(null);
    }

    @After
    public void tearDown() {
        TestPreferences.unload();
        NavbarStyle.reload();
    }

    private static Object read(Object from, Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(from);
    }

    /** "Edge only" is kept under a key the kit has too, as another type: its card must never read that one. */
    @Test
    public void theCardHearsOfAChangeWithoutTheKitsOwnSettings() {
        GlassLook.store(with(GlassLook.EDGE_ONLY, 1));
        int[] heard = {0};
        garage.watch(() -> heard[0]++);
        GlassLook.store(with(GlassLook.HEIGHT, 70));
        assertTrue(heard[0] > 0);
        garage.unwatch(() -> { });
        int before = heard[0];
        GlassLook.store(with(GlassLook.HEIGHT, 72));
        assertEquals(before, heard[0]);
    }

    private static Map<String, Integer> with(String key, int value) {
        Map<String, Integer> look = GlassLook.stored();
        look.put(key, value);
        return look;
    }

    @Test
    public void itsPagesListEveryValueOnce() throws Exception {
        Set<String> listed = new HashSet<>();
        for (GarageItem.Category category : garage.categories()) {
            for (Object item : (List<?>) read(category, GarageItem.Category.class, "items")) {
                Setting setting = (Setting) read(item, GarageItem.class, "setting");
                assertTrue(setting.key, listed.add(setting.key));
            }
        }
        Set<String> all = new HashSet<>(GlassLook.RANGES.keySet());
        all.add(GlassLook.LIGHTWEIGHT);
        assertEquals(all, listed);
    }

    /** New users get the southstar21 lens (the patch option's own default), and can pick iOS. */
    @Test
    public void theFirstLookIsSouthstar21AndAnUntouchedBarMatchesOne() {
        assertEquals("southstar21", garage.looks().keySet().iterator().next());
        assertEquals(1, (int) garage.looks().get("southstar21").get(GlassLook.DROP));
        assertEquals(0, (int) garage.looks().get("iOS").get(GlassLook.DROP));
        assertEquals(1, (int) garage.defaults().get(GlassLook.DROP));
    }

    @Test
    public void readyMadeLooksAreInRangeAndDiffer() {
        Set<Map<String, Integer>> seen = new HashSet<>();
        assertTrue(garage.looks().size() >= 5);
        for (Map<String, Integer> look : garage.looks().values()) {
            assertTrue(seen.add(look));
            for (Map.Entry<String, Integer> e : look.entrySet()) {
                GlassLook.Range range = GlassLook.RANGES.get(e.getKey());
                assertNotNull(e.getKey(), range);
                assertEquals(e.getKey(), range.clamp(e.getValue()), (int) e.getValue());
            }
        }
    }

    private static Object call(LookCode code, String name, Class<?> type, Object argument) throws Exception {
        Method method = LookCode.class.getDeclaredMethod(name, type);
        method.setAccessible(true);
        return method.invoke(code, argument);
    }

    @Test
    public void codesBringEveryLookBack() throws Exception {
        LookCode codes = garage.codes();
        for (Map<String, Integer> look : garage.looks().values()) {
            Map<String, Integer> values = garage.defaults();
            values.putAll(look);
            String code = (String) call(codes, "write", Map.class, values);
            assertTrue(code, code.startsWith("SS21-MG1-"));
            @SuppressWarnings("unchecked")
            Map<String, Integer> back = (Map<String, Integer>) call(codes, "read", String.class, code);
            for (Map.Entry<String, Integer> e : back.entrySet()) assertEquals(e.getKey(), values.get(e.getKey()), e.getValue());
            // The glass that draws it stays as it is.
            assertTrue(!back.containsKey(GlassLook.LIGHTWEIGHT));
        }
    }

    @Test
    public void anotherAppsCodeIsTurnedDown() throws Exception {
        for (String other : new String[]{"SS21-G1-Q900-1PMQ-0NM5-Q8Q", "SS21-YG1-0000-0000"}) {
            try {
                call(garage.codes(), "read", String.class, other);
                fail(other);
            } catch (InvocationTargetException e) {
                assertTrue(e.getCause().getMessage(), e.getCause().getMessage().contains("YouTube Music"));
            }
        }
    }

    /** What a code holds, in its order. The server has the same list: change neither. */
    private static final String FIELDS = "southstar21_style,0,1,1 blur,0,40,4 refraction,0,100,60 opacity,0,100,55 vibrancy,50,200,125 "
            + "edge_clarity,0,100,55 edge_colors,0,100,50 shadow,0,100,50 height,56,80,64 side_margin,0,24,8 "
            + "bottom_gap,4,24,8 roundness,10,100,100 tab_inset,9,24,9 selection_shade,0,300,100 "
            + "selection_width,0,18,10 selection_inset,0,10,4 drop_size,100,150,130 song_opacity,0,100,55 "
            + "song_height,48,64,48 ring,0,7,0";

    @Test
    public void theCodesFieldsNeverChange() throws Exception {
        StringBuilder fields = new StringBuilder();
        for (LookCode.Field field : (LookCode.Field[]) read(garage.codes(), LookCode.class, "fields")) {
            if (fields.length() > 0) fields.append(' ');
            fields.append((String) read(field, LookCode.Field.class, "key"));
            for (String part : new String[]{"min", "max", "base"}) fields.append(',').append(read(field, LookCode.Field.class, part));
        }
        assertEquals(FIELDS, fields.toString());
    }

    /** Looks the server's own tests have ({@code tests/look-codes.tsv} there), by setting in the alphabet's order. */
    @Test
    public void codesReadAsTheServerSays() {
        String[] keys = {"blur", "bottom_gap", "drop_size", "edge_clarity", "edge_colors", "height", "opacity",
                "refraction", "ring", "roundness", "selection_inset", "selection_shade", "selection_width", "shadow",
                "side_margin", "song_height", "song_opacity", "southstar21_style", "tab_inset", "vibrancy"};
        Object[][] looks = {
                {"SS21-MG1-0000-R38G", 4, 8, 130, 55, 50, 64, 55, 60, 0, 100, 4, 100, 10, 50, 8, 48, 55, 1, 9, 125},
                {"SS21-MG1-ZZZZ-9T9G-S4CP-SPM3-BAM2-1208-01FN-XZG", 39, 15, 108, 25, 54, 76, 97, 36, 7, 52, 0, 65, 2,
                        54, 3, 53, 0, 0, 17, 196},
                {"SS21-MG1-FZVX-K6NY-8Y1A-4V8W-0GQP-B23C-9WC9-G", 38, 4, 103, 65, 40, 76, 62, 53, 1, 43, 1, 246, 11,
                        77, 14, 48, 49, 1, 9, 121},
                {"SS21-MG1-FZZF-5TR2-8X2D-V0QC-E313-F2M5-T4A2-S0", 11, 11, 120, 34, 55, 67, 2, 86, 4, 16, 4, 55, 17,
                        48, 22, 56, 23, 1, 10, 121}};
        CommunityLooks shared = GlassGarage.looksToShare();
        for (Object[] look : looks) {
            Map<String, Integer> values = shared.values((String) look[0]);
            assertEquals(keys.length, values.size());
            for (int i = 0; i < keys.length; i++) assertEquals(look[0] + " " + keys[i], look[i + 1], values.get(keys[i]));
            assertEquals(look[0], shared.canonical((String) look[0]));
        }
    }
}
