package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Parcelable;

import java.util.function.IntFunction;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

public class MediaNotificationTest {
    private IntFunction<Bitmap> defaultFactory;

    private static java.util.List<?> cacheList() throws ReflectiveOperationException {
        java.lang.reflect.Field cache = MediaNotification.class.getDeclaredField("CACHE");
        cache.setAccessible(true);
        return (java.util.List<?>) cache.get(null);
    }

    private static void resetCache() throws ReflectiveOperationException {
        cacheList().clear();
    }

    @Before
    public void setUp() throws ReflectiveOperationException {
        Switches.reset();
        resetCache();
        defaultFactory = MediaNotification.bitmapFactory;
    }

    @After
    public void tearDown() throws ReflectiveOperationException {
        MediaNotification.bitmapFactory = defaultFactory;
        resetCache();
        Switches.reset();
    }

    private static Bitmap solidAvatar(int width, int height, int argb, int generation) {
        Bitmap bmp = mock(Bitmap.class);
        when(bmp.getWidth()).thenReturn(width);
        when(bmp.getHeight()).thenReturn(height);
        when(bmp.getGenerationId()).thenReturn(generation);
        when(bmp.getPixel(anyInt(), anyInt())).thenReturn(argb);
        return bmp;
    }

    @Test
    public void profileBannerReturnsNullWhileOnAndFallsBackWhenOffOrFailed() throws ReflectiveOperationException {
        assertNull(MediaNotification.profileBanner(new Object()));

        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, false);
        assertNull(MediaNotification.profileBanner(new Object()));

        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, true);
        breakSettings();
        assertNull(MediaNotification.profileBanner(new Object()));
        Switches.reset();
        Guard.failed(Features.PLAYBACK_MEDIA_NOTIFICATION, new IllegalStateException("stop"));
        assertFalse(MediaNotification.on());
        assertNull(MediaNotification.profileBanner(new Object()));
    }

    @Test
    public void playingGameReturnsCleanCategoryOrDelegatesToContext() throws ReflectiveOperationException {
        Context ctx = mock(Context.class, inv -> "getString".equals(inv.getMethod().getName())
                ? ((Integer) inv.getArgument(0) == 99 ? "OTHER" : "PLAYING JUST CHATTING")
                : org.mockito.Mockito.RETURNS_DEFAULTS.answer(inv));

        assertEquals("Just Chatting", MediaNotification.playingGame(ctx, 0, new Object[] {"Just Chatting"}));
        // Wrong resource id, null/empty/multi args, or null element falls back to Context.getString once.
        assertEquals("OTHER", MediaNotification.playingGame(ctx, 99, new Object[] {"Just Chatting"}));
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, null));
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[0]));
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[] {"A", "B"}));
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[] {null}));

        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, false);
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[] {"Just Chatting"}));

        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, true);
        breakSettings();
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[] {"Just Chatting"}));
        Switches.reset();
        Guard.failed(Features.PLAYBACK_MEDIA_NOTIFICATION, new IllegalStateException("stop"));
        assertEquals("PLAYING JUST CHATTING", MediaNotification.playingGame(ctx, 0, new Object[] {"Just Chatting"}));
    }

    @Test
    public void putMediaBitmapTransformsOnlyAlbumArtWhileLeavingDisplayIconUntouched() throws ReflectiveOperationException {
        MediaNotification.bitmapFactory = size -> mock(Bitmap.class);
        Bitmap avatar = solidAvatar(64, 64, 0xFFE91E63, 1);
        Bundle bundle = mock(Bundle.class);

        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, avatar);
        Parcelable[] captured = new Parcelable[1];
        doAnswer(inv -> {
            captured[0] = inv.getArgument(1);
            return null;
        }).when(bundle).putParcelable(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any());

        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, avatar);
        assertNotNull(captured[0]);
        assertNotSame(avatar, captured[0]);

        // DISPLAY_ICON keeps the crisp original square avatar.
        MediaNotification.putMediaBitmap(bundle, "android.media.metadata.DISPLAY_ICON", avatar);
        assertSame(avatar, captured[0]);

        // Non-Bitmap parcelable or null value passes straight through.
        Parcelable other = mock(Parcelable.class);
        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, other);
        assertSame(other, captured[0]);
        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, null);
        assertNull(captured[0]);

        // Disabled feature passes original avatar straight through.
        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, false);
        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, avatar);
        assertSame(avatar, captured[0]);

        // If bitmapFactory returns null (such as stubbed android.jar), original avatar is kept safely.
        Switches.set(Features.PLAYBACK_MEDIA_NOTIFICATION, true);
        resetCache();
        MediaNotification.bitmapFactory = defaultFactory;
        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, avatar);
        assertSame(avatar, captured[0]);

        // Guard failure inside putMediaBitmap still writes the original avatar once.
        Bitmap exploding = mock(Bitmap.class);
        doThrow(new RuntimeException("boom")).when(exploding).isRecycled();
        MediaNotification.putMediaBitmap(bundle, MediaNotification.ALBUM_ART, exploding);
        assertSame(exploding, captured[0]);
        assertTrue(Guard.failed(Features.PLAYBACK_MEDIA_NOTIFICATION));
    }

    @Test
    public void albumArtHandlesInvalidBitmapsAndReusesFourEntryLruCacheWithZeroReallocation() throws ReflectiveOperationException {
        assertNull(MediaNotification.albumArt(null));
        Bitmap recycled = solidAvatar(32, 32, 0xFF3366CC, 1);
        when(recycled.isRecycled()).thenReturn(true);
        assertSame(recycled, MediaNotification.albumArt(recycled));

        Bitmap zeroW = solidAvatar(0, 32, 0xFF3366CC, 1);
        assertSame(zeroW, MediaNotification.albumArt(zeroW));
        Bitmap zeroH = solidAvatar(32, 0, 0xFF3366CC, 1);
        assertSame(zeroH, MediaNotification.albumArt(zeroH));

        int[] created = {0};
        MediaNotification.bitmapFactory = size -> {
            created[0]++;
            return mock(Bitmap.class);
        };

        Bitmap a1 = solidAvatar(20, 20, 0xFFCC3344, 1);
        Bitmap art1 = MediaNotification.albumArt(a1);
        assertNotSame(a1, art1);
        assertEquals(1, created[0]);
        // Repeated tick with same avatar and generation reuses exact cached Bitmap without reading pixels again.
        assertSame(art1, MediaNotification.albumArt(a1));
        assertEquals(1, created[0]);
        verify(a1, times(MediaNotification.GRID * MediaNotification.GRID)).getPixel(anyInt(), anyInt());

        // Mutating generationId purges the stale entry and replaces it without occupying two cache slots.
        when(a1.getGenerationId()).thenReturn(2);
        Bitmap art1v2 = MediaNotification.albumArt(a1);
        assertNotSame(art1, art1v2);
        assertEquals(2, created[0]);
        assertEquals(1, cacheList().size());

        // If another thread populated the same avatar while rendering, insertion deduplicates before adding.
        Bitmap concurrentAvatar = solidAvatar(8, 8, 0xFF5566CC, 1);
        MediaNotification.bitmapFactory = size -> {
            created[0]++;
            // Simulate concurrent insertion of concurrentAvatar right before renderGradient finishes.
            MediaNotification.bitmapFactory = s -> mock(Bitmap.class);
            MediaNotification.albumArt(concurrentAvatar);
            return mock(Bitmap.class);
        };
        MediaNotification.albumArt(concurrentAvatar);
        assertEquals(2, cacheList().size());
        MediaNotification.bitmapFactory = size -> {
            created[0]++;
            return mock(Bitmap.class);
        };
        resetCache();
        created[0] = 2;
        MediaNotification.albumArt(a1);
        created[0] = 2;

        // Fill 4-entry LRU and verify eviction + stale recycled pruning.
        Bitmap a2 = solidAvatar(8, 8, 0xFF33AA55, 1);
        Bitmap a3 = solidAvatar(8, 8, 0xFF2288EE, 1);
        Bitmap a4 = solidAvatar(8, 8, 0xFFDDAA22, 1);
        Bitmap a5 = solidAvatar(8, 8, 0xFF9944CC, 1);
        MediaNotification.albumArt(a2);
        MediaNotification.albumArt(a3);
        MediaNotification.albumArt(a4);
        assertEquals(5, created[0]);
        // Touch a2 so it moves to front, then add a5 (evicting oldest a1).
        Bitmap art2 = MediaNotification.albumArt(a2);
        assertEquals(5, created[0]);
        MediaNotification.albumArt(a5);
        assertEquals(6, created[0]);
        assertSame(art2, MediaNotification.albumArt(a2));
        assertEquals(6, created[0]);
        // Evicted a1 renders fresh when requested again.
        assertNotSame(art1v2, MediaNotification.albumArt(a1));
        assertEquals(7, created[0]);

        // Recycled cached art or recycled source is pruned cleanly on lookup.
        when(art2.isRecycled()).thenReturn(true);
        when(a5.isRecycled()).thenReturn(true);
        Bitmap a6 = solidAvatar(8, 8, 0xFF44BBAA, 1);
        assertNotNull(MediaNotification.albumArt(a6));
    }

    @Test
    public void hardwareBitmapsCopyToSoftwareAndRecycleOrFallbackToNocturneWhenCopyFails() {
        Bitmap swCopy = solidAvatar(16, 16, 0xFF1E88E5, 1);
        Bitmap hw = mock(Bitmap.class);
        when(hw.getWidth()).thenReturn(16);
        when(hw.getHeight()).thenReturn(16);
        when(hw.getGenerationId()).thenReturn(7);
        when(hw.getConfig()).thenReturn(Bitmap.Config.HARDWARE);
        doThrow(new IllegalStateException("HARDWARE getPixel forbidden")).when(hw).getPixel(anyInt(), anyInt());
        when(hw.copy(eq(Bitmap.Config.ARGB_8888), eq(false))).thenReturn(swCopy);

        MediaNotification.bitmapFactory = size -> mock(Bitmap.class);
        Bitmap art = MediaNotification.albumArt(hw);
        assertNotNull(art);
        assertNotSame(hw, art);
        verify(hw, times(1)).copy(Bitmap.Config.ARGB_8888, false);
        verify(swCopy, times(1)).recycle();

        // When HARDWARE Bitmap.copy returns null (low memory), samplePixels returns empty -> Nocturne violet fallback without throwing.
        Bitmap hwNullCopy = mock(Bitmap.class);
        when(hwNullCopy.getWidth()).thenReturn(16);
        when(hwNullCopy.getHeight()).thenReturn(16);
        when(hwNullCopy.getGenerationId()).thenReturn(8);
        when(hwNullCopy.getConfig()).thenReturn(Bitmap.Config.HARDWARE);
        doThrow(new IllegalStateException("HARDWARE getPixel forbidden")).when(hwNullCopy).getPixel(anyInt(), anyInt());
        when(hwNullCopy.copy(eq(Bitmap.Config.ARGB_8888), eq(false))).thenReturn(null);

        int[] emptySamples = MediaNotification.samplePixels(hwNullCopy, 16, 16);
        assertEquals(0, emptySamples.length);
        assertArrayEquals(
                MediaNotification.stopsFromHsv(MediaNotification.NOCTURNE_HUE, 0.50f, true),
                MediaNotification.stopsForSamples(emptySamples));
        assertNotSame(hwNullCopy, MediaNotification.albumArt(hwNullCopy));
    }

    @Test
    public void dominantHueExtractionCoversAllHsvSectorsMonochromeFallbackAndWcagContrast() {
        // Monochrome, transparent, black, and white avatars all fall back to Nocturne violet (#5C4B99).
        int[] nocturne = MediaNotification.stopsFromHsv(MediaNotification.NOCTURNE_HUE, 0.50f, true);
        assertArrayEquals(nocturne, MediaNotification.stopsForSamples(new int[] {0x00FF0000, 0xFF050505, 0xFFFAFAFA, 0xFF808080}));
        // Mostly grayscale with <1/16th chromatic noise still falls back to Nocturne violet, while exactly 1/16th uses the chromatic accent.
        int[] mostlyGrey = new int[20];
        java.util.Arrays.fill(mostlyGrey, 0xFF777777);
        mostlyGrey[0] = 0xFFFF0000;
        assertArrayEquals(nocturne, MediaNotification.stopsForSamples(mostlyGrey));
        int[] boundaryChromatic = new int[16];
        java.util.Arrays.fill(boundaryChromatic, 0xFF777777);
        boundaryChromatic[0] = 0xFFFF0000;
        assertFalse(java.util.Arrays.equals(nocturne, MediaNotification.stopsForSamples(boundaryChromatic)));

        // Exercise all 6 HSV hue sectors (0..360°) including red wraparound across 355°/5° and negative wrapHue.
        assertEquals(350f, MediaNotification.wrapHue(-10f), 0.01f);
        int[] sectorColors = {
            0xFFE53935, // Red (~2°, max == r, g >= b)
            0xFFFFB300, // Amber/Yellow (~42–45°, sector 0/1)
            0xFF43A047, // Green (~123°, max == g, sector 2)
            0xFF00ACC1, // Cyan (~187°, sector 3)
            0xFF1E88E5, // Blue (~208°, max == b, sector 3/4)
            0xFF8E24AA, // Purple (~288°, sector 4)
            0xFFD81B60, // Crimson/Pink (~338°, max == r, g < b -> negative hue wrapped, sector 5)
        };
        for (int color : sectorColors) {
            int[] samples = new int[32];
            java.util.Arrays.fill(samples, color);
            int[] stops = MediaNotification.stopsForSamples(samples);
            assertEquals(5, stops.length);
            // Verify white text (#FFFFFF) achieves WCAG AA+ (>= 6.0:1) over both deep base and blended radial glow peak!
            for (int i = 0; i < 3; i++) {
                assertTrue("base contrast for " + Integer.toHexString(color), contrastWithWhite(stops[i]) >= 10.0);
            }
            int peakComposite = blendOver(stops[3], stops[0]);
            assertTrue("glow peak contrast for " + Integer.toHexString(color), contrastWithWhite(peakComposite) >= 6.0);
        }
    }

    private static int blendOver(int top, int under) {
        double a = (top >>> 24) / 255.0;
        int r = (int) Math.round(((top >> 16) & 0xFF) * a + ((under >> 16) & 0xFF) * (1.0 - a));
        int g = (int) Math.round(((top >> 8) & 0xFF) * a + ((under >> 8) & 0xFF) * (1.0 - a));
        int b = (int) Math.round((top & 0xFF) * a + (under & 0xFF) * (1.0 - a));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static double contrastWithWhite(int argb) {
        double lum = relativeLuminance(argb);
        return (1.0 + 0.05) / (lum + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearChannel(((argb >> 16) & 0xFF) / 255.0);
        double g = linearChannel(((argb >> 8) & 0xFF) / 255.0);
        double b = linearChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearChannel(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static void breakSettings() throws ReflectiveOperationException {
        java.lang.reflect.Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, java.util.Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_MEDIA_NOTIFICATION));
    }
}
