package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** A garage for a bar of an app's own, with values, looks and codes of its own. */
public class GarageSourceTest {
    private static final BooleanSetting LIGHT = new BooleanSetting("own_light", "Lightweight", "", false, true);
    private static final IntSetting BLUR = new IntSetting("own_blur", "Blur", "", false, 0, 40, "dp", () -> 12);
    private static final ChoiceSetting RING = new ChoiceSetting("own_ring", "Ring", "", false,
            new String[]{"Red", "White", "Off"}, null, 0);

    private static final class Own extends GarageSource {
        Map<String, Integer> kept = new HashMap<>(defaults());

        @Override
        public String title() {
            return "Glass garage";
        }

        @Override
        public List<GarageItem.Category> categories() {
            return Arrays.asList(new GarageItem.Category("Looks", "grid"),
                    new GarageItem.Category("Glass", "glass", new GarageItem(LIGHT),
                            new GarageItem(BLUR).when(v -> v.value(LIGHT) == 0)),
                    new GarageItem.Category("Mini player", "note", new GarageItem(RING)
                            .hiddenBy(LIGHT, on -> on != 0, "Hidden", "Use full glass", 0)));
        }

        @Override
        public Map<String, Integer> stored() {
            return kept;
        }

        @Override
        public void store(Map<String, Integer> values) {
            kept = new HashMap<>(values);
        }

        @Override
        public Map<String, Map<String, Integer>> looks() {
            Map<String, Integer> frosted = new HashMap<>();
            frosted.put(BLUR.key, 30);
            Map<String, Map<String, Integer>> looks = new HashMap<>();
            looks.put("Frosted", frosted);
            return looks;
        }

        @Override
        public LookCode codes() {
            return LookCode.own("Glass garage > Looks > Load a code", new LookCode.Field(LIGHT.key, 0, 1, 1),
                    new LookCode.Field(BLUR.key, 0, 40, 12), new LookCode.Field(RING.key, 0, 7, 0));
        }

        @Override
        public GarageStage stage(Activity activity, Supplier<Map<String, Integer>> values, Bitmap picture) {
            throw new UnsupportedOperationException();
        }
    }

    private final Own own = new Own();

    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void itsValuesAreOnlyItsOwn() {
        Map<String, Integer> values = own.stored();
        assertEquals(3, values.size());
        assertEquals(12, (int) values.get(BLUR.key));
        assertNull(own.customKey());
        // Nothing went through the kit's settings.
        values = new HashMap<>(values);
        values.put(BLUR.key, 3);
        own.store(values);
        assertEquals(12, BLUR.get());
    }

    @Test
    public void itsLooksHaveNames() {
        assertEquals("Your own mix", own.nameOf(own.stored()));
        assertEquals("Frosted", own.nameOf(own.look("Frosted")));
        assertEquals(1, own.changes(own.look("Frosted"), own.stored()));
        SavedLooks.add("Mine", own.codes().write(own.stored()));
        assertEquals("Mine", own.nameOf(own.stored()));
        // It is this garage's only: the kit's own never see it.
        assertTrue(SavedLooks.all(LookCode.expressive()).isEmpty());
    }

    @Test
    public void itsCodesRoundTripAndSayWhereToGo() throws Exception {
        Map<String, Integer> values = own.look("Frosted");
        values.put(LIGHT.key, 0);
        values.put(RING.key, 2);
        LookCode codes = own.codes();
        String code = codes.write(values);
        assertEquals(values, codes.read(code));
        String shared = codes.shareText("Mine", code);
        assertEquals(values, codes.read(shared));
        assertEquals("Mine", codes.nameFrom(shared));
        assertTrue(shared, shared.contains("Glass garage > Looks > Load a code"));
    }

    @Test
    public void aChoiceFromANewerVersionBecomesTheDefault() {
        Map<String, Integer> values = new HashMap<>(own.stored());
        values.put(RING.key, 6);
        assertEquals(0, (int) own.known(values).get(RING.key));
    }

    @Test
    public void itemsAnswerToTheDraft() {
        GarageItem blur = own.categories().get(1).items.get(1), ring = own.categories().get(2).items.get(0);
        Map<String, Integer> draft = new HashMap<>(own.stored());
        GarageItem.Values values = s -> draft.get(s.key);
        assertFalse(blur.isShown(values));
        assertNotNull(ring.mask(values));
        draft.put(LIGHT.key, 0);
        assertTrue(blur.isShown(values));
        assertNull(ring.mask(values));
    }

    @Test
    public void theSolidBarHasNoLooksToShare() {
        GarageKind solid = GarageKind.SOLID;
        assertNull(solid.codes());
        assertTrue(solid.looks().isEmpty());
        assertEquals("As it comes", solid.nameOf(solid.stored()));
        BarStyle.HEIGHT.set(70);
        assertEquals("Your own mix", solid.nameOf(solid.stored()));
        BarStyle style = solid.style(solid.stored());
        assertTrue(style.solid);
        assertEquals(ExpressiveLayout.NONE, style.expressive);
        assertEquals(70, style.heightDp);
        for (GarageItem.Category category : solid.categories()) assertFalse(category.items.isEmpty());
    }

    @Test
    public void aTabMayHaveNoIconYet() {
        BarTab waiting = new BarTab("home", null, null).spoken("Home");
        assertEquals("", waiting.label);
        assertTrue(waiting.sameAs(new BarTab("home", "", null).spoken("Home")));
        assertFalse(waiting.sameAs(waiting.progress(0.5f)));
        assertFalse(waiting.sameAs(waiting.spoken("Start")));
        assertEquals(3, waiting.badge(3).progress(0.5f).badge);
    }

    @Test
    public void theHeightIsKnownWithoutABar() {
        BarStyle style = GarageKind.SOLID.style(GarageKind.SOLID.stored());
        assertEquals(style.heightDp + style.bottomGapDp, BarController.restingHeight(style, 1f, false));
        BarStyle.HEIGHT.set(48);
        style = GarageKind.SOLID.style(GarageKind.SOLID.stored());
        assertEquals(48 + style.bottomGapDp, BarController.restingHeight(style, 1f, false));
    }

    @Test
    public void anAppMayKeepTheSpaceBelowItself() {
        TestPreferences.install(new TestPreferences.TestApp('X', "X") {
            @Override
            public boolean padsBelow() {
                return true;
            }
        });
        BarStyle style = GarageKind.SOLID.style(GarageKind.SOLID.stored());
        assertEquals(style.heightDp, BarController.restingHeight(style, 1f, false));
        // Its pictures in the settings still float.
        assertEquals(style.heightDp + style.bottomGapDp, BarController.restingHeight(style, 1f, true));
        assertFalse(new GarageItem(BarStyle.BOTTOM_GAP).isShown(s -> 0));
        assertTrue(new GarageItem(BarStyle.HEIGHT).isShown(s -> 0));
    }
}
