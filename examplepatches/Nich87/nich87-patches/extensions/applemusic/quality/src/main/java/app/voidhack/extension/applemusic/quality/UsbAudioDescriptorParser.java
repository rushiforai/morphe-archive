package app.voidhack.extension.applemusic.quality;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pure-Java USB Audio Class 1.0 and 2.0 raw descriptor parser, alt-setting
 * selector, and Feature Unit hardware volume helpers. Android-independent so it
 * can be unit-tested exhaustively in :patches:test against real UAC1/UAC2 dumps.
 */
public final class UsbAudioDescriptorParser {
    private static final int DESC_DEVICE = 0x01;
    private static final int DESC_INTERFACE_ASSOCIATION = 0x0B;
    private static final int DESC_CONFIGURATION = 0x02;
    private static final int DESC_INTERFACE = 0x04;
    private static final int DESC_ENDPOINT = 0x05;
    private static final int DESC_CS_INTERFACE = 0x24;
    private static final int DESC_CS_ENDPOINT = 0x25;

    private static final int USB_CLASS_AUDIO = 0x01;
    private static final int SUBCLASS_AUDIOCONTROL = 0x01;
    private static final int SUBCLASS_AUDIOSTREAMING = 0x02;
    private static final int PROTOCOL_UAC2 = 0x20;

    private static final int PROTOCOL_UAC3 = 0x30;

    // AudioControl CS_INTERFACE subtypes
    private static final int AC_HEADER = 0x01;
    private static final int AC_INPUT_TERMINAL = 0x02;
    private static final int AC_OUTPUT_TERMINAL = 0x03;
    private static final int AC_MIXER_UNIT = 0x04;
    private static final int AC_SELECTOR_UNIT = 0x05;
    private static final int AC_FEATURE_UNIT = 0x06;
    private static final int AC_CLOCK_SOURCE = 0x0A;
    private static final int AC_CLOCK_SELECTOR = 0x0B;

    private static final int AC_CLOCK_MULTIPLIER = 0x0C;

    // AudioStreaming CS_INTERFACE subtypes
    private static final int AS_GENERAL = 0x01;
    private static final int AS_FORMAT_TYPE = 0x02;

    // UAC Q8.8 silence sentinel (-32768 = 0x8000 = -inf dB)
    public static final int VOLUME_SILENCE_DB256 = -32768;

    // Standard audio rates used to expand continuous UAC2 RANGE subranges
    private static final int[] STANDARD_SAMPLE_RATES = {
            44100, 48000, 88200, 96000, 176400, 192000, 352800, 384000, 705600, 768000
    };

    private UsbAudioDescriptorParser() {}

    public static final class AltSettingInfo {
        public final int interfaceNumber;
        public final int altSetting;
        public final int uacVersion;          // 1 or 2
        public final int terminalLink;
        public final boolean isPcm;
        public final int channelCount;
        public final int subslotBytes;        // Wire container bytes per sample: 2, 3, or 4
        public final int bitResolution;       // Significant bits: 16, 24, or 32
        public final int endpointOut;         // ISO OUT endpoint address (0x01..0x0F)
        public final int maxPacketSize;       // Effective bytes per microframe/frame
        public final int bInterval;           // Endpoint bInterval
        public final int syncType;            // 1=Async, 2=Adaptive, 3=Sync
        public final boolean epSupportsFreqControl; // UAC1 CS_ENDPOINT bit 0
        public final int endpointFeedback;    // ISO IN feedback endpoint address (0x81..0x8F) or 0
        public final int feedbackMaxPacketSize;
        public final int[] discreteSampleRates;
        public final int continuousMinRateHz;
        public final int continuousMaxRateHz;

        public AltSettingInfo(
                int interfaceNumber,
                int altSetting,
                int uacVersion,
                int terminalLink,
                boolean isPcm,
                int channelCount,
                int subslotBytes,
                int bitResolution,
                int endpointOut,
                int maxPacketSize,
                int bInterval,
                int syncType,
                boolean epSupportsFreqControl,
                int endpointFeedback,
                int feedbackMaxPacketSize,
                int[] discreteSampleRates,
                int continuousMinRateHz,
                int continuousMaxRateHz) {
            this.interfaceNumber = interfaceNumber;
            this.altSetting = altSetting;
            this.uacVersion = uacVersion;
            this.terminalLink = terminalLink;
            this.isPcm = isPcm;
            this.channelCount = channelCount;
            this.subslotBytes = subslotBytes;
            this.bitResolution = bitResolution;
            this.endpointOut = endpointOut;
            this.maxPacketSize = maxPacketSize;
            this.bInterval = bInterval;
            this.syncType = syncType;
            this.epSupportsFreqControl = epSupportsFreqControl;
            this.endpointFeedback = endpointFeedback;
            this.feedbackMaxPacketSize = feedbackMaxPacketSize;
            this.discreteSampleRates = discreteSampleRates == null
                    ? new int[0] : AudioQualityModels.sanitizeSampleRates(discreteSampleRates);
            this.continuousMinRateHz = continuousMinRateHz;
            this.continuousMaxRateHz = continuousMaxRateHz;
        }

        public boolean supportsRateInDescriptor(int sampleRateHz) {
            if (sampleRateHz <= 0) return false;
            if (uacVersion == 2) return true; // UAC2 rates come from CLOCK_SOURCE RANGE control transfer
            if (continuousMinRateHz > 0 && continuousMaxRateHz >= continuousMinRateHz) {
                return sampleRateHz >= continuousMinRateHz && sampleRateHz <= continuousMaxRateHz;
            }
            if (discreteSampleRates.length == 0) return true;
            for (int r : discreteSampleRates) {
                if (r == sampleRateHz) return true;
            }
            return false;
        }

        public boolean isHighSpeedTransport() {
            if (uacVersion != 2) return false;
            // UAC 2.0 runs at High-Speed (8000 uframes/s) unless explicit 3-byte FS feedback says Full-Speed.
            return feedbackMaxPacketSize != 3;
        }

        public int maxDescriptorRateHz() {
            if (continuousMaxRateHz > 0) return continuousMaxRateHz;
            return AudioQualityModels.maxSampleRate(discreteSampleRates);
        }
    }

    public static final class FeatureUnitInfo {
        public final int unitId;
        public final int sourceId;
        public final boolean masterMute;
        public final boolean perChannelMute;
        public final boolean masterVolume;
        public final boolean perChannelVolume;

        public FeatureUnitInfo(
                int unitId,
                int sourceId,
                boolean masterMute,
                boolean perChannelMute,
                boolean masterVolume,
                boolean perChannelVolume) {
            this.unitId = unitId;
            this.sourceId = sourceId;
            this.masterMute = masterMute;
            this.perChannelMute = perChannelMute;
            this.masterVolume = masterVolume;
            this.perChannelVolume = perChannelVolume;
        }

        public boolean supportsMute() {
            return masterMute || perChannelMute;
        }

        public boolean supportsVolume() {
            return masterVolume || perChannelVolume;
        }
    }

    public static final class VolumeRange {
        public final int minDb256;
        public final int maxDb256;
        public final int resDb256;

        public VolumeRange(int minDb256, int maxDb256, int resDb256) {
            this.minDb256 = minDb256;
            this.maxDb256 = maxDb256;
            this.resDb256 = Math.max(1, resDb256);
        }

        public boolean isAdjustable() {
            return maxDb256 > minDb256;
        }
    }

    public static final class ParsedUsbAudioDevice {
        public final int uacVersion;           // 1 = UAC 1.0, 2 = UAC 2.0, 0 = none
        public final int audioControlInterfaceId;
        private final Map<AltSettingInfo, AudioFunction> ownersByAlt;
        private final Map<AltSettingInfo, FeatureUnitInfo> featureUnitsByAlt;
        private final FeatureUnitInfo playbackFeatureUnit;
        public final int featureUnitId;        // Playback FeatureUnit bUnitID or -1
        public final boolean featureUnitSupportsMute;
        public final boolean featureUnitSupportsVolume;
        public final boolean featureUnitMasterMute;
        public final boolean featureUnitPerChannelMute;
        public final boolean featureUnitMasterVolume;
        public final boolean featureUnitPerChannelVolume;
        public final List<AltSettingInfo> playbackAltSettings;

        private ParsedUsbAudioDevice(
                int uacVersion,
                int audioControlInterfaceId,
                Map<AltSettingInfo, AudioFunction> ownersByAlt,
                Map<AltSettingInfo, FeatureUnitInfo> featureUnitsByAlt,
                FeatureUnitInfo primary,
                List<AltSettingInfo> playbackAltSettings) {
            this.uacVersion = uacVersion;
            this.audioControlInterfaceId = audioControlInterfaceId;
            this.ownersByAlt = ownersByAlt;
            this.featureUnitsByAlt = featureUnitsByAlt;
            playbackFeatureUnit = primary;
            featureUnitId = primary == null ? -1 : primary.unitId;
            featureUnitMasterMute = primary != null && primary.masterMute;
            featureUnitPerChannelMute = primary != null && primary.perChannelMute;
            featureUnitMasterVolume = primary != null && primary.masterVolume;
            featureUnitPerChannelVolume = primary != null && primary.perChannelVolume;
            this.featureUnitSupportsMute = featureUnitMasterMute || featureUnitPerChannelMute;
            this.featureUnitSupportsVolume = featureUnitMasterVolume || featureUnitPerChannelVolume;
            this.playbackAltSettings = playbackAltSettings == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(playbackAltSettings));
        }

        public boolean isValidPlaybackDevice() {
            return uacVersion > 0 && !playbackAltSettings.isEmpty();
        }

        public FeatureUnitInfo featureUnitFor(AltSettingInfo alt) {
            return alt == null ? playbackFeatureUnit : featureUnitsByAlt.get(alt);
        }

        Uac2Clock clockFor(AltSettingInfo alt) {
            Uac2Clock.Topology topology = topologyFor(alt);
            return topology == null ? null : topology.descriptor.clock;
        }

        int controlInterfaceFor(AltSettingInfo alt) {
            AudioFunction owner = ownersByAlt.get(alt);
            return owner == null ? -1 : owner.id;
        }

        Set<Integer> interfacesFor(AltSettingInfo alt) {
            AudioFunction owner = ownersByAlt.get(alt);
            return owner == null ? Collections.singleton(alt.interfaceNumber) : owner.interfaces;
        }

        Uac2Clock.Topology topologyFor(AltSettingInfo alt) {
            AudioFunction owner = ownersByAlt.get(alt);
            return owner == null || alt.uacVersion != 2 ? null : owner.clocks.get(alt.terminalLink);
        }

        Uac2Clock commonPlaybackClock() {
            Uac2Clock common = null;
            for (AltSettingInfo alt : playbackAltSettings) {
                Uac2Clock clock = clockFor(alt);
                if (clock == null || (common != null && common.index != clock.index)) return null;
                common = clock;
            }
            return common;
        }

        public int getMaxBitDepth() {
            int max = 0;
            for (AltSettingInfo alt : playbackAltSettings) {
                if (alt.isPcm && alt.bitResolution > max) max = alt.bitResolution;
            }
            return max;
        }

        public int getMaxDescriptorSampleRateHz() {
            int max = 0;
            for (AltSettingInfo alt : playbackAltSettings) {
                if (!alt.isPcm) continue;
                int r = alt.maxDescriptorRateHz();
                if (r > max) max = r;
            }
            return max;
        }
    }

    public static final class ParsedConfiguration {
        public final int configIndex, configValue, totalLength;
        public final boolean complete, hasUac3;
        public final int uac3BaddSubClass;
        public final ParsedUsbAudioDevice device;
        public final List<String> functionSummaries;
        private final byte[] audioDescriptors;

        private ParsedConfiguration(int index, int value, int length, boolean complete,
                                    boolean uac3, int badd, ParsedUsbAudioDevice device, List<String> functions,
                                    byte[] audioDescriptors) {
            this.configIndex = index;
            this.configValue = value;
            this.totalLength = length;
            this.complete = complete;
            this.hasUac3 = uac3;
            this.uac3BaddSubClass = badd;
            this.device = device;
            this.functionSummaries = Collections.unmodifiableList(functions);
            this.audioDescriptors = audioDescriptors;
        }
    }

    /** Last complete descriptor diagnosis for the selected physical device. */
    static final class UnsupportedPlayback {
        private static final class Detection {
            final int deviceId;
            final int configuration;

            Detection(int deviceId, int configuration) {
                this.deviceId = deviceId;
                this.configuration = configuration;
            }
        }

        private volatile Detection detection;

        void parsed(int deviceId, ParsedConfiguration config) {
            if (config.complete) {
                detection = config.hasUac3 && !config.device.isValidPlaybackDevice()
                        ? new Detection(deviceId, config.configValue) : null;
            }
        }

        int configurationFor(int deviceId) {
            Detection current = detection;
            return current != null && current.deviceId == deviceId ? current.configuration : 0;
        }

        boolean hasDifferentDevice(Integer deviceId) {
            Detection current = detection;
            return current != null && (deviceId == null || current.deviceId != deviceId);
        }

        boolean selectDevice(Integer deviceId) {
            if (!hasDifferentDevice(deviceId)) return false;
            detection = null;
            return true;
        }

        void detached(int deviceId) {
            if (configurationFor(deviceId) != 0) detection = null;
        }
    }

    public static final class ParsedDeviceInventory {
        public final List<ParsedConfiguration> configurations;
        public final int advertisedConfigurationCount;

        private ParsedDeviceInventory(List<ParsedConfiguration> configurations, int advertisedCount) {
            this.configurations = Collections.unmodifiableList(configurations);
            this.advertisedConfigurationCount = advertisedCount;
        }

        public ParsedConfiguration forValue(int value) {
            ParsedConfiguration match = null;
            for (ParsedConfiguration config : configurations) {
                if (config.configValue != value) continue;
                if (match == null) {
                    match = config;
                    continue;
                }
                // Some DACs repeat bConfigurationValue. Match the first Android configuration
                // only if every copy describes the same audio function.
                if (!match.complete || !config.complete || match.audioDescriptors.length == 0
                        || !Arrays.equals(match.audioDescriptors, config.audioDescriptors)) return null;
            }
            return match;
        }
    }

    public static ParsedDeviceInventory parseAllConfigurations(byte[] raw) {
        List<ParsedConfiguration> configs = new ArrayList<>();
        if (raw == null) raw = new byte[0];
        int advertisedCount = 0;
        int offset = 0;
        while (offset + 2 <= raw.length) {
            int length = raw[offset] & 0xff;
            int type = raw[offset + 1] & 0xff;
            if (type == DESC_CONFIGURATION) {
                int available = raw.length - offset;
                int total = available >= 4 ? le16(raw, offset + 2) : 0;
                int value = available >= 6 ? raw[offset + 5] & 0xff : -1;
                int limit = offset + Math.min(available, Math.max(total, length));
                int end = descriptorsEnd(raw, offset, limit);
                configs.add(parseConfiguration(raw, offset, end, configs.size(), value, total,
                        length >= 9 && total >= length && end - offset == total));
                if (end == offset) break;
                offset = end;
                continue;
            }
            if (length < 2 || length > raw.length - offset) break;
            if (type == DESC_DEVICE && length >= 18) advertisedCount = raw[offset + 17] & 0xff;
            offset += length;
        }
        if (configs.isEmpty()) {
            int end = descriptorsEnd(raw, 0, raw.length);
            configs.add(parseConfiguration(raw, 0, end, 0, -1, raw.length, end == raw.length));
        }
        return new ParsedDeviceInventory(configs, advertisedCount);
    }

    // Stop at a descriptor boundary, including an early configuration header in a truncated block.
    private static int descriptorsEnd(byte[] raw, int start, int limit) {
        int end = start;
        while (end + 2 <= limit) {
            int size = raw[end] & 0xff;
            if (size < 2 || size > limit - end) break;
            if (end != start && (raw[end + 1] & 0xff) == DESC_CONFIGURATION) break;
            end += size;
        }
        return end;
    }

    static final class ActiveConfiguration {
        final int transferResult;
        final int value;

        ActiveConfiguration(Uac2Clock.ControlTransfer transfer, int soleConfigurationValue) {
            byte[] data = new byte[1];
            transferResult = transfer.transfer(0x80, 0x08, 0, 0, data, 1, 500);
            value = transferResult == 1 ? data[0] & 0xff : soleConfigurationValue;
        }

        boolean confirms(int expected) {
            return transferResult == 1 && expected > 0 && value == expected;
        }
    }

    /** Android may expose only the first (or a partial) configuration through getRawDescriptors. */
    static ParsedDeviceInventory completeInventory(byte[] raw, int androidCount, int activeValue,
                                                   Uac2Clock.ControlTransfer transfer) {
        ParsedDeviceInventory inventory = parseAllConfigurations(raw);
        ParsedConfiguration active = inventory.forValue(activeValue);
        if (active != null && active.complete) return inventory;
        int count = Math.max(androidCount, inventory.advertisedConfigurationCount);

        List<ParsedConfiguration> configs = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            int value = (DESC_CONFIGURATION << 8) | index;
            byte[] header = new byte[9];
            int ret = transfer.transfer(0x80, 0x06, value, 0, header, header.length, 1000);
            ParsedConfiguration config = null;
            if (ret == header.length && header[0] == 9 && header[1] == DESC_CONFIGURATION) {
                int total = le16(header, 2);
                if (total >= header.length) {
                    byte[] block = new byte[total];
                    ret = transfer.transfer(0x80, 0x06, value, 0, block, total, 1000);
                    if (ret >= 9 && ret <= total && block[0] == 9 && block[1] == DESC_CONFIGURATION
                            && block[5] == header[5] && le16(block, 2) == total) {
                        int end = descriptorsEnd(block, 0, ret);
                        config = parseConfiguration(block, 0, end, index, block[5] & 0xff, total, end == total);
                    }
                }
            }
            if (index < inventory.configurations.size()) {
                ParsedConfiguration original = inventory.configurations.get(index);
                if (original.configValue > 0 && (config == null || (!config.complete && original.complete
                        && original.configValue == config.configValue))) config = original;
            }
            if (config != null) configs.add(config);
        }
        // An understated configuration count must not hide a conflicting copy from the raw dump.
        if (count < inventory.configurations.size()) {
            configs.addAll(inventory.configurations.subList(count, inventory.configurations.size()));
        }
        return new ParsedDeviceInventory(configs, count);
    }

    public static ParsedConfiguration parseForConfiguration(byte[] raw, int activeConfigValue) {
        return parseAllConfigurations(raw).forValue(activeConfigValue);
    }

    public static ParsedUsbAudioDevice parse(byte[] raw) {
        List<ParsedConfiguration> configs = parseAllConfigurations(raw).configurations;
        if (configs.size() == 1) return configs.get(0).device;
        ParsedUsbAudioDevice best = null;
        for (ParsedConfiguration config : configs) {
            if (config.complete && config.device.isValidPlaybackDevice()
                    && (best == null || config.device.uacVersion > best.uacVersion)) best = config.device;
        }
        return best != null ? best : new ParsedUsbAudioDevice(0, -1, Collections.emptyMap(),
                Collections.emptyMap(), null, Collections.emptyList());
    }

    private static final class Association {
        final int first, count, functionClass, subclass, protocol;

        Association(byte[] raw, int offset) {
            first = raw[offset + 2] & 0xff;
            count = raw[offset + 3] & 0xff;
            functionClass = raw[offset + 4] & 0xff;
            subclass = raw[offset + 5] & 0xff;
            protocol = raw[offset + 6] & 0xff;
        }

        boolean contains(int id) {
            return id >= first && id < first + count;
        }

        boolean isUac3() {
            return functionClass == USB_CLASS_AUDIO && protocol == PROTOCOL_UAC3;
        }
    }

    private static final class AudioFunction {
        final int id;
        int version;
        boolean declaresStreams;
        final Set<Integer> interfaces = new HashSet<>();
        final Set<Integer> streams = new HashSet<>();
        final Map<Integer, Integer> inputTerminalClockSource = new HashMap<>();
        final Map<Integer, Integer> clockSourceControls = new HashMap<>();
        final Map<Integer, int[]> clockSelectorPins = new HashMap<>();
        final Set<Integer> multipliers = new HashSet<>();
        final Map<Integer, Uac2Clock.Topology> clocks = new HashMap<>();
        final Map<Integer, FeatureUnitInfo> featureUnitsById = new HashMap<>();
        final List<FeatureUnitInfo> featureUnits = new ArrayList<>();
        final Map<Integer, int[]> unitSources = new HashMap<>();
        final Map<Integer, Integer> outputTerminalSource = new HashMap<>();
        final Map<Integer, Integer> outputTerminalType = new HashMap<>();

        AudioFunction(int id, int protocol) {
            this.id = id;
            interfaces.add(id);
            version = protocol == PROTOCOL_UAC3 ? 3 : protocol == PROTOCOL_UAC2 ? 2 : 1;
        }

        void readControlDescriptor(byte[] raw, int i, int bLength) {
            // UAC3 AC_HEADER has bCategory at offset 3, not bcdADC.
            if (version == 3 || bLength < 3) return;
            int subtype = raw[i + 2] & 0xff;
            if (subtype == AC_HEADER && bLength >= 5) {
                if ((le16(raw, i + 3) >> 8) == 2) version = 2;
                if (version == 1 && bLength >= 8) {
                    declaresStreams = true;
                    int count = raw[i + 7] & 0xff;
                    if (count <= bLength - 8) {
                        for (int j = 0; j < count; j++) streams.add(raw[i + 8 + j] & 0xff);
                    }
                }
            } else if (subtype == AC_INPUT_TERMINAL && bLength >= 6) {
                int termId = raw[i + 3] & 0xFF;
                int termType = le16(raw, i + 4);
                if (version == 2 && bLength >= 17 && termType == 0x0101) {
                    int cSourceId = raw[i + 7] & 0xFF;
                    inputTerminalClockSource.put(termId, cSourceId);
                }
            } else if (subtype == AC_OUTPUT_TERMINAL && bLength >= 8) {
                int termId = raw[i + 3] & 0xFF;
                int termType = le16(raw, i + 4);
                int sourceId = raw[i + 7] & 0xFF;
                outputTerminalType.put(termId, termType);
                outputTerminalSource.put(termId, sourceId);
                unitSources.put(termId, new int[]{sourceId});
            } else if ((subtype == AC_MIXER_UNIT || subtype == AC_SELECTOR_UNIT) && bLength >= 6) {
                int unitId = raw[i + 3] & 0xFF;
                int nrPins = raw[i + 4] & 0xFF;
                if (nrPins > 0 && bLength >= 5 + nrPins) {
                    int[] pins = new int[nrPins];
                    for (int p = 0; p < nrPins; p++) {
                        pins[p] = raw[i + 5 + p] & 0xFF;
                    }
                    unitSources.put(unitId, pins);
                }
            } else if (subtype == AC_FEATURE_UNIT && bLength >= 7) {
                int unitId = raw[i + 3] & 0xFF;
                int sourceId = raw[i + 4] & 0xFF;
                unitSources.put(unitId, new int[]{sourceId});
                boolean masterMute = false;
                boolean perChMute = false;
                boolean masterVol = false;
                boolean perChVol = false;
                if (version == 2 && bLength >= 10) {
                    int numEntries = (bLength - 6) / 4;
                    for (int ch = 0; ch < numEntries; ch++) {
                        int off = i + 5 + ch * 4;
                        if (off + 4 > i + bLength) break;
                        int ctrl = le32(raw, off);
                        boolean m = (ctrl & 0x03) == 0x03;        // RW mute
                        boolean v = ((ctrl >>> 2) & 0x03) == 0x03; // RW volume
                        if (ch == 0) {
                            masterMute = m;
                            masterVol = v;
                        } else {
                            if (m) perChMute = true;
                            if (v) perChVol = true;
                        }
                    }
                } else if (version == 1 && bLength >= 7) {
                    int ctrlSize = raw[i + 5] & 0xFF;
                    if (ctrlSize >= 1) {
                        int numEntries = (bLength - 7) / ctrlSize;
                        for (int ch = 0; ch < numEntries; ch++) {
                            int off = i + 6 + ch * ctrlSize;
                            if (off >= i + bLength) break;
                            int ctrl = raw[off] & 0xFF;
                            boolean m = (ctrl & 0x01) != 0;
                            boolean v = (ctrl & 0x02) != 0;
                            if (ch == 0) {
                                masterMute = m;
                                masterVol = v;
                            } else {
                                if (m) perChMute = true;
                                if (v) perChVol = true;
                            }
                        }
                    }
                }
                FeatureUnitInfo fu = new FeatureUnitInfo(
                        unitId, sourceId, masterMute, perChMute, masterVol, perChVol);
                featureUnits.add(fu);
                featureUnitsById.put(unitId, fu);
            } else if (version == 2 && subtype == AC_CLOCK_SOURCE && bLength >= 8) {
                int clockId = raw[i + 3] & 0xFF;
                int bmControls = raw[i + 5] & 0xFF;
                clockSourceControls.put(clockId, bmControls);
            } else if (version == 2 && subtype == AC_CLOCK_SELECTOR && bLength >= 6) {
                int selId = raw[i + 3] & 0xFF;
                int nrPins = raw[i + 4] & 0xFF;
                if (bLength >= 5 + nrPins) {
                    int[] pins = new int[nrPins];
                    for (int p = 0; p < nrPins; p++) {
                        pins[p] = raw[i + 5 + p] & 0xFF;
                    }
                    clockSelectorPins.put(selId, pins);
                }
            } else if (version == 2 && subtype == AC_CLOCK_MULTIPLIER && bLength >= 7) {
                multipliers.add(raw[i + 3] & 0xff);
            }
        }

        FeatureUnitInfo featureUnit(int terminal) {
            FeatureUnitInfo unit = findPlaybackFeatureUnit(terminal, outputTerminalType, outputTerminalSource,
                    unitSources, featureUnitsById, featureUnits);
            if (unit != null || terminal > 0) return unit;
            for (Map.Entry<Integer, Integer> out : outputTerminalSource.entrySet()) {
                if (Integer.valueOf(0x0101).equals(outputTerminalType.get(out.getKey()))) continue;
                unit = featureUnitsById.get(out.getValue());
                if (unit != null && unit.supportsVolume()) return unit;
            }
            return null;
        }
    }

    private static AudioFunction ownerFor(int stream, Map<Integer, AudioFunction> functions,
                                          List<Association> associations) {
        AudioFunction owner = null;
        for (Association group : associations) {
            if (!group.contains(stream)) continue;
            if (group.functionClass != USB_CLASS_AUDIO || group.isUac3()) return null;
            for (AudioFunction function : functions.values()) {
                if (!group.contains(function.id)) continue;
                if (owner != null && owner != function) return null;
                owner = function;
            }
            if (owner == null) return null;
        }
        for (AudioFunction function : functions.values()) {
            if (function.streams.contains(stream)) {
                if (owner != null && owner != function) return null;
                owner = function;
            }
        }
        if (owner != null || functions.size() != 1) return owner;
        AudioFunction single = functions.values().iterator().next();
        for (Association group : associations) if (group.contains(single.id)) return null;
        return single.declaresStreams ? null : single;
    }

    private static ParsedConfiguration parseConfiguration(byte[] raw, int start, int end, int index,
            int value, int total, boolean complete) {
        Map<Integer, AudioFunction> functions = new LinkedHashMap<>();
        List<Association> associations = new ArrayList<>();
        List<String> summaries = new ArrayList<>();
        ByteArrayOutputStream audioDescriptors = new ByteArrayOutputStream();
        boolean inAudioInterface = false;
        AudioFunction ac = null;
        boolean hasUac3 = false;
        int badd = 0;
        for (int i = start; i < end; i += raw[i] & 0xff) {
            int length = raw[i] & 0xff;
            int type = raw[i + 1] & 0xff;
            // Include associations, clocks, controls, formats and endpoints verbatim.
            // Configuration power fields and unrelated interfaces (e.g. HID) can differ.
            if (type == DESC_INTERFACE_ASSOCIATION) inAudioInterface = false;
            if (type == DESC_INTERFACE) inAudioInterface = length >= 9 && raw[i + 5] == USB_CLASS_AUDIO;
            if (type == DESC_INTERFACE_ASSOCIATION || inAudioInterface) audioDescriptors.write(raw, i, length);
            if (type == DESC_INTERFACE_ASSOCIATION && length >= 8) {
                Association group = new Association(raw, i);
                associations.add(group);
                if (group.isUac3()) {
                    badd = group.subclass;
                }
                summaries.add("iad=" + group.first + "+" + group.count + " class=" + group.functionClass
                        + " subclass=" + group.subclass + " protocol=" + group.protocol);
                ac = null;
            } else if (type == DESC_INTERFACE) {
                ac = null;
                if (!inAudioInterface) continue;
                int protocol = raw[i + 7] & 0xff;
                if ((raw[i + 6] & 0xff) == SUBCLASS_AUDIOCONTROL && raw[i + 3] == 0) {
                    ac = new AudioFunction(raw[i + 2] & 0xff, protocol);
                    functions.put(ac.id, ac);
                }
            } else if (ac != null && type == DESC_CS_INTERFACE) {
                ac.readControlDescriptor(raw, i, length);
            }
        }
        for (AudioFunction function : functions.values()) {
            summaries.add("ac=" + function.id + " uac=" + function.version);
            for (Map.Entry<Integer, Integer> terminal : function.inputTerminalClockSource.entrySet()) {
                function.clocks.put(terminal.getKey(), new Uac2Clock.Topology(function.id, terminal.getValue(),
                        function.clockSourceControls, function.clockSelectorPins, function.multipliers));
            }
        }

        List<AltSettingBuilder> altBuilders = new ArrayList<>();
        AltSettingBuilder currentAs = null;
        boolean uac3Stream = false;
        boolean lastEndpointWasIsoOut = false;
        for (int i = start; i < end; i += raw[i] & 0xff) {
            int bLength = raw[i] & 0xff;
            int bType = raw[i + 1] & 0xff;
            if (bType == DESC_INTERFACE || bType == DESC_INTERFACE_ASSOCIATION) {
                currentAs = null;
                uac3Stream = false;
                lastEndpointWasIsoOut = false;
                if (bType != DESC_INTERFACE || bLength < 9 || raw[i + 5] != USB_CLASS_AUDIO
                        || raw[i + 6] != SUBCLASS_AUDIOSTREAMING) continue;
                int iface = raw[i + 2] & 0xff;
                int alt = raw[i + 3] & 0xff;
                int protocol = raw[i + 7] & 0xff;
                AudioFunction owner = ownerFor(iface, functions, associations);
                if (owner != null) owner.interfaces.add(iface);
                uac3Stream = protocol == PROTOCOL_UAC3;
                for (Association group : associations) {
                    if (group.contains(iface) && group.isUac3()) uac3Stream = true;
                }
                if (uac3Stream) {
                    summaries.add("as=" + iface + " alt=" + alt + " uac=3");
                    continue;
                }
                if (alt == 0) continue;
                if ((owner == null && (!functions.isEmpty() || !associations.isEmpty()))
                        || (owner != null && owner.version == 3)) {
                    summaries.add("as=" + iface + " alt=" + alt + " skipped=unbound_or_uac3");
                    continue;
                }
                int version = owner == null ? (protocol == PROTOCOL_UAC2 ? 2 : 1) : owner.version;
                currentAs = new AltSettingBuilder(iface, alt, version, owner);
                altBuilders.add(currentAs);
            } else if (uac3Stream && bType == DESC_ENDPOINT && bLength >= 7) {
                // A UAC3 (including BADD) AS alternate must carry OUT isochronous audio data.
                // A microphone may have an OUT feedback endpoint (usage 1).
                int address = raw[i + 2] & 0xff;
                int attributes = raw[i + 3] & 0xff;
                int usage = (attributes >> 4) & 3;
                hasUac3 |= address > 0 && address <= 15 && (attributes & 3) == 1
                        && (usage == 0 || usage == 2);
            } else if (currentAs != null && bType == DESC_CS_INTERFACE && bLength >= 3) {
                int subtype = raw[i + 2] & 0xFF;
                if (subtype == AS_GENERAL) {
                    if (currentAs.uacVersion == 2 && bLength >= 16) {
                        currentAs.terminalLink = raw[i + 3] & 0xFF;
                        int formatType = raw[i + 5] & 0xFF;
                        int bmFormats = le32(raw, i + 6);
                        int nrCh = raw[i + 10] & 0xFF;
                        currentAs.isPcm = (formatType == 1) && ((bmFormats & 0x01) != 0);
                        if (nrCh > 0) currentAs.channelCount = nrCh;
                    } else if (currentAs.uacVersion == 1 && bLength >= 7) {
                        currentAs.terminalLink = raw[i + 3] & 0xFF;
                        int wFormatTag = le16(raw, i + 5);
                        currentAs.isPcm = (wFormatTag == 0x0001);
                    }
                } else if (subtype == AS_FORMAT_TYPE && bLength >= 6) {
                    int formatType = raw[i + 3] & 0xFF;
                    if (formatType == 1) {
                        if (currentAs.uacVersion == 2 && bLength >= 6) {
                            currentAs.subslotBytes = raw[i + 4] & 0xFF;
                            currentAs.bitResolution = raw[i + 5] & 0xFF;
                        } else if (currentAs.uacVersion == 1 && bLength >= 11) {
                            currentAs.channelCount = raw[i + 4] & 0xFF;
                            currentAs.subslotBytes = raw[i + 5] & 0xFF;
                            currentAs.bitResolution = raw[i + 6] & 0xFF;
                            int samFreqType = raw[i + 7] & 0xFF;
                            if (samFreqType == 0 && bLength >= 14) {
                                currentAs.continuousMinRateHz = le24(raw, i + 8);
                                currentAs.continuousMaxRateHz = le24(raw, i + 11);
                            } else if (samFreqType > 0) {
                                int maxEntries = Math.min(samFreqType, (bLength - 8) / 3);
                                int[] rates = new int[maxEntries];
                                for (int r = 0; r < maxEntries; r++) {
                                    rates[r] = le24(raw, i + 8 + r * 3);
                                }
                                currentAs.discreteSampleRates = rates;
                            }
                        }
                    } else {
                        currentAs.isPcm = false;
                    }
                }
            } else if (currentAs != null && bType == DESC_ENDPOINT && bLength >= 7) {
                int epAddr = raw[i + 2] & 0xFF;
                int bmAttr = raw[i + 3] & 0xFF;
                int rawMaxPkt = le16(raw, i + 4);
                int maxPkt = (rawMaxPkt & 0x07FF) * (1 + ((rawMaxPkt >>> 11) & 0x03));
                int bInterval = raw[i + 6] & 0xFF;

                int xferType = bmAttr & 0x03;
                boolean isIn = (epAddr & 0x80) != 0;
                int syncType = (bmAttr >>> 2) & 0x03;
                int usageType = (bmAttr >>> 4) & 0x03;

                if (xferType == 1 && !isIn && usageType != 1) {
                    // Isochronous OUT audio data endpoint
                    currentAs.endpointOut = epAddr;
                    currentAs.maxPacketSize = maxPkt;
                    currentAs.bInterval = bInterval;
                    currentAs.syncType = syncType;
                    lastEndpointWasIsoOut = true;
                } else if (xferType == 1 && isIn && (usageType == 1
                        || (usageType == 0 && currentAs.endpointOut > 0 && maxPkt <= 8))) {
                    // Isochronous IN explicit feedback endpoint
                    currentAs.endpointFeedback = epAddr;
                    currentAs.feedbackMaxPacketSize = maxPkt;
                    lastEndpointWasIsoOut = false;
                } else {
                    lastEndpointWasIsoOut = false;
                }
            } else if (currentAs != null && lastEndpointWasIsoOut && bType == DESC_CS_ENDPOINT && bLength >= 4) {
                int subtype = raw[i + 2] & 0xFF;
                if (subtype == 0x01) { // EP_GENERAL
                    int epAttr = raw[i + 3] & 0xFF;
                    currentAs.epSupportsFreqControl = (epAttr & 0x01) != 0;
                }
            }
        }

        List<AltSettingInfo> alts = new ArrayList<>();
        Map<AltSettingInfo, AudioFunction> owners = new HashMap<>();
        Map<AltSettingInfo, FeatureUnitInfo> units = new HashMap<>();
        int version = 0;
        int primaryControl = -1;
        for (AltSettingBuilder b : altBuilders) {
            AudioFunction owner = b.owner;
            summaries.add("as=" + b.interfaceNumber + " alt=" + b.altSetting + " ac=" + (owner == null ? -1 : owner.id)
                    + " uac=" + b.uacVersion + " epOut=" + b.endpointOut + " pcm=" + b.isPcm + " bits=" + b.bitResolution);
            if (b.endpointOut <= 0 || !b.isPcm || b.subslotBytes < 2 || b.subslotBytes > 4) continue;
            if (b.bitResolution <= 0) b.bitResolution = b.subslotBytes * 8;
            if (b.channelCount <= 0) b.channelCount = 2;
            AltSettingInfo alt = b.build();
            if (alts.isEmpty() && owner != null) primaryControl = owner.id;
            if (owner != null) {
                owners.put(alt, owner);
                units.put(alt, owner.featureUnit(alt.terminalLink));
            }
            alts.add(alt);
            version = Math.max(version, alt.uacVersion);
        }
        if (alts.isEmpty()) {
            for (AudioFunction function : functions.values()) {
                if (function.version <= 2 && function.version > version) {
                    version = function.version;
                    primaryControl = function.id;
                }
            }
        }
        ParsedUsbAudioDevice device = new ParsedUsbAudioDevice(version, primaryControl, owners, units,
                alts.isEmpty() ? null : units.get(alts.get(0)), alts);
        return new ParsedConfiguration(index, value, total, complete, hasUac3, badd, device, summaries,
                audioDescriptors.toByteArray());
    }

    private static FeatureUnitInfo findPlaybackFeatureUnit(
            int playbackTerminalId,
            Map<Integer, Integer> outputTerminalType,
            Map<Integer, Integer> outputTerminalSource,
            Map<Integer, int[]> unitSources,
            Map<Integer, FeatureUnitInfo> featureUnitsById,
            List<FeatureUnitInfo> featureUnits) {
        if (featureUnits.isEmpty()) return null;

        // 1. Walk backward from playback OutputTerminals (wTerminalType != 0x0101 USB Streaming capture)
        FeatureUnitInfo bestOnPath = null;
        for (Map.Entry<Integer, Integer> outEntry : outputTerminalSource.entrySet()) {
            int outId = outEntry.getKey();
            Integer outType = outputTerminalType.get(outId);
            if (outType != null && outType == 0x0101) continue; // Skip USB capture output terminal

            List<FeatureUnitInfo> fusOnPath = new ArrayList<>();
            boolean reachesPlaybackInput = collectFeatureUnitsReachingInput(
                    outEntry.getValue(), playbackTerminalId, unitSources, featureUnitsById,
                    new HashSet<>(), fusOnPath);
            if (reachesPlaybackInput && !fusOnPath.isEmpty()) {
                for (FeatureUnitInfo fu : fusOnPath) {
                    if (fu.supportsVolume()) return fu;
                    if (bestOnPath == null) bestOnPath = fu;
                }
            }
        }
        if (bestOnPath != null) return bestOnPath;

        // 2. Direct child of playbackTerminalId
        for (FeatureUnitInfo fu : featureUnits) {
            if (playbackTerminalId > 0 && fu.sourceId == playbackTerminalId && fu.supportsVolume()) {
                return fu;
            }
        }
        for (FeatureUnitInfo fu : featureUnits) {
            if (playbackTerminalId > 0 && fu.sourceId == playbackTerminalId) {
                return fu;
            }
        }

        return null;
    }

    private static boolean collectFeatureUnitsReachingInput(
            int nodeId,
            int targetInputId,
            Map<Integer, int[]> unitSources,
            Map<Integer, FeatureUnitInfo> featureUnitsById,
            Set<Integer> visited,
            List<FeatureUnitInfo> found) {
        if (nodeId <= 0 || !visited.add(nodeId)) return false;
        if (targetInputId > 0 && nodeId == targetInputId) return true;

        int[] sources = unitSources.get(nodeId);
        if (sources == null) return false;
        boolean reached = false;
        for (int src : sources) {
            if (collectFeatureUnitsReachingInput(src, targetInputId, unitSources, featureUnitsById, visited, found)) {
                reached = true;
            }
        }
        if (reached) {
            FeatureUnitInfo fu = featureUnitsById.get(nodeId);
            if (fu != null && !found.contains(fu)) {
                found.add(fu);
            }
        }
        return reached;
    }

    /**
     * Selects the best bit-perfect AudioStreaming alt setting for the requested
     * source bit depth, sample rate, and channel count. Never selects DSD/raw
     * non-PCM alt settings and strongly avoids truncating bit depth.
     */
    public static AltSettingInfo selectBestAltSetting(
            ParsedUsbAudioDevice device,
            int sourceBitDepth,
            int targetSampleRateHz,
            int targetChannels) {
        List<AltSettingInfo> ranked = rankCandidateAltSettings(device, sourceBitDepth, targetSampleRateHz, targetChannels);
        return ranked.isEmpty() ? null : ranked.get(0);
    }

    enum PlaybackFailure {
        CHANNEL_UNSUPPORTED, RATE_UNSUPPORTED, SETUP_FAILED, DESCRIPTOR_FAILED, OPEN_FAILED, STREAM_FAILED, UAC3_UNSUPPORTED;

        PlaybackFailure combine(PlaybackFailure other) {
            // An inconclusive setup/claim failure outranks a rate rejection from another alternate.
            return ordinal() >= other.ordinal() ? this : other;
        }
    }

    public static List<AltSettingInfo> rankCandidateAltSettings(ParsedUsbAudioDevice device,
            int sourceBitDepth, int targetSampleRateHz, int targetChannels) {
        if (device == null || !device.isValidPlaybackDevice()) return Collections.emptyList();
        int desiredBits = sourceBitDepth > 0 ? sourceBitDepth : 24;
        int desiredCh = targetChannels > 0 ? targetChannels : 2;
        List<AltSettingInfo> eligible = new ArrayList<>();
        for (AltSettingInfo alt : device.playbackAltSettings) {
            if (alt.isPcm && alt.endpointOut > 0 && alt.channelCount == desiredCh
                    && (targetSampleRateHz <= 0 || alt.supportsRateInDescriptor(targetSampleRateHz))) {
                eligible.add(alt);
            }
        }
        eligible.sort(Comparator.comparingInt((AltSettingInfo alt) -> altScore(alt, desiredBits)).reversed());
        return eligible;
    }

    private static int altScore(AltSettingInfo alt, int desiredBits) {
        int score = 0;
        if (alt.bitResolution == desiredBits) {
            score += 1000;
        } else if (alt.bitResolution > desiredBits) {
            score += 850 - (alt.bitResolution - desiredBits);
        } else {
            score += 100 + alt.bitResolution;
        }

        if (alt.subslotBytes * 8 == alt.bitResolution) {
            score += 20;
        }
        if (alt.syncType == 1 && alt.endpointFeedback > 0) {
            score += 30;
        } else if (alt.syncType == 1) {
            score += 10;
        }

        return score;
    }

    /**
     * Parses a UAC 2.0 CS_SAM_FREQ_CONTROL RANGE response buffer into discrete
     * supported sample rates (Hz), sorted and deduplicated.
     */
    public static int[] parseUac2SampleRateRange(byte[] response, int length) {
        return parseUac2RateTable(response, length).discreteRates();
    }

    static final class Uac2RateTable {
        private final List<Subrange> ranges;
        final boolean complete;

        Uac2RateTable(List<Subrange> ranges, boolean complete) {
            this.ranges = ranges;
            this.complete = complete;
        }

        boolean supportsRate(int rate) {
            for (Subrange range : ranges) {
                if (range.contains(rate)) return true;
            }
            return false;
        }

        boolean rulesOut(int rate) {
            return complete && !supportsRate(rate);
        }

        int maxRateHz() {
            int max = 0;
            for (Subrange range : ranges) max = Math.max(max, range.max);
            return max;
        }

        int[] discreteRates() {
            List<Integer> rates = new ArrayList<>();
            for (Subrange range : ranges) {
                int previousCount = rates.size();
                if (range.min != range.max && range.resolution > 0) {
                    for (int rate : STANDARD_SAMPLE_RATES) {
                        if (range.contains(rate)) rates.add(rate);
                    }
                }
                if (rates.size() == previousCount) {
                    rates.add(range.min);
                    if (range.min != range.max) rates.add(range.max);
                }
            }
            int[] out = new int[rates.size()];
            for (int i = 0; i < rates.size(); i++) out[i] = rates.get(i);
            return AudioQualityModels.sanitizeSampleRates(out);
        }
    }

    private static final class Subrange {
        final int min, max, resolution;

        Subrange(int min, int max, int resolution) {
            this.min = min;
            this.max = max;
            this.resolution = resolution;
        }

        boolean contains(int rate) {
            return rate >= min && rate <= max && (resolution == 0 || (rate - min) % resolution == 0);
        }
    }

    static Uac2RateTable parseUac2RateTable(byte[] response, int length) {
        if (response == null || length < 2 || length > response.length) {
            return new Uac2RateTable(Collections.emptyList(), false);
        }
        int declared = le16(response, 0);
        boolean complete = declared > 0 && length >= 2 + declared * 12;
        List<Subrange> ranges = new ArrayList<>();
        for (int i = 0, off = 2; i < declared && off + 12 <= length; i++, off += 12) {
            int min = le32(response, off);
            int max = le32(response, off + 4);
            int res = le32(response, off + 8);
            if (min > 0 && max >= min && res >= 0) ranges.add(new Subrange(min, max, res));
            else complete = false;
        }
        return new Uac2RateTable(ranges, complete);
    }

    /**
     * Parses a UAC 2.0 FU_VOLUME_CONTROL RANGE response (wNumSubRanges + 6-byte
     * signed Q8.8 min/max/res tuples in 1/256 dB units).
     */
    public static VolumeRange parseUac2VolumeRange(byte[] response, int length) {
        if (response == null || length < 8 || length > response.length) return null;
        int numSubRanges = le16(response, 0);
        if (numSubRanges <= 0) return null;

        int minFinite = Integer.MAX_VALUE;
        int minAny = Integer.MAX_VALUE;
        int maxAny = Integer.MIN_VALUE;
        int minRes = Integer.MAX_VALUE;

        int off = 2;
        for (int s = 0; s < numSubRanges && off + 6 <= length; s++, off += 6) {
            int minVal = le16Signed(response, off);
            int maxVal = le16Signed(response, off + 2);
            int resVal = le16(response, off + 4);
            if (maxVal < minVal) continue;
            if (minVal < minAny) minAny = minVal;
            if (minVal != VOLUME_SILENCE_DB256 && minVal < minFinite) minFinite = minVal;
            if (maxVal > maxAny) maxAny = maxVal;
            if (resVal > 0 && resVal < minRes) minRes = resVal;
        }
        if (maxAny == Integer.MIN_VALUE || minAny == Integer.MAX_VALUE) return null;
        int chosenMin = (minFinite != Integer.MAX_VALUE && minFinite < maxAny) ? minFinite : minAny;
        int chosenRes = (minRes != Integer.MAX_VALUE) ? minRes : 256;
        if (maxAny <= chosenMin) return null;
        return new VolumeRange(chosenMin, maxAny, chosenRes);
    }

    /**
     * Quantizes a target Q8.8 volume value (1/256 dB) to a valid hardware step
     * supported by the DAC within [minDb256, maxDb256].
     */
    public static int quantizeVolumeDb256(int targetDb256, int minDb256, int maxDb256, int resDb256) {
        if (maxDb256 <= minDb256) return maxDb256;
        if (targetDb256 <= minDb256) return minDb256;
        if (targetDb256 >= maxDb256) return maxDb256;
        int step = Math.max(1, resDb256);
        int steps = Math.round((targetDb256 - minDb256) / (float) step);
        int q = minDb256 + steps * step;
        if (q < minDb256) return minDb256;
        if (q > maxDb256) return maxDb256;
        return q;
    }

    /**
     * Maps a 0..100 user volume percentage onto a perceptual audiophile dB taper
     * (covering up to 72 dB dynamic window below maxDb) quantized to DAC hardware steps.
     */
    public static int percentToVolumeDb256(float percent, int minDb256, int maxDb256, int resDb256) {
        if (maxDb256 <= minDb256) return maxDb256;
        if (percent <= 0f) return minDb256;
        if (percent >= 100f) return maxDb256;

        float frac = Math.max(0f, Math.min(1f, percent / 100f));
        int effectiveMin = Math.max(minDb256, maxDb256 - (72 * 256));
        double span = maxDb256 - effectiveMin;
        double target = maxDb256 - span * Math.pow(1.0 - frac, 1.35);
        return quantizeVolumeDb256((int) Math.round(target), minDb256, maxDb256, resDb256);
    }

    /**
     * Inverse of percentToVolumeDb256() for syncing slider UI with DAC hardware dB.
     */
    public static float volumeDb256ToPercent(int db256, int minDb256, int maxDb256, boolean muted) {
        if (muted || maxDb256 <= minDb256 || db256 <= minDb256 || db256 == VOLUME_SILENCE_DB256) {
            return 0f;
        }
        if (db256 >= maxDb256) return 100f;
        int effectiveMin = Math.max(minDb256, maxDb256 - (72 * 256));
        if (db256 <= effectiveMin) return 1f;
        double ratio = (double) (maxDb256 - db256) / (double) (maxDb256 - effectiveMin);
        double frac = 1.0 - Math.pow(Math.max(0.0, Math.min(1.0, ratio)), 1.0 / 1.35);
        return (float) Math.max(1.0, Math.min(100.0, frac * 100.0));
    }

    public static String formatVolumeDb(int db256) {
        if (db256 == VOLUME_SILENCE_DB256) return "-∞ dB";
        double db = db256 / 256.0;
        if (Math.abs(db) < 0.05) return "0.0 dB";
        if (db > 0.0) return String.format(Locale.US, "+%.1f dB", db);
        return String.format(Locale.US, "%.1f dB", db);
    }

    private static int le16(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int le16Signed(byte[] b, int off) {
        return (short) le16(b, off);
    }

    private static int le24(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8) | ((b[off + 2] & 0xFF) << 16);
    }

    private static int le32(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static final class AltSettingBuilder {
        final int interfaceNumber;
        final int altSetting;
        final int uacVersion;
        int terminalLink = -1;
        boolean isPcm = true;
        int channelCount = 2;
        int subslotBytes = 0;
        int bitResolution = 0;
        int endpointOut = -1;
        int maxPacketSize = 0;
        int bInterval = 1;
        int syncType = 0;
        boolean epSupportsFreqControl = false;
        int endpointFeedback = 0;
        int feedbackMaxPacketSize = 0;
        int[] discreteSampleRates = new int[0];
        int continuousMinRateHz = 0;
        int continuousMaxRateHz = 0;

        final AudioFunction owner;

        AltSettingBuilder(int interfaceNumber, int altSetting, int uacVersion, AudioFunction owner) {
            this.owner = owner;
            this.interfaceNumber = interfaceNumber;
            this.altSetting = altSetting;
            this.uacVersion = uacVersion;
        }

        AltSettingInfo build() {
            return new AltSettingInfo(
                    interfaceNumber,
                    altSetting,
                    uacVersion,
                    terminalLink,
                    isPcm,
                    channelCount,
                    subslotBytes,
                    bitResolution,
                    endpointOut,
                    maxPacketSize,
                    bInterval,
                    syncType,
                    epSupportsFreqControl,
                    endpointFeedback,
                    feedbackMaxPacketSize,
                    discreteSampleRates,
                    continuousMinRateHz,
                    continuousMaxRateHz
            );
        }
    }
}
