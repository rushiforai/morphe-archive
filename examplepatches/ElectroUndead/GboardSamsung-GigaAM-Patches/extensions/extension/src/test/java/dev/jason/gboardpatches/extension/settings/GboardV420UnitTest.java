package dev.jason.gboardpatches.extension.settings;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;

public final class GboardV420UnitTest {

    @Test
    public void whatsNewResolvesAllMissedReleasesWhenSkippingVersions() {
        List<GboardWhatsNewSheet.ReleaseEntry> from417 =
                GboardWhatsNewSheet.resolveReleasesToDisplay("4.17.1");
        Assert.assertEquals(8, from417.size());
        Assert.assertEquals("4.25.0", from417.get(0).version);
        Assert.assertEquals("4.24.0", from417.get(1).version);
        Assert.assertEquals("4.23.0", from417.get(2).version);
        Assert.assertEquals("4.22.0", from417.get(3).version);
        Assert.assertEquals("4.21.0", from417.get(4).version);
        Assert.assertEquals("4.20.0", from417.get(5).version);
        Assert.assertEquals("4.19.0", from417.get(6).version);
        Assert.assertEquals("4.18.0", from417.get(7).version);

        List<GboardWhatsNewSheet.ReleaseEntry> from418 =
                GboardWhatsNewSheet.resolveReleasesToDisplay("4.18.1");
        Assert.assertEquals(7, from418.size());
        Assert.assertEquals("4.25.0", from418.get(0).version);
        Assert.assertEquals("4.24.0", from418.get(1).version);
        Assert.assertEquals("4.23.0", from418.get(2).version);
        Assert.assertEquals("4.22.0", from418.get(3).version);
        Assert.assertEquals("4.21.0", from418.get(4).version);
        Assert.assertEquals("4.20.0", from418.get(5).version);
        Assert.assertEquals("4.19.0", from418.get(6).version);

        List<GboardWhatsNewSheet.ReleaseEntry> from420 =
                GboardWhatsNewSheet.resolveReleasesToDisplay("4.20.0");
        Assert.assertEquals(5, from420.size());
        Assert.assertEquals("4.25.0", from420.get(0).version);
        Assert.assertEquals("4.24.0", from420.get(1).version);
        Assert.assertEquals("4.23.0", from420.get(2).version);
        Assert.assertEquals("4.22.0", from420.get(3).version);
        Assert.assertEquals("4.21.0", from420.get(4).version);

        List<GboardWhatsNewSheet.ReleaseEntry> fresh =
                GboardWhatsNewSheet.resolveReleasesToDisplay(null);
        Assert.assertEquals(1, fresh.size());
        Assert.assertEquals("4.25.0", fresh.get(0).version);
    }

    @Test
    public void customKeySoundPackAndCustomColorParsingWork() {
        Assert.assertTrue(GboardKeySoundsEngine.isSupportedAudioName("key.ogg"));
        Assert.assertTrue(GboardKeySoundsEngine.isSupportedAudioName("RETRO_BACK.WAV"));
        Assert.assertFalse(GboardKeySoundsEngine.isSupportedAudioName("readme.txt"));
        int[] colors = GboardKeyEffectsSettings.parseCustomColors("#FF0000, #00FF00, #0000FF, #FFFF00");
        Assert.assertEquals(4, colors.length);
    }
}
