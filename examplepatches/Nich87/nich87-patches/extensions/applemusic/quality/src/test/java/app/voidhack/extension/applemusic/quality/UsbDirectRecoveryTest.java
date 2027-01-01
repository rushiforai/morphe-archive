package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class UsbDirectRecoveryTest {
    private static final byte[] DATA_OUT = {7, 5, 1, 5, (byte) 192, 0, 1};

    @Test
    public void recoveryRetainsTargetsAcrossRepeatedFailuresAndIndependentDevices() {
        UsbDirectLifecyclePolicy.RecoveryState state = new UsbDirectLifecyclePolicy.RecoveryState();
        state.recordFailure(7, Set.of(1, 3));
        state.recordFailure(7, Set.of(4));
        state.recordFailure(8, Set.of(0));
        state.recoveredOrDetached(9);
        assertEquals(Set.of(1, 3, 4), state.interfacesFor(7));
        assertEquals(Set.of(7, 8), state.deviceIds());
        state.recoveredOrDetached(8);
        assertTrue(state.needsRecovery(7));
        assertFalse(state.needsRecovery(8));
        state.recoveredOrDetached(7);
        assertTrue(state.deviceIds().isEmpty());
    }

    @Test
    public void activeConfigUsesTheDeviceReplyAndFallsBackOnlyOnFailedSingleConfigReads() {
        Uac2Clock.ControlTransfer activeThree = (type, request, value, index, data, length, timeout) -> {
            assertEquals(0x80, type);
            assertEquals(8, request);
            assertEquals(0, value);
            assertEquals(0, index);
            assertEquals(1, length);
            assertEquals(500, timeout);
            data[0] = 3;
            return 1;
        };
        assertEquals(3, new UsbAudioDescriptorParser.ActiveConfiguration(activeThree, 0).value);
        Uac2Clock.ControlTransfer failed = (type, request, value, index, data, length, timeout) -> -1;
        UsbAudioDescriptorParser.ActiveConfiguration fallback = new UsbAudioDescriptorParser.ActiveConfiguration(failed, 3);
        assertEquals(-1, fallback.transferResult);
        assertEquals(3, fallback.value);
        assertEquals(0, new UsbAudioDescriptorParser.ActiveConfiguration(failed, 0).value);
        Uac2Clock.ControlTransfer unconfigured = (type, request, value, index, data, length, timeout) -> 1;
        assertEquals(0, new UsbAudioDescriptorParser.ActiveConfiguration(unconfigured, 3).value);
    }

    @Test
    public void cachedInterfaceNumbersRequireAConfirmedMatchingConfiguration() {
        for (int result : new int[]{-1, 0, 1}) {
            Uac2Clock.ControlTransfer reply = (t, r, v, i, data, n, ms) -> {
                data[0] = 3;
                return result;
            };
            UsbAudioDescriptorParser.ActiveConfiguration active = new UsbAudioDescriptorParser.ActiveConfiguration(reply, 3);
            assertEquals(result == 1, active.confirms(3));
            assertFalse(active.confirms(1));
        }
    }

    @Test
    public void delayedVolumeWriteCannotApplyOldGainOrReplaceTheNewStreamsWrite() {
        UsbVolumeQueue writes = new UsbVolumeQueue();
        long previous = writes.generation();
        assertTrue(writes.offer(previous, 0, true));
        writes.advance();
        assertNull(writes.take());

        long current = writes.generation();
        assertTrue(writes.offer(current, -256, false));
        assertFalse(writes.offer(current, -512, false));
        assertFalse(writes.offer(previous, 0, true));
        UsbVolumeQueue.Write write = writes.take();
        assertEquals(-512, write.db256);
        assertFalse(write.mute);
        assertNull(writes.take());
    }

    @Test
    public void incompleteCandidateSetupOutranksDefinitiveRateRejectionInEitherOrder() {
        UsbAudioDescriptorParser.PlaybackFailure rate = UsbAudioDescriptorParser.PlaybackFailure.RATE_UNSUPPORTED;
        UsbAudioDescriptorParser.PlaybackFailure setup = UsbAudioDescriptorParser.PlaybackFailure.SETUP_FAILED;
        assertEquals(rate, UsbAudioDescriptorParser.PlaybackFailure.CHANNEL_UNSUPPORTED.combine(rate));
        assertEquals(rate, rate.combine(rate));
        assertEquals(setup, setup.combine(rate));
        assertEquals(setup, rate.combine(setup));
        assertEquals(UsbAudioDescriptorParser.PlaybackFailure.OPEN_FAILED,
                UsbAudioDescriptorParser.PlaybackFailure.OPEN_FAILED.combine(rate));
    }

    @Test
    public void volumeUnitFollowsSelectedPlaybackTerminal() {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        raw.writeBytes(new byte[]{9, 4, 0, 0, 0, 1, 1, 0, 0});
        // Two USB input terminals with independent master-volume and per-channel-volume units.
        raw.writeBytes(new byte[]{9, 0x24, 6, 3, 1, 1, 3, 0, 0});
        raw.writeBytes(new byte[]{9, 0x24, 6, 4, 2, 1, 0, 2, 0});
        raw.writeBytes(new byte[]{9, 0x24, 3, 5, 1, 3, 0, 3, 0});
        raw.writeBytes(new byte[]{9, 0x24, 3, 6, 1, 3, 0, 4, 0});
        writeAlt(raw, 1, DATA_OUT);
        writeAlt(raw, 2, DATA_OUT);
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(raw.toByteArray());
        UsbAudioDescriptorParser.FeatureUnitInfo second = parsed.featureUnitFor(parsed.playbackAltSettings.get(1));
        assertEquals(3, parsed.featureUnitId);
        assertEquals(3, parsed.featureUnitFor(parsed.playbackAltSettings.get(0)).unitId);
        assertEquals(4, second.unitId);
        assertTrue(second.perChannelVolume);
        assertFalse(second.masterVolume);
        assertFalse(second.supportsMute());
    }

    @Test
    public void uac1StreamingCollectionsBindRepeatedFeatureUnitIdsToTheOwningFunction() {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        // AC 0 owns AS 2. AC 1 owns AS 3, which appears first in descriptor order.
        for (int ac = 0; ac <= 1; ac++) {
            body.writeBytes(new byte[]{9, 4, (byte) ac, 0, 0, 1, 1, 0, 0});
            body.writeBytes(new byte[]{9, 0x24, 1, 0, 1, 18, 0, 1, (byte) (ac + 2)});
            body.writeBytes(new byte[]{9, 0x24, 6, 4, 1, 1, (byte) (ac == 0 ? 1 : 2), 0, 0});
        }
        for (int as = 3; as >= 2; as--) {
            ByteArrayOutputStream alt = new ByteArrayOutputStream();
            writeAlt(alt, 1, DATA_OUT);
            byte[] descriptor = alt.toByteArray();
            descriptor[2] = (byte) as;
            body.writeBytes(descriptor);
        }
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        int length = body.size() + 9;
        raw.writeBytes(new byte[]{9, 2, (byte) length, (byte) (length >> 8), 4, 3, 0, (byte) 0x80, 50});
        raw.writeBytes(body.toByteArray());
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parseForConfiguration(
                raw.toByteArray(), 3).device;
        assertEquals(1, parsed.uacVersion);
        assertEquals(2, parsed.playbackAltSettings.size());
        UsbAudioDescriptorParser.AltSettingInfo first = parsed.playbackAltSettings.get(0);
        UsbAudioDescriptorParser.AltSettingInfo second = parsed.playbackAltSettings.get(1);
        assertEquals(1, parsed.controlInterfaceFor(first));
        assertEquals(0, parsed.controlInterfaceFor(second));
        assertTrue(parsed.featureUnitFor(first).masterVolume);
        assertFalse(parsed.featureUnitFor(first).masterMute);
        assertTrue(parsed.featureUnitFor(second).masterMute);
        assertFalse(parsed.featureUnitFor(second).masterVolume);
    }

    @Test
    public void captureDataInAndFeedbackOutCannotQualifyAsPlayback() {
        byte[] capture = {7, 5, (byte) 0x81, 5, (byte) 192, 0, 1};
        byte[] feedback = {7, 5, 2, 0x11, 3, 0, 1};
        assertFalse(parseAlt(capture, feedback).isValidPlaybackDevice());
    }

    @Test
    public void playbackWithoutAudioControlDoesNotInventInterfaceZero() {
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = parseAlt(DATA_OUT);
        assertNotNull(UsbAudioDescriptorParser.selectBestAltSetting(parsed, 16, 48_000, 2));
        assertEquals(-1, parsed.audioControlInterfaceId);
    }

    @Test
    public void smallInputEndpointMustBeExplicitFeedbackOrFollowDataOutWithDataUsage() {
        byte[] smallData = {7, 5, (byte) 0x82, 1, 4, 0, 1};
        byte[] implicitFeedbackData = {7, 5, (byte) 0x83, 0x21, 4, 0, 1};
        byte[] explicitFeedback = {7, 5, (byte) 0x84, 0x11, 4, 0, 1};
        assertEquals(0, parseAlt(smallData, DATA_OUT).playbackAltSettings.get(0).endpointFeedback);
        assertEquals(0, parseAlt(DATA_OUT, implicitFeedbackData).playbackAltSettings.get(0).endpointFeedback);
        assertEquals(0x82, parseAlt(DATA_OUT, smallData).playbackAltSettings.get(0).endpointFeedback);
        assertEquals(0x84, parseAlt(explicitFeedback, DATA_OUT).playbackAltSettings.get(0).endpointFeedback);
    }

    private static UsbAudioDescriptorParser.ParsedUsbAudioDevice parseAlt(byte[]... endpoints) {
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        writeAlt(raw, 1, endpoints);
        return UsbAudioDescriptorParser.parse(raw.toByteArray());
    }

    private static void writeAlt(ByteArrayOutputStream raw, int terminal, byte[]... endpoints) {
        raw.writeBytes(new byte[]{9, 4, (byte) terminal, 1, (byte) endpoints.length, 1, 2, 0, 0});
        raw.writeBytes(new byte[]{7, 0x24, 1, (byte) terminal, 0, 1, 0});
        raw.writeBytes(new byte[]{11, 0x24, 2, 1, 2, 2, 16, 1, (byte) 0x80, (byte) 0xbb, 0});
        for (byte[] endpoint : endpoints) raw.writeBytes(endpoint);
    }
}
