package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.layout.ScreenWatch;

/** The Nocturne look: its table holds the names Twitch still has, and the app's start lays it over only while on. */
public class NocturneTest {
    private static final String OWNER = "tv.twitch.android.app";

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Switches.reset();
        // A start that laid the table leaves no trace for the next test: Nocturne's type and its screen watch.
        NocturneFitTest.laid(false);
        Field watched = ScreenWatch.class.getDeclaredField("watched");
        watched.setAccessible(true);
        watched.set(null, null);
        Field looks = ScreenWatch.class.getDeclaredField("LOOKS");
        looks.setAccessible(true);
        ((List<?>) looks.get(null)).clear();
    }

    /** Twitch's resources as 32.2.0 numbers them, without roobert_heavy and text_alt (a later Twitch dropped them). */
    private static Resources twitch() {
        Resources resources = mock(Resources.class);
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(0);
        int color = 0x7f060000;
        for (Object[] each : Nocturne.COLORS) {
            if (!each[0].equals("text_alt")) when(resources.getIdentifier((String) each[0], "color", OWNER)).thenReturn(++color);
        }
        for (Object[] each : Nocturne.NIGHT_GREYS) when(resources.getIdentifier((String) each[0], "color", OWNER)).thenReturn(++color);
        int font = 0x7f0a0000;
        for (String name : new String[] {"inter_regular", "inter_semibold", "inter_regularitalic", "roobert_light", "roobert_regular",
            "roobert_medium", "roobert_semibold", "roobert_bold", "roobert_lightitalic", "roobert_regularitalic", "roobert_mediumitalic"}) {
            when(resources.getIdentifier(name, "font", OWNER)).thenReturn(++font);
        }
        when(resources.getResourceTypeName(anyInt())).thenAnswer(asked -> {
            if ((int) asked.getArgument(0) == 0x7f010000) return "anim";
            throw new Resources.NotFoundException();
        });
        return resources;
    }

    @Test
    public void theTableGivesEachNameItsNightDayOrInterValue() {
        ArscReader read = new ArscReader(Nocturne.table(twitch(), OWNER).bytes());
        assertEquals(0x7f, read.packageId);
        assertEquals(OWNER, read.packageName);
        assertEquals("anim", read.types.get(0));
        assertEquals("violatv_unused_2", read.types.get(1));
        assertEquals("color", read.types.get(5));
        assertEquals("font", read.types.get(9));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.BG}, read.values.get("color/background_body@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_BG}, read.values.get("color/background_body@0"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.TX1}, read.values.get("color/text_base@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, 0xD90C0B11}, read.values.get("color/transparent_background@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, 0xFF0E0D13}, read.values.get("color/hinted_grey_1@32"));
        // Twitch's raw purple (the Log In circle) and its accent fill (the callout above chat) carry white: the deep
        // accent by night, the day accent by day, never Twitch's purple beside Nocturne's.
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DEEP}, read.values.get("color/twitch_purple@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_ACC}, read.values.get("color/twitch_purple@0"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DEEP}, read.values.get("color/background_accent@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_ACC}, read.values.get("color/background_accent@0"));
        assertNull("a grey keeps its light mode value", read.values.get("color/hinted_grey_1@0"));
        assertNull("a name Twitch dropped is left out", read.values.get("color/text_alt@32"));
        assertArrayEquals(new int[] {ResourceTable.REFERENCE, 0x7f0a0002}, read.values.get("font/roobert_semibold@0"));
        assertArrayEquals(new int[] {ResourceTable.REFERENCE, 0x7f0a0001}, read.values.get("font/roobert_light@0"));
        assertArrayEquals("chat's medium lines read as Nocturne's body, 400", new int[] {ResourceTable.REFERENCE, 0x7f0a0001},
            read.values.get("font/roobert_medium@0"));
        assertNull("no Inter for a Roobert Twitch dropped", read.values.get("font/roobert_heavy@0"));
        assertFalse(read.values.containsKey("font/inter_regular@0"));
    }

    @Test
    public void theBottomBarsTabShownTakesTheAccentWhileItsOtherTabsTakeTheMainText() {
        // Twitch's other tabs read bottom_tab_inactive, which is text_base: the tab shown must differ from it.
        ArscReader read = new ArscReader(Nocturne.table(twitch(), OWNER).bytes());
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.ACC}, read.values.get("color/bottom_tab_active@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_ACC}, read.values.get("color/bottom_tab_active@0"));
        assertNotEquals(read.values.get("color/text_base@32")[1], read.values.get("color/bottom_tab_active@32")[1]);
        assertNotEquals(read.values.get("color/text_base@0")[1], read.values.get("color/bottom_tab_active@0")[1]);
    }

    @Test
    public void aChannelsFollowAndTheThemesAccentTakeNocturnesNotTwitchsPurple() {
        ArscReader read = new ArscReader(Nocturne.table(twitch(), OWNER).bytes());
        // The filled button a channel's page puts Follow on, in Twitch's white: the deep accent by night.
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DEEP}, read.values.get("color/button_background_default@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_ACC}, read.values.get("color/button_background_default@0"));
        // The theme's accent (Browse's tab underline) and a text button's label, as Nocturne's other accents.
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.ACC}, read.values.get("color/background_accent_alt@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.DAY_ACC}, read.values.get("color/background_accent_alt@0"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.ACC}, read.values.get("color/button_label_text@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, Nocturne.ACC_PRESSED}, read.values.get("color/background_button_brand_hover@32"));
    }

    @Test
    public void everyNocturneTextReadsOnItsBackgrounds() {
        // Design principle 7: every text stands out by 4.5 to 1 on the surfaces it sits on.
        for (int text : new int[] {Nocturne.TX1, Nocturne.TX2, Nocturne.TX3, Nocturne.ACC}) {
            for (int surface : new int[] {Nocturne.BG, Nocturne.S1, Nocturne.S2}) {
                assertTrue(Integer.toHexString(text), ReadableNames.contrast(text, surface) >= 4.5);
            }
        }
        for (int text : new int[] {Nocturne.DAY_TX1, Nocturne.DAY_TX2, Nocturne.DAY_TX3, Nocturne.DAY_ACC}) {
            for (int surface : new int[] {Nocturne.DAY_BG, Nocturne.DAY_S1, Nocturne.DAY_S2}) {
                assertTrue(Integer.toHexString(text), ReadableNames.contrast(text, surface) >= 4.5);
            }
        }
        assertTrue(ReadableNames.contrast(Nocturne.ACC_TX, Nocturne.ACC) >= 4.5);
        assertTrue(ReadableNames.contrast(Nocturne.ACC_TX, Nocturne.ACC_PRESSED) >= 4.5);
        assertTrue(ReadableNames.contrast(Nocturne.DAY_ACC_TX, Nocturne.DAY_ACC) >= 4.5);
        assertTrue(ReadableNames.contrast(Nocturne.DAY_ACC_TX, Nocturne.DAY_ACC_PRESSED) >= 4.5);
        // The deep fill carries Twitch's white, and stands from the screen as Twitch's purple does (4.25 to 1).
        assertTrue(ReadableNames.contrast(0xFFFFFFFF, Nocturne.DEEP) >= 4.5);
        assertTrue(ReadableNames.contrast(Nocturne.DEEP, Nocturne.BG) >= 4.25);
        assertTrue(ReadableNames.contrast(Nocturne.TX1, Nocturne.SELECTED) >= 4.5);
        assertTrue(ReadableNames.contrast(Nocturne.DAY_TX1, Nocturne.DAY_SELECTED) >= 4.5);
    }

    private static Application app(Resources resources, File cache, String install) {
        Application app = mock(Application.class);
        when(app.getResources()).thenReturn(resources);
        ApplicationInfo info = new ApplicationInfo();
        info.sourceDir = install;
        when(app.getApplicationInfo()).thenReturn(info);
        when(resources.getResourcePackageName(anyInt())).thenReturn(OWNER);
        when(app.getCacheDir()).thenReturn(cache);
        return app;
    }

    @Test
    public void theStartLaysTheTableOverTheAppsResourcesOnlyWhileOn() throws Exception {
        File cache = Files.createTempDirectory("nocturne").toFile();
        Resources resources = twitch();
        Switches.set(Features.INTERFACE_NOCTURNE, false);
        Application off = app(resources, cache, "/data/app/a/base.apk");
        Nocturne.start(off);
        verify(resources, never()).addLoaders(any(ResourcesLoader[].class));
        assertFalse(Nocturne.laid());
        verify(off, never()).registerActivityLifecycleCallbacks(any());

        Switches.set(Features.INTERFACE_NOCTURNE, true);
        Application on = app(resources, cache, "/data/app/a/base.apk");
        Nocturne.start(on);
        verify(resources).addLoaders(any(ResourcesLoader[].class));
        // Inter in Roobert's place: the texts Twitch sized for Roobert are fitted on each screen after its layouts.
        assertTrue(Nocturne.laid());
        verify(on).registerActivityLifecycleCallbacks(any());
        assertEquals("the table stays in the cache, and nothing else", 1, cache.list().length);

        // The next start reads the table back without asking for a single name.
        Resources again = twitch();
        Nocturne.start(app(again, cache, "/data/app/a/base.apk"));
        verify(again, never()).getIdentifier(anyString(), anyString(), anyString());
        verify(again).addLoaders(any(ResourcesLoader[].class));

        // Another install (an update of Twitch or ViolaTV) builds it anew, and the old table goes.
        File mine = new File(cache, "other.txt");
        assertTrue(mine.createNewFile());
        String before = cache.list()[0].equals("other.txt") ? cache.list()[1] : cache.list()[0];
        Resources updated = twitch();
        Nocturne.start(app(updated, cache, "/data/app/b/base.apk"));
        verify(updated).addLoaders(any(ResourcesLoader[].class));
        assertFalse(new File(cache, before).exists());
        assertTrue("files not Nocturne's stay", mine.exists());
        assertEquals(2, cache.list().length);

        Resources empty = mock(Resources.class);
        Nocturne.start(app(empty, cache, "/data/app/c/base.apk"));
        verify(empty, never()).addLoaders(any(ResourcesLoader[].class));
        for (File each : cache.listFiles()) each.delete();
        cache.delete();
    }

    @Test
    public void aTableItCannotWriteOrReadIsAFailureAndGoes() throws Exception {
        File cache = Files.createTempDirectory("nocturne").toFile();
        File missing = new File(cache, "gone");
        assertThrows(IOException.class, () -> Nocturne.start(app(twitch(), missing, "/data/app/a/base.apk")));

        // A table that cannot be renamed into place (something else holds its name) is left out for this start.
        Application app = app(twitch(), cache, "/data/app/a/base.apk");
        String name = Nocturne.tableFile(app(twitch(), cache, "/data/app/a/base.apk"), twitch(), OWNER).getName();
        new File(cache, name).delete();
        File blocker = new File(cache, name);
        assertTrue(blocker.mkdir());
        assertTrue(new File(blocker, "inside").createNewFile());
        assertNull(Nocturne.tableFile(app, twitch(), OWNER));
        assertTrue("the old table goes, not one being put in place", new File(blocker, "inside").exists());
        assertFalse("the written table goes when it cannot take its name", new File(cache, "violatv-nocturne-0.tmp").exists());

        try (MockedStatic<ResourcesProvider> provider = mockStatic(ResourcesProvider.class)) {
            provider.when(() -> ResourcesProvider.loadFromTable(any(), any())).thenThrow(new IOException("bad table"));
            new File(blocker, "inside").delete();
            blocker.delete();
            File older = new File(cache, "violatv-nocturne-0ld.arsc");
            File other = new File(cache, "violatv-nocturne-77.tmp");
            assertTrue(older.createNewFile());
            assertTrue(other.createNewFile());
            assertThrows(IOException.class, () -> Nocturne.start(app));
            assertFalse("the next start builds it anew", new File(cache, name).exists());
            assertFalse("an older table goes", older.exists());
            assertTrue("another process's table being written stays", other.exists());
        }
        for (File each : cache.listFiles()) each.delete();
        cache.delete();
    }

    @Test
    public void theStartFitsTwitchsTextsSizedForRoobertOnEachScreen() throws Exception {
        File cache = Files.createTempDirectory("nocturne").toFile();
        Nocturne.start(app(twitch(), cache, "/data/app/a/base.apk"));
        Field field = ScreenWatch.class.getDeclaredField("LOOKS");
        field.setAccessible(true);
        List<?> looks = (List<?>) field.get(null);
        assertEquals(1, looks.size());
        // The look it put on each screen's layouts is NocturneFit's: the time live Inter cuts is fitted.
        FitBench.reset();
        try (FitBench bench = new FitBench(FitBench.letters(600))) {
            FitBench.Text time = bench.new Text(android.widget.Chronometer.class, FitBench.id("stream_uptime_label"), bench.inter,
                NocturneFitTest.SIZE, "3:35:55");
            when(time.view.getMaxEms()).thenReturn(4);
            when(time.view.getLineHeight()).thenReturn(NocturneFitTest.LINE);
            when(time.view.getCompoundPaddingLeft()).thenReturn(NocturneFitTest.DOT);
            ((ScreenWatch.Look) looks.get(0)).look(FitBench.activity(), FitBench.decor(bench.resources, time.view));
            assertTrue(time.spacing < 0);
        } finally {
            FitBench.reset();
        }
    }

    @Test
    public void aFailedLookIsOff() {
        assertTrue(Nocturne.on());
        Guard.failed(Features.INTERFACE_NOCTURNE, new IllegalStateException("no"));
        assertFalse(Nocturne.on());
    }
}
