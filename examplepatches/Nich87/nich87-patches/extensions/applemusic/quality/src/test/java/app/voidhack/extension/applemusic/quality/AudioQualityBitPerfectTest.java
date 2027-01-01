package app.voidhack.extension.applemusic.quality;

import app.voidhack.extension.applemusic.quality.AudioQualityModels.UsbMixerOption;

import org.junit.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_16BIT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_24BIT_PACKED;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_32BIT;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AudioQualityBitPerfectTest {
    @Test
    public void rejectedNativePcm16CanUseAdvertisedStereoPcm32AtTheSameRate() {
        var native16 = new UsbMixerOption(false, ENCODING_PCM_16BIT, 44100, 12);
        var wide32 = new UsbMixerOption(false, ENCODING_PCM_32BIT, 44100, 12);
        var options = new ArrayList<>(Arrays.asList(
                new UsbMixerOption(false, ENCODING_PCM_16BIT, 48000, 12),
                new UsbMixerOption(false, ENCODING_PCM_24BIT_PACKED, 44100, 4),
                native16, new UsbMixerOption(false, ENCODING_PCM_16BIT, 44100, 12), wide32));
        assertEquals(native16, AudioQualityModels.selectBestUsbMixerOption(
                options, 44100, 12, 16, ENCODING_PCM_16BIT, true));
        assertEquals(wide32, AudioQualityBitPerfect.nextMixerAfterRejection(
                options, native16, 16, ENCODING_PCM_16BIT));
        assertNull(AudioQualityBitPerfect.nextMixerAfterRejection(options, wide32, 16, ENCODING_PCM_16BIT));
    }

    @Test
    public void rejectedBitPerfectCanUseDefaultBehaviorWithoutNarrowingTheSink() {
        var exclusive = new UsbMixerOption(true, ENCODING_PCM_32BIT, 44100, 12);
        var standard = new UsbMixerOption(false, ENCODING_PCM_32BIT, 44100, 12);
        var options = new ArrayList<>(Arrays.asList(exclusive, standard,
                new UsbMixerOption(false, ENCODING_PCM_16BIT, 44100, 12)));
        assertEquals(standard, AudioQualityBitPerfect.nextMixerAfterRejection(
                options, exclusive, 16, ENCODING_PCM_32BIT));
        assertNull(AudioQualityBitPerfect.nextMixerAfterRejection(options, standard, 16, ENCODING_PCM_32BIT));
    }

    @Test
    public void partialPcmWriteSurvivesBluetoothAndUsbToUsbRouteChanges() {
        for (boolean anotherUsb : new boolean[]{false, true}) {
            var profile = new AudioQualityBitPerfect.MixerProfile(7, 1, null, null, null, null);
            var session = new AudioQualityBitPerfect.ActiveTrackSession(
                    AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_32BIT, 2, true, profile);
            assertFalse(session.onRouteChanged(true, 7));
            assertTrue(session.activeOn(7));
            assertFalse(session.activeOn(8));
            ByteBuffer src = ByteBuffer.wrap(new byte[]{1, 2, 3, 4, 5, 6, 7, 8});
            ByteBuffer output = session.conversion.prepare(src, src.remaining());
            ByteBuffer received = ByteBuffer.allocate(16);
            assertEquals(16, output.remaining());
            for (int i = 0; i < 4; i++) received.put(output.get());
            assertEquals(0, session.conversion.finishWrite(src, 4));
            assertTrue(session.onRouteChanged(anotherUsb, 8));
            assertFalse(session.activeOn(7));
            assertFalse(session.activeOn(8));
            for (int remaining : new int[]{4, 8}) {
                output = session.conversion.prepare(src, src.remaining());
                assertEquals(remaining, output.remaining());
                received.put(output);
                assertEquals(4, session.conversion.finishWrite(src, remaining));
            }
            assertFalse(src.hasRemaining());
            assertArrayEquals(new byte[]{0, 0, 1, 2, 0, 0, 3, 4, 0, 0, 5, 6, 0, 0, 7, 8}, received.array());
        }
    }

    @Test
    public void failedTrackRestoresPreviousProfileImmediatelyThenClearsOnRelease() {
        List<Integer> applied = new ArrayList<>();
        var mixer = new AudioQualityBitPerfect.PreferredMixer<Integer>((old, next) -> applied.add(next));
        Integer first = 44_100;
        assertTrue(mixer.select(first));
        mixer.onOpened();
        assertTrue(mixer.select(48_000));
        assertTrue(mixer.onFallback(first));
        assertEquals(Arrays.asList(44_100, 48_000, 44_100), applied);
        assertTrue(mixer.onRelease(null));
        assertEquals(Arrays.asList(44_100, 48_000, 44_100, null), applied);
        assertFalse(mixer.onRelease(null));
    }

    @Test
    public void failedTrackWithNoLiveSessionOrFailedRestoreClearsTheProvisionalProfile() {
        List<Integer> applied = new ArrayList<>();
        var mixer = new AudioQualityBitPerfect.PreferredMixer<Integer>((old, next) ->
                (next == null || next != 44_100) && applied.add(next));
        mixer.select(48_000);
        assertTrue(mixer.onFallback(null));
        mixer.select(96_000);
        assertTrue(mixer.onFallback(44_100));
        assertEquals(Arrays.asList(48_000, null, 96_000, null), applied);
    }

    @Test
    public void atmosDefersClearUntilLastPcmReleaseAndNewPcmCancelsIt() {
        List<Integer> applied = new ArrayList<>();
        var mixer = new AudioQualityBitPerfect.PreferredMixer<Integer>((old, next) -> applied.add(next));
        Integer first = 44_100, second = 48_000;
        mixer.select(first);
        mixer.onOpened();
        assertFalse(mixer.onFallback(first));
        assertFalse(mixer.onRelease(first));
        assertTrue(mixer.onRelease(null));
        assertEquals(Arrays.asList(44_100, null), applied);
        mixer.select(first);
        mixer.onOpened();
        mixer.onFallback(first);
        mixer.select(second);
        mixer.onOpened();
        assertFalse(mixer.onRelease(second));
        assertFalse(mixer.onRelease(null));
        assertEquals(Arrays.asList(44_100, null, 44_100, 48_000), applied);
    }
}
