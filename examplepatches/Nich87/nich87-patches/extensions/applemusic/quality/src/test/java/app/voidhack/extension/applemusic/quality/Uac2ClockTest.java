package app.voidhack.extension.applemusic.quality;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class Uac2ClockTest {
    @Test
    public void checksContinuousAndSteppedSubrangesAtTheSelectedClock() {
        ByteBuffer reply = ByteBuffer.allocate(26).order(ByteOrder.LITTLE_ENDIAN);
        reply.putShort((short) 2).putInt(8000).putInt(96000).putInt(1)
                .putInt(100000).putInt(160000).putInt(10000);
        UsbAudioDescriptorParser.Uac2RateTable table = new Uac2Clock(3, 7, 1).queryRateTable(
                (type, request, value, index, data, length, timeout) -> {
                    assertEquals(0x703, index);
                    System.arraycopy(reply.array(), 0, data, 0, reply.capacity());
                    return reply.capacity();
                });
        assertTrue(table.complete);
        assertTrue(table.supportsRate(32_000));
        assertTrue(table.supportsRate(32_001));
        assertTrue(table.supportsRate(110_000));
        assertTrue(table.rulesOut(110_001));
        assertTrue(table.rulesOut(96_001));
        assertEquals(160_000, table.maxRateHz());
    }

    @Test
    public void truncatedRangeDefersUnlistedRateToCurrentRateVerification() {
        Uac2Clock clock = new Uac2Clock(0, 1, 1);
        Uac2Clock.ControlTransfer device = (type, request, value, index, data, length, timeout) -> {
            if (request == 1) return replyRate(data, 32_000);
            return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
                    .putShort((short) 2).putInt(48_000).putInt(48_000).putInt(0).position();
        };
        UsbAudioDescriptorParser.Uac2RateTable table = clock.queryRateTable(device);
        assertFalse(table.complete);
        assertTrue(table.supportsRate(48_000));
        assertFalse(table.rulesOut(32_000));
        assertTrue(clock.confirmsRate(device, 32_000));
    }

    @Test
    public void readsRatesBeyondTheFirst256BytesOfRange() {
        int count = 22;
        ByteBuffer reply = ByteBuffer.allocate(2 + count * 12).order(ByteOrder.LITTLE_ENDIAN);
        reply.putShort((short) count);
        for (int i = 0; i < count; i++) {
            int rate = i == count - 1 ? 192_000 : 48_000;
            reply.putInt(rate).putInt(rate).putInt(0);
        }
        Uac2Clock clock = new Uac2Clock(2, 5, 0x01);
        int[] rates = clock.queryRates((type, request, value, index, data, length, timeout) -> {
            assertEquals(0x02, request);
            int copied = Math.min(length, reply.capacity());
            System.arraycopy(reply.array(), 0, data, 0, copied);
            return copied;
        });
        assertArrayEquals(new int[]{48_000, 192_000}, rates);
    }

    @Test
    public void capsOversizedRangeAndFallsBackIfSecondTransferFails() {
        Uac2Clock clock = new Uac2Clock(0, 1, 0x01);
        int[] lengths = new int[2];
        int[] calls = {0};
        int[] rates = clock.queryRates((type, request, value, index, data, length, timeout) -> {
            lengths[calls[0]++] = length;
            if (length > 256) return -1;
            ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
                    .putShort((short) 0xffff).putInt(48_000).putInt(48_000).putInt(0);
            return length;
        });
        assertArrayEquals(new int[]{256, 4096}, lengths);
        assertArrayEquals(new int[0], rates);
    }

    @Test
    public void writableClockRequiresSuccessfulSetAndMatchingCurrentRate() {
        Uac2Clock clock = new Uac2Clock(2, 5, 0x03);
        int[] deviceRate = {48_000};
        Uac2Clock.ControlTransfer device = (type, request, value, index, data, length, timeout) -> {
            assertEquals(0x01, request);
            assertEquals(0x0100, value);
            assertEquals(0x0502, index);
            assertEquals(4, length);
            ByteBuffer rate = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            if (type == 0x21) {
                deviceRate[0] = rate.getInt();
            } else {
                assertEquals(0xA1, type);
                rate.putInt(deviceRate[0]);
            }
            return 4;
        };

        assertTrue(clock.setRateIfWritable(device, 96_000));
        assertTrue(clock.confirmsRate(device, 96_000));
        assertFalse(clock.setRateIfWritable((type, request, value, index, data, length, timeout) -> 3, 96_000));
        assertFalse(clock.confirmsRate(device, 48_000));
    }

    @Test
    public void fixedClockCanBeVerifiedWithoutSetOrOptionalValidityControl() {
        Uac2Clock clock = new Uac2Clock(0, 5, 0x01);
        Uac2Clock.ControlTransfer fixedDevice = (type, request, value, index, data, length, timeout) -> {
            assertEquals(0xA1, type);
            assertEquals(0x0100, value);
            return replyRate(data, 96_000);
        };

        assertTrue(clock.setRateIfWritable(fixedDevice, 96_000));
        assertTrue(clock.confirmsRate(fixedDevice, 96_000));
        assertFalse(clock.confirmsRate(fixedDevice, 48_000));
    }

    @Test
    public void clockNeverConfirmsAnUnreadableFrequencyOrInvalidAdvertisedValidity() {
        Uac2Clock clock = new Uac2Clock(0, 5, 0x07);
        assertFalse(clock.confirmsRate((type, request, value, index, data, length, timeout) -> {
            assertEquals(0x0100, value);
            replyRate(data, 96_000);
            return 3;
        }, 96_000));

        assertFalse(clock.confirmsRate(clockReply(0, 1), 96_000));
        assertFalse(clock.confirmsRate(clockReply(1, -1), 96_000));
        assertTrue(clock.confirmsRate(clockReply(1, 1), 96_000));

        Uac2Clock missingFrequency = new Uac2Clock(0, 5, 0x04);
        assertFalse(missingFrequency.confirmsRate((type, request, value, index, data, length, timeout) -> {
            fail("Clock descriptor has no Sample Rate control");
            return -1;
        }, 96_000));
    }

    @Test
    public void independentPlaybackTerminalsUseTheirOwnRateRanges() {
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(bytes(
                9, 4, 0, 0, 0, 1, 1, 0x20, 0,
                8, 0x24, 0x0A, 5, 1, 1, 0, 0,
                8, 0x24, 0x0A, 6, 1, 1, 0, 0,
                17, 0x24, 2, 1, 1, 1, 0, 5, 2, 3, 0, 0, 0, 0, 0, 0, 0,
                17, 0x24, 2, 2, 1, 1, 0, 6, 2, 3, 0, 0, 0, 0, 0, 0, 0,
                9, 4, 1, 1, 1, 1, 2, 0x20, 0,
                16, 0x24, 1, 1, 0, 1, 1, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 2, 1, 2, 16,
                7, 5, 1, 5, 0, 3, 1,
                9, 4, 2, 1, 1, 1, 2, 0x20, 0,
                16, 0x24, 1, 2, 0, 1, 1, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 2, 1, 3, 24,
                7, 5, 2, 5, 0, 3, 1));
        assertNull(parsed.commonPlaybackClock());
        Uac2Clock.ControlTransfer transfer = (type, request, value, index, data, length, timeout) -> {
            int rate = index == 0x500 ? 48_000 : 96_000;
            return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
                    .putShort((short) 1).putInt(rate).putInt(rate).putInt(0).position();
        };
        assertTrue(parsed.clockFor(parsed.playbackAltSettings.get(0)).queryRateTable(transfer).rulesOut(96_000));
        assertTrue(parsed.clockFor(parsed.playbackAltSettings.get(1)).queryRateTable(transfer).supportsRate(96_000));
    }

    @Test
    public void unknownPlaybackClockDoesNotFallBackToAnUnrelatedSource() {
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(bytes(
                9, 0x04, 0, 0, 0, 0x01, 0x01, 0x20, 0,
                8, 0x24, 0x0A, 0x05, 0x01, 0x07, 0x00, 0x00,
                // Clock 0x09 is not present, and clock 0x05 is not on this playback path.
                17, 0x24, 0x02, 0x01, 0x01, 0x01, 0x00, 0x09, 0x02, 0x03, 0, 0, 0, 0, 0, 0, 0,
                9, 0x04, 1, 1, 1, 0x01, 0x02, 0x20, 0,
                16, 0x24, 0x01, 0x01, 0x00, 0x01, 0x01, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 0x02, 0x01, 3, 24,
                7, 0x05, 0x01, 0x05, 0x00, 0x03, 1
        ));
        UsbAudioDescriptorParser.AltSettingInfo alt =
                UsbAudioDescriptorParser.selectBestAltSetting(parsed, 24, 96_000, 2);
        assertNotNull(alt);
        assertNull(parsed.clockFor(alt));
        assertNull(parsed.commonPlaybackClock());
    }

    @Test
    public void configurationValueSelectsTheUac2FunctionAfterHid() {
        byte[] composite = join(config(1, bytes(9, 4, 0, 0, 0, 3, 0, 0, 0)),
                config(3, uac2Function(0, 5, 5, 24)));
        UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.parseAllConfigurations(composite);
        assertEquals(2, inventory.configurations.size());
        assertFalse(inventory.forValue(1).device.isValidPlaybackDevice());
        assertNull(inventory.forValue(2));
        UsbAudioDescriptorParser.ParsedConfiguration third = UsbAudioDescriptorParser.parseForConfiguration(composite, 3);
        assertTrue(third.complete);
        assertEquals(1, third.configIndex);
        assertEquals(3, third.configValue);
        assertEquals(5, third.device.commonPlaybackClock().sourceId);
        assertEquals(5, UsbAudioDescriptorParser.parse(composite).commonPlaybackClock().sourceId);
    }

    @Test
    public void defaultSelectionPrefersUac2WhileActiveSelectionKeepsUac1() {
        byte[] legacy = config(1, bytes(9, 4, 0, 0, 0, 1, 1, 0, 0,
                9, 0x24, 1, 0, 1, 9, 0, 1, 1,
                9, 4, 1, 1, 1, 1, 2, 0, 0, 7, 0x24, 1, 1, 0, 1, 0,
                11, 0x24, 2, 1, 2, 2, 16, 1, 0x80, 0xbb, 0, 7, 5, 1, 5, 0xc0, 0, 1));
        byte[] composite = join(legacy, config(3, uac2Function(0, 5, 5, 24)));
        assertEquals(1, UsbAudioDescriptorParser.parse(legacy).uacVersion);
        assertEquals(1, UsbAudioDescriptorParser.parseForConfiguration(composite, 1).device.uacVersion);
        assertEquals(2, UsbAudioDescriptorParser.parse(composite).uacVersion);
    }

    @Test
    public void aClockInAnInactiveConfigCannotSatisfyAnActiveTerminal() {
        byte[] combined = join(config(1, uac2Function(0, 5, 5, 24)), config(3, uac2Function(0, 6, 5, 24)));
        UsbAudioDescriptorParser.ParsedUsbAudioDevice active = UsbAudioDescriptorParser.parseForConfiguration(combined, 3).device;
        assertEquals(5, UsbAudioDescriptorParser.parseForConfiguration(combined, 1).device.commonPlaybackClock().sourceId);
        assertTrue(active.isValidPlaybackDevice());
        assertNull(active.commonPlaybackClock());
        UsbAudioDescriptorParser.ParsedUsbAudioDevice first = UsbAudioDescriptorParser.parseForConfiguration(combined, 1).device;
        assertNull(first.clockFor(active.playbackAltSettings.get(0)));
    }

    @Test
    public void twoIadsCanReuseClockAndTerminalIdsWithoutSharingClockControls() {
        byte[] readOnly = uac2Function(0, 5, 5, 24);
        readOnly[8 + 9 + 5] = 1; // First Clock Source bmControls
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(
                config(3, readOnly, uac2Function(2, 5, 5, 16)));
        assertEquals(2, parsed.playbackAltSettings.size());
        Uac2Clock first = parsed.clockFor(parsed.playbackAltSettings.get(0));
        Uac2Clock second = parsed.clockFor(parsed.playbackAltSettings.get(1));
        assertEquals(0x500, first.index);
        assertEquals(0x502, second.index);
        assertNull(parsed.commonPlaybackClock());
        assertTrue(first.setRateIfWritable((type, req, value, index, buf, length, ms) -> {
            throw new AssertionError("Read-only source must not receive SET_CUR");
        }, 48000));
        assertTrue(second.setRateIfWritable((type, req, value, index, buf, length, ms) -> {
            assertEquals(0x502, index);
            return length;
        }, 48000));
    }

    @Test
    public void uac3BaddHeaderAndUac2ShapedStreamingPayloadAreIsolated() {
        byte[] raw = config(4, bytes(8, 0x0b, 0, 2, 1, 0x21, 0x30, 0,
                9, 4, 0, 0, 0, 1, 1, 0x30, 0,
                10, 0x24, 1, 8, 0x72, 0, 0, 0, 0, 0), stream(1, 0x30, 24));
        UsbAudioDescriptorParser.ParsedConfiguration active = UsbAudioDescriptorParser.parseForConfiguration(raw, 4);
        assertTrue(active.hasUac3);
        assertEquals(0x21, active.uac3BaddSubClass);
        assertEquals(0, active.device.uacVersion);
        assertFalse(active.device.isValidPlaybackDevice());
        assertNull(active.device.commonPlaybackClock());
    }

    @Test
    public void completeActiveConfigurationNeedsNoTransfersForMissingOrTruncatedInactiveConfig() {
        byte[] active = config(3, uac2Function(0, 5, 5, 24));
        byte[] partial = Arrays.copyOf(config(7, uac2Function(2, 6, 6, 16)), 9);
        for (byte[] raw : new byte[][]{active, join(active, partial), join(partial, active)}) {
            UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                    raw, 2, 3, (t, r, v, i, data, n, ms) -> {
                        throw new AssertionError("Unexpected descriptor transfer for ordinal " + (v & 0xff));
                    });
            assertEquals(5, inventory.forValue(3).device.commonPlaybackClock().sourceId);
        }
    }

    @Test
    public void uac3CaptureWithOutFeedbackDoesNotDeclareUnsupportedPlayback() {
        byte[] capture = bytes(8, 0x0b, 2, 2, 1, 0x23, 0x30, 0,
                9, 4, 2, 0, 0, 1, 1, 0x30, 0, 9, 4, 3, 1, 2, 1, 2, 0x30, 0,
                7, 5, 0x81, 5, 192, 0, 1, 7, 5, 2, 0x11, 3, 0, 1);
        for (byte[] raw : new byte[][]{config(4, capture), config(4, uac2Function(0, 5, 5, 24), capture)}) {
            assertFalse(UsbAudioDescriptorParser.parseForConfiguration(raw, 4).hasUac3);
        }
    }

    @Test
    public void uac3DiagnosisFollowsTheSelectedDeviceAndItsLastCompleteConfiguration() {
        byte[] uac3 = config(4, stream(1, 0x30, 24));
        UsbAudioDescriptorParser.UnsupportedPlayback diagnosis = new UsbAudioDescriptorParser.UnsupportedPlayback();
        diagnosis.parsed(12, UsbAudioDescriptorParser.parseForConfiguration(uac3, 4));
        diagnosis.detached(13);
        diagnosis.selectDevice(12);
        diagnosis.parsed(12, UsbAudioDescriptorParser.parseForConfiguration(Arrays.copyOf(uac3, 9), 4));
        assertEquals(4, diagnosis.configurationFor(12));
        assertEquals(0, diagnosis.configurationFor(13));

        diagnosis.parsed(12, UsbAudioDescriptorParser.parseForConfiguration(config(3, uac2Function(0, 5, 5, 24)), 3));
        assertEquals(0, diagnosis.configurationFor(12));
        diagnosis.parsed(12, UsbAudioDescriptorParser.parseForConfiguration(uac3, 4));
        diagnosis.selectDevice(13);
        assertEquals(0, diagnosis.configurationFor(12));
        diagnosis.parsed(13, UsbAudioDescriptorParser.parseForConfiguration(uac3, 4));
        diagnosis.detached(13);
        assertEquals(0, diagnosis.configurationFor(13));
    }

    @Test
    public void failedFunctionRecoveryIncludesItsMicrophoneAndExcludesTheNextFunction() {
        byte[] first = uac2Function(0, 5, 5, 24);
        first[3] = 3; // First IAD includes AC 0, playback AS 1, capture AS 2.
        byte[] mic = bytes(9, 4, 2, 1, 1, 1, 2, 0x20, 0, 7, 5, 0x81, 5, 192, 0, 1);
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed =
                UsbAudioDescriptorParser.parse(config(3, first, mic, uac2Function(3, 5, 5, 24)));
        assertEquals(Set.of(0, 1, 2), parsed.interfacesFor(parsed.playbackAltSettings.get(0)));
        assertEquals(Set.of(3, 4), parsed.interfacesFor(parsed.playbackAltSettings.get(1)));
    }

    @Test
    public void duplicateActiveValueWithIdenticalAudioDescriptorsKeepsTheFirstPlaybackFunction() {
        // Questyle M18i log: two complete configurations numbered 1, PCM32/24 and a raw alternate.
        byte[] rawAlt = stream(1, 0x20, 32, 3, 1);
        rawAlt[9 + 6] = 0;
        rawAlt[9 + 9] = (byte) 0x80; // AS_GENERAL bmFormats: RAW_DATA
        byte[] audio = join(uac2Function(0, 5, 5, 32), stream(1, 0x20, 24, 2, 1), rawAlt);
        byte[] first = config(1, audio);
        byte[] withHid = config(1, audio, bytes(9, 4, 2, 0, 0, 3, 0, 0, 0));
        for (byte[] second : new byte[][]{first, withHid}) {
            UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                    join(first, second), 2, 1, (t, r, v, i, b, n, ms) -> {
                        throw new AssertionError("Complete equivalent configurations need no readback");
                    });
            assertEquals(2, inventory.configurations.size());
            UsbAudioDescriptorParser.ParsedConfiguration active = inventory.forValue(1);
            assertNotNull(active);
            assertEquals(0, active.configIndex);
            assertEquals(5, active.device.commonPlaybackClock().sourceId);
            List<UsbAudioDescriptorParser.AltSettingInfo> ranked =
                    UsbAudioDescriptorParser.rankCandidateAltSettings(active.device, 16, 44_100, 2);
            assertEquals(2, ranked.size());
            assertEquals(24, ranked.get(0).bitResolution);
            assertEquals(32, ranked.get(1).bitResolution);
        }
    }

    @Test
    public void duplicateActiveValueAlsoResolvesAfterDescriptorReadback() {
        byte[] audio = config(1, uac2Function(0, 5, 5, 24));
        UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                null, 2, 1, (t, r, v, i, b, n, ms) -> {
                    System.arraycopy(audio, 0, b, 0, n);
                    return n;
                });
        assertEquals(2, inventory.configurations.size());
        assertNotNull(inventory.forValue(1));
        assertEquals(0, inventory.forValue(1).configIndex);
    }

    @Test
    public void duplicateActiveValueCannotHideAConflictingClockEndpointOrTruncation() {
        byte[] first = config(1, uac2Function(0, 5, 5, 24));
        byte[] otherClock = config(1, uac2Function(0, 6, 6, 24));
        byte[] otherInterval = first.clone();
        otherInterval[otherInterval.length - 1] = 2;
        for (byte[] second : new byte[][]{otherClock, otherInterval, Arrays.copyOf(first, first.length - 1)}) {
            byte[] raw = join(first, second);
            assertNull(UsbAudioDescriptorParser.parseForConfiguration(raw, 1));
            for (int count : new int[]{1, 2}) {
                UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                        raw, count, 1, (t, r, v, i, b, n, ms) -> -1);
                assertNull(inventory.forValue(1));
            }
        }
    }

    @Test
    public void descriptorReadbackRepairsTruncatedConfigAndUsesOrdinalForNonconsecutiveValue() {
        byte[] hid = config(1, bytes(9, 4, 0, 0, 0, 3, 0, 0, 0));
        byte[] audio = config(3, uac2Function(0, 5, 5, 24));
        byte[] raw = join(hid, Arrays.copyOf(audio, audio.length - 4));
        assertFalse(UsbAudioDescriptorParser.parseForConfiguration(raw, 3).complete);
        for (byte[] partial : new byte[][]{raw, hid}) {
            List<Integer> requests = new ArrayList<>();
            UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                    partial, 2, 3, (type, request, value, index, buf, length, timeout) -> {
                        assertEquals(0x80, type);
                        assertEquals(0x06, request);
                        assertEquals(0, index);
                        requests.add(value);
                        byte[] block = value == 0x200 ? hid : audio;
                        assertTrue(length == 9 || length == block.length);
                        System.arraycopy(block, 0, buf, 0, length);
                        return length;
                    });
            assertEquals(Arrays.asList(0x200, 0x200, 0x201, 0x201), requests);
            assertTrue(inventory.forValue(3).complete);
            assertEquals(1, inventory.forValue(3).configIndex);
            assertEquals(5, inventory.forValue(3).device.commonPlaybackClock().sourceId);
        }
    }

    @Test
    public void aShortFullDescriptorReplyCannotValidateAnIncompleteActiveConfig() {
        byte[] audio = config(3, uac2Function(0, 5, 5, 24));
        UsbAudioDescriptorParser.ParsedDeviceInventory inventory = UsbAudioDescriptorParser.completeInventory(
                null, 1, 3, (type, request, value, index, buf, length, timeout) -> {
                    int count = length == 9 ? 9 : length - 1;
                    System.arraycopy(audio, 0, buf, 0, count);
                    return count;
                });
        assertFalse(inventory.forValue(3).complete);
    }

    @Test
    public void selectorReadsOnlyCurrentPinAndRejectsShortInvalidAndCyclicReplies() {
        // Selector 9 can select source 5 or selector 8. Selector 8 can select source 6 or loop to 9.
        byte[] entities = bytes(8, 0x24, 0x0a, 6, 1, 3, 0, 0,
                9, 0x24, 0x0b, 9, 2, 5, 8, 1, 0,
                9, 0x24, 0x0b, 8, 2, 6, 9, 1, 0);
        UsbAudioDescriptorParser.ParsedUsbAudioDevice device = UsbAudioDescriptorParser.parse(
                config(3, uac2Function(2, 5, 9, 24, entities)));
        Uac2Clock.Topology topology = device.topologyFor(device.playbackAltSettings.get(0));
        assertNull(topology.descriptor.clock);
        assertTrue(topology.needsSelectorRead());
        int[] reads = {0};
        Uac2Clock.Resolution resolved = topology.resolveClock((type, req, value, index, data, length, timeout) -> {
            assertEquals(0xa1, type);
            assertEquals(1, req);
            assertEquals(0x0100, value);
            assertEquals(reads[0]++ == 0 ? 0x0902 : 0x0802, index);
            assertEquals(1, length);
            assertEquals(1000, timeout);
            data[0] = (byte) (index == 0x0902 ? 2 : 1);
            return 1;
        });
        assertEquals(2, reads[0]);
        assertEquals(0x602, resolved.clock.index);
        for (int pin : new int[]{0, 3, 255}) {
            Uac2Clock.Resolution invalid = topology.resolveClock((type, req, value, idx, data, length, ms) -> {
                data[0] = (byte) pin;
                return 1;
            });
            assertNull(invalid.clock);
            assertTrue(invalid.reason.contains("pin=" + pin));
        }
        Uac2Clock.Resolution shortReply = topology.resolveClock((t, r, v, i, b, n, ms) -> 0);
        assertNull(shortReply.clock);
        assertTrue(shortReply.reason.contains("ret=0"));
        Uac2Clock.Resolution cycle = topology.resolveClock((t, r, v, i, b, n, ms) -> {
            b[0] = 2;
            return 1;
        });
        assertNull(cycle.clock);
        assertTrue(cycle.reason.startsWith("CYCLE"));
    }

    @Test
    public void rankedAlternatesRetainUsableClockAfterPreferredMultiplier() {
        byte[] multiplier = bytes(7, 0x24, 0x0c, 9, 5, 3, 0);
        byte[] secondTerminal = bytes(17, 0x24, 2, 2, 1, 1, 0, 5, 2, 3, 0, 0, 0, 0, 0, 0, 0);
        UsbAudioDescriptorParser.ParsedUsbAudioDevice parsed = UsbAudioDescriptorParser.parse(
                config(3, uac2Function(0, 5, 9, 24, multiplier, secondTerminal), stream(1, 0x20, 16, 2, 2)));
        List<UsbAudioDescriptorParser.AltSettingInfo> ranked =
                UsbAudioDescriptorParser.rankCandidateAltSettings(parsed, 24, 48000, 2);
        assertEquals(2, ranked.size());
        assertEquals(ranked.get(0), UsbAudioDescriptorParser.selectBestAltSetting(parsed, 24, 48000, 2));
        Uac2Clock.ControlTransfer noUsb = (t, r, v, i, b, n, ms) -> {
            throw new AssertionError("Static clock topology must resolve without a transfer");
        };
        Uac2Clock.Resolution first = parsed.topologyFor(ranked.get(0)).resolveClock(noUsb);
        assertNull(first.clock);
        assertTrue(first.reason.startsWith("MULTIPLIER_UNSUPPORTED"));
        assertEquals(16, ranked.get(1).bitResolution);
        assertEquals(0x500, parsed.topologyFor(ranked.get(1)).resolveClock(noUsb).clock.index);
    }

    private static byte[] uac2Function(int control, int source, int terminalClock, int bits, byte[]... entities) {
        return join(bytes(8, 0x0b, control, 2, 1, 0, 0x20, 0,
                9, 4, control, 0, 0, 1, 1, 0x20, 0,
                8, 0x24, 0x0a, source, 1, 3, 0, 0,
                17, 0x24, 2, 1, 1, 1, 0, terminalClock, 2, 3, 0, 0, 0, 0, 0, 0, 0),
                join(entities), stream(control + 1, 0x20, bits));
    }

    private static byte[] stream(int iface, int protocol, int bits) {
        return stream(iface, protocol, bits, 1, 1);
    }

    private static byte[] stream(int iface, int protocol, int bits, int alt, int terminal) {
        return bytes(9, 4, iface, alt, 1, 1, 2, protocol, 0,
                16, 0x24, 1, terminal, 0, 1, 1, 0, 0, 0, 2, 3, 0, 0, 0, 0,
                6, 0x24, 2, 1, bits / 8, bits, 7, 5, 1, 5, 0, 3, 1);
    }

    private static byte[] config(int value, byte[]... descriptors) {
        byte[] body = join(descriptors);
        int length = body.length + 9;
        Set<Integer> interfaces = new HashSet<>();
        for (int i = 0; i < body.length; i += body[i] & 0xff) {
            if (body[i + 1] == 4) interfaces.add(body[i + 2] & 0xff);
        }
        return join(bytes(9, 2, length, length >> 8, interfaces.size(), value, 0, 0x80, 50), body);
    }

    private static byte[] join(byte[]... descriptors) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        for (byte[] descriptor : descriptors) data.writeBytes(descriptor);
        return data.toByteArray();
    }

    private static Uac2Clock.ControlTransfer clockReply(int isValid, int validityLength) {
        return (type, request, value, index, data, length, timeout) -> {
            if (value == 0x0100) return replyRate(data, 96_000);
            assertEquals(0x0200, value);
            data[0] = (byte) isValid;
            return validityLength;
        };
    }

    private static int replyRate(byte[] data, int sampleRateHz) {
        ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).putInt(sampleRateHz);
        return 4;
    }

    private static byte[] bytes(int... values) {
        byte[] data = new byte[values.length];
        for (int i = 0; i < values.length; i++) data[i] = (byte) values[i];
        return data;
    }
}
