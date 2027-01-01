package app.voidhack.extension.applemusic.quality;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import app.voidhack.extension.applemusic.quality.AudioQualityModels.OutputPathId;
import app.voidhack.extension.applemusic.quality.AudioQualityModels.PathAvailability;

import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_16BIT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_24BIT_PACKED;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_32BIT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.ENCODING_PCM_FLOAT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.EXO_ENCODING_PCM_24BIT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.EXO_ENCODING_PCM_32BIT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_HAL_MISMATCH_CHANNELS;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_HAL_MISMATCH_FORMAT;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_HAL_MISMATCH_NONE;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_HAL_MISMATCH_NON_PCM;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_HAL_MISMATCH_RATE;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_MIXER_ATTEMPT_NONE;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_MIXER_ATTEMPT_SETTER_REJECTED;
import static app.voidhack.extension.applemusic.quality.AudioQualityModels.USB_MIXER_ATTEMPT_TRACK_FAILED;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AudioQualityModelsTest {

    @Test
    public void hiResLosslessResampledTo48kOnBluetooth() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS,
                24,
                96000,
                2,
                -1,
                "alac",
                AudioQualityModels.CAP_LOSSLESS | AudioQualityModels.CAP_HI_RES_LOSSLESS,
                "Idol",
                "YOASOBI"
        );
        AudioQualityModels.PipelineInput pipeline = new AudioQualityModels.PipelineInput(
                "Xiaomi 2512BPNDAG",
                true,
                true,
                96000,
                AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000,
                AudioQualityModels.ENCODING_PCM_FLOAT,
                2,
                48000,
                48000,
                false,
                0,
                0,
                false,
                false,
                false,
                true
        );
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BLUETOOTH_A2DP,
                "WH-1000XM5",
                new int[]{44100, 48000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED},
                "",
                0,
                0,
                false,
                ""
        );

        AudioQualityModels.ResolvedSignalPath resolved = AudioQualityModels.resolve(source, pipeline, hw);
        assertEquals(AudioQualityModels.AudioTier.HI_RES_LOSSLESS, resolved.tier);
        assertEquals(AudioQualityModels.SignalIntegrity.BLUETOOTH_COMPRESSED, resolved.integrity);
        assertEquals(24, resolved.sourceBitDepth);
        assertEquals(96000, resolved.sourceSampleRateHz);
        assertEquals("ALAC", resolved.sourceCodecLabel);
        assertEquals(24, resolved.deviceBitDepth);
        assertEquals(48000, resolved.deviceSampleRateHz);
        assertTrue(resolved.resampledInDevice);
        assertTrue(resolved.deviceUsesFloatPcm);
        assertEquals(AudioQualityModels.OutputKind.BLUETOOTH, resolved.outputKind);
        assertEquals("WH-1000XM5", resolved.outputProductName);
        assertEquals(24, resolved.outputBitDepth);
        assertEquals(48000, resolved.outputSampleRateHz);
    }

    @Test
    public void hiResLosslessBitPerfectOverUsbDac() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS,
                24,
                192000,
                2,
                -1,
                "audio/alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS,
                "Track",
                "Artist"
        );
        AudioQualityModels.PipelineInput pipeline = new AudioQualityModels.PipelineInput(
                "Pixel 9 Pro",
                true,
                true,
                192000,
                AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                192000,
                AudioQualityModels.ENCODING_PCM_24BIT_PACKED,
                2,
                192000,
                48000,
                true,
                192000,
                AudioQualityModels.ENCODING_PCM_24BIT_PACKED,
                true,
                false,
                false,
                true
        );
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_USB_DEVICE,
                "FiiO KA17",
                new int[]{44100, 48000, 96000, 192000, 384000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, AudioQualityModels.ENCODING_PCM_32BIT},
                "",
                0,
                0,
                false,
                ""
        );

        AudioQualityModels.ResolvedSignalPath resolved = AudioQualityModels.resolve(source, pipeline, hw);
        assertEquals(AudioQualityModels.AudioTier.HI_RES_LOSSLESS, resolved.tier);
        assertEquals(AudioQualityModels.SignalIntegrity.BIT_PERFECT, resolved.integrity);
        assertEquals(AudioQualityModels.PipelineMode.BIT_PERFECT, resolved.pipelineMode);
        assertEquals(AudioQualityModels.OutputKind.USB, resolved.outputKind);
        assertFalse(resolved.resampledInDevice);
        assertEquals(24, resolved.deviceBitDepth);
        assertEquals(192000, resolved.deviceSampleRateHz);
        assertEquals(24, resolved.outputBitDepth);
        assertEquals(192000, resolved.outputSampleRateHz);
        assertEquals(384000, resolved.outputMaxSampleRateHz);
        assertEquals(32, resolved.outputMaxBitDepth);
    }

    @Test
    public void losslessOn35mmPreserves24Bit48kAndFlagsHiResAvailable() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS,
                24,
                48000,
                2,
                -1,
                "alac",
                AudioQualityModels.CAP_LOSSLESS | AudioQualityModels.CAP_HI_RES_LOSSLESS,
                "",
                ""
        );
        AudioQualityModels.PipelineInput pipeline = new AudioQualityModels.PipelineInput(
                "Xperia 1 VI",
                true,
                true,
                48000,
                AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                48000,
                AudioQualityModels.ENCODING_PCM_FLOAT,
                2,
                48000,
                48000,
                false,
                0,
                0,
                false,
                true,
                false,
                true
        );
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_WIRED_HEADPHONES,
                "XQ-EC44",
                new int[]{44100, 48000, 96000, 192000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED},
                "",
                0,
                0,
                false,
                ""
        );

        AudioQualityModels.ResolvedSignalPath resolved = AudioQualityModels.resolve(source, pipeline, hw);
        assertEquals(AudioQualityModels.AudioTier.LOSSLESS, resolved.tier);
        assertEquals(AudioQualityModels.SignalIntegrity.LOSSLESS, resolved.integrity);
        assertTrue(resolved.hiResAvailableInCatalog);
        assertFalse(resolved.resampledInDevice);
        assertEquals(AudioQualityModels.OutputKind.WIRED_35MM, resolved.outputKind);
        assertEquals(24, resolved.outputBitDepth);
        assertEquals(48000, resolved.outputSampleRateHz);
        assertTrue(AudioQualityModels.isGenericBuiltInProductName("XQ-EC44", "XQ-EC44"));
    }

    @Test
    public void dolbyAtmosBitstreamPassthroughOverHdmiEarc() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_DOLBY_ATMOS,
                -1,
                48000,
                16,
                768000,
                "audio/eac3-joc",
                AudioQualityModels.CAP_DOLBY_ATMOS | AudioQualityModels.CAP_SPATIAL,
                "Atmos Song",
                "Artist"
        );
        AudioQualityModels.PipelineInput pipeline = new AudioQualityModels.PipelineInput(
                "Android TV",
                true,
                false,
                48000,
                AudioQualityModels.ENCODING_E_AC3_JOC,
                48000,
                AudioQualityModels.ENCODING_E_AC3_JOC,
                6,
                48000,
                48000,
                false,
                0,
                0,
                true,
                false,
                false,
                true
        );
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_HDMI_EARC,
                "Denon AVR-X3800H",
                new int[]{48000, 96000, 192000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_E_AC3_JOC},
                "",
                0,
                0,
                false,
                ""
        );

        AudioQualityModels.ResolvedSignalPath resolved = AudioQualityModels.resolve(source, pipeline, hw);
        assertEquals(AudioQualityModels.AudioTier.DOLBY_ATMOS, resolved.tier);
        assertEquals(AudioQualityModels.SignalIntegrity.SPATIAL, resolved.integrity);
        assertEquals(AudioQualityModels.PipelineMode.PASSTHROUGH, resolved.pipelineMode);
        assertTrue(resolved.deviceBitstreamPassthrough);
        assertEquals(AudioQualityModels.OutputKind.HDMI_EARC, resolved.outputKind);
        assertTrue(resolved.outputSupportsAtmos);
        assertEquals("E-AC-3 JOC", resolved.sourceCodecLabel);
        assertEquals("768 kbps", AudioQualityModels.formatBitrateKbps(resolved.sourceBitrateBps));
    }

    @Test
    public void hiResLosslessResampledOnSpeakerMarksResampled() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS,
                24,
                96000,
                2,
                -1,
                "alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS,
                "",
                ""
        );
        AudioQualityModels.PipelineInput pipeline = new AudioQualityModels.PipelineInput(
                "Pixel 9",
                true,
                true,
                96000,
                AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000,
                AudioQualityModels.ENCODING_PCM_FLOAT,
                2,
                48000,
                48000,
                false,
                0,
                0,
                false,
                false,
                false,
                true
        );
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BUILTIN_SPEAKER,
                "Pixel 9",
                new int[]{48000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED},
                "",
                0,
                0,
                false,
                ""
        );

        AudioQualityModels.ResolvedSignalPath resolved = AudioQualityModels.resolve(source, pipeline, hw);
        assertEquals(AudioQualityModels.SignalIntegrity.RESAMPLED, resolved.integrity);
        assertTrue(resolved.resampledInDevice);
        assertEquals(48000, resolved.deviceSampleRateHz);
        assertEquals(48000, resolved.outputSampleRateHz);
        assertEquals(AudioQualityModels.OutputKind.SPEAKER, resolved.outputKind);
    }

    @Test
    public void bluetoothCodecDecodingAndLdacFormatting() {
        assertEquals(44100, AudioQualityModels.decodeBluetoothSampleRateHz(1));
        assertEquals(48000, AudioQualityModels.decodeBluetoothSampleRateHz(2));
        assertEquals(88200, AudioQualityModels.decodeBluetoothSampleRateHz(4));
        assertEquals(96000, AudioQualityModels.decodeBluetoothSampleRateHz(8));
        assertEquals(176400, AudioQualityModels.decodeBluetoothSampleRateHz(16));
        assertEquals(192000, AudioQualityModels.decodeBluetoothSampleRateHz(32));
        assertEquals(0, AudioQualityModels.decodeBluetoothSampleRateHz(0));

        assertEquals(16, AudioQualityModels.decodeBluetoothBitsPerSample(1));
        assertEquals(24, AudioQualityModels.decodeBluetoothBitsPerSample(2));
        assertEquals(32, AudioQualityModels.decodeBluetoothBitsPerSample(4));
        assertEquals(0, AudioQualityModels.decodeBluetoothBitsPerSample(0));

        assertEquals("LDAC", AudioQualityModels.resolveBluetoothCodecName(4, "", ""));
        assertEquals("AAC", AudioQualityModels.resolveBluetoothCodecName(1, "", ""));
        assertEquals("aptX HD", AudioQualityModels.resolveBluetoothCodecName(3, "APTX_HD", ""));
        assertEquals("LHDC", AudioQualityModels.resolveBluetoothCodecName(99, "", "{codecName:LHDC,mCodecType:99}"));
        assertEquals("", AudioQualityModels.resolveBluetoothCodecName(1000000, "UNKNOWN", "{codecName:UNKNOWN}"));

        assertEquals("LDAC · 990 kbps", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 96000, 1000L));
        assertEquals("LDAC · 909 kbps", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 44100, 1000L));
        assertEquals("LDAC · 660 kbps", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 48000, 1001L));
        assertEquals("LDAC · 330 kbps", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 96000, 1002L));
        assertEquals("LDAC · ABR", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 96000, 1003L));
        assertEquals("LDAC", AudioQualityModels.formatBluetoothCodecLabel("LDAC", 96000, 0L));
        assertEquals("AAC", AudioQualityModels.formatBluetoothCodecLabel("AAC", 44100, 0L));

        // End-to-end resolution with active LDAC 24-bit / 96 kHz probe
        AudioQualityModels.SourceInput src = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96000, 2, 3443000, "alac",
                AudioQualityModels.CAP_LOSSLESS | AudioQualityModels.CAP_HI_RES_LOSSLESS, "Song", "Artist");
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Xiaomi 17 Ultra", true, true, 96000, AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000, AudioQualityModels.ENCODING_PCM_FLOAT, 2, 96000, 48000,
                false, 0, 0, true, true, false, true);
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BLUETOOTH_A2DP, "WH-1000XM4",
                new int[]{44100, 48000, 88200, 96000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, AudioQualityModels.ENCODING_PCM_32BIT},
                "LDAC · 990 kbps", 24, 96000, false, "");

        AudioQualityModels.ResolvedSignalPath res = AudioQualityModels.resolve(src, pipe, hw);
        assertEquals(AudioQualityModels.PipelineMode.DIRECT, res.pipelineMode);
        assertEquals("LDAC · 990 kbps", res.bluetoothCodecName);
        assertEquals(24, res.outputBitDepth);
        assertEquals(96000, res.outputSampleRateHz);
        assertEquals(32, res.outputMaxBitDepth);
        assertEquals(96000, res.outputMaxSampleRateHz);
    }

    @Test
    public void usbBitPerfectSelectionAndOutputPathInventory() {
        List<AudioQualityModels.UsbMixerOption> supported = Arrays.asList(
                new AudioQualityModels.UsbMixerOption(false, AudioQualityModels.ENCODING_PCM_16BIT, 48000, 12),
                new AudioQualityModels.UsbMixerOption(false, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 96000, 12),
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_16BIT, 44100, 12),
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_16BIT, 96000, 12),
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 96000, 12),
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_32BIT, 192000, 12)
        );

        // 24-bit / 96 kHz picks exact 24-bit packed Bit-Perfect (not 16-bit, not preferred mixer)
        AudioQualityModels.UsbMixerOption opt96 = AudioQualityModels.selectBestUsbMixerOption(
                supported, 96000, 12, 24, true);
        assertNotNull(opt96);
        assertTrue(opt96.bitPerfect);
        assertEquals(AudioQualityModels.ENCODING_PCM_24BIT_PACKED, opt96.encoding);

        // 24-bit / 192 kHz picks lossless 32-bit integer container Bit-Perfect
        AudioQualityModels.UsbMixerOption opt192 = AudioQualityModels.selectBestUsbMixerOption(
                supported, 192000, 12, 24, true);
        assertNotNull(opt192);
        assertTrue(opt192.bitPerfect);
        assertEquals(AudioQualityModels.ENCODING_PCM_32BIT, opt192.encoding);

        // 16-bit / 44.1 kHz picks exact 16-bit Bit-Perfect
        AudioQualityModels.UsbMixerOption opt44 = AudioQualityModels.selectBestUsbMixerOption(
                supported, 44100, 12, 16, true);
        assertNotNull(opt44);
        assertTrue(opt44.bitPerfect);
        assertEquals(AudioQualityModels.ENCODING_PCM_16BIT, opt44.encoding);

        // Never truncates 24-bit source down to 16-bit bit-perfect
        List<AudioQualityModels.UsbMixerOption> only16 = Collections.singletonList(
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_16BIT, 96000, 12));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(only16, 96000, 12, 24, false));

        // Verify output path inventory marks USB_BIT_PERFECT as ACTIVE when engaged
        AudioQualityModels.SourceInput src = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96000, 2, 3326000, "alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS, "Song", "Artist");
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Xiaomi 17 Ultra", true, true, 96000, AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 2, 96000, 48000,
                true, 96000, AudioQualityModels.ENCODING_PCM_24BIT_PACKED,
                true, false, false, true, true, true, false, supported);
        AudioQualityModels.HardwareOutputInput hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_USB_DEVICE, "USB-Audio - Hi-Res Audio",
                new int[]{44100, 48000, 96000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED},
                "", 0, 0, false, "");

        AudioQualityModels.ResolvedSignalPath res = AudioQualityModels.resolve(src, pipe, hw);
        assertEquals(AudioQualityModels.PipelineMode.BIT_PERFECT, res.pipelineMode);
        assertTrue(res.usbBitPerfectSupportedByHal);
        assertTrue(res.usbPreferredMixerSupportedByHal);
        assertEquals(AudioQualityModels.OutputPathId.USB_DIRECT_DRIVER, res.outputPaths.get(0).id);
        assertEquals(AudioQualityModels.OutputPathId.USB_BIT_PERFECT, res.outputPaths.get(1).id);
        assertEquals(AudioQualityModels.PathAvailability.ACTIVE, res.outputPaths.get(1).availability);
        assertEquals(AudioQualityModels.OutputPathId.USB_PREFERRED_MIXER, res.outputPaths.get(2).id);
        assertEquals(AudioQualityModels.PathAvailability.AVAILABLE, res.outputPaths.get(2).availability);
    }

    @Test
    public void equivalentExoAndAndroidPcmContainersCanPassThrough() {
        assertEquals(ENCODING_PCM_24BIT_PACKED, AudioQualityModels.normalizePcmEncoding(EXO_ENCODING_PCM_24BIT));
        assertEquals(ENCODING_PCM_32BIT, AudioQualityModels.normalizePcmEncoding(EXO_ENCODING_PCM_32BIT));
        assertEquals(ENCODING_PCM_FLOAT, AudioQualityModels.normalizePcmEncoding(ENCODING_PCM_FLOAT));
        assertTrue(AudioQualityModels.canConvertPcmLosslessly(EXO_ENCODING_PCM_24BIT, ENCODING_PCM_24BIT_PACKED));
        assertTrue(AudioQualityModels.canConvertPcmLosslessly(EXO_ENCODING_PCM_32BIT, ENCODING_PCM_32BIT));
        assertTrue(AudioQualityModels.canConvertPcmLosslessly(ENCODING_PCM_32BIT, EXO_ENCODING_PCM_32BIT));
    }

    @Test
    public void integerToFloatPreservesSignedPcmSamples() {
        for (int encoding : new int[]{ENCODING_PCM_16BIT, EXO_ENCODING_PCM_24BIT}) {
            int width = AudioQualityModels.bytesPerSample(encoding);
            int scale = width == 2 ? 32768 : 8388608;
            int[] samples = {-scale, -scale + 1, -12345, -1, 0, 1, 12345, scale - 2, scale - 1};
            ByteBuffer src = ByteBuffer.allocate(1 + samples.length * width);
            src.position(1);
            for (int sample : samples) {
                for (int b = 0; b < width; b++) src.put((byte) (sample >> (b * 8)));
            }
            src.position(1);
            ByteBuffer output = ByteBuffer.allocate(samples.length * Float.BYTES);
            assertTrue(AudioQualityModels.canConvertPcmLosslessly(encoding, ENCODING_PCM_FLOAT));
            assertEquals(output.capacity(), AudioQualityModels.convertPcmSamples(
                    src, src.position(), encoding, output, ENCODING_PCM_FLOAT, samples.length));
            assertEquals(1, src.position());
            output.order(ByteOrder.LITTLE_ENDIAN);
            for (int sample : samples) {
                assertEquals(sample, (double) output.getFloat() * scale, 0.0);
            }
        }
        assertFalse(AudioQualityModels.canConvertPcmLosslessly(EXO_ENCODING_PCM_32BIT, ENCODING_PCM_FLOAT));
    }

    @Test
    public void mixerSelectionSkipsHigherRankedIncompatibleContainers() {
        List<AudioQualityModels.UsbMixerOption> supported = Arrays.asList(
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_16BIT, 44100, 12),
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 44100, 12),
                new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_32BIT, 44100, 12));
        // Even a 16-bit recording can arrive at the sink in a 24- or 32-bit container.
        assertEquals(supported.get(1), AudioQualityModels.selectBestUsbMixerOption(
                supported, 44100, 12, 16, EXO_ENCODING_PCM_24BIT, true));
        assertEquals(supported.get(2), AudioQualityModels.selectBestUsbMixerOption(
                supported, 44100, 12, 16, EXO_ENCODING_PCM_32BIT, true));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(
                supported, 44100, 12, 16, EXO_ENCODING_PCM_32BIT, false));
    }

    private static AudioQualityModels.ResolvedSignalPath resolveUsbHal(
            int trackRate, int readbackRate, boolean bitPerfectReadback, int attempt) {
        return resolveUsbHal(trackRate, readbackRate, bitPerfectReadback, attempt, ENCODING_PCM_24BIT_PACKED, 2);
    }

    private static AudioQualityModels.ResolvedSignalPath resolveUsbHal(
            int trackRate, int readbackRate, boolean bitPerfectReadback, int attempt, int encoding, int channels) {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 24, trackRate, 2, 0, "alac", 0, "", "");
        List<AudioQualityModels.UsbMixerOption> supported = Arrays.asList(
                new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_24BIT_PACKED, 48000, 12),
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 48000, 12));
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Phone", true, true, trackRate, EXO_ENCODING_PCM_24BIT,
                trackRate, encoding, channels, 48000, 48000,
                bitPerfectReadback, readbackRate, ENCODING_PCM_24BIT_PACKED, false, false, false, true,
                true, false, false, supported, AudioQualityModels.UsbDirectState.NONE, true,
                attempt, attempt == USB_MIXER_ATTEMPT_NONE ? 0 : trackRate, attempt == USB_MIXER_ATTEMPT_NONE ? 0 : 24);
        return resolveUsb(source, pipe);
    }

    private static AudioQualityModels.ResolvedSignalPath resolveUsb(AudioQualityModels.SourceInput source,
            AudioQualityModels.PipelineInput pipe) {
        AudioQualityModels.HardwareOutputInput hardware = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_USB_DEVICE, "USB DAC", new int[]{48000},
                new int[]{ENCODING_PCM_24BIT_PACKED}, "", 0, 0, false, "");
        return AudioQualityModels.resolve(source, pipe, hardware);
    }

    private static PathAvailability availability(AudioQualityModels.ResolvedSignalPath path, OutputPathId id) {
        return path.outputPaths.stream().filter(entry -> entry.id == id).findFirst().get().availability;
    }

    @Test
    public void floatToPcm32PreservesQuietSamplesAndSaturatesAtFullScale() {
        float quiet = Math.scalb(1.0f, -25);
        float[] samples = {quiet, -quiet, Float.NaN, -1f, 1f, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY};
        int[] expected = {64, -64, 0, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE};
        ByteBuffer in = ByteBuffer.allocate(samples.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (float sample : samples) in.putFloat(sample);
        ByteBuffer out = ByteBuffer.allocate(samples.length * 4);
        assertEquals(out.capacity(), AudioQualityModels.convertPcmSamples(
                in, 0, ENCODING_PCM_FLOAT, out, ENCODING_PCM_32BIT, samples.length));
        out.order(ByteOrder.LITTLE_ENDIAN);
        for (int value : expected) assertEquals(value, out.getInt());
    }

    @Test
    public void fullPrecisionFloatSkipsPacked24ButAlacFloatCanUseIt() {
        AudioQualityModels.UsbMixerOption packed = new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 48000, 12);
        AudioQualityModels.UsbMixerOption floating = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_FLOAT, 48000, 12);
        AudioQualityModels.UsbMixerOption wide = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_32BIT, 48000, 12);
        List<AudioQualityModels.UsbMixerOption> options = Arrays.asList(packed, floating);
        assertEquals(packed, AudioQualityModels.selectBestUsbMixerOption(options, 48000, 12, 24, ENCODING_PCM_FLOAT, true));
        assertEquals(floating, AudioQualityModels.selectBestUsbMixerOption(options, 48000, 12, 32, ENCODING_PCM_FLOAT, true));
        assertEquals(wide, AudioQualityModels.selectBestUsbMixerOption(Arrays.asList(packed, floating, wide),
                48000, 12, 32, ENCODING_PCM_FLOAT, true));
    }

    @Test
    public void usbSelectionSkipsIndexMaskOnlyProfile() {
        AudioQualityModels.UsbMixerOption indexOnly = new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 48000, 0);
        AudioQualityModels.UsbMixerOption stereo = new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_32BIT, 48000, 12);
        assertEquals(stereo, AudioQualityModels.selectBestUsbMixerOption(
                Arrays.asList(indexOnly, stereo), 48000, 12, 24, ENCODING_PCM_FLOAT, false));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(
                Collections.singletonList(indexOnly), 48000, 0, 24, ENCODING_PCM_FLOAT, false));
    }

    @Test
    public void releasedTrackOrDifferentEncodingCannotActivateEitherMixerFromReadback() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 48000, 2, 0, "alac", 0, "", "");
        for (boolean bitPerfect : new boolean[]{true, false}) {
            for (boolean live : new boolean[]{true, false}) {
                int encoding = live ? ENCODING_PCM_16BIT : ENCODING_PCM_24BIT_PACKED;
                AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                        "Phone", live, true, 48000, encoding, 48000, encoding, 2, 48000, 48000,
                        bitPerfect, 48000, ENCODING_PCM_24BIT_PACKED, false, false, false, live);
                assertEquals(AudioQualityModels.PipelineMode.MIXER, resolveUsb(source, pipe).pipelineMode);
            }
            assertEquals(bitPerfect ? AudioQualityModels.PipelineMode.BIT_PERFECT : AudioQualityModels.PipelineMode.USB_PREFERRED_MIXER,
                    resolveUsbHal(48000, 48000, bitPerfect, USB_MIXER_ATTEMPT_NONE, EXO_ENCODING_PCM_24BIT, 2).pipelineMode);
        }
    }

    @Test
    public void directRecoveryNeedsReconnectEvenWhenDisabledOrPermissionMissing() {
        assertUsbDirectUnavailable(2, "RECOVERY_NEEDED");
    }

    @Test
    public void finalPcmFrameRemainsInSourceUntilAllSixOutputBytesAreAccepted() {
        AudioQualityModels.ConvertedPcmBuffer pcm =
                new AudioQualityModels.ConvertedPcmBuffer(ENCODING_PCM_16BIT, ENCODING_PCM_24BIT_PACKED, 2);
        ByteBuffer src = ByteBuffer.wrap(new byte[]{99, 1, 2, 3, 4, 99});
        src.position(1);
        src.limit(5);
        ByteBuffer received = ByteBuffer.allocate(6);

        assertPcmWrite(pcm, src, 20, 0, 0, received);
        assertPcmWrite(pcm, src, 20, 3, 0, received);
        assertNull(pcm.prepare(src, 3)); // Too small to acknowledge the held source frame.
        src.limit(4);
        assertNull(pcm.prepare(src, 20));
        src.limit(5);
        assertPcmWrite(pcm, src, 4, 0, 0, received);
        assertPcmWrite(pcm, src, 4, -6, -6, received);
        assertPcmWrite(pcm, src, 4, 2, 0, received);
        assertEquals(1, src.position());
        assertPcmWrite(pcm, src, 4, 1, 4, received);
        assertFalse(src.hasRemaining());
        assertArrayEquals(new byte[]{0, 1, 2, 0, 3, 4}, received.array());
    }

    @Test
    public void partialSecondPcmFrameDrainsBeforeRemainingFramesAreConverted() {
        AudioQualityModels.ConvertedPcmBuffer pcm =
                new AudioQualityModels.ConvertedPcmBuffer(ENCODING_PCM_16BIT, ENCODING_PCM_24BIT_PACKED, 2);
        ByteBuffer src = ByteBuffer.allocate(40);
        ByteBuffer expected = ByteBuffer.allocate(60);
        for (int sample = 1; sample <= 20; sample++) {
            src.put((byte) sample).put((byte) -sample);
            expected.put((byte) 0).put((byte) sample).put((byte) -sample);
        }
        src.flip();
        ByteBuffer received = ByteBuffer.allocate(60);

        assertPcmWrite(pcm, src, 40, 9, 4, received);
        assertPcmWrite(pcm, src, 4, 3, 4, received);
        assertPcmWrite(pcm, src, 4, 6, 4, received);
        assertPcmWrite(pcm, src, 40, 42, 28, received);
        assertFalse(src.hasRemaining());
        assertArrayEquals(expected.array(), received.array());
    }

    private static void assertPcmWrite(AudioQualityModels.ConvertedPcmBuffer pcm, ByteBuffer src,
                                       int size, int accepted, int expectedResult, ByteBuffer received) {
        int start = src.position();
        ByteBuffer output = pcm.prepare(src, size);
        assertNotNull(output);
        assertTrue(output.remaining() <= Math.min(src.remaining(), size) / 4 * 6);
        for (int i = 0; i < accepted; i++) received.put(output.get());
        int result = pcm.finishWrite(src, accepted);
        assertEquals(expectedResult, result);
        assertEquals(Math.max(0, result), src.position() - start);
    }

    @Test
    public void uac3DirectPathIsUnavailableWithEitherSettingAndPermissionState() {
        assertUsbDirectUnavailable(3, "UAC3_UNSUPPORTED");
    }

    private static void assertUsbDirectUnavailable(int uacVersion, String errorReason) {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 48000, 2, 0, "alac", 0, "", "");
        for (boolean setting : new boolean[]{false, true}) {
            for (boolean permission : new boolean[]{false, true}) {
                AudioQualityModels.UsbDirectState direct = new AudioQualityModels.UsbDirectState(
                        true, true, permission, setting, false, "DAC", uacVersion, 0, 0, 0, 0, 24, 96000, errorReason, 0);
                AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                        "Phone", true, true, 48000, ENCODING_PCM_16BIT, 48000, ENCODING_PCM_16BIT, 2,
                        48000, 48000, false, 0, 0, false, false, false, true,
                        false, false, false, Collections.emptyList(), direct);
                assertEquals(PathAvailability.UNAVAILABLE, availability(resolveUsb(source, pipe), OutputPathId.USB_DIRECT_DRIVER));
            }
        }
    }

    @Test
    public void compatibilityUsesSinkEncodingAndExactSurroundMaskBeforeWidening() {
        int side51 = 0x183c;
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 48000, 6, 0, "alac", 0, "", "");
        List<AudioQualityModels.UsbMixerOption> supported = Arrays.asList(
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_32BIT, 48000, side51),
                new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_24BIT_PACKED, 48000, side51));
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 48000, ENCODING_PCM_16BIT, 48000, ENCODING_PCM_32BIT, 6,
                48000, 48000, false, 48000, ENCODING_PCM_24BIT_PACKED, false, false, false, true,
                true, true, false, supported, AudioQualityModels.UsbDirectState.NONE, true,
                USB_MIXER_ATTEMPT_NONE, 0, 0, false, ENCODING_PCM_16BIT, side51);
        AudioQualityModels.ResolvedSignalPath path = resolveUsb(source, pipe);
        assertEquals(PathAvailability.ACTIVE, availability(path, OutputPathId.USB_BIT_PERFECT));
        assertEquals(PathAvailability.AVAILABLE, availability(path, OutputPathId.USB_PREFERRED_MIXER));
        assertEquals(USB_HAL_MISMATCH_NONE, path.usbPreferredMixerMismatchReason);
    }

    @Test
    public void mixerFailuresBelongToOneDeviceGenerationAndBehavior() {
        AudioQualityModels.SourceInput source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 24, 44100, 2, 0, "alac", 0, "", "");
        for (boolean bitPerfect : new boolean[]{false, true}) {
            for (int failure : new int[]{USB_MIXER_ATTEMPT_SETTER_REJECTED, USB_MIXER_ATTEMPT_TRACK_FAILED}) {
                AudioQualityModels.MixerAttempt attempt = new AudioQualityModels.MixerAttempt(
                        2, 7, bitPerfect, USB_MIXER_ATTEMPT_NONE, 44100, 24).withOutcome(failure);
                assertEquals(USB_MIXER_ATTEMPT_NONE, attempt.forConfiguration(3, 7).outcome);
                assertEquals(USB_MIXER_ATTEMPT_NONE, attempt.forConfiguration(2, 8).outcome);
                assertEquals(failure, attempt.forConfiguration(2, 7).outcome);
                AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                        "Phone", true, true, 44100, EXO_ENCODING_PCM_24BIT, 44100, ENCODING_PCM_24BIT_PACKED, 2,
                        48000, 48000, false, 0, 0, false, false, false, true,
                        true, false, false, Collections.emptyList(), AudioQualityModels.UsbDirectState.NONE, true,
                        attempt.outcome, attempt.sampleRateHz, attempt.bitDepth, attempt.bitPerfect, 0, 0);
                AudioQualityModels.ResolvedSignalPath path = resolveUsb(source, pipe);
                assertEquals(bitPerfect ? failure : USB_MIXER_ATTEMPT_NONE, path.mixerAttemptForPath(OutputPathId.USB_BIT_PERFECT));
                assertEquals(bitPerfect ? USB_MIXER_ATTEMPT_NONE : failure, path.mixerAttemptForPath(OutputPathId.USB_PREFERRED_MIXER));
            }
        }
    }

    @Test
    public void nativeRateMixerRequiresAnAdvertisedRateEvenWhenTheDacSupportsHigherRates() {
        var source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 44100, 2, 0, "alac", 0, "", "");
        var pcm48 = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_32BIT, 48000, 12);
        var pcm384 = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_32BIT, 384000, 12);
        var pcm44 = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_32BIT, 44100, 12);
        for (boolean has44 : new boolean[]{false, true}) {
            var supported = has44 ? Arrays.asList(pcm48, pcm384, pcm44) : Arrays.asList(pcm48, pcm384);
            var pipe = new AudioQualityModels.PipelineInput(
                    "Phone", true, true, 44100, ENCODING_PCM_16BIT, 44100, ENCODING_PCM_16BIT, 2,
                    48000, 48000, false, 0, 0, false, false, false, true,
                    false, false, false, supported);
            var result = resolveUsb(source, pipe);
            assertEquals(has44 ? USB_HAL_MISMATCH_NONE : USB_HAL_MISMATCH_RATE,
                    result.usbPreferredMixerMismatchReason);
            assertEquals(has44 ? PathAvailability.AVAILABLE : PathAvailability.UNAVAILABLE,
                    availability(result, OutputPathId.USB_PREFERRED_MIXER));
            assertEquals(AudioQualityModels.PipelineMode.MIXER, result.pipelineMode);
            assertEquals(48000, result.deviceSampleRateHz);
            assertEquals(has44 ? pcm44 : null, AudioQualityModels.selectBestUsbMixerOption(
                    supported, 44100, 12, 16, ENCODING_PCM_16BIT, true));
            assertEquals(pcm48, AudioQualityModels.selectBestUsbMixerOption(
                    supported, 48000, 12, 24, ENCODING_PCM_FLOAT, true));
        }
    }

    @Test
    public void missingSourceDepthUsesKnownSinkPrecisionWithoutNarrowing() {
        var pcm16 = new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_16BIT, 44100, 12);
        var supported = Collections.singletonList(pcm16);
        assertEquals(pcm16, AudioQualityModels.selectBestUsbMixerOption(
                supported, 44100, 12, 0, ENCODING_PCM_16BIT, true));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(supported, 44100, 12, 24, ENCODING_PCM_16BIT, true));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(supported, 44100, 12, 0, ENCODING_PCM_FLOAT, true));
        assertNull(AudioQualityModels.selectBestUsbMixerOption(supported, 44100, 12, 0, 0, true));
    }

    @Test
    public void usbHalRowsExplainUnavailableTrackAndKeepDeviceCapabilities() {
        AudioQualityModels.ResolvedSignalPath result = resolveUsbHal(
                44100, 0, false, USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED);
        assertTrue(result.usbPreferredMixerSupportedByHal);
        assertTrue(result.usbBitPerfectSupportedByHal);
        assertFalse(result.usbPreferredMixerSupportedForTrack);
        assertFalse(result.usbBitPerfectSupportedForTrack);
        assertEquals(USB_HAL_MISMATCH_RATE, result.usbPreferredMixerMismatchReason);
        assertEquals(USB_HAL_MISMATCH_RATE, result.usbBitPerfectMismatchReason);
        for (AudioQualityModels.OutputPathId id : Arrays.asList(
                AudioQualityModels.OutputPathId.USB_PREFERRED_MIXER, AudioQualityModels.OutputPathId.USB_BIT_PERFECT)) {
            AudioQualityModels.OutputPathEntry entry = result.outputPaths.stream()
                    .filter(path -> path.id == id).findFirst().get();
            assertEquals(AudioQualityModels.PathAvailability.UNAVAILABLE, entry.availability);
            assertEquals(24, entry.activeBits);
            assertEquals(44100, entry.activeRateHz);
            assertEquals(24, entry.maxBits);
            assertEquals(48000, entry.maxRateHz);
        }
        assertEquals(44100, result.usbMixerAttemptSampleRateHz);
        assertEquals(24, result.usbMixerAttemptBitDepth);
        assertEquals(USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED, result.usbMixerAttemptOutcome);
    }

    @Test
    public void matchingRateStillRequiresCompatiblePcmAndChannelMask() {
        AudioQualityModels.ResolvedSignalPath wide = resolveUsbHal(
                48000, 0, false, USB_MIXER_ATTEMPT_NONE, EXO_ENCODING_PCM_32BIT, 2);
        assertFalse(wide.usbPreferredMixerSupportedForTrack);
        assertFalse(wide.usbBitPerfectSupportedForTrack);
        assertEquals(USB_HAL_MISMATCH_FORMAT, wide.usbBitPerfectMismatchReason);
        assertEquals(USB_HAL_MISMATCH_FORMAT, wide.usbPreferredMixerMismatchReason);

        AudioQualityModels.ResolvedSignalPath surround = resolveUsbHal(
                48000, 0, false, USB_MIXER_ATTEMPT_NONE, EXO_ENCODING_PCM_24BIT, 6);
        assertFalse(surround.usbPreferredMixerSupportedForTrack);
        assertFalse(surround.usbBitPerfectSupportedForTrack);
        assertEquals(USB_HAL_MISMATCH_CHANNELS, surround.usbBitPerfectMismatchReason);
        assertEquals(USB_HAL_MISMATCH_CHANNELS, surround.usbPreferredMixerMismatchReason);

        AudioQualityModels.ResolvedSignalPath atmos = resolveUsbHal(
                48000, 48000, true, USB_MIXER_ATTEMPT_NONE, AudioQualityModels.ENCODING_E_AC3_JOC, 6);
        assertEquals(USB_HAL_MISMATCH_NON_PCM, atmos.usbBitPerfectMismatchReason);
        assertEquals(USB_HAL_MISMATCH_NON_PCM, atmos.usbPreferredMixerMismatchReason);
        assertEquals(AudioQualityModels.PipelineMode.PASSTHROUGH, atmos.pipelineMode);
    }

    @Test
    public void nonPcmSinkRemainsUnavailableWithoutLiveBitstreamOrKnownRate() {
        AudioQualityModels.SourceInput atmos = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_DOLBY_ATMOS, 0, 0, 6, 0, "eac3-joc", 0, "", "");
        List<AudioQualityModels.UsbMixerOption> options = Arrays.asList(
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 48000, 12),
                new AudioQualityModels.UsbMixerOption(false, ENCODING_PCM_24BIT_PACKED, 48000, 12));
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Phone", false, false, 0, 0, 0, 0, 6, 48000, 48000,
                true, 48000, ENCODING_PCM_24BIT_PACKED, false, false, false, false,
                true, false, false, options);
        AudioQualityModels.ResolvedSignalPath path = resolveUsb(atmos, pipe);
        assertEquals(USB_HAL_MISMATCH_NON_PCM, path.usbBitPerfectMismatchReason);
        assertEquals(USB_HAL_MISMATCH_NON_PCM, path.usbPreferredMixerMismatchReason);
        assertEquals(PathAvailability.UNAVAILABLE, availability(path, OutputPathId.USB_BIT_PERFECT));
        assertEquals(PathAvailability.UNAVAILABLE, availability(path, OutputPathId.USB_PREFERRED_MIXER));
    }

    @Test
    public void liveTrackRequiresMatchingMixerReadbackAndNoFailedAttempt() {
        for (boolean bitPerfect : new boolean[]{false, true}) {
            assertEquals(AudioQualityModels.PipelineMode.MIXER,
                    resolveUsbHal(44100, 48000, bitPerfect, USB_MIXER_ATTEMPT_NONE).pipelineMode);
            for (int outcome : new int[]{USB_MIXER_ATTEMPT_FORMAT_UNSUPPORTED,
                    USB_MIXER_ATTEMPT_SETTER_REJECTED, USB_MIXER_ATTEMPT_TRACK_FAILED}) {
                assertEquals(AudioQualityModels.PipelineMode.MIXER,
                        resolveUsbHal(48000, 48000, bitPerfect, outcome).pipelineMode);
            }
            AudioQualityModels.ResolvedSignalPath matching = resolveUsbHal(48000, 48000, bitPerfect, USB_MIXER_ATTEMPT_NONE);
            assertEquals(bitPerfect ? AudioQualityModels.PipelineMode.BIT_PERFECT : AudioQualityModels.PipelineMode.USB_PREFERRED_MIXER,
                    matching.pipelineMode);
            assertTrue(matching.usbBitPerfectSupportedForTrack);
            assertTrue(matching.usbPreferredMixerSupportedForTrack);
        }
    }

    @Test
    public void usbDirectDriverOverridesUnexposedHalAndReportsBitPerfect() {
        AudioQualityModels.SourceInput src = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96000, 2, 3326000, "alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS, "Song", "Artist");
        AudioQualityModels.UsbDirectState directActive = new AudioQualityModels.UsbDirectState(
                true, true, true, true, true,
                "USB-Audio - Hi-Res Audio", 2, 96000, 24, 3, 96001, 24, 96000, "", 0);
        // Simulate AudioManager reporting speaker after kernel snd-usb-audio was detached
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Xiaomi 17 Ultra", false, true, 96000, AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                0, 0, 2, 48000, 48000,
                false, 0, 0, false, true, false, false,
                false, false, false, Collections.emptyList(), directActive);
        AudioQualityModels.HardwareOutputInput hwSpeaker = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BUILTIN_SPEAKER, "Xiaomi 17 Ultra",
                new int[]{48000}, new int[]{AudioQualityModels.ENCODING_PCM_16BIT},
                "", 0, 0, false, "");

        AudioQualityModels.ResolvedSignalPath res = AudioQualityModels.resolve(src, pipe, hwSpeaker);
        assertEquals(AudioQualityModels.PipelineMode.USB_DIRECT_DRIVER, res.pipelineMode);
        assertEquals(AudioQualityModels.SignalIntegrity.BIT_PERFECT, res.integrity);
        assertEquals(AudioQualityModels.OutputKind.USB, res.outputKind);
        assertEquals("USB-Audio - Hi-Res Audio", res.outputProductName);
        assertEquals(24, res.deviceBitDepth);
        assertEquals(96000, res.deviceSampleRateHz);
        assertEquals(24, res.outputBitDepth);
        assertEquals(96000, res.outputSampleRateHz);
        assertEquals(96000, res.outputMaxSampleRateHz);
        assertFalse(res.resampledInDevice);
        assertEquals(AudioQualityModels.OutputPathId.USB_DIRECT_DRIVER, res.outputPaths.get(0).id);
        assertEquals(AudioQualityModels.PathAvailability.ACTIVE, res.outputPaths.get(0).availability);
        assertEquals(AudioQualityModels.OutputPathId.USB_BIT_PERFECT, res.outputPaths.get(1).id);
        assertEquals(AudioQualityModels.PathAvailability.UNAVAILABLE, res.outputPaths.get(1).availability);
    }

    @Test
    public void signalPathOnlyHidesUnpatchedUsbDacOutputPaths() {
        AudioQualityModels.SourceInput src = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96000, 2, 3326000, "alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS, "Song", "Artist");
        List<AudioQualityModels.UsbMixerOption> supported = Collections.singletonList(
                new AudioQualityModels.UsbMixerOption(true, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 96000, 12));
        AudioQualityModels.PipelineInput pipe = new AudioQualityModels.PipelineInput(
                "Pixel 9 Pro", true, true, 96000, AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000, AudioQualityModels.ENCODING_PCM_FLOAT, 2, 48000, 48000,
                false, 0, 0, false, false, false, true,
                false, false, false, supported, AudioQualityModels.UsbDirectState.NONE,
                false);
        AudioQualityModels.HardwareOutputInput hwUsb = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_USB_DEVICE, "FiiO KA17",
                new int[]{44100, 48000, 96000},
                new int[]{AudioQualityModels.ENCODING_PCM_16BIT, AudioQualityModels.ENCODING_PCM_24BIT_PACKED},
                "", 0, 0, false, "");

        AudioQualityModels.ResolvedSignalPath res = AudioQualityModels.resolve(src, pipe, hwUsb);
        for (AudioQualityModels.OutputPathEntry entry : res.outputPaths) {
            assertFalse("Unexpected USB_DIRECT_DRIVER when USB DAC patch is disabled",
                    entry.id == AudioQualityModels.OutputPathId.USB_DIRECT_DRIVER);
            assertFalse("Unexpected inactive USB_BIT_PERFECT when USB DAC patch is disabled",
                    entry.id == AudioQualityModels.OutputPathId.USB_BIT_PERFECT);
            assertFalse("Unexpected inactive USB_PREFERRED_MIXER when USB DAC patch is disabled",
                    entry.id == AudioQualityModels.OutputPathId.USB_PREFERRED_MIXER);
        }

        // If the platform itself already has OS USB Bit-Perfect active, signal-path-only still reports it truthfully.
        AudioQualityModels.PipelineInput osActiveBp = new AudioQualityModels.PipelineInput(
                "Pixel 9 Pro", true, true, 96000, AudioQualityModels.EXO_ENCODING_PCM_24BIT,
                96000, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, 2, 96000, 48000,
                true, 96000, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, true, false, false, true,
                false, false, false, Collections.emptyList(), AudioQualityModels.UsbDirectState.NONE,
                false);
        AudioQualityModels.ResolvedSignalPath resActive = AudioQualityModels.resolve(src, osActiveBp, hwUsb);
        assertEquals(AudioQualityModels.PipelineMode.BIT_PERFECT, resActive.pipelineMode);
        assertEquals(AudioQualityModels.OutputPathId.USB_BIT_PERFECT, resActive.outputPaths.get(0).id);
        assertEquals(AudioQualityModels.PathAvailability.ACTIVE, resActive.outputPaths.get(0).availability);
    }

    @Test
    public void usbDescriptorParserHandlesUac2WithClockSelectorAndSkipsDsd() {
        // Synthetic UAC 2.0 descriptor:
        // AC iface 0 (proto 0x20): ClockSource 0x05 (RW), ClockSelector 0x09 -> [0x05],
        //   InputTerminal 0x01 (USB Streaming, bCSourceID=0x09), FeatureUnit 0x06 (src=0x01, mute+vol RW),
        //   OutputTerminal 0x03 (Headphones, src=0x06).
        // AS iface 1 (proto 0x20):
        //   alt 0 (0 ep),
        //   alt 1: PCM 16-bit (subslot 2), ISO OUT 0x01 async + feedback 0x81 (4B),
        //   alt 2: PCM 24-bit (subslot 3), ISO OUT 0x01 async + feedback 0x81 (4B),
        //   alt 3: PCM 32-bit (subslot 4), ISO OUT 0x01 async + feedback 0x81 (4B),
        //   alt 4: Raw DSD (bmFormats=0x80000000, 32-bit) -> MUST be skipped!
        byte[] uac2 = bytes(
                // Interface 0, alt 0, AudioControl UAC2
                9, 0x04, 0, 0, 0, 0x01, 0x01, 0x20, 0,
                // AC_HEADER (bcdADC 0x0200)
                9, 0x24, 0x01, 0x00, 0x02, 0x08, 0x40, 0x00, 0x00,
                // CLOCK_SOURCE bClockID=0x05, bmAttr=0x01, bmControls=0x07 (freq RW + valid R)
                8, 0x24, 0x0A, 0x05, 0x01, 0x07, 0x00, 0x00,
                // CLOCK_SELECTOR bClockID=0x09, nrPins=1, pin[0]=0x05
                7, 0x24, 0x0B, 0x09, 0x01, 0x05, 0x00,
                // INPUT_TERMINAL id=0x01, wTerminalType=0x0101, bAssoc=0, bCSourceID=0x09, bNrCh=2
                17, 0x24, 0x02, 0x01, 0x01, 0x01, 0x00, 0x09, 0x02, 0x03, 0, 0, 0, 0, 0, 0, 0,
                // FEATURE_UNIT id=0x06, src=0x01, bmaControls(0)=0x0000000F (mute RW + vol RW)
                10, 0x24, 0x06, 0x06, 0x01, 0x0F, 0x00, 0x00, 0x00, 0x00,
                // OUTPUT_TERMINAL id=0x03, type=0x0302, assoc=0, src=0x06, cSrc=0x09
                12, 0x24, 0x03, 0x03, 0x02, 0x03, 0x00, 0x06, 0x09, 0x00, 0x00, 0x00,
                // AS iface 1 alt 0
                9, 0x04, 1, 0, 0, 0x01, 0x02, 0x20, 0,
                // AS iface 1 alt 1: PCM 16-bit (subslot 2)
                9, 0x04, 1, 1, 2, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x01, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 2, 16,
                7, 0x05, 0x01, 0x05, 0x00, 0x02, 1,
                7, 0x05, 0x81, 0x11, 0x04, 0x00, 4,
                // AS iface 1 alt 2: PCM 24-bit (subslot 3)
                9, 0x04, 1, 2, 2, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x01, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 3, 24,
                7, 0x05, 0x01, 0x05, 0x00, 0x03, 1,
                7, 0x05, 0x81, 0x11, 0x04, 0x00, 4,
                // AS iface 1 alt 3: PCM 32-bit (subslot 4)
                9, 0x04, 1, 3, 2, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x01, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 4, 32,
                7, 0x05, 0x01, 0x05, 0x00, 0x04, 1,
                7, 0x05, 0x81, 0x11, 0x04, 0x00, 4,
                // AS iface 1 alt 4: Raw DSD (bmFormats = 0x80000000, non-PCM)
                9, 0x04, 1, 4, 2, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x00, 0, 0, 0x80, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 4, 32,
                7, 0x05, 0x01, 0x05, 0x00, 0x04, 1,
                7, 0x05, 0x81, 0x11, 0x04, 0x00, 4
        );

        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(uac2);
        assertTrue(parsed.isValidPlaybackDevice());
        assertEquals(2, parsed.uacVersion);
        assertEquals(0, parsed.audioControlInterfaceId);
        assertEquals(0x06, parsed.featureUnitId);
        assertTrue(parsed.featureUnitSupportsMute);
        assertTrue(parsed.featureUnitSupportsVolume);
        assertEquals(3, parsed.playbackAltSettings.size()); // Alt 4 (DSD) skipped!

        UsbAudioDescriptorParser.AltSettingInfo alt24 =
                UsbAudioDescriptorParser.selectBestAltSetting(parsed, 24, 96000, 2);
        assertNotNull(alt24);
        assertNotNull(parsed.clockFor(alt24));
        assertEquals(0x05, parsed.clockFor(alt24).sourceId); // ClockSelector 0x09 -> ClockSource 0x05
        assertEquals(2, alt24.altSetting);
        assertEquals(3, alt24.subslotBytes);
        assertEquals(24, alt24.bitResolution);
        assertEquals(0x01, alt24.endpointOut);
        assertEquals(0x81, alt24.endpointFeedback);
        assertTrue(alt24.isHighSpeedTransport());

        // UAC2 RANGE response: 3 discrete rates (44100, 96000, 192000)
        byte[] rangeBuf = bytes(
                3, 0,
                0x44, 0xAC, 0x00, 0x00, 0x44, 0xAC, 0x00, 0x00, 0, 0, 0, 0,
                0x00, 0x77, 0x01, 0x00, 0x00, 0x77, 0x01, 0x00, 0, 0, 0, 0,
                0x00, 0xEE, 0x02, 0x00, 0x00, 0xEE, 0x02, 0x00, 0, 0, 0, 0
        );
        int[] rates = UsbAudioDescriptorParser.parseUac2SampleRateRange(rangeBuf, rangeBuf.length);
        assertEquals(3, rates.length);
        assertEquals(44100, rates[0]);
        assertEquals(96000, rates[1]);
        assertEquals(192000, rates[2]);
    }

    @Test
    public void usbDescriptorParserHandlesUac1FullSpeed24Bit96k() {
        // Synthetic UAC 1.0 Full-Speed 24-bit/96kHz dongle (plus an ignored Mic IN interface)
        byte[] uac1 = bytes(
                // AC iface 0 (proto 0x00)
                9, 0x04, 0, 0, 0, 0x01, 0x01, 0x00, 0,
                9, 0x24, 0x01, 0x00, 0x01, 0x1E, 0x00, 0x01, 0x01,
                12, 0x24, 0x02, 0x01, 0x01, 0x01, 0x00, 0x02, 0x03, 0x00, 0x00, 0x00,
                9, 0x24, 0x06, 0x02, 0x01, 0x01, 0x03, 0x00, 0x00,
                // AS Playback iface 1 alt 1: 24-bit (subframe 3), rates 44100, 48000, 96000
                9, 0x04, 1, 1, 1, 0x01, 0x02, 0x00, 0,
                7, 0x24, 0x01, 0x01, 0x01, 0x01, 0x00,
                17, 0x24, 0x02, 0x01, 2, 3, 24, 3,
                    0x44, 0xAC, 0x00, // 44100
                    0x80, 0xBB, 0x00, // 48000
                    0x00, 0x77, 0x01, // 96000
                9, 0x05, 0x01, 0x09, 0x46, 0x02, 1, 0, 0, // ISO OUT 0x01, Adaptive, maxPkt=582
                7, 0x25, 0x01, 0x01, 0x00, 0x00, 0x00,    // CS_ENDPOINT: sampling freq control supported
                // AS Microphone iface 2 alt 1 (ISO IN only -> MUST be ignored)
                9, 0x04, 2, 1, 1, 0x01, 0x02, 0x00, 0,
                7, 0x24, 0x01, 0x04, 0x01, 0x01, 0x00,
                11, 0x24, 0x02, 0x01, 1, 2, 16, 1, 0x80, 0xBB, 0x00,
                9, 0x05, 0x82, 0x05, 0x64, 0x00, 1, 0, 0
        );

        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(uac1);
        assertTrue(parsed.isValidPlaybackDevice());
        assertEquals(1, parsed.uacVersion);
        assertEquals(1, parsed.playbackAltSettings.size());
        assertEquals(96000, parsed.getMaxDescriptorSampleRateHz());
        assertEquals(24, parsed.getMaxBitDepth());

        UsbAudioDescriptorParser.AltSettingInfo alt96 =
                UsbAudioDescriptorParser.selectBestAltSetting(parsed, 24, 96000, 2);
        assertNotNull(alt96);
        assertEquals(1, alt96.interfaceNumber);
        assertEquals(1, alt96.altSetting);
        assertEquals(3, alt96.subslotBytes);
        assertEquals(24, alt96.bitResolution);
        assertTrue(alt96.epSupportsFreqControl);
        assertFalse(alt96.isHighSpeedTransport());

        // 192 kHz is NOT supported by this 96 kHz UAC1 dongle -> must return null so engine falls back safely
        assertNull(UsbAudioDescriptorParser.selectBestAltSetting(parsed, 24, 192000, 2));
    }

    @Test
    public void usbHardwareVolumeParsingTopologyAndDbCurve() {
        // UAC 2.0 descriptor with TWO Feature Units:
        // - FU 0x06 on Mic IN (0x04) -> USB Capture OUT (0x05, wTerminalType=0x0101) — MUST be ignored!
        // - FU 0x0A on Playback USB IN (0x01) -> Mixer (0x08) -> FU 0x0A (per-channel L+R vol only!) -> Headphones OUT (0x03)
        byte[] uac2Graph = bytes(
                9, 0x04, 0, 0, 0, 0x01, 0x01, 0x20, 0,
                9, 0x24, 0x01, 0x00, 0x02, 0x08, 0x60, 0x00, 0x00,
                8, 0x24, 0x0A, 0x05, 0x01, 0x07, 0x00, 0x00,
                // Playback USB InputTerminal 0x01
                17, 0x24, 0x02, 0x01, 0x01, 0x01, 0x00, 0x05, 0x02, 0x03, 0, 0, 0, 0, 0, 0, 0,
                // Mic InputTerminal 0x04 (0x0201)
                17, 0x24, 0x02, 0x04, 0x01, 0x02, 0x00, 0x05, 0x01, 0x01, 0, 0, 0, 0, 0, 0, 0,
                // Mic FeatureUnit 0x06 (src=0x04, master vol RW)
                10, 0x24, 0x06, 0x06, 0x04, 0x0F, 0x00, 0x00, 0x00, 0x00,
                // USB Capture OutputTerminal 0x05 (type 0x0101, src=0x06)
                12, 0x24, 0x03, 0x05, 0x01, 0x01, 0x00, 0x06, 0x05, 0, 0, 0,
                // MixerUnit 0x08 (1 pin = 0x01)
                7, 0x24, 0x04, 0x08, 0x01, 0x01, 0x00,
                // Playback FeatureUnit 0x0A (src=0x08; ch0=mute RW only, ch1=vol RW, ch2=vol RW)
                18, 0x24, 0x06, 0x0A, 0x08,
                    0x03, 0x00, 0x00, 0x00, // ch0: mute RW
                    0x0C, 0x00, 0x00, 0x00, // ch1: vol RW
                    0x0C, 0x00, 0x00, 0x00, // ch2: vol RW
                    0x00,
                // Headphones OutputTerminal 0x03 (type 0x0302, src=0x0A)
                12, 0x24, 0x03, 0x03, 0x02, 0x03, 0x00, 0x0A, 0x05, 0, 0, 0,
                // AS playback alt 1
                9, 0x04, 1, 1, 1, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x01, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 3, 24,
                7, 0x05, 0x01, 0x05, 0x00, 0x03, 1
        );

        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(uac2Graph);
        assertEquals(0x0A, parsed.featureUnitId); // Must pick playback FU 0x0A (not mic FU 0x06!)
        assertTrue(parsed.featureUnitMasterMute);
        assertFalse(parsed.featureUnitMasterVolume);
        assertTrue(parsed.featureUnitPerChannelVolume);
        assertTrue(parsed.featureUnitSupportsVolume);

        // UAC2 FU_VOLUME_CONTROL RANGE response: 1 subrange: -64.0 dB (-16384), 0.0 dB (0), step 0.5 dB (128)
        byte[] volRangeBytes = bytes(
                1, 0,
                0x00, 0xC0, // -16384 (-64.0 dB)
                0x00, 0x00, // 0 (0.0 dB)
                0x80, 0x00  // 128 (0.5 dB step)
        );
        UsbAudioDescriptorParser.VolumeRange range =
                UsbAudioDescriptorParser.parseUac2VolumeRange(volRangeBytes, volRangeBytes.length);
        assertNotNull(range);
        assertEquals(-16384, range.minDb256);
        assertEquals(0, range.maxDb256);
        assertEquals(128, range.resDb256);

        // Quantization & curve endpoints
        assertEquals(0, UsbAudioDescriptorParser.percentToVolumeDb256(100f, range.minDb256, range.maxDb256, range.resDb256));
        assertEquals(-16384, UsbAudioDescriptorParser.percentToVolumeDb256(0f, range.minDb256, range.maxDb256, range.resDb256));
        int mid = UsbAudioDescriptorParser.percentToVolumeDb256(50f, range.minDb256, range.maxDb256, range.resDb256);
        assertEquals(0, (mid - range.minDb256) % range.resDb256); // Exact hardware step multiple
        assertTrue("Expected mid dB between -35 dB and -15 dB, got " + mid, mid > -9000 && mid < -3800);

        // Round-trip percent <-> dB
        float backPct = UsbAudioDescriptorParser.volumeDb256ToPercent(mid, range.minDb256, range.maxDb256, false);
        assertTrue(Math.abs(backPct - 50f) < 2.0f);
        assertEquals(0f, UsbAudioDescriptorParser.volumeDb256ToPercent(mid, range.minDb256, range.maxDb256, true), 0.001f);

        assertEquals("0.0 dB", UsbAudioDescriptorParser.formatVolumeDb(0));
        assertEquals("-18.5 dB", UsbAudioDescriptorParser.formatVolumeDb(-18 * 256 - 128));
        assertEquals("+3.0 dB", UsbAudioDescriptorParser.formatVolumeDb(3 * 256));
        assertEquals("-∞ dB", UsbAudioDescriptorParser.formatVolumeDb(UsbAudioDescriptorParser.VOLUME_SILENCE_DB256));
    }

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) (values[i] & 0xFF);
        return out;
    }

    @Test
    public void floatAtNonzeroOffsetProducesSignedLittleEndianPacked24() {
        int offset = 5;
        ByteBuffer src = ByteBuffer.allocateDirect(offset + 4 * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        src.position(offset);
        src.putFloat(-1.0f).putFloat(-0x123456 / 8388608.0f).putFloat(0x123456 / 8388608.0f).putFloat(1.0f);
        src.flip();

        ByteBuffer dst = ByteBuffer.allocate(12).order(ByteOrder.BIG_ENDIAN);
        assertEquals(12, AudioQualityModels.convertPcmSamples(
                src, offset, ENCODING_PCM_FLOAT, dst, ENCODING_PCM_24BIT_PACKED, 4));
        assertArrayEquals(bytes(0x00, 0x00, 0x80, 0xaa, 0xcb, 0xed,
                                0x56, 0x34, 0x12, 0xff, 0xff, 0x7f), dst.array());
        assertEquals(ByteOrder.BIG_ENDIAN, dst.order());
        assertEquals(0, src.position());
    }

    @Test
    public void exhaustive24BitFloatRoundTripAndIntWideningAreBitExact() {
        // Exhaustively verify all 16,777,216 24-bit signed integers through Apple Music's
        // exact FloatResamplingAudioProcessor scaling factor (1.0 / 0x7FFFFFFF).
        final double factor = 4.656612875245797E-10d;
        for (int s24 = -8388608; s24 <= 8388607; s24++) {
            float f = (float) (((double) (s24 << 8)) * factor);
            int recovered = AudioQualityModels.floatToSigned24(f);
            assertEquals("Mismatch at s24=" + s24, s24, recovered);
        }

        // Verify ByteBuffer packing for FLOAT -> PCM_24BIT_PACKED and PCM_32BIT
        int[] samples = {-8388608, -123456, 0, 123456, 8388607};
        ByteBuffer floatBuf = ByteBuffer.allocate(samples.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (int s : samples) {
            floatBuf.putFloat((float) (((double) (s << 8)) * factor));
        }
        floatBuf.flip();

        ByteBuffer out24 = ByteBuffer.allocate(samples.length * 3).order(ByteOrder.LITTLE_ENDIAN);
        int written24 = AudioQualityModels.convertPcmSamples(
                floatBuf, 0, AudioQualityModels.ENCODING_PCM_FLOAT,
                out24, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, samples.length);
        assertEquals(samples.length * 3, written24);
        for (int i = 0; i < samples.length; i++) {
            int p = i * 3;
            int got = (out24.get(p) & 0xFF)
                    | ((out24.get(p + 1) & 0xFF) << 8)
                    | (out24.get(p + 2) << 16); // sign-extended top byte
            assertEquals(samples[i], got);
        }

        ByteBuffer out32 = ByteBuffer.allocate(samples.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        int written32 = AudioQualityModels.convertPcmSamples(
                floatBuf, 0, AudioQualityModels.ENCODING_PCM_FLOAT,
                out32, AudioQualityModels.ENCODING_PCM_32BIT, samples.length);
        assertEquals(samples.length * 4, written32);
        for (int i = 0; i < samples.length; i++) {
            assertEquals(samples[i] << 8, out32.getInt(i * 4));
        }

        // Verify 16-bit -> 24-bit and 32-bit zero-padded lossless widening
        short[] s16 = {Short.MIN_VALUE, -1, 0, 12345, Short.MAX_VALUE};
        ByteBuffer pcm16 = ByteBuffer.allocate(s16.length * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (short v : s16) pcm16.putShort(v);
        pcm16.flip();

        ByteBuffer w24 = ByteBuffer.allocate(s16.length * 3).order(ByteOrder.LITTLE_ENDIAN);
        AudioQualityModels.convertPcmSamples(
                pcm16, 0, AudioQualityModels.ENCODING_PCM_16BIT,
                w24, AudioQualityModels.ENCODING_PCM_24BIT_PACKED, s16.length);
        for (int i = 0; i < s16.length; i++) {
            assertEquals(0, w24.get(i * 3));
            short hi = (short) ((w24.get(i * 3 + 1) & 0xFF) | ((w24.get(i * 3 + 2) & 0xFF) << 8));
            assertEquals(s16[i], hi);
        }
    }

    private static AudioQualityModels.PipelineInput activeUsbPipeline(boolean bitPerfectReadback,
            int processorEncoding, AudioQualityModels.UsbDirectState direct) {
        return new AudioQualityModels.PipelineInput(
                "Phone", true, true, 44_100, EXO_ENCODING_PCM_24BIT, 44_100, ENCODING_PCM_24BIT_PACKED, 2,
                48_000, 48_000, bitPerfectReadback, 44_100, ENCODING_PCM_24BIT_PACKED, false, false, false, true,
                true, true, false, Collections.emptyList(), direct, true, USB_MIXER_ATTEMPT_NONE,
                0, 0, false, processorEncoding, 12);
    }

    @Test
    public void defaultBehaviorReadbackSupersedesEarlierBitPerfectSession() {
        var source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 24, 44_100, 2, 900_000, "alac", 0, "", "");
        var result = resolveUsb(source, activeUsbPipeline(false, ENCODING_PCM_24BIT_PACKED,
                AudioQualityModels.UsbDirectState.NONE));
        assertEquals(AudioQualityModels.PipelineMode.USB_PREFERRED_MIXER, result.pipelineMode);
        assertEquals(AudioQualityModels.SignalIntegrity.LOSSLESS, result.integrity);
    }

    @Test
    public void onlyAndroidPathTraversesThe16BitAudioProcessorStage() {
        var source = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 24, 44_100, 2, 900_000, "alac", 0, "", "");
        var android = resolveUsb(source, activeUsbPipeline(true, ENCODING_PCM_16BIT, AudioQualityModels.UsbDirectState.NONE));
        assertEquals(24, android.outputBitDepth);
        assertEquals(AudioQualityModels.SignalIntegrity.RESAMPLED, android.integrity);
        var direct = new AudioQualityModels.UsbDirectState(
                true, true, true, true, true, "DAC", 2, 44_100, 24, 3, 44_100, 24, 96_000, "", 0);
        assertEquals(AudioQualityModels.SignalIntegrity.BIT_PERFECT,
                resolveUsb(source, activeUsbPipeline(true, ENCODING_PCM_16BIT, direct)).integrity);
    }

    @Test
    public void aptxLosslessRequiresALosslessSourceAndAacNeverInheritsPcmPrecision() {
        var hw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BLUETOOTH_A2DP, "Headphones", new int[]{44_100},
                new int[]{ENCODING_PCM_16BIT}, "aptX Lossless", 16, 44_100, false, "");
        var pipe = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 44_100, ENCODING_PCM_16BIT, 44_100, ENCODING_PCM_16BIT, 2,
                44_100, 44_100, false, 0, 0, false, false, false, true);
        var aac = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HIGH_QUALITY, 16, 44_100, 2, 256_000, "audio/mp4a-latm", 0, "", "");
        var result = AudioQualityModels.resolve(aac, pipe, hw);
        assertEquals(0, result.sourceBitDepth);
        assertEquals(AudioQualityModels.SignalIntegrity.BLUETOOTH_COMPRESSED, result.integrity);
        var alac = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 44_100, 2, 900_000, "alac", 0, "", "");
        assertEquals(AudioQualityModels.SignalIntegrity.LOSSLESS, AudioQualityModels.resolve(alac, pipe, hw).integrity);
    }

    @Test
    public void aptxLosslessMustPreserveSourceBitDepthAtTheBluetoothOutput() {
        var alac = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 24, 44_100, 2, 900_000, "alac", 0, "", "");
        var pipe = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 44_100, EXO_ENCODING_PCM_24BIT, 44_100, ENCODING_PCM_24BIT_PACKED, 2,
                44_100, 44_100, false, 0, 0, false, false, false, true);
        for (int bits : new int[]{16, 24}) {
            var hw = new AudioQualityModels.HardwareOutputInput(
                    AudioQualityModels.DEV_BLUETOOTH_A2DP, "Headphones", new int[]{44_100},
                    new int[]{ENCODING_PCM_24BIT_PACKED}, "aptX Lossless", bits, 44_100, false, "");
            var path = AudioQualityModels.resolve(alac, pipe, hw);
            assertEquals(bits, path.outputBitDepth);
            assertEquals(bits == 16 ? AudioQualityModels.SignalIntegrity.BLUETOOTH_COMPRESSED
                    : AudioQualityModels.SignalIntegrity.LOSSLESS, path.integrity);
        }
    }

    @Test
    public void bitPerfectVerdictReflectsContainersDspLossyAndUsbFallbackAccurately() {
        // 1. 16-bit lossless zero-padded in 32-bit USB Direct container -> BIT_PERFECT
        AudioQualityModels.SourceInput lossless16 = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_LOSSLESS, 16, 44100, 2, 900000, "alac",
                AudioQualityModels.CAP_LOSSLESS, "Track", "Artist");
        AudioQualityModels.UsbDirectState direct32 = new AudioQualityModels.UsbDirectState(
                true, true, true, true, true, "DAC", 2, 44100, 32, 4, 44100, 32, 192000, "", 0);
        AudioQualityModels.PipelineInput directPipeWithAppDsp = new AudioQualityModels.PipelineInput(
                "Phone", false, true, 44100, ENCODING_PCM_16BIT, 0, 0, 2, 48000, 48000,
                false, 0, 0, false, true, true, true, false, false, false,
                Collections.emptyList(), direct32, true, USB_MIXER_ATTEMPT_NONE, 0, 0, false, 0, 0, true);
        AudioQualityModels.HardwareOutputInput speakerHw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_BUILTIN_SPEAKER, "Phone", new int[]{48000},
                new int[]{ENCODING_PCM_16BIT}, "", 0, 0, false, "");
        AudioQualityModels.ResolvedSignalPath directRes = AudioQualityModels.resolve(
                lossless16, directPipeWithAppDsp, speakerHw);
        assertEquals(AudioQualityModels.SignalIntegrity.BIT_PERFECT, directRes.integrity);

        // 2. 24-bit lossless truncated to 16-bit USB container -> RESAMPLED (not Bit-Perfect)
        AudioQualityModels.SourceInput hiRes24 = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HI_RES_LOSSLESS, 24, 96000, 2, 3200000, "alac",
                AudioQualityModels.CAP_HI_RES_LOSSLESS, "Track", "Artist");
        AudioQualityModels.UsbDirectState direct16Only = new AudioQualityModels.UsbDirectState(
                true, true, true, true, true, "16-bit DAC", 1, 96000, 16, 2, 0, 16, 96000, "", 0);
        AudioQualityModels.PipelineInput truncatedPipe = new AudioQualityModels.PipelineInput(
                "Phone", false, true, 96000, EXO_ENCODING_PCM_24BIT, 0, 0, 2, 48000, 48000,
                false, 0, 0, false, false, false, true, false, false, false,
                Collections.emptyList(), direct16Only);
        assertEquals(AudioQualityModels.SignalIntegrity.RESAMPLED,
                AudioQualityModels.resolve(hiRes24, truncatedPipe, speakerHw).integrity);

        // 3. Android 14+ BIT_PERFECT when AudioDeviceInfo only advertises 48k/16b mixer defaults
        List<AudioQualityModels.UsbMixerOption> hal96 = Collections.singletonList(
                new AudioQualityModels.UsbMixerOption(true, ENCODING_PCM_24BIT_PACKED, 96000, 12));
        AudioQualityModels.HardwareOutputInput limitedInfoUsbHw = new AudioQualityModels.HardwareOutputInput(
                AudioQualityModels.DEV_USB_DEVICE, "Dongle DAC", new int[]{48000},
                new int[]{ENCODING_PCM_16BIT}, "", 0, 0, false, "");
        AudioQualityModels.PipelineInput bpClean = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 96000, EXO_ENCODING_PCM_24BIT, 96000, ENCODING_PCM_24BIT_PACKED, 2,
                48000, 48000, true, 96000, ENCODING_PCM_24BIT_PACKED, false, false, false, true,
                true, true, false, hal96);
        AudioQualityModels.ResolvedSignalPath bpCleanRes = AudioQualityModels.resolve(
                hiRes24, bpClean, limitedInfoUsbHw);
        assertEquals(AudioQualityModels.SignalIntegrity.BIT_PERFECT, bpCleanRes.integrity);
        assertEquals(96000, bpCleanRes.outputSampleRateHz);
        assertEquals(24, bpCleanRes.outputBitDepth);
        assertEquals(96000, bpCleanRes.outputMaxSampleRateHz);
        assertEquals(24, bpCleanRes.outputMaxBitDepth);

        // 4. Android 14+ BIT_PERFECT with Sound Check or Vocal Separation active -> never BIT_PERFECT
        AudioQualityModels.PipelineInput bpSoundCheck = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 96000, EXO_ENCODING_PCM_24BIT, 96000, ENCODING_PCM_24BIT_PACKED, 2,
                48000, 48000, true, 96000, ENCODING_PCM_24BIT_PACKED, false, true, false, true,
                true, true, false, hal96);
        assertEquals(AudioQualityModels.SignalIntegrity.HI_RES_LOSSLESS,
                AudioQualityModels.resolve(hiRes24, bpSoundCheck, limitedInfoUsbHw).integrity);
        AudioQualityModels.PipelineInput bpVocalSep = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 96000, EXO_ENCODING_PCM_24BIT, 96000, ENCODING_PCM_24BIT_PACKED, 2,
                48000, 48000, true, 96000, ENCODING_PCM_24BIT_PACKED, false, false, false, true,
                true, true, false, hal96, AudioQualityModels.UsbDirectState.NONE, true,
                USB_MIXER_ATTEMPT_NONE, 0, 0, false, 0, 0, true);
        assertEquals(AudioQualityModels.SignalIntegrity.STANDARD,
                AudioQualityModels.resolve(hiRes24, bpVocalSep, limitedInfoUsbHw).integrity);

        // 5. Lossy AAC over USB Direct -> sourceBitDepth == 0 and SignalIntegrity.STANDARD
        AudioQualityModels.SourceInput aac = new AudioQualityModels.SourceInput(
                AudioQualityModels.VARIANT_HIGH_QUALITY, -1, 44100, 2, 256000, "audio/mp4a-latm",
                0, "AAC Song", "Artist");
        AudioQualityModels.ResolvedSignalPath aacDirect = AudioQualityModels.resolve(
                aac, directPipeWithAppDsp, speakerHw);
        assertEquals(0, aacDirect.sourceBitDepth);
        assertEquals(AudioQualityModels.SignalIntegrity.STANDARD, aacDirect.integrity);

        // 6. USB Direct fallback to standard AudioTrack -> USB_DIRECT_DRIVER unavailable & not BIT_PERFECT
        AudioQualityModels.UsbDirectState fallbackDirect = new AudioQualityModels.UsbDirectState(
                true, true, true, true, false, "DAC", 2, 0, 0, 0, 0, 24, 48000, "RATE_UNSUPPORTED", 96000);
        AudioQualityModels.PipelineInput fallbackPipe = new AudioQualityModels.PipelineInput(
                "Phone", true, true, 96000, EXO_ENCODING_PCM_24BIT, 96000, ENCODING_PCM_FLOAT, 2,
                48000, 48000, false, 0, 0, false, false, false, true,
                false, false, false, Collections.emptyList(), fallbackDirect);
        AudioQualityModels.ResolvedSignalPath fallbackRes = AudioQualityModels.resolve(
                hiRes24, fallbackPipe, limitedInfoUsbHw);
        assertEquals(PathAvailability.UNAVAILABLE, availability(fallbackRes, OutputPathId.USB_DIRECT_DRIVER));
        assertEquals(AudioQualityModels.SignalIntegrity.RESAMPLED, fallbackRes.integrity);
    }
}
