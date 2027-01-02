package com.topgboard.voicefirst.extension;

import java.io.ByteArrayOutputStream;

/**
 * Minimal protobuf field walker that enables Rambler's on-device voice-corrections
 * learning (MuseStats) in the User Feature Cache. On a renamed package no Phenotype
 * server config ever arrives, so both gates stay closed by default:
 * {@code enabled_user_feature_cache_features} must list feature 23 (MUSE_STATS), and
 * {@code input_actions_processor_params} must carry a MuseStats config (field 8) with
 * a non-zero word limit (field 17). Malformed input is returned unchanged.
 */
final class VoiceCorrectionsProto {

    private static final int MUSE_STATS_FEATURE_FIELD = 23;
    private static final int MUSE_STATS_CONFIG_FIELD = 8;
    private static final int VOICE_CORRECTION_BUDGET_FIELD = 7;
    private static final int MIN_OCCURRENCE_FIELD = 8;
    private static final int LEARNED_WORD_BUDGET_FIELD = 16;
    private static final int WORD_LIMIT_FIELD = 17;
    private static final int DEFAULT_VOICE_CORRECTION_BUDGET = 50;
    private static final int DEFAULT_MIN_OCCURRENCE = 3;
    private static final int DEFAULT_LEARNED_WORD_BUDGET = 20;
    private static final int WORD_LIMIT = 500;

    private static final int WIRE_VARINT = 0;
    private static final int WIRE_FIXED64 = 1;
    private static final int WIRE_LENGTH = 2;
    private static final int WIRE_FIXED32 = 5;

    private VoiceCorrectionsProto() {
    }

    /** Adds MUSE_STATS to a cache feature list that lacks it (including empty defaults). */
    static byte[] withMuseStatsFeature(byte[] features) {
        if (features == null) {
            return null;
        }
        int offset = 0;
        while (offset < features.length) {
            Field entry = Field.read(features, offset);
            if (entry == null || entry.number != 1 || entry.wireType != WIRE_LENGTH) {
                return features;
            }
            Field feature = Field.read(features, entry.valueStart);
            if (feature == null || feature.end > entry.end) {
                return features;
            }
            if (feature.number == MUSE_STATS_FEATURE_FIELD) {
                return features;
            }
            offset = entry.end;
        }
        byte[] feature = lengthField(MUSE_STATS_FEATURE_FIELD, new byte[0]);
        return concat(features, lengthField(1, feature));
    }

    /**
     * Gives the MuseStats config a word limit when it has none. A missing config is
     * added with Gboard's own defaults for the other values plus a non-zero voice
     * correction budget; an existing one is merged (protobuf singular-field semantics)
     * by appending only the limit.
     */
    static byte[] withMuseStatsWordLimit(byte[] params) {
        if (params == null) {
            return null;
        }
        boolean hasConfig = false;
        int offset = 0;
        while (offset < params.length) {
            Field field = Field.read(params, offset);
            if (field == null) {
                return params;
            }
            if (field.number == MUSE_STATS_CONFIG_FIELD) {
                if (field.wireType != WIRE_LENGTH) {
                    return params;
                }
                hasConfig = true;
                Integer limit = varintField(params, field.valueStart, field.end, WORD_LIMIT_FIELD);
                if (limit == null) {
                    return params;
                }
                if (limit.intValue() > 0) {
                    return params;
                }
            }
            offset = field.end;
        }
        ByteArrayOutputStream config = new ByteArrayOutputStream();
        if (!hasConfig) {
            writeVarintField(config, VOICE_CORRECTION_BUDGET_FIELD, DEFAULT_VOICE_CORRECTION_BUDGET);
            writeVarintField(config, MIN_OCCURRENCE_FIELD, DEFAULT_MIN_OCCURRENCE);
            writeVarintField(config, LEARNED_WORD_BUDGET_FIELD, DEFAULT_LEARNED_WORD_BUDGET);
        }
        writeVarintField(config, WORD_LIMIT_FIELD, WORD_LIMIT);
        return concat(params, lengthField(MUSE_STATS_CONFIG_FIELD, config.toByteArray()));
    }

    /** Returns the last value of a varint field, 0 when absent, or null when malformed. */
    private static Integer varintField(byte[] bytes, int start, int end, int number) {
        int value = 0;
        int offset = start;
        while (offset < end) {
            Field field = Field.read(bytes, offset);
            if (field == null || field.end > end) {
                return null;
            }
            if (field.number == number) {
                if (field.wireType != WIRE_VARINT) {
                    return null;
                }
                value = field.varint;
            }
            offset = field.end;
        }
        return Integer.valueOf(value);
    }

    private static byte[] lengthField(int number, byte[] value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeTag(out, number, WIRE_LENGTH);
        writeVarint(out, value.length);
        out.write(value, 0, value.length);
        return out.toByteArray();
    }

    private static void writeVarintField(ByteArrayOutputStream out, int number, int value) {
        writeTag(out, number, WIRE_VARINT);
        writeVarint(out, value);
    }

    private static void writeTag(ByteArrayOutputStream out, int number, int wireType) {
        writeVarint(out, (number << 3) | wireType);
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    private static final class Field {
        final int number;
        final int wireType;
        final int varint;
        final int valueStart;
        final int end;

        private Field(int number, int wireType, int varint, int valueStart, int end) {
            this.number = number;
            this.wireType = wireType;
            this.varint = varint;
            this.valueStart = valueStart;
            this.end = end;
        }

        /** Reads one field at {@code offset}, or null when malformed/truncated. */
        static Field read(byte[] bytes, int offset) {
            if (offset < 0 || offset >= bytes.length) {
                return null;
            }
            long tag = 0;
            int shift = 0;
            int pos = offset;
            boolean tagDone = false;
            while (pos < bytes.length && shift < 35) {
                int b = bytes[pos++] & 0xFF;
                tag |= (long) (b & 0x7F) << shift;
                shift += 7;
                if ((b & 0x80) == 0) {
                    tagDone = true;
                    break;
                }
            }
            if (!tagDone || pos > bytes.length) {
                return null;
            }
            int number = (int) (tag >>> 3);
            int wireType = (int) (tag & 7);
            if (number <= 0) {
                return null;
            }
            switch (wireType) {
                case WIRE_VARINT: {
                    long value = 0;
                    int s = 0;
                    boolean done = false;
                    while (pos < bytes.length && s < 70) {
                        int b = bytes[pos++] & 0xFF;
                        value |= (long) (b & 0x7F) << s;
                        s += 7;
                        if ((b & 0x80) == 0) {
                            done = true;
                            break;
                        }
                    }
                    if (!done) {
                        return null;
                    }
                    return new Field(number, wireType, (int) value, pos, pos);
                }
                case WIRE_FIXED64:
                    if (pos + 8 > bytes.length) {
                        return null;
                    }
                    return new Field(number, wireType, 0, pos, pos + 8);
                case WIRE_LENGTH: {
                    long length = 0;
                    int s = 0;
                    boolean done = false;
                    while (pos < bytes.length && s < 35) {
                        int b = bytes[pos++] & 0xFF;
                        length |= (long) (b & 0x7F) << s;
                        s += 7;
                        if ((b & 0x80) == 0) {
                            done = true;
                            break;
                        }
                    }
                    if (!done || length < 0 || pos + length > bytes.length) {
                        return null;
                    }
                    return new Field(number, wireType, 0, pos, (int) (pos + length));
                }
                case WIRE_FIXED32:
                    if (pos + 4 > bytes.length) {
                        return null;
                    }
                    return new Field(number, wireType, 0, pos, pos + 4);
                default:
                    return null;
            }
        }
    }
}
