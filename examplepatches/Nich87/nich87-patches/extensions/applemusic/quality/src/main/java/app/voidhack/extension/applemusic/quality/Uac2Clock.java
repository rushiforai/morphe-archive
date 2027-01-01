package app.voidhack.extension.applemusic.quality;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class Uac2Clock {
    private static final int HOST_TO_INTERFACE = 0x21;
    private static final int INTERFACE_TO_HOST = 0xA1;
    private static final int CUR = 0x01;
    private static final int RANGE = 0x02;
    private static final int SAMPLE_RATE = 0x0100;
    private static final int CLOCK_VALIDITY = 0x0200;
    private static final int READ_ONLY = 1;
    private static final int READ_WRITE = 3;
    private static final int TIMEOUT_MS = 1000;

    @FunctionalInterface
    interface ControlTransfer {
        int transfer(int requestType, int request, int value, int index,
                     byte[] buffer, int length, int timeoutMs);
    }

    enum ClockState {
        SOURCE, MULTI_PIN_SELECTOR, MULTIPLIER_UNSUPPORTED, MISSING, CYCLE, AMBIGUOUS,
        SELECTOR_READ_FAILED, DEPTH_LIMIT
    }

    static final class Resolution {
        final Uac2Clock clock;
        final ClockState state;
        final String reason;

        private Resolution(Uac2Clock clock) {
            this.clock = clock;
            state = ClockState.SOURCE;
            reason = "source=" + clock.sourceId;
        }

        private Resolution(ClockState state, String detail) {
            this.clock = null;
            this.state = state;
            this.reason = state.name() + detail;
        }
    }

    /** One terminal's clock graph, scoped to its owning AudioControl interface. */
    static final class Topology {
        final int interfaceId;
        final int rootId;
        private final Map<Integer, Integer> sources;
        private final Map<Integer, int[]> selectors;
        private final Set<Integer> multipliers;
        final Resolution descriptor;

        Topology(int interfaceId, int rootId, Map<Integer, Integer> sources,
                 Map<Integer, int[]> selectors, Set<Integer> multipliers) {
            this.interfaceId = interfaceId;
            this.rootId = rootId;
            this.sources = sources;
            this.selectors = selectors;
            this.multipliers = multipliers;
            descriptor = walk(null);
        }

        boolean needsSelectorRead() {
            return descriptor.state == ClockState.MULTI_PIN_SELECTOR;
        }

        Resolution resolveClock(ControlTransfer transfer) {
            return needsSelectorRead() ? walk(transfer) : descriptor;
        }

        private Resolution walk(ControlTransfer transfer) {
            Set<Integer> visited = new HashSet<>();
            int id = rootId;
            for (int depth = 0; depth <= 8; depth++) {
                if (!visited.add(id)) return new Resolution(ClockState.CYCLE, " entity=" + id);
                Integer controls = sources.get(id);
                int[] pins = selectors.get(id);
                if ((controls != null && pins != null) || (multipliers.contains(id)
                        && (controls != null || pins != null))) {
                    return new Resolution(ClockState.AMBIGUOUS, " entity=" + id);
                }
                if (controls != null && id > 0) {
                    return new Resolution(new Uac2Clock(interfaceId, id, controls));
                }
                if (multipliers.contains(id)) return new Resolution(ClockState.MULTIPLIER_UNSUPPORTED, " entity=" + id);
                if (id <= 0 || pins == null || pins.length == 0) return new Resolution(ClockState.MISSING, " entity=" + id);
                if (depth == 8) break;
                int pin = 1;
                if (pins.length > 1) {
                    if (transfer == null) return new Resolution(ClockState.MULTI_PIN_SELECTOR, "");
                    byte[] data = new byte[1];
                    int ret = transfer.transfer(INTERFACE_TO_HOST, CUR, 0x0100,
                            (id << 8) | interfaceId, data, 1, TIMEOUT_MS);
                    pin = data[0] & 0xFF;
                    if (ret != 1 || pin < 1 || pin > pins.length) {
                        return new Resolution(ClockState.SELECTOR_READ_FAILED, " selector.GET_CUR entity=" + id + " ret=" + ret + " pin=" + pin);
                    }
                }
                id = pins[pin - 1];
            }
            return new Resolution(ClockState.DEPTH_LIMIT, " entity=" + id);
        }
    }

    final int sourceId;
    final int index;
    private final int frequencyAccess;
    private final int validityAccess;

    Uac2Clock(int interfaceId, int sourceId, int controls) {
        this.sourceId = sourceId;
        index = (sourceId << 8) | interfaceId;
        frequencyAccess = controls & 0x03;
        validityAccess = (controls >>> 2) & 0x03;
    }

    boolean setRateIfWritable(ControlTransfer transfer, int rateHz) {
        if (frequencyAccess == READ_ONLY) return true;
        if (frequencyAccess != READ_WRITE) return false;
        byte[] data = ByteBuffer.allocate(Integer.BYTES).order(ByteOrder.LITTLE_ENDIAN)
                .putInt(rateHz).array();
        return transfer.transfer(HOST_TO_INTERFACE, CUR, SAMPLE_RATE, index,
                data, data.length, TIMEOUT_MS) == data.length;
    }

    boolean confirmsRate(ControlTransfer transfer, int rateHz) {
        if (frequencyAccess != READ_ONLY && frequencyAccess != READ_WRITE) return false;
        byte[] rate = new byte[Integer.BYTES];
        if (transfer.transfer(INTERFACE_TO_HOST, CUR, SAMPLE_RATE, index,
                rate, rate.length, TIMEOUT_MS) != rate.length
                || ByteBuffer.wrap(rate).order(ByteOrder.LITTLE_ENDIAN).getInt() != rateHz) {
            return false;
        }

        if (validityAccess == 0) return true;
        if (validityAccess != READ_ONLY) return false;
        byte[] validity = new byte[1];
        return transfer.transfer(INTERFACE_TO_HOST, CUR, CLOCK_VALIDITY, index,
                validity, validity.length, TIMEOUT_MS) == validity.length && validity[0] == 1;
    }

    int[] queryRates(ControlTransfer transfer) {
        return queryRateTable(transfer).discreteRates();
    }

    UsbAudioDescriptorParser.Uac2RateTable queryRateTable(ControlTransfer transfer) {
        if (frequencyAccess != READ_ONLY && frequencyAccess != READ_WRITE) {
            return UsbAudioDescriptorParser.parseUac2RateTable(null, 0);
        }
        byte[] data = new byte[256];
        int length = transfer.transfer(INTERFACE_TO_HOST, RANGE, SAMPLE_RATE, index,
                data, data.length, TIMEOUT_MS);
        if (length == data.length) {
            int subRanges = (data[0] & 0xff) | ((data[1] & 0xff) << 8);
            int expectedLength = 2 + subRanges * 12;
            if (expectedLength > length) {
                data = new byte[Math.min(expectedLength, 4096)];
                length = transfer.transfer(INTERFACE_TO_HOST, RANGE, SAMPLE_RATE, index,
                        data, data.length, TIMEOUT_MS);
            }
        }
        return UsbAudioDescriptorParser.parseUac2RateTable(data, length);
    }
}

/** Coalesces Feature Unit writes while keeping each gain value with its stream's volume range. */
final class UsbVolumeQueue {
    static final class Write {
        final long generation;
        final int db256;
        final boolean mute;

        Write(long generation, int db256, boolean mute) {
            this.generation = generation;
            this.db256 = db256;
            this.mute = mute;
        }
    }

    private volatile long generation;
    private Write pending;

    long generation() {
        return generation;
    }

    // The engine serializes advance and take with the USB control transfer under CTRL_LOCK.
    synchronized void advance() {
        generation++;
    }

    synchronized boolean offer(long stream, int db256, boolean mute) {
        if (stream != generation) return false;
        boolean schedule = pending == null;
        pending = new Write(stream, db256, mute);
        return schedule;
    }

    synchronized Write take() {
        Write write = pending;
        pending = null;
        return write != null && write.generation == generation ? write : null;
    }
}
